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

function filterByCategory(categoryName) {
    const url = new URL(window.location.href);
    if (categoryName === '전체') {
        url.searchParams.delete('category');
    } else {
        url.searchParams.set('category', categoryName);
    }
    url.searchParams.set('page', 0); // 페이지 초기화
    window.location.href = url.toString();
}

document.addEventListener("DOMContentLoaded", function () {
    const selected = document.getElementById("selectedCategory");
    if (selected) {
        selected.scrollIntoView({ behavior: "smooth", inline: "center", block: "nearest" });
    }
});

function submitSearch() {
    const input = document.getElementById("searchKeyword");
    const keyword = input.value.trim();
    if (!keyword) return;

    const url = new URL(window.location.href);
    url.searchParams.set("keyword", keyword);
    url.searchParams.set("page", 0); // 검색했으니 첫 페이지부터

    window.location.href = url.toString();
}

document.addEventListener("DOMContentLoaded", function () {
    const input = document.getElementById("searchKeyword");

    input.addEventListener("keydown", function (event) {
        if (event.key === "Enter") {
            event.preventDefault(); // 폼 제출 방지
            submitSearch(); // 검색 함수 호출
        }
    });
});

document.addEventListener('DOMContentLoaded', () => {
    const tabs = document.querySelectorAll('#tabs li');
    const panels = [
        document.getElementById('panel-0'),
        document.getElementById('panel-1'),
        document.getElementById('panel-2'),
    ];

    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            const idx = parseInt(tab.getAttribute('data-index'), 10);
            // 탭 스타일 초기화
            tabs.forEach(t => t.classList.remove('border-green-500', 'border-b-2', 'font-semibold'));
            tab.classList.add('border-green-500', 'border-b-2', 'font-semibold');
            // 패널 토글
            panels.forEach((panel, i) => {
                panel.classList.toggle('hidden', i !== idx);
            });
        });
    });
});




