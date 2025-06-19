// 장르 버튼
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

        // 캘린더 fetch 함수 호출
        fetchCalendarData(current.getFullYear(), current.getMonth() + 1);
    });
});

