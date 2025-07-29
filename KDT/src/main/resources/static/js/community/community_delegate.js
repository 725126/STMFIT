// 부매니저 위임
async function promoteToSubManager(email, name) {
    showConfirmModal({
        message: `${name}을(를)\n 부매니저로 지정하시겠습니까?`,
        onConfirm: async () => {
            try {
                const res = await fetch(`/api/community/promote/${communityId}?email=${email}`, {
                    method: 'POST'
                });

                const message = await res.text();

                if (res.ok) {
                    showToast(message);
                    // 새로고침
                    setTimeout(() => {
                        location.reload();
                    }, 1000);
                } else {
                    console.error('[매니저 지정] 실패 응답:', message);
                    showToast("[매니저 지정] 실패");
                }
            } catch (err) {
                console.error('[매니저 지정] 요청 중 오류 발생:', err);
                showToast("[매니저 지정] 오류 발생");
            }
        }
    });
}

// 부매니저 권한 삭제
async function removeSubManager(email, name) {
    showConfirmModal({
        message: `${name}의\n 부매니저 권한을 삭제하시겠습니까?`,
        onConfirm: async () => {
            try {
                const res = await fetch(`/api/community/demote/${communityId}?email=${email}`, {
                    method: 'POST'
                });

                const message = await res.text();

                if (res.ok) {
                    showToast(message);
                    // 새로고침
                    setTimeout(() => {
                        location.reload();
                    }, 1000);
                } else {
                    console.error('[부매니저 권한 삭제] 실패 응답:', message);
                    showToast("[부매니저 권한 삭제] 실패");
                }
            } catch (err) {
                console.error('[부매니저 권한 삭제] 오류 발생:', err);
                showToast("[부매니저 권한 삭제] 오류가 발생");
            }
        }
    });
}


// 매니저 권한 위임
async function delegateToManager(email, name) {
    showConfirmModal({
        message: `${name}에게 매니저 권한을 위임하시겠습니까?`,
        onConfirm: async () => {
            try {
                const res = await fetch(`/api/community/delegate/${communityId}?email=${email}`, {
                    method: 'POST'
                });

                const message = await res.text();

                if (res.ok) {
                    showToast(message);
                    setTimeout(() => {
                        location.href = `/community/list/${appId}`;
                    }, 1000);
                } else {
                    console.error('[매니저 권한 위임] 실패 응답:', message);
                    showToast("[매니저 권한 위임] 실패");
                }
            } catch (err) {
                console.error('[매니저 권한 위임] 오류 발생:', err);
                showToast("[매니저 권한 위임] 오류가 발생했어요.");
            }
        }
    });
}


