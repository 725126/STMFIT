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

// 커뮤니티명 수정
const nameSpan = document.getElementById("communityName");
const nameInput = document.getElementById("communityNameInput");
const editBtn = document.getElementById("editBtn");
const editBtns = document.getElementById("editBtns");

let originalName = "";

function editCommunityName() {
    originalName = nameSpan.innerText.trim();
    nameInput.value = originalName;

    nameSpan.classList.add("hidden");
    nameInput.classList.remove("hidden");
    editBtn.classList.add("hidden");
    editBtns.classList.remove("hidden");

    nameInput.focus();
}

function cancelEdit() {
    nameInput.classList.add("hidden");
    nameSpan.classList.remove("hidden");
    editBtn.classList.remove("hidden");
    editBtns.classList.add("hidden");
}

function submitCommunityName(cid) {
    const newName = nameInput.value.trim();
    if (!newName) {
        alert("새 커뮤니티명을 입력해주세요.");
        return;
    }

    fetch(`/api/community/${cid}/rename`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name: newName })
    })
        .then(res => {
            if (res.ok) {
                nameSpan.innerText = newName;
                cancelEdit(); // 입력창 닫고 되돌림
                showToast("수정되었습니다.");
            } else {
                showToast("수정이 실패했습니다.");
            }
        });
}

document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".post-card").forEach(card => {
        card.addEventListener("click", function () {
            const url = this.dataset.url;
            if (url) location.href = url;
        });
    });
});

const floatingBtn = document.getElementById("floatingBtnGroup");
const paginationBox = document.getElementById("paginationBox");

console.log(postSize);

if (postSize > 4) {
    const observer = new IntersectionObserver(
        (entries) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    // 페이지네이션이 보이면 더 위로!
                    floatingBtn.classList.remove("bottom-20");
                    floatingBtn.classList.add("bottom-60");
                } else {
                    // 안 보이면 원위치
                    floatingBtn.classList.remove("bottom-60");
                    floatingBtn.classList.add("bottom-20");
                }
            });
        },
        {
            root: null, // viewport 기준
            threshold: 0.3, // 30%만 보여도 감지
        }
    );

    observer.observe(paginationBox);
}



