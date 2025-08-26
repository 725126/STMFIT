function toggleMenu(show) {
    document.getElementById('sideMenu').classList.toggle('hidden', !show);
    document.getElementById('overlay').classList.toggle('hidden', !show);
}

function openSearchPage() {
    document.getElementById('searchPage').classList.remove('hidden');
    document.getElementById('searchInput').focus();
}
function closeSearchPage() {
    document.getElementById('searchPage').classList.add('hidden');
    document.getElementById('searchInput').value = '';
    document.getElementById('searchResults').innerHTML = '';
}

async function searchGames(query) {
    const list = document.getElementById("searchResults");
    const input = document.getElementById("searchInput");

    list.innerHTML = "";

    if (query.trim() === "") {
        list.classList.add("hidden");
        return;
    }

    const res = await fetch(`/api/games/autocompleteSearch?query=${encodeURIComponent(query)}`);
    if (!res.ok) {
        list.classList.add("hidden");
        return;
    }

    const games = await res.json(); // [{name: "스타듀밸리", appid: "12345"}, ...]

    if (games.length === 0) {
        list.classList.add("hidden");
        return;
    } else {
        list.classList.remove("hidden");  // 이 부분 추가
    }

    const results = [];

    games.forEach(game => {
        results.push({
            title: game.title,
            steamUrl: game.steamUrl,
            appId: game.appId,
            communityCheck: game.communityCheck,
            favoriteCount: game.favoriteCount
        });
    });

    console.log(results);

    const container = document.getElementById('searchResults');
    container.innerHTML = '';
    results.forEach(game => {
        const div = document.createElement('li');
        div.className = 'group bg-white dark:bg-[#0f172a] rounded-2xl border border-gray-200 dark:border-gray-700 px-4 py-3 hover:shadow-sm active:opacity-95 transition select-none';
        div.innerHTML = `<div class="font-semibold leading-6 prose prose-sm max-w-none">
                              <i data-lucide="gamepad" class="inline w-5 h-5 -mt-[1px] text-[#123458] shrink-0 align-text-bottom"></i>
                              <span class="text-gray-900">${game.title}</span>
                          </div>
                          <div class="mt-1 text-sm text-gray-600 dark:text-gray-300 flex items-center gap-3">
                            <span class="inline-flex items-center gap-1.5 px-2 py-0.5 rounded-full border bg-gray-50 text-gray-700 border-gray-200 dark:bg-gray-800/60 dark:text-gray-300 dark:border-gray-700">
                              <i data-lucide="users" class="w-4 h-4"></i>
                              <span>${game.communityCheck === "true" ? '커뮤니티: ○' : '커뮤니티: ⨉'}</span>
                            </span>
                            <span class="inline-flex items-center gap-1.5 px-2 py-0.5 rounded-full border bg-gray-50 text-gray-700 border-gray-200 dark:bg-gray-800/60 dark:text-gray-300 dark:border-gray-700">
                              <i data-lucide="star" class="w-4 h-4"></i>
                              <span>유저 수: ${game.favoriteCount}</span>
                            </span>
                          </div>
                        `;
        div.onclick = () => {
            openGameModal(game.title, game.steamUrl, game.appId);
        };

        container.appendChild(div);

        // Lucide 아이콘 렌더링
        if (window.lucide?.createIcons) lucide.createIcons();
    });
}

function slideLeft(id) {
    document.getElementById(id).scrollBy({ left: -300, behavior: 'smooth' });
}
function slideRight(id) {
    document.getElementById(id).scrollBy({ left: 300, behavior: 'smooth' });
}