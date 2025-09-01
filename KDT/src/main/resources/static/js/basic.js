// *** 아이콘 로드 ***
document.addEventListener("DOMContentLoaded", () => {
    lucide.createIcons();
});

// *** 뒤로가기 ***
// 페이지 이동 버튼에 onclick="sessionStorage.setItem('prevUrl', window.location.href)" 넣어서 이전 페이지 url을 세션에 저장
// 뒤로가기 버튼에 onclick="goBack(); return false;" 넣어서 사용
function goBack() {
    const prevUrl = sessionStorage.getItem('prevUrl');
    if (prevUrl) {
        sessionStorage.removeItem('prevUrl');
        window.location.href = prevUrl;
    } else {
        window.location.href = '/homePage/main'; // fallback
    }
}

// *** 뒤로가기 NEW ***
// 페이지 초기 로드 시 자동 push
// 뒤로가기 시 버튼에 goBackWithStack() 적용
const BACK_STACK_KEY = "pageStack";

// 현재 URL을 스택에 push
function pushPageToStack() {
    const stack = JSON.parse(sessionStorage.getItem(BACK_STACK_KEY) || "[]");
    const currentUrl = window.location.pathname + window.location.search;

    // 동일 페이지 중복 push 방지
    if (stack.length === 0 || stack[stack.length - 1] !== currentUrl) {
        stack.push(currentUrl);
        sessionStorage.setItem(BACK_STACK_KEY, JSON.stringify(stack));
    }
}

function goBackWithStack(fallbackUrl = "/homePage/main") {
    let stack = JSON.parse(sessionStorage.getItem(BACK_STACK_KEY) || "[]");

    if (stack.length > 1) {
        stack.pop(); // 현재 페이지 제거
        const prev = stack.pop(); // 이전 페이지 꺼내기
        sessionStorage.setItem(BACK_STACK_KEY, JSON.stringify(stack));
        window.location.href = prev;
    } else {
        // 스택이 비었으면 fallback
        showToast("이전 기록이 없어 메인으로 이동합니다.", null, { type: "warning" });
        window.location.href = fallbackUrl;
    }
}

// *** 페이지 이동 + 뒤로가기 설정 ***
// 페이지 이동 버튼 태그가 a가 아닌 경우, 이동 url을 매개변수로 받아 페이지 이동과 이전 링크 세션 저장을 동시에
function goToPageAndSaveBack(url) {
    sessionStorage.setItem('prevUrl', window.location.href);
    location.href = url;
}

// *** 토스트 메세지 ***
// ▼ 사용 예시 ▼
// 1. 단순 호출
// >> showToast('카테고리가 저장되었습니다.');
// 2. 링크 포함(기존 시그니처 유지)
// >> showToast('차단된 사용자가 있습니다.', '/community/blocks');
// 3. 확장 옵션 사용
// >> showToast('저장 중 오류가 발생했습니다.', null, { type: 'error', timeout: 5000 });
// >> showToast('차단 내역 확인', '/community/blocks', { type: 'warning', linkText: '바로가기' });
(() => {
    const el   = document.getElementById('toast');
    const card = document.getElementById('toastCard');
    const icon = document.getElementById('toastIcon');
    const msg  = document.getElementById('toastMessage');
    const link = document.getElementById('toastLink');
    const closeBtn = document.getElementById('toastClose');

    let timer;

    // 타입별 스타일 스위치 (원하면 이 부분만 커스텀)
    function setToastStyle(type) {
        let bg = 'bg-black', text = 'text-white', iconName = 'info', linkColor = 'text-yellow-300';

        switch (type) {
            case 'success': bg = 'bg-emerald-600'; iconName = 'check-circle'; linkColor = 'text-white'; break;
            case 'warning': bg = 'bg-amber-600';   iconName = 'alert-triangle'; linkColor = 'text-black'; break;
            case 'error':   bg = 'bg-red-600';     iconName = 'alert-octagon'; linkColor = 'text-white'; break;
            default:        bg = 'bg-black';       iconName = 'info';           linkColor = 'text-yellow-300';
        }

        card.className = `flex items-start gap-3 ${bg} ${text} text-sm px-4 py-3 rounded-xl shadow-lg`;
        icon?.setAttribute('data-lucide', iconName);
        // lucide 갱신
        if (window.lucide?.createIcons) window.lucide.createIcons({ icons: { [iconName]: window.lucide.icons[iconName] } });

        link.classList.remove('text-yellow-300', 'text-white', 'text-black');
        link.classList.add(linkColor);
    }

    function open() {
        el.setAttribute('data-state', 'open');
        el.setAttribute('aria-hidden', 'false');
        // 예전 클래스 토글과의 호환(원래 코드 방식도 지원)
        el.classList.remove('hidden', 'pointer-events-none');
    }

    function close() {
        el.removeAttribute('data-state');
        el.setAttribute('aria-hidden', 'true');
        el.classList.add('hidden', 'pointer-events-none');
    }

    // ✅ 공개 API: 기존 시그니처 유지 + 옵션 확장
    // showToast(message, linkUrl = null, options = { timeout?: number, type?: 'info'|'success'|'warning'|'error', linkText?: string })
    window.showToast = function(message, linkUrl = null, options = {}) {
        const { timeout = 4000, type = 'info', linkText } = options;

        // 메시지
        msg.innerHTML = message ?? '';

        // 링크
        if (linkUrl) {
            link.href = linkUrl;
            if (linkText) link.textContent = linkText; // 지정 시 텍스트 교체
            link.classList.remove('hidden');
        } else {
            link.classList.add('hidden');
            link.removeAttribute('href');
        }

        // 스타일
        setToastStyle(type);

        // 오픈 + 타이머
        open();
        clearTimeout(timer);
        if (timeout > 0) {
            timer = setTimeout(close, timeout);
        }
    };

    // 필요하면 외부에서 강제 닫기
    window.closeToast = close;

    // UX 보완: hover 동안 자동닫기 일시정지
    el.addEventListener('mouseenter', () => clearTimeout(timer));
    el.addEventListener('mouseleave', () => {
        if (el.getAttribute('data-state') === 'open') {
            timer = setTimeout(close, 1200);
        }
    });

    closeBtn?.addEventListener('click', (e) => {
        e.preventDefault();
        e.stopPropagation();
        close();
    });
})();

