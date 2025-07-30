let page = 0;
let isLoading = false;
let hasNext = true;
let keyword = "";
let filterStatus = ""; // "", "blocked", "unblocked"
let observerStarted = false;

const listEl = document.getElementById("favoriteList");
const observerTarget = document.getElementById("scrollEndTrigger");

// ✅ 비어있는 목록 안내 메시지
function updateEmptyMessage(visible) {
    const emptyEl = document.getElementById("emptyMessage");
    if (!emptyEl) return;
    emptyEl.classList.toggle("hidden", !visible);
}

// ✅ 무한 스크롤용 감지기 등록
function startObserver() {
    const observer = new IntersectionObserver(entries => {

        if (entries[0].isIntersecting && !isLoading && hasNext) {
            console.log("📌 감지됨, 페이지:", page);
            fetchFavoriteUsers();
        }
    }, {
        root: null, // viewport 기준
        threshold: 0.1
    });
    observer.observe(observerTarget);
}

// ✅ 즐겨찾기 유저 목록 불러오기
function fetchFavoriteUsers() {
    if (isLoading || !hasNext) return;

    isLoading = true;

    fetch(`/api/community/favorite?cid=${communityId}&page=${page}&size=10&keyword=${encodeURIComponent(keyword)}&status=${filterStatus}`)
        .then(res => res.json())
        .then(data => {
            console.log("📥 응답 내용 확인:", data);

            if (page === 0 && (!data.dtoList || data.dtoList.length === 0)) {
                updateEmptyMessage(true);
                console.log("updateEmptyMessage(true); data: ", data);
            } else {
                updateEmptyMessage(false);
                console.log("updateEmptyMessage(false); data: ", data);
            }

            data.dtoList.forEach(user => {
                const card = document.createElement("div");
                card.className = `rounded-lg border px-4 py-3 flex items-center justify-between`;

                let profileUrl = user.profileUrl;
                if (profileUrl === null) {
                    profileUrl = "https://cdn-icons-png.flaticon.com/512/149/149071.png";
                }

                card.innerHTML = `
                <div class="flex items-center gap-3">
                        <img src="${profileUrl}" alt="프로필"
                             class="w-12 h-12 rounded-full object-cover border"/>
                        <div>
                            <div class="font-semibold text-gray-800 truncate">${user.nickname}</div>
                            <div class="text-gray-500 text-xs truncate">${user.email}</div>
                            <div class="text-xs text-gray-400 mt-1">즐겨찾기 등록: ${user.regDate}</div>
                        </div>
                    </div>
                    <div class="flex gap-2 relative">
                        <button onclick="toggleDropdown(this)" class="text-gray-500 text-xl ${user.blocked ? 'hidden' : ''}">
                            <i class="bi bi-three-dots-vertical"></i>
                        </button>
                        <div class="dropdown-menu absolute right-0 top-8 mt-1 w-40 bg-white border rounded border hidden z-10 ${user.blocked ? 'hidden' : ''}">
                            <!-- 부매니저 지정 -->
                            <button data-email="${user.email}" data-name="${user.nickname}" 
                                    onclick="promoteToSubManager(this.dataset.email, this.dataset.name)"
                                    class="w-full text-left px-4 py-2 hover:bg-gray-100 text-sm">
                                부매니저 지정
                            </button>
                            <!-- 매니저 권한 위임 -->
                            <button data-email="${user.email}" data-name="${user.nickname}" 
                                    onclick="delegateToManager(this.dataset.email, this.dataset.name)"
                                    class="w-full text-left px-4 py-2 hover:bg-gray-100 text-sm">
                                매니저 권한 위임
                            </button>
                            <!-- 차단 -->
                           <button data-nickname="${user.nickname}"
                                    data-userid="${user.userId}" data-cid="${communityId}"
                                    onclick="confirmBlockUser(this.dataset.userid, this.dataset.nickname, this.dataset.cid, this)"
                                    class="w-full text-left px-4 py-2 text-red-600 hover:bg-red-50 hover:text-red-700 text-sm font-semibold">
                                차단
                            </button>
                       </div>
                </div>
                `;

                listEl.appendChild(card);
            });

            hasNext = data.hasNext;
            page++;

            // ✅ 첫 페치 이후 observer 한 번만 시작
            if (!observerStarted) {
                startObserver();
                observerStarted = true;
            }
        })
        .catch(err => {
            console.error("❌ fetch 실패:", err);
            updateEmptyMessage(true);
        })
        .finally(() => {
            isLoading = false;
            showSpinner(false);
        });
}

// ✅ 검색 입력 시
function onSearch(input) {
    keyword = input.trim();
    page = 0;
    hasNext = true;
    listEl.innerHTML = '';

    updateEmptyMessage(false);
    showSpinner(true);
    fetchFavoriteUsers();
}

// ✅ 최초 1회만 실행 (DOM 아래에 위치 시 자동 실행)
fetchFavoriteUsers();

// 툴팁 열기/닫기 토글
let tooltipTimeout;

function toggleTooltip() {
    const tooltip = document.getElementById("tooltip");

    // 이미 보이는 중이면 닫기
    if (tooltip.classList.contains("opacity-100")) {
        tooltip.classList.remove("opacity-100", "visible");
        tooltip.classList.add("opacity-0", "invisible");
        return;
    }

    // 열기
    tooltip.classList.remove("opacity-0", "invisible");
    tooltip.classList.add("opacity-100", "visible");

    // 자동 닫힘: 3초 뒤
    clearTimeout(tooltipTimeout);
    tooltipTimeout = setTimeout(() => {
        tooltip.classList.remove("opacity-100", "visible");
        tooltip.classList.add("opacity-0", "invisible");
    }, 3000);
}

