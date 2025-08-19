let page = 0;
let isLoading = false;
let hasNext = true;
let keyword = "";
let observerStarted = false;

const listEl = document.getElementById("blockList");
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
            fetchBlockedUsers();
        }
    }, {
        threshold: 0.1
    });
    observer.observe(observerTarget);
}

function fetchBlockedUsers() {
    if (isLoading || !hasNext) return;
    isLoading = true;

    fetch(`/api/community/block?cid=${communityId}&page=${page}&size=10&keyword=${encodeURIComponent(keyword)}`)
        .then(res => res.json())
        .then(data => {
            console.log("📥 응답 내용 확인:", data);

            if (page === 0 && (!data.dtoList || data.dtoList.length === 0)) {
                updateEmptyMessage(true);
            } else {
                updateEmptyMessage(false);
            }

            data.dtoList.forEach(user => {
                const card = document.createElement("div");
                card.className = "bg-white rounded-lg border px-4 py-3 flex items-center justify-between mb-4";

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
                                            <div class="text-xs text-gray-400 mt-1">차단일: ${user.regDate}</div>
                                        </div>
                                    </div>
                                    <div class="flex gap-2">
                                        <button type="button"
                                                data-nickname="${user.nickname}"
                                                data-userid="${user.userId}" data-cid="${communityId}"
                                                onclick="confirmBlockUser(this.dataset.userid, this.dataset.nickname, 
                                                this.dataset.cid, this)"
                                                class="bg-red-500 text-white px-3 py-1 rounded text-xs hidden">
                                            <i class="bi bi-slash-circle me-1"></i> 차단
                                        </button>
                                        <button type="button"
                                                data-nickname="${user.nickname}"
                                                data-userid="${user.userId}" data-cid="${communityId}"
                                                 onclick="confirmUnBlockUser(this.dataset.userid, this.dataset.nickname, 
                                                this.dataset.cid, this)"
                                                class="bg-gray-400 text-white px-3 py-1 rounded text-xs">
                                            <i class="bi bi-unlock me-1"></i> 해제
                                        </button>
                                    </div>
                                `;
                listEl.appendChild(card);

                console.log("📌 listEl =", listEl);
            })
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
    fetchBlockedUsers();
}

fetchBlockedUsers();
