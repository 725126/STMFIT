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
            slideAndNavigate(`/community/comment/${pid}`);
            // window.location.href = `/community/comment/${pid}`;
        });
    }
});

// 댓글 목록으로
document.getElementById("nextComment").addEventListener("click", (e) => {
    window.location.href = `/community/comment/${pid}`;
});

// 마지막 댓글로
document.getElementById("goToLastComment").addEventListener("click", (e) => {
    location.href = lastPageUrl.toString();
});
