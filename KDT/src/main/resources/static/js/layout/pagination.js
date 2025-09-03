function createPagination(total, current) {
    const container = document.getElementById("pagination");
    container.innerHTML = "";

    const createBtn = (text, page, isActive = false) => {
        const btn = document.createElement("button");
        btn.textContent = text;
        btn.className = `truncate text-sm shrink-0 w-8 h-8 page-btn${isActive ? " active bg-[#123458] text-white rounded-full font-semibold" : " text-gray-800"}`;
        btn.title = `${page}페이지로 이동`;
        btn.onclick = () => {
            currentPage = page;
            updateUI();
        };
        return btn;
    };

    const paginationWrapper = document.getElementById("pagination");

    // 기존 버튼 렌더링 전 컨테이너 비우기
    paginationWrapper.innerHTML = "";

    const maxVisiblePages = current <= 999 ? 5 : 3;
    let startPage = Math.max(1, current - 2);
    let endPage = Math.min(total, current + 2);

    // 페이지가 적을 경우 범위 조정
    if (endPage - startPage < maxVisiblePages - 1) {
        if (startPage === 1) {
            endPage = Math.min(total, startPage + maxVisiblePages - 1);
        } else if (endPage === total) {
            startPage = Math.max(1, total - maxVisiblePages + 1);
        }
    }

    // 👇 갭 조절 로직: 시작 페이지와 끝 페이지가 총 페이지와 얼마나 가까운지 계산
    const needTightGap = (startPage > 2 && endPage < total - 1);
    paginationWrapper.classList.remove("gap-3", "gap-2");
    paginationWrapper.classList.add(needTightGap ? "gap-2" : "gap-3");

    // 첫 페이지 항상 출력
    if (startPage > 1) {
        paginationWrapper.appendChild(createBtn(1, 1, current === 1));
        if (startPage > 2) {
            const dots = document.createElement("button");
            dots.className = "dots w-8 h-8 disabled:cursor-not-allowed";
            dots.textContent = "···";
            paginationWrapper.appendChild(dots);
        }
    }

    // 중심 페이지 출력
    for (let i = startPage; i <= endPage; i++) {
        paginationWrapper.appendChild(createBtn(i, i, i === current));
    }

    // 마지막 페이지 항상 출력
    if (endPage < total) {
        if (endPage < total - 1) {
            const dots = document.createElement("button");
            dots.className = "dots";
            dots.textContent = "···";
            paginationWrapper.appendChild(dots);
        }
        paginationWrapper.appendChild(createBtn(total, total, current === total));
    }
}

function updateUI() {
    createPagination(totalPages, currentPage);

    const prevBtn = document.getElementById("prevBtn");
    const nextBtn = document.getElementById("nextBtn");

    const isFirst = currentPage === 1;
    const isLast = currentPage === totalPages;

    // prev 버튼
    prevBtn.classList.toggle("disabled", isFirst);
    prevBtn.disabled = isFirst;

    // next 버튼
    nextBtn.classList.toggle("disabled", isLast);
    nextBtn.disabled = isLast;

    // 현재 페이지 값 입력창 반영
    document.getElementById("gotoInput").value = currentPage;

    // 페이지 버튼 클릭 이벤트 설정
    document.querySelectorAll(".page-btn").forEach(btn => {
        btn.onclick = () => {
            const page = parseInt(btn.textContent) - 1;
            goToPage(page);
        };
    });
}

function getLastPathSegment() {
    const pathname = window.location.pathname; // 쿼리 파라미터 제외
    const pathSegments = pathname.split('/').filter(segment => segment); // 빈 문자열 제거
    return pathSegments[pathSegments.length - 1]; // 마지막 segment 반환
}

console.log(getLastPathSegment()); // 예시 출력: "user-list"

document.getElementById("prevBtn").onclick = () => {
    if (currentPage > 1) {
        goToPage(currentPage - 2); // 1-based → 0-based
    }
};

document.getElementById("nextBtn").onclick = () => {
    if (currentPage < totalPages) {
        goToPage(currentPage); // 1-based → 0-based
    }
};

Inputmask({
    alias: "integer",
    allowMinus: false,
    min: 1,
    max: totalPages,
    rightAlign: false,
    placeholder: ""
}).mask("#gotoInput");

// 이동 버튼 클릭
document.getElementById("goBtn").onclick = () => {
    const value = parseInt(document.getElementById("gotoInput").value);
    if (!isNaN(value) && value >= 1 && value <= totalPages) {
        goToPage(value - 1); // 0-based
    } else {
        showToast("1 ~ " + totalPages + " 사이 정수를 입력해 주세요", null, { type: 'warning', timeout: 5000 })
    }
};

function goToPage(targetPage) {
    if (window.currentSearchQuery && window.currentSearchQuery.trim() !== "") {
        // 검색 중이면 ajax 호출로 페이지 변경
        onSearch(window.currentSearchQuery, targetPage);
    } else {
        // 검색 중 아니면 기존 URL 이동 (서버 렌더링 방식)
        const url = new URL(window.location.href);
        const params = new URLSearchParams(url.search);
        params.set("page", targetPage);
        location.href = url.pathname + "?" + params.toString();
    }
}

updateUI();