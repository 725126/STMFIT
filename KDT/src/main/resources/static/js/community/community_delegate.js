// 부매니저 지정
async function promoteToSubManager(email, name) {
    if (currentSubManagerCount >= MAX_SUB_MANAGERS) {
        showToast('부매니저는 최대 10명까지만 지정할 수 있습니다.', null, { type: 'warning', timeout: 5000 });
        return;
    }

    showConfirmModal({
        message: `[${name}]을(를) 부매니저로 지정하시겠습니까?`,
        onConfirm: async () => {
            try {
                const res = await fetch(`/api/community/promote/${communityId}?email=${email}`, {
                    method: 'POST'
                });

                // const result = await res.json();
                const result = await res.json().catch(() => ({}));

                if (res.ok && result.success) {
                    showToast(result.message || "부매니저로 지정되었습니다.", null, { type: 'success' });
                    setTimeout(() => location.href = `/community/delegate/${communityId}`, 1000);
                } else {
                    const msg = result.message || "[매니저 지정] 실패";
                    console.error('[부매니저 지정] 실패 응답:', msg);
                    showToast(msg, null, { type: 'error' });
                }
            } catch (err) {
                console.error('[부매니저 지정] 요청 중 오류 발생:', err);
                showToast(err.message, null, { type: 'error' });
            }

            //     if (res.ok && result.success) {
            //         showToast(result.message);
            //         setTimeout(() => location.href = `/community/delegate/${communityId}`, 1000);
            //     } else {
            //         console.error('[매니저 지정] 실패 응답:', result.message);
            //         showToast("[매니저 지정] 실패");
            //     }
            // } catch (err) {
            //     console.error('[매니저 지정] 요청 중 오류 발생:', err);
            //     showToast("[매니저 지정] 오류 발생");
            // }
        }
    });
}


// 부매니저 권한 삭제
async function removeSubManager(email, name) {
    showConfirmModal({
        message: `[${name}]의 부매니저 권한을 삭제하시겠습니까?`,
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
                    showToast('[부매니저 권한 삭제] 실패', null, { type: 'error', timeout: 5000 });
                }
            } catch (err) {
                console.error('[부매니저 권한 삭제] 오류 발생:', err);
                showToast('[부매니저 권한 삭제] 오류 발생', null, { type: 'error', timeout: 5000 });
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
                    showToast(message, null, { type: 'success' });
                    setTimeout(() => {
                        location.href = `/community/list/${appId}`;
                    }, 1000);
                } else {
                    console.error('[매니저 권한 위임] 실패 응답:', message);
                    // 서버가 보낸 구체 사유(예: 한도 초과)를 그대로 보여줌
                    showToast(message || "[매니저 권한 위임] 실패", null, { type: 'error' });
                }
            }  catch (err) {
                console.error('[매니저 권한 위임] 오류 발생:', err);
                showToast("[매니저 권한 위임] 오류가 발생", null, { type: 'error' });
            }
        }
    });
}


