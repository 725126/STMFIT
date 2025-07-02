document.addEventListener("DOMContentLoaded", () => {
    quill.root.innerHTML = postContent;

    // 썸네일 자동 선택 복원
    const firstSelected = document.querySelector('#editor-container .thumbnail-selected');
    if (firstSelected) {
        firstSelected.classList.add('thumbnail-selected');
        thumbnailImage = firstSelected;
    }
});
