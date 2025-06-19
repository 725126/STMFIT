document.querySelectorAll(".genre-btn").forEach(btn => {
    btn.addEventListener("click", async () => {
        const genre = btn.textContent.trim();  // '액션', '캐주얼' 이런 한글명
        console.log('클릭한 장르:', genre);

        let url = '/api/main/genre';
            url += '?abc=def&tags=' + encodeURIComponent(genre);

        const res = await fetch(url);
        const data = await res.json();
        console.log('서버 응답:', data);
        renderGames(data);
    });
});



function renderGames(games) {
    const container = document.getElementById('genreSlider');
    container.innerHTML = ''; // 기존 카드 비우기

    // 최대 12개까지만 렌더링
    games.slice(0, 12).forEach(game => {
        const card = document.createElement('div');
        card.className = "inline-block flex-shrink-0 w-32 sm:w-36 bg-white rounded-lg shadow overflow-hidden cursor-pointer";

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

// 기본 날짜 포맷은 'yyyy-MM-dd' 가정 (예: 2025-06-19)
// 1. 오늘 날짜와 입력 날짜의 일(day) 차이 계산 함수
function dateDiffFromNow(dateStr) {
    const inputDate = new Date(dateStr);
    const now = new Date();

    if (isNaN(inputDate)) return 0; // 잘못된 날짜면 0 반환

    // 날짜 차이 (밀리초)
    const diffTime = now - inputDate;

    // 밀리초 -> 일(day) 변환
    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));
    return diffDays;
}

// 2. 날짜 문자열 포맷 함수 (pattern은 제한적 지원, yyyy/MM/dd, yyyy-MM-dd, dd/MM/yyyy 등 간단한 치환만)
// 복잡한 포맷 필요하면 라이브러리 추천
function formatDate(dateStr, pattern) {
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
