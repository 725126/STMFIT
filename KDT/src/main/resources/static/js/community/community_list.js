// 검색창 버튼
function toggleSearch(show) {
    const searchBtn = document.getElementById('searchToggleBtn');
    const searchBox = document.getElementById('searchBox');

    if (show) {
        searchBtn.classList.add('invisible');
        searchBox.classList.remove('opacity-0', 'translate-y-4', 'invisible');
    } else {
        searchBtn.classList.remove('invisible');
        searchBox.classList.add('opacity-0', 'translate-y-4', 'invisible');
    }
}

// 게시판 카테고리 모달
function toggleCategoryModal() {
    document.getElementById("categoryModal").classList.toggle("hidden");
}

// 즐겨찾기 버튼
// let isFavorited = false;
//
// function toggleFavorite() {
//     isFavorited = !isFavorited;
//     const icon = document.getElementById("favoriteIcon");
//
//     if (isFavorited) {
//         icon.classList.remove("bi-star");
//         icon.classList.add("bi-star-fill");
//     } else {
//         icon.classList.remove("bi-star-fill");
//         icon.classList.add("bi-star");
//     }
// }
