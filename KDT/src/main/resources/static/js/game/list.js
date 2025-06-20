// 게임 목록 페이지 JS
// 게임목록 클릭 시 알림창 (임시)
function openGameModal(name, link, id) {
    alert(`${name}\n링크: ${link}\n게임 ID: ${id}`);
}

// 드롭다운 메뉴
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
    // 값 설정 및 UI 업데이트
    selectedValues[type] = value;
    document.querySelector(`#btn-${type} .selected-text`).textContent = value;

    // closeAllSheets();
    if (type === 'price' && value === '직접 입력') {
        document.getElementById('price-custom-input').classList.remove('hidden');
        return;
    }

    // 직접입력 폼 숨기기
    if (type === 'price') {
        document.getElementById('price-custom-input').classList.add('hidden');
    }

    closeAllSheets();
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
}

//장르 버튼 클릭 시 이벤트
document.querySelectorAll(".genre-btn").forEach(btn => {
    btn.addEventListener("click", async () => {
        const genre = btn.textContent.trim();  // '액션', '캐주얼' 이런 한글명
        console.log('클릭한 장르:', genre);

        let url = '/api/genre/game';
        url += '?abc=def&tags=' + encodeURIComponent(genre);
        console.log("태그보냄:" + url);

        const res = await fetch(url);
        const data = await res.json();
        console.log('서버 응답:', data);
        renderGames(data);
    });
});

function renderGames(games) {
    const container = document.getElementById('cardList');
    container.innerHTML = ''; // 기존 카드 비우기

    // 최대 12개까지만 렌더링
    games.forEach(game => {
        const card = document.createElement('div');
        card.className = "bg-white rounded-lg shadow hover:scale-105 transition-transform cursor-pointer";

        card.innerHTML = `
            <div class="aspect-[4/3] w-full bg-gray-100 relative">
                <button type="button"
                        class="absolute top-1 left-1 bg-[#123458] bg-opacity-80 text-white text-[0.7rem] px-1.5 py-0.5 rounded-full z-10 flex items-center gap-1 hover:bg-opacity-80 transition"
                        data-id="${game.appid}"
                        onclick="location.href='/steam/update/game?gameid=${game.appid}&returnUrl=' + window.location.pathname;">
                    <i class="bi bi-arrow-clockwise"></i>
                    <span>${dateDiffFromNow(game.modDate)}일전</span>
                </button>

                <div class="absolute bottom-1 right-1 text-white text-[10px] font-bold z-10 flex flex-col items-end shadow space-y-0.5">
                    ${game.discount !== "0" ? `<div class="bg-red-800 bg-opacity-40 px-1.5 py-0.5 rounded line-through text-[9px] text-gray-300">${game.originalPrice}</div>` : ''}
                    ${game.price !== "0"
            ? `<div class="bg-red-800 bg-opacity-70 px-1.5 py-0.5 rounded text-[10px]">${game.price}</div>`
            : `<div class="bg-red-800 bg-opacity-70 px-1.5 py-0.5 rounded text-[10px]">무료</div>`}
                </div>

                <<img src="${game.thumbnailUrl}" alt="${game.name}"
                     data-name="${game.name}" data-url="${game.gameUrl}" data-appid="${game.appid}"
                     onclick="openGameModal('${game.name}', '${game.gameUrl}', '${game.appid}')"/>
            </div>

            <div class="px-2 py-1 space-y-0.5">
                <div class="text-[12px] font-semibold text-gray-800 truncate">${game.name}</div>
                <div class="text-[10px] text-gray-500">발매일: ${formatDate(game.releaseDate, 'yyyy-MM-dd')}</div>
            </div>
        `;

        container.appendChild(card);
    });
}