// *** 확인 모달 ***
document.getElementById("commonConfirmModal").addEventListener("click", function(e) {
    e.stopPropagation();
});

function showConfirmModal({ message = "확인하시겠습니까?", onConfirm, onCancel }) {
    const modal = document.getElementById("commonConfirmModal");
    const messageEl = document.getElementById("commonModalMessage");
    const cancelBtn = document.getElementById("commonModalCancelBtn");
    const confirmBtn = document.getElementById("commonModalConfirmBtn");

    messageEl.innerHTML = message;
    modal.classList.remove("hidden");
    modal.classList.add("flex");

    // 이전 이벤트 제거 후 새로 설정
    const newCancel = () => {
        modal.classList.remove("flex");
        modal.classList.add("hidden");
        cancelBtn.removeEventListener('click', newCancel);
        confirmBtn.removeEventListener('click', newConfirm);
        if (onCancel) onCancel();
    };

    const newConfirm = () => {
        modal.classList.remove("flex");
        modal.classList.add("hidden");
        cancelBtn.removeEventListener('click', newCancel);
        confirmBtn.removeEventListener('click', newConfirm);
        if (onConfirm) onConfirm();
    };

    cancelBtn.addEventListener('click', newCancel);
    confirmBtn.addEventListener('click', newConfirm);
}

// *** 장르 필터 버튼 ***
const genreButtons = document.querySelectorAll(".genre-btn");

// 장르 필터 버튼 클릭 시
if (genreButtons != null) {
    genreButtons.forEach((btn) => {
        btn.addEventListener("click", () => {
            // 스타일 토글
            genreButtons.forEach((b) => {
                b.classList.remove("bg-[#123458]", "text-white", "border-[#123458]");
                b.classList.add("bg-white", "text-gray-800", "border");
            });
            btn.classList.remove("bg-white", "text-gray-800", "border");
            btn.classList.add("bg-[#123458]", "text-white", "border-[#123458]");

            // 선택된 장르 저장
            selectedGenre = btn.textContent.trim();

            // ✅ 현재 페이지 경로 확인
            const path = window.location.pathname;
            const abc = `def`;
            let baseUrl;

            switch (true) {
                case path.startsWith("/calendar"):
                    fetchCalendarData(current.getFullYear(), current.getMonth() + 1);
                    break;
                case path.startsWith("/homePage/main"):
                    baseUrl = `/api/genre/main?abc=${abc}`;
                    break;
                case path.startsWith("/game/list"):
                    baseUrl = `/api/genre/game?abc=${abc}`;
                    break;
                default:
                    baseUrl = `/homePage/main`;
            }

            const url = selectedGenre === "전체"
                ? baseUrl
                : `${baseUrl}&tags=${encodeURIComponent(selectedGenre)}`;

            // fetch 요청
            fetch(url)
                .then(res => res.json())
                .then(data => {
                    events = data;
                });
        });
    });
}

