document.querySelector("form").addEventListener("submit", async function (e) {
    e.preventDefault();

    const input = document.getElementById("commentInput");
    const content = input.value.trim();

    if (!content) {
        showToast("댓글을 입력해주세요.");
        return;
    }

    const res = await fetch("/api/comment/create", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({postId: pid, content})
    });

    if (res.ok) {
        const data = await res.json();
        input.value = "";

        const newComment = `
            <div class="flex gap-3 items-start relative py-2">
                <img src="${data.profileUrl}" alt="프로필" class="w-8 h-8 rounded-full object-cover">
                <div class="flex-1">
                    <div class="flex items-center gap-2 text-sm">
                        <span class="font-medium text-gray-800">${data.nickname}</span>
                    </div>
                    <p class="text-sm mt-1">${data.content}</p>
                    <div class="flex items-center text-xs text-gray-400 mt-1 space-x-2">
                        <span>${data.date}</span>
                        <button><i class="bi bi-hand-thumbs-up"></i></button>
                    </div>
                </div>
                <div class="relative">
                    <button onclick="toggleDropdown(this)" class="text-gray-500 hover:text-gray-800">
                        <i class="bi bi-three-dots-vertical"></i>
                    </button>
                    <div class="dropdown-menu hidden absolute right-0 mt-1 w-24 bg-white border rounded shadow z-50 text-sm">
                        <button class="block w-full text-left px-3 py-2 hover:bg-gray-100">수정</button>
                        <button class="block w-full text-left px-3 py-2 hover:bg-gray-100">삭제</button>
                        <button class="block w-full text-left px-3 py-2 hover:bg-gray-100">신고</button>
                    </div>
                </div>
            </div>`;

        document.querySelector(".comment-box").insertAdjacentHTML("beforeend", newComment);
    } else {
        showToast("댓글 등록에 실패했어요.");
    }
});

document.addEventListener("DOMContentLoaded", () => {
    const commentBox = document.querySelector(".comment-box");
    let page = 1; // 초기 0페이지는 타임리프로 렌더링 됐으므로 다음은 1
    const size = 10;
    let isLoading = false;
    let isEnd = false;

    window.addEventListener("scroll", async () => {
        if (isEnd || isLoading) return;

        const scrollBottom = window.innerHeight + window.scrollY;
        const documentHeight = document.body.offsetHeight;

        // 스크롤이 거의 맨 아래에 도달했을 때 로딩
        if (scrollBottom >= documentHeight - 100) {
            isLoading = true;

            const res = await fetch(`/api/comment/list/${pid}?page=${page}&size=${size}`);
            if (res.ok) {
                const comments = await res.json();

                if (comments.length === 0) {
                    isEnd = true;
                    return;
                }

                comments.forEach(c => {

                    const isMine = (c.userId === currentUserId);

                    console.log("userId: " + c.userId);
                    console.log("currentUserId: " + currentUserId);

                    const dropdown = `
                        <div class="relative">
                            <button onclick="toggleDropdown(this)" class="text-gray-500 hover:text-gray-800">
                                <i class="bi bi-three-dots-vertical"></i>
                            </button>
                            <div class="dropdown-menu hidden absolute right-0 mt-1 w-24 bg-white border rounded shadow z-50 text-sm">
                                ${isMine ? `
                                    <button class="block w-full text-left px-3 py-2 hover:bg-gray-100">수정</button>
                                    <button class="block w-full text-left px-3 py-2 hover:bg-gray-100">삭제</button>
                                ` : `
                                    <button class="block w-full text-left px-3 py-2 hover:bg-gray-100">신고</button>
                                `}
                            </div>
                        </div>
                    `;

                    const commentEl = `
                        <div class="flex gap-3 items-start relative py-2">
                            <img src="${c.profileUrl}" alt="프로필" class="w-8 h-8 rounded-full object-cover">
                            <div class="flex-1">
                                <div class="flex items-center gap-2 text-sm">
                                    <span class="font-medium text-gray-800">${c.nickname}</span>
                                </div>
                                <p class="text-sm mt-1">${c.content}</p>
                                <div class="flex items-center text-xs text-gray-400 mt-1 space-x-2">
                                    <span>${c.date}</span>
                                    <button><i class="bi bi-hand-thumbs-up"></i></button>
                                </div>
                            </div>
                            ${dropdown}
                        </div>
                    `;

                    commentBox.insertAdjacentHTML("beforeend", commentEl);
                });


                page++;
                isLoading = false;
            } else {
                showToast("댓글을 불러오지 못했어요.");
            }
        }
    });
});




