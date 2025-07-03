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

// 썸네일 설정 함수
function setThumbnail(img) {
    document.querySelectorAll('#editor-container img').forEach(i => {
        i.classList.remove('thumbnail-selected');
    });
    img.classList.add('thumbnail-selected');
    thumbnailImage = img;
}

// 이미지 클릭 시 썸네일 변경
document.querySelector('#editor-container').addEventListener('click', function (e) {
    if (e.target.tagName === 'IMG') {
        // 현재 이미지가 이미 썸네일이면 아무 것도 안 함 (해제 불가)
        if (thumbnailImage === e.target) return;

        setThumbnail(e.target); // 썸네일 재지정
    }
});


// 이미지 삽입 감지: 에디터에 이미지 삽입된 후 자동 썸네일 지정
const editor = document.querySelector('#editor-container');
const observer = new MutationObserver((mutations) => {
    mutations.forEach(mutation => {
        mutation.addedNodes.forEach(node => {
            if (node.tagName === 'IMG' && !thumbnailImage) {
                setThumbnail(node); // 첫 이미지 자동 썸네일 지정
            }
        });
    });
});
observer.observe(editor, { childList: true, subtree: true });

// Quill 에디터 이미지 삽입 핸들링 (압축 포함)
quill.getModule('toolbar').addHandler('image', () => {
    const input = document.createElement('input');
    input.setAttribute('type', 'file');
    input.setAttribute('accept', 'image/*');
    input.click();

    input.onchange = async () => {
        const file = input.files[0];
        if (!file) return;

        let compressedFile = file;

        if (file.size > 300 * 1024) {
            compressedFile = await compressImage(file, 0.7); // 300KB 초과 시 압축
        }

        const reader = new FileReader();
        reader.onload = () => {
            const range = quill.getSelection(true);
            quill.insertEmbed(range.index, 'image', reader.result);
            quill.setSelection(range.index + 1);
        };
        reader.readAsDataURL(compressedFile);
    };
});

// 이미지 압축 함수
async function compressImage(file, initialQuality = 0.7) {
    return new Promise((resolve, reject) => {
        const img = new Image();
        const canvas = document.createElement('canvas');
        const reader = new FileReader();

        reader.onload = () => {
            img.src = reader.result;
        };

        img.onerror = reject;

        img.onload = () => {
            const MAX_WIDTH = 1200;
            const scale = Math.min(1, MAX_WIDTH / img.width);
            const width = img.width * scale;
            const height = img.height * scale;

            canvas.width = width;
            canvas.height = height;
            const ctx = canvas.getContext('2d');
            ctx.drawImage(img, 0, 0, width, height);

            let quality = initialQuality;

            function tryCompress() {
                canvas.toBlob((blob) => {
                    if (blob.size <= 300 * 1024 || quality < 0.4) {
                        resolve(blob); // 용량 만족하거나 더 낮추면 품질 손상 위험 → 종료
                    } else {
                        quality -= 0.1;
                        tryCompress(); // 재귀적으로 다시 압축 시도
                    }
                }, 'image/jpeg', quality);
            }

            tryCompress(); // 첫 압축 시도
        };

        reader.readAsDataURL(file);
    });
}

// 🔽 등록 시 썸네일 자동 수집 (예: hidden input 채워주기)
document.querySelector('form')?.addEventListener('submit', function (e) {
    const thumbInput = document.querySelector('input[name="thumbnailUrl"]');
    if (thumbInput && thumbnailImage) {
        thumbInput.value = thumbnailImage.getAttribute('src');
    }
});

// 수정 모드 여부 판단
// const isEditMode = typeof pid !== "undefined";

