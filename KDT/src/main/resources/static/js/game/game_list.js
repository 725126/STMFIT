// 무한 스크롤 처리
let currentPage = 1;
let isLoading = false;
let hasNextPage = true;
let selectedTag = { tag: null };
let dCheck = false;
let cCheck = false;
let kCheck = false;
let defaultThumbnail = '';

// 드롭다운 필터 상태
const selectedValues = {
    sort: '최신',
    status: '출시됨',
    price: '전체'
};

function openBottomSheet(type) {
    closeAllSheets();
    document.getElementById("overlay").classList.remove("hidden");
    document.getElementById(`sheet-${type}`).classList.remove("hidden");

    document.querySelectorAll(`#sheet-${type} .sheet-option`).forEach(el => {
        el.classList.toggle('selected', el.textContent.trim() === selectedValues[type]);
    });
}

function closeAllSheets() {
    document.getElementById("overlay").classList.add("hidden");
    ['sort', 'status', 'price'].forEach(id => {
        document.getElementById(`sheet-${id}`).classList.add("hidden");
    });
}

function selectOption(type, value) {
    selectedValues[type] = value;
    sessionStorage.setItem('selectedValues', JSON.stringify(selectedValues));
    document.querySelector(`#btn-${type} .selected-text`).textContent = value;

    if (type === 'price' && value === '직접 입력') {
        document.getElementById('price-custom-input').classList.remove('hidden');
        return;
    }

    if (type === 'price') {
        document.getElementById('price-custom-input').classList.add('hidden');
    }

    closeAllSheets();
    fetchGames(1);
}

function applyCustomPrice() {
    const min = document.getElementById('min-price').value;
    const max = document.getElementById('max-price').value;

    if (!min || !max || parseInt(min) > parseInt(max)) {
        alert('올바른 금액 범위를 입력하세요.');
        return;
    }

    const formatted = `${Number(min).toLocaleString()}원 ~ ${Number(max).toLocaleString()}원`;
    selectedValues['price'] = formatted;
    document.querySelector(`#btn-price .selected-text`).textContent = formatted;

    document.getElementById('price-custom-input').classList.add('hidden');
    closeAllSheets();
    fetchGames(1);
}

// 장르 버튼 클릭
document.querySelectorAll(".genre-btn").forEach(btn => {
    btn.addEventListener("click", () => {
        const genre = btn.textContent.trim();

        // 현재 선택된 장르가 클릭된 장르와 같으면 선택 취소 처리
        if (selectedTag.tag === genre) {
            selectedTag.tag = null;
            sessionStorage.removeItem('selectedTag');
        } else {
            selectedTag.tag = genre;
            sessionStorage.setItem('selectedTag', genre);
        }

        // UI 업데이트: 모든 버튼에서 selected 클래스 제거 후 선택된 버튼만 추가
        document.querySelectorAll(".genre-btn").forEach(b => {
            b.classList.toggle('selected', b.textContent.trim() === selectedTag.tag);
        });

        // 페이지 초기화
        sessionStorage.removeItem('scrollPos');
        sessionStorage.removeItem('currentPage');
        currentPage = 1;
        hasNextPage = true;

        fetchGames(1, selectedTag.tag);
    });
});

// 할인 체크 확인
document.getElementById('discountCheck').addEventListener('change', async () => {
    dCheck = document.getElementById('discountCheck').checked;
    sessionStorage.setItem('discountCheck', dCheck);

    sessionStorage.removeItem('scrollPos');
    sessionStorage.removeItem('currentPage');
    currentPage = 1;
    hasNextPage = true;

    await fetchGames(1, selectedTag.tag);
});

// 커뮤니티 체크 확인
document.getElementById('communityCheck').addEventListener('change', async () => {
    cCheck = document.getElementById('communityCheck').checked;
    sessionStorage.setItem('communityCheck', cCheck);

    sessionStorage.removeItem('scrollPos');
    sessionStorage.removeItem('currentPage');
    currentPage = 1;
    hasNextPage = true;
    await fetchGames(1, selectedTag.tag);
});

