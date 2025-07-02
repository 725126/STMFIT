function toggleBoardDropdown() {
    document.getElementById("boardDropdown").classList.toggle("hidden");
}

function selectBoard(name) {
    const selected = document.getElementById("selectedBoard");
    const boardDropdown = document.getElementById("boardDropdown");

    // name으로 선택된 버튼 찾기
    const btn = Array.from(document.querySelectorAll("#boardList button"))
        .find(b => b.dataset.name === name);

    if (!btn) {
        showToast("카테고리 정보를 찾을 수 없습니다.");
        return;
    }

    // 텍스트 및 dataset 설정
    selected.innerText = name;
    selected.dataset.name = btn.dataset.name;
    selected.dataset.id = btn.dataset.id;

    boardDropdown.classList.add("hidden");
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
            [{header: [1, 2, false]}],
            ['bold', 'italic', 'underline'],
            ['image', 'link'],
            [{list: 'ordered'}, {list: 'bullet'}],
            ['clean']
        ]
    }
});

let thumbnailImage = null;

// ✅ 전역에 한 번만 등록
document.querySelector('#editor-container').addEventListener('click', function (e) {
    if (e.target.tagName === 'IMG') {
        document.querySelectorAll('#editor-container img').forEach(img => {
            img.classList.remove('thumbnail-selected');
        });
        e.target.classList.add('thumbnail-selected');
        thumbnailImage = e.target;
    }
});

async function handlePostSubmit() {
    const contentHTML = quill.root.innerHTML;
    const parser = new DOMParser();
    const doc = parser.parseFromString(contentHTML, "text/html");
    const imgTags = doc.querySelectorAll("img");

    let imageCount = 0;

    for (const img of imgTags) {
        if (imageCount >= 3) {
            showToast("이미지는 최대 3장까지만 등록 가능합니다.");
            return;
        }

        const src = img.getAttribute("src");

        if (src.startsWith("data:image")) {
            const blob = await (await fetch(src)).blob();
            if (blob.size > 5 * 1024 * 1024) { // 720 * 1280 >> 저화질
                showToast("이미지 최대 용량은 5MB입니다.");
                return;
            }

            const formData = new FormData();
            formData.append("image", blob, `image${Date.now()}.png`);

            const res = await fetch("/api/image/upload", {
                method: "POST",
                body: formData,
            });

            if (!res.ok) {
                showToast("이미지 업로드 실패");
                return;
            }

            const { imageUrl } = await res.json();
            img.setAttribute("src", imageUrl);
            imageCount++;
        }
    }

    const finalContent = doc.body.innerHTML;
    const title = document.querySelector("input[placeholder='제목']").value.trim();
    const caId = document.getElementById("selectedBoard").dataset.id;

    if (!caId || !title || !finalContent) {
        showToast("카테고리, 제목, 내용을 모두 입력해주세요.");
        return;
    }

    const res = await fetch("/api/post/create", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ caId, title, content: finalContent })
    });

    if (res.ok) {
        showToast("등록 완료!");
        setTimeout(() => location.href = "/community/read", 1000);
    } else {
        showToast("등록 실패!");
    }
}



