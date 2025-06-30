function confirmBlockUser(userId, cid, button) {
    showConfirmModal({
        message: "차단하시겠습니까?",
        onConfirm: () => blockUser(userId, cid, button)
    });
}

function confirmUnBlockUser(userId, cid, button) {
    showConfirmModal({
        message: "차단을 해제하시겠습니까?",
        onConfirm: () => unblockUser(userId, cid, button)
    });
}

function blockUser(userId, cid, button) {
    fetch(`/api/community/block/${cid}`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({userId: userId})
    })
        .then(res => {
            if (res.ok) {
                showToast("차단 완료!", `/community/block/${cid}`);
                button.classList.add("hidden");
                // 해제 버튼 보이기
                const unblockBtn = button.parentElement.querySelector("button[onclick^='confirmUnBlockUser']");
                if (unblockBtn) {
                    unblockBtn.classList.remove("hidden");
                }
                // setTimeout(() => {
                //     location.reload();
                // }, 1000); // 1초 후 새로고침
            } else {
                showToast("[차단] 실패");
            }
        })
        .catch(err => {
            showToast("[차단] 에러 발생: " + err);
        });
}

function unblockUser(userId, cid, button) {
    fetch(`/api/community/unblock/${cid}`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({userId: userId})
    })
        .then(res => {
            if (res.ok) {
                showToast("[차단 해제] 완료!");
                button.classList.add("hidden");

                // 차단 버튼 보이기
                const blockBtn = button.parentElement.querySelector("button[onclick^='confirmBlockUser']");
                if (blockBtn) {
                    blockBtn.classList.remove("hidden");
                }
            } else {
                showToast("[차단 해제] 실패");
            }
        })
        .catch(err => {
            showToast("[차단 해제] 에러 발생: " + err);
        });
}

function updateEmptyMessage(visible) {
    const emptyEl = document.getElementById("emptyMessage");

    console.log("emptyMessage: " + visible);

    if (!emptyEl) return;
    emptyEl.classList.toggle("hidden", !visible);
}