// *** 게임 카드 클릭 시 모달(스팀 페이지 이동, 커뮤니티 이동) ***
document.addEventListener("DOMContentLoaded", () => {
    // 모달 HTML 삽입
    const modalHTML = `
<div id="communityConfirmModal" class="fixed inset-0 z-[1001] flex items-center justify-center bg-black bg-opacity-50 hidden">
    <div class="bg-white rounded-xl shadow-lg p-6 w-full max-w-xs text-center">
        <h2 class="text-lg font-semibold mb-4">커뮤니티가 존재하지 않습니다</h2>
        <p class="text-sm text-gray-600 mb-6">커뮤니티를 만드시겠습니까?</p>
        <div class="flex justify-center gap-3">
            <button onclick="closeCommunityConfirm()" class="px-4 py-2 rounded bg-gray-200 text-gray-700 hover:bg-gray-300">취소</button>
            <button id="confirmCreateBtn" class="px-4 py-2 rounded bg-[#123458] text-white hover:bg-[#0f2e4a]">만들기</button>
        </div>
    </div>
</div>
`;
    // html에 모달 삽입
    document.body.insertAdjacentHTML("beforeend", modalHTML);

    const confirmCreateBtn = document.getElementById("confirmCreateBtn");

    // 커뮤니티 버튼 이벤트 연결 (커뮤니티 존재 여부 확인)
    if (confirmCreateBtn != null) {
        confirmCreateBtn.addEventListener("click", () => {
            const url = `/game/create?appid=${pendingAppid}&name=${encodeURIComponent(pendingName)}`;
            location.href = url;
        });
    }
});

function openGameModal(title, steamUrl, appid) {
    // document.getElementById('gameModalTitle').innerHTML = `<span class="truncate block w-100" title="${title}"><i class="bi bi-controller pe-2"></i>${title}</span>`;
    document.getElementById('gameModalTitle').innerHTML = `
      <span class="truncate block w-100" title="${title}">
        <svg data-lucide="gamepad" class="w-5 h-5 inline-block mr-2"></svg>${title}
      </span>`;

    const actionsDiv = document.getElementById('gameModalActions');
    actionsDiv.innerHTML = '';

    // 스팀 페이지 이동 버튼
    actionsDiv.innerHTML += `
      <a href="${steamUrl}" target="_blank" 
         class="block w-full bg-gray-100 rounded px-4 py-3 text-sm hover:bg-gray-200 flex items-center">
         <svg data-lucide="link" class="w-5 h-5 mr-2"></svg>
         스팀 페이지 보기
      </a>`;

    // 커뮤니티 이동 or 생성 버튼
    const btn = document.createElement("button");
    btn.className = "block w-full bg-[#123458] text-white rounded px-4 py-3 text-sm hover:opacity-90 text-left flex items-center";
    btn.innerHTML = `<svg data-lucide="users" class="w-5 h-5 mr-2"></svg> 커뮤니티`;
    btn.onclick = () => goToGameCommunity(appid, title);
    actionsDiv.appendChild(btn);

    // 아이콘 렌더링
    if (window.lucide?.createIcons) {
        lucide.createIcons();
    }


    document.getElementById('gameModal').classList.remove('hidden');
}

let pendingAppid = "";
let pendingName = "";

function goToGameCommunity(appid, name) {
    sessionStorage.setItem('prevUrl', window.location.href);

    fetch(`/api/community/check?appid=${appid}`)
        .then(res => res.json())
        .then(data => {
            if (data.exists) {
                // 서버에서 URL 직접 내려주는 경우
                location.href = data.url;
            } else {
                // 모달 방식
                pendingAppid = appid;
                pendingName = name;
                document.getElementById("communityConfirmModal").classList.remove("hidden");
            }
        });
}

function closeCommunityConfirm() {
    document.getElementById("communityConfirmModal").classList.add("hidden");
    pendingAppid = "";
    pendingName = "";
}

function closeGameModal() {
    document.getElementById('gameModal').classList.add('hidden');
}

// *** 즐겨찾기 ***
function toggleFavorite(communityId) {
    const icon = document.getElementById(`favoriteIcon-${communityId}`);
    const isFavorited = icon.classList.contains("bi-star-fill");

    const method = isFavorited ? "DELETE" : "POST";

    fetch(`/api/favorite/${communityId}`, {
        method,
        headers: {
            'Content-Type': 'application/json'
        }
    }).then(res => {
        if (res.ok) {
            icon.classList.toggle("bi-star");
            icon.classList.toggle("bi-star-fill");
            icon.classList.toggle("text-yellow-300");

            // 즐겨찾기 목록 페이지인 경우 새로고침
            if (window.location.pathname === "/favorite/list") {
                window.location.reload();
            }
        } else {
            res.text().then(alert);
        }
    });
}

