// 장르 버튼
let selectedGenre = "전체";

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
        let baseUrl;

        switch (true) {
            case path.startsWith("/calendar"):
                const year = current.getFullYear();
                const month = current.getMonth() + 1;
                const ym = `${year}-${String(month).padStart(2, '0')}`;
                baseUrl = `/api/calendar?yearMonth=${ym}`;
                // 전체 or 장르 필터링
                const url = selectedGenre === "전체"
                    ? baseUrl
                    : `${baseUrl}&tags=${encodeURIComponent(selectedGenre)}`;

                // fetch 요청
                fetch(url)
                    .then(res => res.json())
                    .then(data => {
                        events = data;
                        renderCalendar(current);
                    });
                break;
            case path.startsWith("/homePage/main"):
                const abc = `def`;
                baseUrl = `/api/main/genre?abc=${abc}`;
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


