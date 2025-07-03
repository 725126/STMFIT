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
        div.className = 'bg-gray-100 rounded p-3 cursor-pointer hover:bg-gray-200';
        div.innerHTML = `<div class='font-semibold'>🎮 ${game.title}</div>
<div class='text-sm text-gray-600'>${game.communityCheck === "true" ? '커뮤니티 O' : '커뮤니티 X'} / 유저 수 : ${game.favoriteCount}</div>`;
        div.onclick = () => {
            openGameModal(game.title, game.steamUrl, game.appId);
        };
        container.appendChild(div);
    });
}

function slideLeft(id) {
    document.getElementById(id).scrollBy({ left: -300, behavior: 'smooth' });
}
function slideRight(id) {
    document.getElementById(id).scrollBy({ left: 300, behavior: 'smooth' });
}

// 햄버거 버튼 > 드롭다운 메뉴
// function toggleDropdown() {
//     const dropdown = document.getElementById('dropdownMenu');
//     dropdown.classList.toggle('hidden');
// }
//
// // // 바깥 클릭 시 닫기
// window.addEventListener('click', function (e) {
//     const menu = document.getElementById('dropdownMenu');
//     const button = document.querySelector('button[onclick="toggleDropdown()"]');
//     if (!menu.contains(e.target) && !button.contains(e.target)) {
//         menu.classList.add('hidden');
//     }
// });