// 한국어지원 체크 확인
document.getElementById('koreanSupportCheck').addEventListener('change', async () => {
    kCheck = document.getElementById('koreanSupportCheck').checked;
    sessionStorage.setItem('koreanSupportCheck', kCheck);

    sessionStorage.removeItem('scrollPos');
    sessionStorage.removeItem('currentPage');
    currentPage = 1;
    hasNextPage = true;
    await fetchGames(1, selectedTag.tag);
});


// 게임 리스트 가져오기
async function fetchGames(page, genre = selectedTag.tag) {
    const data = {
        page: page,
        size: 15,
        sort: selectedValues.sort,
        status: selectedValues.status,
        priceCheck: selectedValues.price,
        tags: genre ? [genre] : undefined,
        discount: dCheck,
        communityCheck: cCheck,
        koreanSupport: kCheck,
        // 필요한 추가 필드가 있으면 여기에 추가
    };

    console.log(genre);

    const params = new URLSearchParams();

    for (const [key, value] of Object.entries(data)) {
        if (value !== undefined && value !== null && value !== '') {
            // tags는 배열이므로 처리
            if (Array.isArray(value)) {
                value.forEach(v => params.append(key, v));
            } else {
                params.append(key, value);
            }
        }
    }

    const url = '/game/list/data?' + params.toString();
    const res = await fetch(url);
    const resClone = res.clone();

    if (!res.ok) {
        const errorText = await resClone.text();
        console.error("서버 오류 응답:", errorText);
        return;
    }

    let dataResponse;

    try {
        dataResponse = await res.json();
    } catch (e) {
        const raw = await resClone.text();
        console.error("JSON 파싱 실패. 원문:", raw);
        return;
    }

    if (!Array.isArray(dataResponse.dtoList)) {
        console.error("dtoList가 배열이 아님", dataResponse);
        return;
    }

    console.log("데이타  확인 : ", dataResponse);

    // 카드 리스트 컨테이너
    const cardList = document.getElementById('cardList');
    if (!cardList) {
        console.warn("#cardList 요소를 찾을 수 없습니다.");
        return;
    }

    // 페이지가 1이면 기존 카드 리스트 초기화
    if (page === 1) {
        cardList.innerHTML = '';
    }

    // 게임 카드 렌더링 함수
    dataResponse.dtoList.forEach(game => {
        // 각 게임 데이터 필드 (필요에 따라 서버 데이터 필드명 맞추기)
        const {
            appid,
            name,
            thumbnailUrl,
            gameUrl,
            modDate,
            price,
            discount,
            originalPrice,
            releaseDate
        } = game;

        // 카드 div 생성
        const cardDiv = document.createElement('div');
        cardDiv.className = 'cardListInner bg-white rounded-lg shadow hover:scale-105 transition-transform cursor-pointer';

        cardDiv.innerHTML = `
            <div class="aspect-[4/3] w-full bg-gray-100 relative">
                <button type="button"
                    class="absolute top-1 left-1 bg-[#123458] bg-opacity-80 text-white text-[0.7rem] px-1.5 py-0.5 rounded-full z-10 flex items-center gap-1 hover:bg-opacity-80 transition"
                    data-id="${appid}"
                   onclick="sessionStorage.setItem('scrollPos', window.scrollY); sessionStorage.setItem('currentPage', currentPage); location.href='/steam/update/game?gameid=${appid}&returnUrl=' + window.location.pathname;">
                    <i class="bi bi-arrow-clockwise"></i>
                    <span>${dateDiffFromNowSelf(modDate)}일전</span>
                </button>

                <div class="absolute bottom-1 right-1 text-white text-[10px] font-bold z-10 flex flex-col items-end shadow space-y-0.5">
                    ${(discount !== '0' && discount !== '') ? `<div class="bg-red-800 bg-opacity-40 px-1.5 py-0.5 rounded line-through text-[9px] text-gray-300">${originalPrice}</div>` : ''}
                    <div class="bg-red-800 bg-opacity-70 px-1.5 py-0.5 rounded text-[10px]">${originalPrice === '0' ? '무료' : price}</div>
                </div>

                <img src="${thumbnailUrl}" alt="${name}" 
                    data-name="${name}" data-url="${gameUrl}" data-appid="${appid}"
                    onclick="openGameModal('${name}', '${gameUrl}', '${appid}')" 
                    onerror="this.onerror=null; this.src='${defaultThumbnail}'"/>
            </div>
            <div class="px-2 py-1 space-y-0.5">
                <div class="text-[12px] font-semibold text-gray-800 truncate">${name}</div>
                <div class="text-[10px] text-gray-500">발매일: ${formatDateSelf(releaseDate, 'yyyy-MM-dd')}</div>
            </div>
        `;

        cardList.appendChild(cardDiv);
    });

    // 아래는 선택된 게임 정보를 폼에 hidden input으로 넣는 예시 (원하면 사용)
    const modalForm = document.querySelector('#ModifyModal form');
    if (modalForm) {
        modalForm.querySelectorAll('input.dynamic-hidden').forEach(input => input.remove());

        dataResponse.dtoList.forEach(game => {
            const input = document.createElement('input');
            input.type = 'hidden';
            input.name = 'selectedGames';
            input.value = game.appid;
            input.classList.add('dynamic-hidden');
            modalForm.appendChild(input);
        });
    }
}

