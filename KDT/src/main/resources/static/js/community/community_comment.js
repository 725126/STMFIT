const commentForm = document.querySelector("form");

if (commentForm != null) {
    commentForm.addEventListener("submit", async function (e) {
        e.preventDefault();

        const input = document.getElementById("commentInput");
        const content = input.value.trim();

        if (!content) {
            showToast('댓글을 입력해주세요.', null, { type: 'warning', timeout: 5000 });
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

            const lastPage = data.totalPages;

            // 마지막 페이지로 이동
            const url = new URL(window.location.href);
            url.searchParams.set("page", lastPage - 1);
            url.searchParams.set("scroll", "last");
            location.href = url.toString();

            document.querySelector(".comment-box").insertAdjacentHTML("beforeend", newComment);
        } else {
            showToast('댓글 등록에 실패했어요.', null, { type: 'error', timeout: 5000 });
        }
    });
}

let editingCommentId = null;
let lastEditBtn = null;

// 댓글 수정 모달
function openEditModal(btn) {
    lastEditBtn = btn;
    editingCommentId = btn.dataset.commentId;

    const modal = document.getElementById("commentEditModal");
    modal.classList.remove("hidden");

    // 댓글 정보 세팅
    document.getElementById("editProfileImg").src = btn.dataset.profileUrl;
    document.getElementById("editNickname").textContent = btn.dataset.nickname;
    document.getElementById("editDate").textContent = btn.dataset.date;
    document.getElementById("commentEdit").value = btn.dataset.content;

    // 스크롤 모달로 이동
    modal.scrollIntoView({behavior: "smooth", block: "center"});
}

function closeEditModal() {
    document.getElementById("commentEditModal").classList.add("hidden");
    editingCommentId = null;
}

async function submitCommentEdit() {
    const content = document.getElementById("commentEdit").value.trim();
    if (!content) {
        showToast('내용을 입력해주세요.', null, { type: 'warning', timeout: 5000 });
        return;
    }

    try {
        const res = await fetch(`/api/comment/update/${editingCommentId}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({content})
        });

        if (res.ok) {
            const data = await res.json();

            if (data.result === "success") {
                const target = document.querySelector(`#comment-${editingCommentId}`);
                closeEditModal();

                setTimeout(() => {
                    if (target) {
                        const updatedHtml = data.updatedContent ?? content;
                        target.querySelector(".comment-content").innerHTML = updatedHtml;
                        target.classList.add("ring", "ring-inset", "rounded-md", "z-[100000]");

                        if (lastEditBtn) {
                            lastEditBtn.dataset.content = updatedHtml;
                        }

                        // ✅ 수동 위치 보정 스크롤
                        const rect = target.getBoundingClientRect();
                        const offset = window.scrollY + rect.top - 80;
                        window.scrollTo({top: offset, behavior: "smooth"});

                        setTimeout(() => {
                            target.classList.remove("ring", "ring-inset", "rounded-md", "z-[100000]");
                        }, 1500);

                        showToast('댓글이 수정되었습니다.', null, { type: 'success', timeout: 5000 });
                    }
                }, 150);
            } else {
                showToast(data.message || "댓글 수정이 실패하였습니다.", null, { type: 'error', timeout: 5000 });
            }
        }
    } catch (err) {
        console.error(err);
        showToast('댓글 수정 중 오류가 발생했습니다.', null, { type: 'error', timeout: 5000 });
    }
}

function confirmDeleteComment(commentId) {
    showConfirmModal({
        message: "댓글을 삭제하시겠습니까?",
        onConfirm: () => deleteComment(commentId)
    });
}

async function deleteComment(commentId) {
    try {
        const response = await fetch(`/api/comment/delete/${commentId}`, {
            method: 'DELETE'
        });

        const result = await response.json();
        if (result.success) {
            showToast("댓글이 삭제되었습니다.");
            document.getElementById(`comment-${commentId}`)?.remove(); // DOM 제거
        } else {
            showToast(result.message || "삭제 실패");
        }
    } catch (error) {
        showToast("요청 중 오류 발생");
    }
}

function changeSort(sortType, event) {
    if (event) event.preventDefault(); // 혹시 모를 새로고침 방지

    if (sortType === currentSort) return;

    const url = new URL(window.location.href);
    url.searchParams.set('sort', sortType);
    url.searchParams.set('page', 0);

    window.location.href = url.toString(); // 이동
}






