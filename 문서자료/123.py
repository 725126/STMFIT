import requests
from bs4 import BeautifulSoup
import time
import json
import re

HEADERS = {
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko)'
}

def get_game_appids(page):
    url = f'https://store.steampowered.com/search/results/?query&start={page*50}&count=50&sort_by=Released_DESC'
    res = requests.get(url, headers=HEADERS)
    
    # 응답 상태 코드 출력
    if res.status_code != 200:
        print("Error: Unable to fetch the page")
        return []
    
    soup = BeautifulSoup(res.text, 'html.parser')
    appids = []
    
    # 페이지에 게임이 없으면 종료 (끝 페이지)
    if not soup.select('a.search_result_row'):
        return []
    
    for a in soup.select('a.search_result_row'):
        href = a['href']
        parts = href.split('/')
        if 'app' in parts:
            appid = parts[parts.index('app') + 1]
            appids.append(appid)
    
    return appids

def is_excluded_game(name):
    exclude_keywords = [
        'dlc', 'bundle', 'expansion', 'skin', 'ost', 'soundtrack', 'pack', 'outfit',
        'trial', 'test', 'prologue', 'chapter', 'demo', 'episode', 'mod', 'modpack',
        'lite', 'edition', 'featurette', 'free sample', 'preview',
        'mini', 'trailer', 'teaser', 'sample', 'test build', 'dev build',
        'workshop', 'prelude', 'season',

        # 한글 키워드
        '번들', '스킨', '확장팩', '사운드트랙', '팩', '테스트', '체험판', '프롤로그', '에피소드',
        '모드', '라이트', '에디션', '챕터', '미리보기', '샘플', '예고편',
        '티저', '체험', '소규모', '맛보기', '프리뷰', '사전', '시즌', '복장', '의상'
    ]
    name_lower = name.lower()
    return any(keyword in name_lower for keyword in exclude_keywords)

def check_demo_available(soup):
    demo_btn = soup.find('div', id='demoGameBtn')
    if demo_btn:
        # 버튼이 있으면 데모 있음으로 판단
        return True
    return False

# 한글 지원 여부 확인
def check_korean_support(soup):
    language_table = soup.find('table', class_='game_language_options')
    if not language_table:
        return False

    for row in language_table.find_all('tr'):
        cols = row.find_all('td')
        if not cols:
            continue

        language_name = cols[0].get_text(strip=True)
        if '한국어' in language_name or 'Korean' in language_name:
            # '지원하지 않음'이 포함된 경우는 False
            if len(cols) == 2 and '지원하지 않음' in cols[1].get_text():
                return False

            # 체크 표시가 하나라도 있으면 True
            for col in cols[1:]:
                if '✔' in col.get_text():
                    return True
            return False  # 언어 있음 + 체크 없음
    return False

# [개발자] 정규화 함수 선언
def clean_text(text):
    return re.sub(r'[\s\n]+', ' ', text).replace("개발자:", "").strip().lower()

def get_game_details(appid):
    url = f'https://store.steampowered.com/app/{appid}/?l=koreana'
    res = requests.get(url, headers=HEADERS)
    soup = BeautifulSoup(res.text, 'html.parser')

    # 게임명 (한글, 영문)
    name_tag = soup.find('div', class_='apphub_AppName')
    name = name_tag.text.strip() if name_tag else 'N/A'

    # 이름 기반 제외 필터 적용
    if is_excluded_game(name):
        print(f"제외된 게임: {name}")
        return None

    demo = check_demo_available(soup)  # 데모 여부 확인

    # 태그
    tags = [tag.text.strip() for tag in soup.find_all('a', class_='app_tag')]
    
    # 썸네일 URL
    thumbnail_tag = soup.find('img', class_='game_header_image_full')
    thumbnail_url = thumbnail_tag['src'] if thumbnail_tag else 'N/A'
    
# 평점
    rating_tag = soup.find('span', class_='title_reviews')
    if rating_tag:
        rating = rating_tag.text.strip()
    else:
        rating_tag = soup.find('span', class_='game_review_summary')
        rating = rating_tag.text.strip() if rating_tag else 'N/A'

    # 긍정적/부정적 평가
    review_score_tag = soup.find('meta', {'itemprop': 'ratingValue'})
    review_score = review_score_tag['content'] if review_score_tag else 'N/A'

    # 리뷰 개수 추가: meta 태그에서 reviewCount 속성 읽기
    review_count_tag = soup.find('meta', itemprop='reviewCount')
    review_count = review_count_tag['content'] if review_count_tag else '0'

    # 가격 및 할인율
     # ✅ 여기서 wrapper를 정의합니다.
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

    # 출시일
    release_tag = soup.find('div', class_='date')
    release_date = release_tag.text.strip() if release_tag else 'N/A'

    # 개발사
    developer_tag = soup.find('div', class_='dev_row')
    developer = developer_tag.text.strip().replace('Developer:', '').strip() if developer_tag else 'N/A'

    # 게임 URL
    game_url = f'https://store.steampowered.com/app/{appid}/?l=koreana'

    # 한글 지원 여부 확인
    korean_support = check_korean_support(soup)

    return {
        'appid': appid,
        'name': name,
        'demo': demo,
        'tags': tags,
        'game_url': game_url,
        'thumbnail_url': thumbnail_url,
        'rating': rating,
        'review_score': review_score,  # 긍정적/부정적 평가
        'review_count': review_count,  # 추가된 리뷰 갯수
        'original_price': original_price,
        'price': price,
        'discount': discount,
        'release_date': release_date,
        'developer': clean_text(developer),
        'korean_support': korean_support  # 한글 지원 여부 추가
    }

def save_to_json(data, filename):
    # 파일에 데이터를 저장
    with open(filename, 'a', encoding='utf-8') as f:
        json.dump(data, f, ensure_ascii=False, indent=4)

if __name__ == '__main__':
    all_games = []
    page = 3000  # 첫 페이지부터 시작
    file_index = 0  # 첫 번째 파일 인덱스

    while True:
        appids = get_game_appids(page)  # 페이지에 있는 앱 ID 가져오기
        if not appids:  # 더 이상 게임이 없으면 종료
            break
        
        for appid in appids:
            details = get_game_details(appid)  # 각 게임의 세부 정보 가져오기
            
            # 사운드트랙 게임은 details가 None으로 반환되므로, None인 경우 처리하지 않음
            if details is None:
                continue  # 사운드트랙 게임은 건너뜀
            
            all_games.append(details)
            print(f"게임 추가: {details['name']}")
            time.sleep(1)  # 요청 간 딜레이
            
            # 50개마다 새로운 파일로 저장
            if len(all_games) >= 50:
                filename = f'steam_game_page_{file_index}.json'  # 파일 이름에 인덱스 추가
                save_to_json(all_games, filename)
                print(f"파일 {file_index} 저장 완료: {len(all_games)}개 게임 저장됨.")
                file_index += 1  # 파일 인덱스 증가
                all_games = []  # 데이터 초기화
        
        page += 1  # 페이지 증가
        time.sleep(5)  # 페이지 전환 시 딜레이

    # 마지막에 남아있는 데이터 저장
    if all_games:
        filename = f'steam_game_page_{file_index}.json'  # 마지막 파일 이름
        save_to_json(all_games, filename)
        print(f"최종 저장 완료: {len(all_games)}개 게임 저장됨.")