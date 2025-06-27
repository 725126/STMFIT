let page = 0;
let isLoading = false;
let hasNext = true;
let keyword = "";

const listEl = document.getElementById("blockList");
const observerTarget = document.getElementById("scrollEndTrigger");

function fetchBlockedUsers() {
    if (isLoading || !hasNext) return;
    isLoading = true;

    fetch(`/api/community/block?cid=${communityId}&page=${page}&size=10&keyword=${encodeURIComponent(keyword)}`)
        .then(res => res.json())
        .then(data => {
            if (page === 0 && data.dtoList.length === 0) {
                updateEmptyMessage(true); // 검색 결과 없음
            } else {
                updateEmptyMessage(false); // 유저 있음
            }

            data.dtoList.forEach(user => {
                const card = document.createElement("div");
                card.className = "bg-white rounded-lg border px-4 py-3 flex items-center justify-between";
                card.innerHTML = `
                                    <div class="flex items-center gap-3">
                                        <img src="https://cdn-icons-png.flaticon.com/512/149/149071.png" alt="프로필"
                                             class="w-12 h-12 rounded-full object-cover border"/>
                                        <div>
                                            <div class="font-semibold text-gray-800 truncate">${user.nickname}</div>
                                            <div class="text-gray-500 text-xs truncate">${user.email}</div>
                                            <div class="text-xs text-gray-400 mt-1">차단일: ${user.regDate}</div>
                                        </div>
                                    </div>
                                    <div class="flex gap-2">
                                        <button type="button"
                                                data-userid="${user.userId}" data-cid="${communityId}"
                                                onclick="confirmBlockUser(this.dataset.userid, this.dataset.cid, this)"
                                                class="bg-red-500 text-white px-3 py-1 rounded text-xs hidden">
                                            <i class="bi bi-slash-circle me-1"></i> 차단
                                        </button>
                                        <button type="button"
                                                data-userid="${user.userId}" data-cid="${communityId}"
                                                onclick="confirmUnBlockUser(this.dataset.userid, this.dataset.cid, this)"
                                                class="bg-gray-400 text-white px-3 py-1 rounded text-xs">
                                            <i class="bi bi-unlock me-1"></i> 해제
                                        </button>
                                    </div>
                                `;
                listEl.appendChild(card);
            });
            hasNext = data.next;
            page++;
        })
        .finally(() => isLoading = false);
}

const observer = new IntersectionObserver(entries => {
    if (entries[0].isIntersecting) fetchBlockedUsers();
}, {threshold: 0.5});

if (observerTarget) observer.observe(observerTarget);

function onSearch(input) {
    keyword = input.trim();
    page = 0;
    hasNext = true;
    listEl.innerHTML = '';
    fetchBlockedUsers();
}
