document.querySelectorAll(".genre-btn").forEach(btn => {
    btn.addEventListener("click", async () => {
        const genre = btn.textContent.trim();  // '액션', '캐주얼' 이런 한글명
        console.log('클릭한 장르:', genre);

        let url = '/api/genre/main';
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
        card.className = "inline-block flex-shrink-0 w-32 sm:w-36 bg-white rounded-lg overflow-hidden cursor-pointer";

        card.innerHTML = `
            <div class="aspect-[4/3] w-full bg-gray-100 relative">
                <button type="button"
                        class="absolute top-1 left-1 bg-[#123458] bg-opacity-80 text-white text-[0.7rem] px-1.5 py-0.5 rounded-full z-10 flex items-center gap-1 hover:bg-opacity-80 transition"
                        data-id="${game.appid}"
                        onclick="location.href='/steam/update/game?gameid=${game.appid}&returnUrl=' + window.location.pathname;">
                    <i class="bi bi-arrow-clockwise"></i>
                    <span>${window.dateDiffFromNow(game.modDate)}일전</span>
                </button>

                <div class="absolute bottom-1 right-1 text-white text-[10px] font-bold z-10 flex flex-col items-end shadow space-y-0.5">
                    ${game.discount !== "0" ? `<div class="bg-red-800 bg-opacity-40 px-1.5 py-0.5 rounded line-through text-[9px] text-gray-300">${game.originalPrice}</div>` : ''}
                    ${game.price !== "0"
            ? `<div class="bg-red-800 bg-opacity-70 px-1.5 py-0.5 rounded text-[10px]">${game.price}</div>`
            : `<div class="bg-red-800 bg-opacity-70 px-1.5 py-0.5 rounded text-[10px]">무료</div>`}
                </div>

                <img src="${game.thumbnailUrl}" alt="${game.name}"
                     data-name="${game.name}" data-url="${game.gameUrl}" data-appid="${game.appid}"
                     onclick="openGameModal(this.dataset.name, this.dataset.url, this.dataset.appid)" class="w-full h-full object-cover cursor-pointer"/>
            </div>

            <div class="px-2 py-1 space-y-0.5">
                <div class="text-[12px] font-semibold text-gray-800 truncate">${game.name}</div>
                <div class="text-[10px] text-gray-500">발매일: ${formatDate(game.releaseDate, 'yyyy-MM-dd')}</div>
            </div>
        `;

        container.appendChild(card);
    });
}

document.addEventListener('DOMContentLoaded', () => {
    // itemContainerDiv가 존재할 경우에만 실행
    const itemContainerDiv = document.getElementById('itemContainer'); // ID는 상황에 맞게 변경
    if (!itemContainerDiv) return;

    const elements = itemContainerDiv.querySelectorAll('.shortContent');

    elements.forEach(el => {
        const text = el.textContent.trim(); // 공백 제거
        if (text.length > 20) {
            el.textContent = text.slice(0, 20) + '...';
        }
    });
});