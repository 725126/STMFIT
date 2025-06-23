// 드롭다운 필터 상태
const selectedValues = {
    sort: '최신',
    status: '전체',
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
    document.querySelector(`#btn-${type} .selected-text`).textContent = value;

    if (type === 'price' && value === '직접 입력') {
        document.getElementById('price-custom-input').classList.remove('hidden');
        return;
    }

    if (type === 'price') {
        document.getElementById('price-custom-input').classList.add('hidden');
    }

    closeAllSheets();
    fetchGames(1); // 필터 바뀌었을 때 첫 페이지부터 다시 불러오기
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
const selectedGenre = { tag: null };
document.querySelectorAll(".genre-btn").forEach(btn => {
    btn.addEventListener("click", () => {
        selectedGenre.tag = btn.textContent.trim();
        fetchGames(1);
    });
});

// 게임 리스트 가져오기
async function fetchGames(page) {
    const data = {
        page: page,
        size: 10,
        sort: selectedValues.sort,
        status: selectedValues.status,
        priceCheck: selectedValues.price,
        tags: selectedGenre.tag ? [selectedGenre.tag] : undefined,
        // 필요한 추가 필드가 있으면 여기에 추가
    };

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
                    onclick="location.href='/steam/update/game?gameid=${appid}&returnUrl=' + window.location.pathname;">
                    <i class="bi bi-arrow-clockwise"></i>
                    <span>${dateDiffFromNowSelf(modDate)}일전</span>
                </button>

                <div class="absolute bottom-1 right-1 text-white text-[10px] font-bold z-10 flex flex-col items-end shadow space-y-0.5">
                    ${discount !== '0' ? `<div class="bg-red-800 bg-opacity-40 px-1.5 py-0.5 rounded line-through text-[9px] text-gray-300">${originalPrice}</div>` : ''}
                    <div class="bg-red-800 bg-opacity-70 px-1.5 py-0.5 rounded text-[10px]">${price === '0' ? '무료' : price}</div>
                </div>

                <img src="${thumbnailUrl}" alt="${name}" 
                    data-name="${name}" data-url="${gameUrl}" data-appid="${appid}"
                    onclick="openGameModal('${name}', '${gameUrl}', '${appid}')" />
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



// 무한 스크롤 처리
let currentPage = 1;
let isLoading = false;
let hasNextPage = true;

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
