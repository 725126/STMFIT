// 커뮤니티 생성 페이지 JS
// 커뮤니티 생성 > 연동 대상 게임 검색 시 자동완성
const dummyGames = [
    "스타듀밸리", "엘든 링", "발더스 게이트 3", "하데스", "콜 오브 듀티", "GTA V", "문명 6", "파이널 판타지 14"
];

function showSuggestions(value) {
    const list = document.getElementById("suggestions");
    list.innerHTML = "";
    if (value.trim() === "") {
        list.classList.add("hidden");
        return;
    }
    const filtered = dummyGames.filter(g => g.toLowerCase().includes(value.toLowerCase()));
    if (filtered.length === 0) {
        list.classList.add("hidden");
        return;
    }
    filtered.forEach(game => {
        const li = document.createElement("li");
        li.textContent = game;
        li.className = "px-4 py-2 text-sm hover:bg-gray-100 cursor-pointer";
        li.onclick = () => {
            document.getElementById("gameInput").value = game;
            list.classList.add("hidden");
        };
        list.appendChild(li);
    });
    list.classList.remove("hidden");
}

document.addEventListener('click', (e) => {
    if (!e.target.closest('#gameInput')) {
        document.getElementById("suggestions").classList.add("hidden");
    }
});

document.querySelector('#createBtn').addEventListener('click', async () => {
    const name = document.querySelector('input[placeholder="커뮤니티 이름을 입력해주세요."]').value;
    const appid = document.getElementById('gameInput').dataset.appid; // 선택 시 appid 저장되게 수정 필요
    const discordLinked = document.querySelectorAll('input[type=checkbox]')[0].checked;

    const res = await fetch('/api/community/create', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({ name, appid, discordLinked })
    });

    if (res.ok) {
        const data = await res.json();
        window.location.href = data.url;
    } else {
        alert("생성 실패: 중복된 커뮤니티거나 오류 발생");
    }
});
