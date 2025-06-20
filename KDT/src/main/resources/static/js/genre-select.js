// 장르 버튼
const genreButtons = document.querySelectorAll(".genre-btn");

// 장르 버튼
genreButtons.forEach((btn) => {
    btn.addEventListener("click", () => {
        // 스타일 토글
        genreButtons.forEach((b) => {
            b.classList.remove("bg-[#123458]", "text-white", "border-[#123458]");
            b.classList.add("bg-white", "text-gray-800", "border");
        });
        btn.classList.remove("bg-white", "text-gray-800", "border");
        btn.classList.add("bg-[#123458]", "text-white", "border-[#123458]");

        // 선택된 장르 저장
        selectedGenre = btn.textContent.trim();

        // ✅ 현재 페이지 경로 확인
        const path = window.location.pathname;
        const abc = `def`;
        let baseUrl;

        switch (true) {
            case path.startsWith("/calendar"):
                fetchCalendarData(current.getFullYear(), current.getMonth() + 1);
            case path.startsWith("/homePage/main"):
                baseUrl = `/api/genre/main?abc=${abc}`;
                break;
            case path.startsWith("/game/list"):
                baseUrl = `/api/genre/game?abc=${abc}`;
                break;
            default:
                baseUrl = `/homePage/main`;
        }

        const url = selectedGenre === "전체"
            ? baseUrl
            : `${baseUrl}&tags=${encodeURIComponent(selectedGenre)}`;

        // fetch 요청
        fetch(url)
            .then(res => res.json())
            .then(data => {
                events = data;
            });
    });
});


