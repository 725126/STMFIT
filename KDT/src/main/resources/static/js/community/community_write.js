function toggleBoardDropdown() {
    document.getElementById("boardDropdown").classList.toggle("hidden");
}

function selectBoard(name) {
    document.getElementById("selectedBoard").innerText = name;
    document.getElementById("boardDropdown").classList.add("hidden");
}

function filterBoard(keyword) {
    const items = document.querySelectorAll("#boardList button");
    items.forEach(btn => {
        btn.classList.toggle("hidden", !btn.innerText.includes(keyword));
    });
}

window.onclick = function (e) {
    if (!e.target.closest(".relative")) {
        document.getElementById("boardDropdown").classList.add("hidden");
    }
};

const quill = new Quill('#editor-container', {
    theme: 'snow',
    placeholder: '내용을 입력하세요...',
    modules: {
        toolbar: [
            [{ header: [1, 2, false] }],
            ['bold', 'italic', 'underline'],
            ['image', 'link'],
            [{ list: 'ordered' }, { list: 'bullet' }],
            ['clean']
        ]
    }
});

let thumbnailImage = null;

document.querySelector('#editor-container').addEventListener('click', function (e) {
    if (e.target.tagName === 'IMG') {
        // 모든 이미지에서 썸네일 표시 제거
        document.querySelectorAll('#editor-container img').forEach(img => {
            img.classList.remove('thumbnail-selected');
        });

        // 선택된 이미지에 썸네일 표시
        e.target.classList.add('thumbnail-selected');
        thumbnailImage = e.target.getAttribute('src');
    }
});