// *** 드롭다운 ***
// 해당 페이지 구현 시 basic과 통일
function toggleDropdown(btn) {
    const menu = btn.nextElementSibling;
    const isHidden = menu.classList.contains("hidden");

    // 모든 드롭다운 닫기
    document.querySelectorAll('.dropdown-menu').forEach(el => el.classList.add('hidden'));

    // 현재 메뉴만 열기
    if (isHidden) {
        menu.classList.remove('hidden');
    }
}

// 바깥 클릭 시 닫기
document.addEventListener('click', function (e) {
    if (!e.target.closest('.dropdown-menu') && !e.target.closest('button[onclick="toggleDropdown(this)"]')) {
        document.querySelectorAll('.dropdown-menu').forEach(el => el.classList.add('hidden'));
    }
});

// *** 댓글 추천 ***
async function recommendComment(commentId) {
    console.log("recommend Comment coId: " + commentId);

    let btn = document.getElementById(`comment-recommend-${commentId}`);
    if (!btn || btn.disabled) return;

    const res = await fetch(`/api/comment/recommend/${commentId}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" }
    });

    const result = await res.json();

    if (result.result === "success") {
        btn.querySelector(".count").textContent = result.count;
        console.log("recommend Comment recommended: " + result.recommended);

        if (result.recommended) {
            btn.classList.remove("text-gray-400");
            btn.classList.add("text-[#0065F8]");
        } else {
            btn.classList.remove("text-[#0065F8]");
            btn.classList.add("text-gray-400");
        }
    } else {
        showToast("추천에 실패했어요.");
    }
}

// *** 툴팁 열기/닫기 토글 ***
let tooltipTimeout;

function toggleTooltip(button) {
    const tooltipId = button.dataset.tooltipId;
    const tooltip = document.getElementById(tooltipId);

    if (!tooltip) {
        console.log("툴팁 없음");
        return;
    }

    const isVisible = tooltip.classList.contains("opacity-100");

    // 닫기
    if (isVisible) {
        tooltip.classList.remove("opacity-100", "visible");
        tooltip.classList.add("opacity-0", "invisible");
        return;
    }

    // 열기
    tooltip.classList.remove("opacity-0", "invisible");
    tooltip.classList.add("opacity-100", "visible");

    // 자동 닫힘
    clearTimeout(tooltipTimeout);
    tooltipTimeout = setTimeout(() => {
        tooltip.classList.remove("opacity-100", "visible");
        tooltip.classList.add("opacity-0", "invisible");
    }, 3000);
}

// *** 디바운스 검색 ***
// >> onSearch()는 각 페이지에서 별도 구현
// 검색 입력 처리 지연 방지
const debouncedSearch = _.debounce((value) => {
    onSearch(value);
}, 300);

// input 변경 시 실행
function handleSearchInput(input) {
    const value = input.value.trim();

    showSpinner(true); // 검색 중 스피너 ON
    debouncedSearch(value);

    // 삭제 버튼 표시 여부
    const clearBtn = document.getElementById('clearSearchBtn');
    if (clearBtn) {
        clearBtn.classList.toggle('hidden', value === '');
    }
}

// 검색어 삭제 시
function clearSearchInput(button) {
    const container = button.closest('.relative');
    const input = container.querySelector('input[type="text"]');
    if (!input) return;

    input.value = '';
    handleSearchInput(input); // 삭제 후 즉시 반응
}

// 검색 로딩 스피너 표시
function showSpinner(isVisible) {
    const spinner = document.getElementById('loadingSpinner');
    const clearBtn = document.getElementById('clearSearchBtn');
    if (spinner) {
        spinner.classList.toggle('hidden', !isVisible);
        clearBtn.classList.toggle('hidden', isVisible);
    }
}

// *** 입력 글자 수 표시 ***
const desc = document.getElementById('description');
const charCount = document.getElementById('charCount');
if (desc) {
    desc.addEventListener('input', () => {
        charCount.textContent = desc.value.length;
    });
}

// *** 커뮤니티명 글자수 제한 검증 ***
function getByteLength(str) {
    return [...str].reduce((len, ch) => {
        return len + (ch.charCodeAt(0) > 127 ? 2 : 1);
    }, 0);
}
