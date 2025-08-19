function confirmDelete(pid) {
    showConfirmModal({
        message: "정말 이 글을 삭제하시겠습니까?",
        onConfirm: () => {
            fetch(`/api/post/delete/${pid}`, {
                method: 'DELETE'
            })
                .then(res => res.json())
                .then(data => {
                    showToast("삭제 완료!");
                    setTimeout(() => {
                        location.href = `/community/list/${data.appid}`;
                    }, 1000);
                })
                .catch(err => {
                    showToast("에러 발생: " + err);
                });
        }
    });
}

// 댓글 입력창 클릭 시 댓글 페이지로 이동
document.addEventListener("DOMContentLoaded", () => {
    const commentInput = document.getElementById("commentInput");
    if (commentInput && commentInput.hasAttribute("readonly")) {
        commentInput.addEventListener("click", () => {
            // slideAndNavigate(`/community/comment/${pid}`);
            window.location.href = `/community/comment/${pid}`;
        });
    }
});

const nextComment = document.getElementById("nextComment");
// 댓글 목록으로
if (nextComment != null) {
    nextComment.addEventListener("click", (e) => {
        window.location.href = `/community/comment/${pid}`;
    });
}

// 마지막 댓글로
const goToLastComment = document.getElementById("goToLastComment");
if (goToLastComment != null) {
    goToLastComment.addEventListener("click", (e) => {
        location.href = lastPageUrl.toString();
    });
}

document.addEventListener("DOMContentLoaded", () => {
    const pid = document.getElementById("likeBtn").dataset.pid;

    fetch(`/api/post/like/count/${pid}`)
        .then(res => res.json())
        .then(count => {
            document.getElementById("likeCount").textContent = count;
        });

    fetch(`/api/post/like/check/${pid}`)
        .then(res => res.json())
        .then(isLiked => {
            if (isLiked) {
                document.getElementById("heartIcon").setAttribute("data-lucide", "heart");
                document.getElementById("heartIcon").classList.add("fill-pink-500", "stroke-pink-500");
            }
            lucide.createIcons();
        });
});

function toggleLike() {
    const pid = document.getElementById("likeBtn").dataset.pid;

    fetch(`/api/post/like/${pid}`, {method: "POST"})
        .then(res => res.json())
        .then(data => {
            const icon = document.getElementById("heartIcon");
            const countSpan = document.getElementById("likeCount");

            countSpan.textContent = data.likeCount;

            if (data.liked) {
                icon.classList.add("fill-pink-500", "stroke-pink-500");
            } else {
                icon.classList.remove("fill-pink-500", "stroke-pink-500");
                showToast("좋아요를 취소했어요.");
            }
            lucide.createIcons();
        })
        .catch(() => showToast("로그인이 필요해요."));
}

function goBackToPrevOrList(appid) {
    const prevUrl = sessionStorage.getItem('prevUrl');

    if (prevUrl) {
        if (prevUrl.includes('/community/list/')) {
            // 게시판 페이지였으면 해당 URL로 이동
            window.location.href = prevUrl;
        }
    } else {
        // 기본 커뮤니티 리스트로 이동
        window.location.href = `/community/list/${appid}`;
    }
}






