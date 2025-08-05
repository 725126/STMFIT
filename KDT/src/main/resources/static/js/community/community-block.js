function confirmBlockUser(userId, nickname, cid, button) {
    showConfirmModal({
        message: `[${nickname}]을(를) 차단하시겠습니까?`,
        onConfirm: () => blockUser(userId, cid, button)
    });
}

function confirmUnBlockUser(userId, nickname, cid, button) {
    showConfirmModal({
        message: `[${nickname}]의 차단을 해제하시겠습니까?`,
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
                showToast("[차단] 완료!");
                button.classList.add("hidden");

                // 잠그고 로딩 표시
                document.getElementById("overlayBlocker").classList.remove("hidden");

                setTimeout(() => {
                    document.getElementById("overlayBlocker").classList.add("hidden");
                    location.reload();
                }, 1000);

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

                // 잠그고 로딩 표시
                document.getElementById("overlayBlocker").classList.remove("hidden");

                setTimeout(() => {
                    document.getElementById("overlayBlocker").classList.add("hidden");
                    location.reload();
                }, 1000);

            } else {
                showToast("[차단 해제] 실패");
            }
        })
        .catch(err => {
            showToast("[차단 해제] 에러 발생: " + err);
        });
}

// 검색 입력 처리 지연 방지
let debounceTimer;
function debouncedSearch(value) {
    clearTimeout(debounceTimer);
    debounceTimer = setTimeout(() => {
        onSearch(value);
    }, 200);  // 200~300ms 정도 추천
}

// 검색 로딩 스피너
function showSpinner(isVisible) {
    const spinner = document.getElementById('loadingSpinner');
    if (spinner) {
        spinner.classList.toggle('hidden', !isVisible);
    }
}

