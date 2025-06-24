from datetime import datetime
import re

def parse_release_date(date_str):
    # 한국어 형식: '2024년 6월 20일'
    kr_match = re.match(r"(\d{4})년\s*(\d{1,2})월\s*(\d{1,2})일", date_str)
    if kr_match:
        year, month, day = kr_match.groups()
        return f"{year}-{int(month):02d}-{int(day):02d}"
    # 영어 형식: '20 Jun, 2024' or 'Jun 20, 2024'
    try:
        return datetime.strptime(date_str.strip(), '%d %b, %Y').strftime('%Y-%m-%d')
    except:
        try:
            return datetime.strptime(date_str.strip(), '%b %d, %Y').strftime('%Y-%m-%d')
        except:
            return "0000-00-00"

import requests
from bs4 import BeautifulSoup
import time
import json
import random
import os
import re
from dateutil import parser

HEADERS = {
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko)'
}

def get_next_file_index(directory='.'):
    index = 0
    while os.path.exists(os.path.join(directory, f"steam_game_page_{index}.json")):
        index += 1
    return index

# [발매일] 정규화 함수 선언
def normalize_date(date_str):
    try:
        date_str = date_str.replace("년", "-").replace("월", "-").replace("일", "")
        return parser.parse(date_str).strftime('%Y-%m-%d')
    except:
        return date_str.strip()
    
# [개발자] 정규화 함수 선언
def clean_text(text):
    return re.sub(r'[\s\n]+', ' ', text).replace("개발자:", "").strip().lower()

def fetch_all_appids():
    url = "https://api.steampowered.com/ISteamApps/GetAppList/v2/"
    try:
        res = requests.get(url, timeout=15)
        apps = res.json()["applist"]["apps"]
        return apps
    except Exception as e:
        print(f"❌ 전체 appid 목록 가져오기 실패: {e}")
        return []

def load_finished_appids():
    if os.path.exists('finished_appids.json'):
        with open('finished_appids.json', 'r', encoding='utf-8') as f:
            return set(json.load(f))
    return set()

def save_finished_appids(appids):
    with open('finished_appids.json', 'w', encoding='utf-8') as f:
        json.dump(list(appids), f, ensure_ascii=False, indent=4)

def check_korean_support(soup):
    lang_table = soup.find('table', class_='game_language_options')
    if not lang_table:
        return False
    for row in lang_table.find_all('tr'):
        cols = row.find_all('td')
        if not cols:
            continue
        lang_name = cols[0].text.strip()
        if '한국어' in lang_name or 'Korean' in lang_name:
            if any('지원하지 않음' in col.get_text() for col in cols):
                return False
            if any('✔' in col.get_text() or '지원' in col.get_text() or col.find('img') for col in cols[1:]):
                return True
    return False

def determine_game_type(soup, name):
    name_lower = name.lower()
    if any(keyword in name_lower for keyword in [
        'demo',       
        '체험판',      
        'prologue',   
        'trial',      
        'test',        
        '프롤로그',     
        '데모',         
        '체험',         
        '테스트'        
    ]):
        return 'Demo'
    bubble = soup.find('div', class_='game_area_bubble')
    if bubble and '하위 콘텐츠입니다' in bubble.get_text():
        return 'DLC'
    return 'Game'

# 평가 수
def extract_review_count(soup):
    # (0) 가장 명확한 '(평가 28,878개)' 패턴
    summary_bar = soup.find('div', class_='user_reviews_summary_bar')
    if summary_bar:
        count_tag = summary_bar.find('span', string=re.compile(r'평가\s*[\d,]+개'))
        if count_tag:
            match = re.search(r'평가\s*([\d,]+)개', count_tag.text)
            if match:
                return int(match.group(1).replace(',', ''))

    # (1) 기존 방식: "(20,348)" 형식
    tag = soup.find('span', class_='responsive_reviewdesc')
    if tag:
        match = re.search(r'\(([\d,]+)\)', tag.text)
        if match:
            return int(match.group(1).replace(',', ''))

    # (2) 기존 방식: "20,348개 사용자 평가"
    match = re.search(r'([\d,]+)\s*개 사용자 평가', soup.get_text())
    if match:
        return int(match.group(1).replace(',', ''))

    # (3) 기존 방식: "Very Positive<br>Based on 20,348 user reviews"
    alt_tag = soup.find(attrs={"data-tooltip-html": re.compile("user reviews")})
    if alt_tag:
        match = re.search(r'([\d,]+) user reviews', alt_tag["data-tooltip-html"])
        if match:
            return int(match.group(1).replace(',', ''))

    return 0

def check_demo_available(soup):
    demo_btn = soup.find('div', id='demoGameBtn')
    if demo_btn:
        # 버튼이 있으면 데모 있음으로 판단
        return True
    return False

