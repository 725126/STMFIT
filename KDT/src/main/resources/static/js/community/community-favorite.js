let page = 0;
let isLoading = false;
let hasNext = true;
let keyword = "";

const listEl = document.getElementById("favoriteList"); // 유저 카드 리스트 영역
const observerTarget = document.getElementById("scrollEndTrigger"); // 하단 감지 div

function fetchFavoriteUsers() {
    if (isLoading || !hasNext) return;

    isLoading = true;

    fetch(`/api/community/favorite?cid=${communityId}&page=${page}&size=10&keyword=${encodeURIComponent(keyword)}&status=${filterStatus}`)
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
                            <div class="text-xs text-gray-400 mt-1">즐겨찾기 등록: ${user.regDate}</div>
                        </div>
                    </div>
                    <div class="flex gap-2">
                        <button type="button"
                                data-userid="${user.email}" data-cid="${communityId}"
                                onclick="confirmBlockUser(this.dataset.userid, this.dataset.cid, this)"
                                class="bg-red-500 text-white px-3 py-1 rounded text-xs ${user.blocked ? 'hidden' : ''}">
                            <i class="bi bi-slash-circle me-1"></i> 차단
                        </button>
                        <button type="button"
                                data-userid="${user.email}" data-cid="${communityId}"
                                onclick="confirmUnBlockUser(this.dataset.userid, this.dataset.cid, this)"
                                class="bg-gray-400 text-white px-3 py-1 rounded text-xs ${user.blocked ? '' : 'hidden'}">
                            <i class="bi bi-unlock me-1"></i> 해제
                        </button>
                    </div>
                `;

                document.getElementById("favoriteList").appendChild(card);
            });

            hasNext = data.hasNext;
            page++;
        })
        .finally(() => isLoading = false);
}

if (observerTarget) {
    const observer = new IntersectionObserver(entries => {
        if (entries[0].isIntersecting) fetchFavoriteUsers();
    }, {
        threshold: 0.5
    });
    observer.observe(observerTarget);
}


// 검색 이벤트
function onSearch(input) {
    keyword = input.trim();
    page = 0;
    hasNext = true;
    listEl.innerHTML = '';
    fetchFavoriteUsers();
}

// 차단 유저 필터링
let filterStatus = ""; // 전체, blocked, unblocked

document.querySelectorAll(".filter-btn").forEach(btn => {
    btn.addEventListener("click", () => {
        // 버튼 스타일 갱신
        document.querySelectorAll(".filter-btn").forEach(b => {
            b.classList.remove("bg-[#123458]", "text-white");
            b.classList.add("bg-white", "text-gray-800", "border");
        });
        btn.classList.remove("bg-white", "text-gray-800", "border");
        btn.classList.add("bg-[#123458]", "text-white");

        // 상태 변경
        filterStatus = btn.dataset.status;
        page = 0;
        hasNext = true;
        listEl.innerHTML = '';
        fetchFavoriteUsers();
    });
});


