// 장르 버튼
let selectedGenre = "전체";

const genreButtons = document.querySelectorAll(".genre-btn");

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

        // fetch 요청
        const year = current.getFullYear();
        const month = current.getMonth() + 1;
        const baseUrl = `/api/calendar?yearMonth=${year}-${String(month).padStart(2, '0')}`;
        const url = selectedGenre === "전체"
            ? baseUrl
            : `${baseUrl}&tags=${encodeURIComponent(selectedGenre)}`;

        fetch(url)
            .then(res => res.json())
            .then(data => {
                events = data;
                renderCalendar(current);
            });
    });
});
