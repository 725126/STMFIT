// 검색창 버튼
function toggleSearch(show) {
    const searchBtn = document.getElementById('searchToggleBtn');
    const searchBox = document.getElementById('searchBox');
    const input     = document.getElementById('searchInput');

    if (show) {
        searchBtn.classList.add('invisible');
        searchBox.classList.remove('opacity-0','translate-y-4','invisible');
        input.focus();  // ← 여기에 포커스 추가
    } else {
        searchBtn.classList.remove('invisible');
        searchBox.classList.add('opacity-0','translate-y-4','invisible');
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
        showToast('새 커뮤니티명을 입력해주세요.', null, { type: 'warning', timeout: 5000 })
        return;
    }

    const validPattern = /^[가-힣a-zA-Z0-9 ]+$/;
    // 1) 허용 문자 체크 (한글, 영문, 숫자, 공백만 허용)
    if (!validPattern.test(newName)) {
        showToast('한글, 영문, 숫자, 공백만 사용할 수 있습니다.', null, { type: 'warning', timeout: 5000 });
        return;
    }

    // 2) 글자 수 체크 (한글 10자 = 20바이트, 영문 최대 20자)
    if (getByteLength(newName) > 20) {
        showToast('한글 10자, 영문 20자까지 입력 가능합니다.', null, { type: 'warning', timeout: 5000 });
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
                showToast('수정되었습니다.', null, { type: 'success', timeout: 5000 });
            } else {
                showToast('수정이 실패했습니다.', null, { type: 'error', timeout: 5000 });
            }
        });
}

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
    // 게시글 이동
    document.querySelectorAll(".post-card").forEach(card => {
        card.addEventListener("click", function () {
            const url = this.dataset.url;
            if (url) location.href = url;
        });
    });

    // 카테고리
    const selected = document.getElementById("selectedCategory");
    if (selected) {
        selected.scrollIntoView({ behavior: "smooth", inline: "center", block: "nearest" });
    }

    // 탭메뉴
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
            tab.classList.add('border-[#123458]', 'border-b-2', 'font-semibold');
            // 패널 토글
            panels.forEach((panel, i) => {
                panel.classList.toggle('hidden', i !== idx);
            });
        });
    });
});

function searchCommunityByType(type) {
    if (keyword === "") {
        showToast('검색어를 입력해주세요.', null, { type: 'warning', timeout: 5000 });
        return;
    }

    const url = new URL(window.location.href);
    url.searchParams.set('keyword', keyword);
    url.searchParams.set('dataType', type);

    console.log("🔍 검색 URL:", url);
    window.location.href = url.toString();
}

// 고정 게시글 슬라이드
document.addEventListener("DOMContentLoaded", () => {
    const carousel = document.getElementById('carousel');
    const prevBtn = document.getElementById('slideLeftBtn');
    const nextBtn = document.getElementById('slideRightBtn');

    // 버튼 표시 상태 업데이트 함수
    const updateButtonVisibility = () => {
        const scrollLeft = carousel.scrollLeft;
        const maxScrollLeft = carousel.scrollWidth - carousel.clientWidth;

        // 이전 버튼 숨김 조건: 맨 왼쪽
        prevBtn.style.display = scrollLeft <= 0 ? 'none' : 'block';

        // 다음 버튼 숨김 조건: 맨 오른쪽
        nextBtn.style.display = scrollLeft >= maxScrollLeft - 1 ? 'none' : 'block';
    };

    // 슬라이드 이벤트 핸들러
    const handleScroll = (direction) => (event) => {
        event.preventDefault();
        event.stopPropagation();

        const offset = direction === 'left' ? -300 : 300;
        carousel.scrollBy({ left: offset, behavior: 'smooth' });

        // 약간의 지연 후 버튼 상태 갱신 (스크롤 애니메이션이 끝난 후)
        setTimeout(updateButtonVisibility, 400);
    };

    // 초기 이벤트 등록
    prevBtn.addEventListener('click', handleScroll('left'));
    nextBtn.addEventListener('click', handleScroll('right'));

    // 수동 스크롤할 경우에도 버튼 상태 갱신
    carousel.addEventListener('scroll', updateButtonVisibility);

    // 초기 상태 설정
    updateButtonVisibility();
});