//무한스크롤 전용 자동 앵커
window.addEventListener('load', async () => {
    // 체크박스 상태 복원
    const storedDCheck = sessionStorage.getItem('discountCheck');
    if (storedDCheck !== null) {
        dCheck = storedDCheck === 'true';
        document.getElementById('discountCheck').checked = dCheck;
    }
    // 커뮤니티, 한국어지원도 동일하게 복원
    const storedCCheck = sessionStorage.getItem('communityCheck');
    if (storedCCheck !== null) {
        cCheck = storedCCheck === 'true';
        document.getElementById('communityCheck').checked = cCheck;
    }
    const storedKCheck = sessionStorage.getItem('koreanSupportCheck');
    if (storedKCheck !== null) {
        kCheck = storedKCheck === 'true';
        document.getElementById('koreanSupportCheck').checked = kCheck;
    }

    // 장르 복원
    const storedTag = sessionStorage.getItem('selectedTag');
    if (storedTag) {
        selectedTag.tag = storedTag;

        // UI 업데이트
        document.querySelectorAll(".genre-btn").forEach(btn => {
            btn.classList.toggle('selected', btn.textContent.trim() === storedTag);
        });
    }

    // 무한스크롤 위치 및 페이지 복원 (기존 코드 유지)
    const scrollPos = sessionStorage.getItem('scrollPos');
    const savedPage = sessionStorage.getItem('currentPage');

    if (scrollPos && savedPage) {
        currentPage = parseInt(savedPage);
        for (let p = 1; p <= currentPage; p++) {
            await fetchGames(p, selectedTag.tag);
        }
        window.scrollTo(0, parseInt(scrollPos));
        sessionStorage.removeItem('scrollPos');
        sessionStorage.removeItem('currentPage');
    } else {
        fetchGames(1, selectedTag.tag);
    }
});


window.addEventListener('scroll', () => {
    if (isLoading || !hasNextPage) return;

    const scrollPosition = window.scrollY + window.innerHeight;
    const threshold = document.body.offsetHeight - 200;

    if (scrollPosition > threshold) {
        isLoading = true;
        currentPage++;
        fetchGames(currentPage).then(() => {
            isLoading = false;
        });
    }
});

function dateDiffFromNowSelf(dateStr) {
    if (!dateStr) return '-';

    const now = new Date();
    const target = new Date(dateStr);
    const diffTime = now - target;

    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));
    return diffDays;
};

function formatDateSelf(dateStr, pattern) {
    const date = new Date(dateStr);
    if (isNaN(date)) return "";

    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0'); // 월은 0부터 시작
    const day = String(date.getDate()).padStart(2, '0');

    // 아주 간단한 포맷 치환
    return pattern
        .replace('yyyy', year)
        .replace('MM', month)
        .replace('dd', day);
}

// 첫 로딩 시 실행
fetchGames(1);
