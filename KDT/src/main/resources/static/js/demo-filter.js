// 데모 버튼
document.querySelectorAll(".demo-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
        // 스타일 토글
        document.querySelectorAll(".demo-btn").forEach(b => {
            b.classList.remove("bg-[#123458]", "text-white");
            b.classList.add("bg-white", "text-gray-800", "border");
        });
        btn.classList.add("bg-[#123458]", "text-white");
        btn.classList.remove("bg-white", "text-gray-800");

        demoFilter = btn.dataset.filter;
        fetchCalendarData(current.getFullYear(), current.getMonth() + 1);
    });
});
