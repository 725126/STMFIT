// 장르 버튼
const genreButtons = document.querySelectorAll(".genre-btn");

genreButtons.forEach((btn) => {
    btn.addEventListener("click", () => {
        genreButtons.forEach((b) => {
            b.classList.remove("bg-[#123458]", "text-white", "border-[#123458]");
            b.classList.add("bg-white", "text-gray-800", "border");
        });
        btn.classList.remove("bg-white", "text-gray-800", "border");
        btn.classList.add("bg-[#123458]", "text-white", "border-[#123458]");
    });
});