async function handlePostSubmit() {
    const contentHTML = quill.root.innerHTML;
    const parser = new DOMParser();
    const doc = parser.parseFromString(contentHTML, "text/html");
    const imgTags = doc.querySelectorAll("img");

    let imageCount = 0;

    for (const img of imgTags) {
        const src = img.getAttribute("src");

        // 기존 업로드된 이미지면 pass
        if (!src.startsWith("data:image")) continue;

        if (imageCount >= 3) {
            showToast("이미지는 최대 3장까지만 등록 가능합니다.");
            return;
        }

        const blob = await (await fetch(src)).blob();
        if (blob.size > 1024 * 1024) {
            showToast("이미지 최대 용량은 1MB입니다.");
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

    const finalContent = doc.body.innerHTML;
    const title = document.querySelector("input[placeholder='제목']").value.trim();
    const caId = document.getElementById("selectedBoard").dataset.id;

    if (!caId || !title || !finalContent) {
        showToast("카테고리, 제목, 내용을 모두 입력해주세요.");
        return;
    }

    // 삭제된 이미지 식별
    if (typeof existingImageUrls !== "undefined" && Array.isArray(existingImageUrls)) {
        const deletedImages = existingImageUrls.filter(url => !currentImageUrls.includes(url));

        if (deletedImages.length > 0) {
            await fetch("/api/image/delete", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(deletedImages)
            });
        }
    }

    const requestBody = { caId, title, content: finalContent };

    const isEditMode = typeof pid !== "undefined";
    const url = isEditMode ? `/api/post/update/${pid}` : "/api/post/create";
    const method = isEditMode ? "PUT" : "POST";

    const res = await fetch(url, {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(requestBody),
    });

    if (res.ok) {
        const targetPid = isEditMode ? pid : await res.json();
        showToast(isEditMode ? "수정 완료!" : "등록 완료!");
        setTimeout(() => {
            location.href = `/community/read/${targetPid}`;
        }, 1000);
    } else {
        showToast(isEditMode ? "수정 실패!" : "등록 실패!");
    }
}

document.addEventListener("DOMContentLoaded", () => {
    if (typeof postContent !== "undefined") {
        quill.root.innerHTML = postContent;

        // 썸네일 이미지 class 재설정
        document.querySelectorAll('#editor-container img').forEach(img => {
            if (img.classList.contains("thumbnail-selected")) {
                thumbnailImage = img;
            }
        });
    }
});
// async function handlePostSubmit() {
//     const contentHTML = quill.root.innerHTML;
//     const parser = new DOMParser();
//     const doc = parser.parseFromString(contentHTML, "text/html");
//     const imgTags = doc.querySelectorAll("img");
//
//     let imageCount = 0;
//
//     for (const img of imgTags) {
//         if (imageCount >= 3) {
//             showToast("이미지는 최대 3장까지만 등록 가능합니다.");
//             return;
//         }
//
//         const src = img.getAttribute("src");
//
//         if (src.startsWith("data:image")) {
//             const blob = await (await fetch(src)).blob();
//             if (blob.size > 1024 * 1024) {
//                 showToast("이미지 최대 용량은 1MB입니다.");
//                 return;
//             }
//
//             const formData = new FormData();
//             formData.append("image", blob, `image${Date.now()}.png`);
//
//             const res = await fetch("/api/image/upload", {
//                 method: "POST",
//                 body: formData,
//             });
//
//             if (!res.ok) {
//                 showToast("이미지 업로드 실패");
//                 return;
//             }
//
//             const { imageUrl } = await res.json();
//             img.setAttribute("src", imageUrl);
//             imageCount++;
//         }
//     }
//
//     const finalContent = doc.body.innerHTML;
//     const title = document.querySelector("input[placeholder='제목']").value.trim();
//     const caId = document.getElementById("selectedBoard").dataset.id;
//
//     if (!caId || !title || !finalContent) {
//         showToast("카테고리, 제목, 내용을 모두 입력해주세요.");
//         return;
//     }
//
//     const requestBody = { caId, title, content: finalContent };
//
//     const url = isEditMode ? `/api/post/update/${pid}` : "/api/post/create";
//     const method = isEditMode ? "PUT" : "POST";
//
//     const res = await fetch(url, {
//         method,
//         headers: { "Content-Type": "application/json" },
//         body: JSON.stringify(requestBody)
//     });
//
//     if (res.ok) {
//         const targetPid = isEditMode ? pid : await res.json();
//         showToast(isEditMode ? "수정 완료!" : "등록 완료!");
//         setTimeout(() => {
//             location.href = `/community/read/${targetPid}`;
//         }, 1000);
//     } else {
//         showToast(isEditMode ? "수정 실패!" : "등록 실패!");
//     }
//
//     // const res = await fetch("/api/post/create", {
//     //     method: "POST",
//     //     headers: { "Content-Type": "application/json" },
//     //     body: JSON.stringify({ caId, title, content: finalContent })
//     // });
//     //
//     // if (res.ok) {
//     //     const pid = await res.json();
//     //     showToast("등록 완료!");
//     //     setTimeout(() => {
//     //         location.href = `/community/read/${pid}`;
//     //     }, 1000);
//     // } else {
//     //     showToast("등록 실패!");
//     // }
// }