def get_game_details(appid):
    url = f'https://store.steampowered.com/app/{appid}/?l=koreana'
    try:
        res = requests.get(url, headers=HEADERS, timeout=10)
        if res.status_code != 200:
            return None
        soup = BeautifulSoup(res.text, 'html.parser')
    except:
        return None

    name_tag = soup.find('div', class_='apphub_AppName')
    name = name_tag.text.strip() if name_tag else None
    if not name:
        return None
    
    # DLC 등 하위 콘텐츠 제외
    exclude_keywords = [
        # 영어 키워드
        'dlc', 'bundle', 'expansion', 'skin', 'ost', 'soundtrack', 'pack', 'outfit',
        'trial', 'test', 'prologue', 'chapter', 'demo', 'episode', 'mod', 'modpack',
        'lite', 'edition', 'featurette', 'free sample', 'alpha', 'beta', 'preview',
        'mini', 'trailer', 'teaser', 'sample', 'test build', 'dev build',
        'workshop', 'prelude', 'season', 'pass',

        # 한글 키워드
        '번들', '스킨', '확장팩', '사운드트랙', '팩', '테스트', '체험판', '프롤로그', '에피소드',
        '모드', '라이트', '에디션', '챕터', '알파', '베타', '미리보기', '샘플', '예고편',
        '티저', '체험', '소규모', '맛보기', '프리뷰', '사전', '시즌', '패스', '복장', '의상'
    ]
    
    name_lower = name.lower()
    if any(keyword in name_lower for keyword in exclude_keywords):
        print(f"❌ 하위 콘텐츠 제외됨: {name} ({appid})")
        return None

    demo = check_demo_available(soup)

    game_type = determine_game_type(soup, name)
    if game_type != 'Game':
        return None
    tags = [tag.text.strip() for tag in soup.find_all('a', class_='app_tag')]
    thumbnail_tag = soup.find('img', class_='game_header_image_full')
    thumbnail_url = thumbnail_tag['src'] if thumbnail_tag else None

    rating_tag = soup.find('span', class_='title_reviews') or soup.find('span', class_='game_review_summary')
    rating = rating_tag.text.strip() if rating_tag else ''

    review_score_tag = soup.find('meta', {'itemprop': 'ratingValue'})
    review_score = review_score_tag['content'] if review_score_tag else ''
    
    # 가격 및 할인
    wrapper = soup.find('div', class_='game_area_purchase_game_wrapper')
    if wrapper:
    # 할인 있는 경우
        price_tag = wrapper.find(class_='discount_final_price')
        original_price_tag = wrapper.find(class_='discount_original_price')
        discount_tag = wrapper.find(class_='discount_pct')

        if price_tag:
        # 할인 있음
            price = price_tag.text.strip()
            original_price = original_price_tag.text.strip() if original_price_tag else price
            discount = discount_tag.text.strip() if discount_tag else '0%'
        else:
        # 할인 없음
            price_tag = wrapper.find(class_='game_purchase_price')
            price = original_price = price_tag.text.strip() if price_tag else 'N/A'
            discount = '0%'
    else:
        price = original_price = discount = 'N/A'

    release_tag = soup.find('div', class_='date')
    release_date = release_tag.text.strip() if release_tag else ''

    developer_tag = soup.find('div', class_='dev_row')
    developer = developer_tag.text.strip().replace('Developer:', '').strip() if developer_tag else ''

    korean_support = check_korean_support(soup)
    review_count = extract_review_count(soup)
    game_url = f'https://store.steampowered.com/app/{appid}/?l=koreana'

    return {
        'appid': str(appid),
        'name': name,
        'demo': demo,
        'tags': tags,
        'game_url': game_url,
        'thumbnail_url': thumbnail_url,
        'rating': rating,
        'review_score': review_score,
        'review_count': str(review_count),
        'price': price,
        'original_price': original_price,
        'discount': discount,
        'release_date': normalize_date(release_date),
        'developer': clean_text(developer),
        'korean_support': korean_support
    }

def save_to_json(data, filename):
    try:
        with open(filename, 'a', encoding='utf-8') as f:
            json.dump(data, f, ensure_ascii=False, indent=4)
    except Exception as e:
        print(f"❌ JSON 저장 실패: {e}")

if __name__ == '__main__':
    seen_game_keys = set()
    all_apps = fetch_all_appids()
    finished_appids = load_finished_appids()
    all_games = []
    file_index = get_next_file_index()

    for i, app in enumerate(all_apps):
        appid = str(app['appid'])
        if appid in finished_appids:
            continue

        try:
            details = get_game_details(appid)
            if details is None:
                finished_appids.add(appid)
                continue

            # ✅ 중복 게임 제거 로직
            clean_name = clean_text(details['name'])
            clean_dev = clean_text(details['developer'])
            clean_date = normalize_date(details['release_date'])
            game_key = f"{clean_name}|{clean_date}|{clean_dev}"

            if game_key in seen_game_keys:
                print(f"⚠️ 중복 게임 건너뜀: {details['name']} ({appid})")
                finished_appids.add(appid)
                continue

            seen_game_keys.add(game_key)

            all_games.append(details)
            finished_appids.add(appid)
            print(f"[{i+1}/{len(all_apps)}] 게임 추가: {details['name']} ")
            time.sleep(random.uniform(0.8, 1.3))

            if len(all_games) >= 50:
                filename = f'steam_game_page_{file_index}.json'
                save_to_json(all_games, filename)
                print(f"파일 {file_index} 저장 완료: {len(all_games)}개 게임 저장됨.")
                all_games = []
                file_index += 1
                save_finished_appids(finished_appids)

        except Exception as e:
            print(f"❌ {appid} 처리 중 오류 발생: {e}")
            continue

    if all_games:
        filename = f'steam_game_page_{file_index}.json'
        save_to_json(all_games, filename)
        print(f"최종 저장 완료: {len(all_games)}개 게임 저장됨.")
        save_finished_appids(finished_appids)
