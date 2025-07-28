async function promoteToSubManager(email) {
    const res = await fetch(`/api/community/promote/${communityId}?email=${email}`, { method: 'POST' });
    showToast(await res.text());

    
}

async function removeSubManager(email) {
    const res = await fetch(`/api/community/demote/${communityId}?email=${email}`, { method: 'POST' });
    showToast(await res.text());
}

async function delegateToManager(email) {
    showConfirmModal({
        message: `${email}에게 매니저 권한을 위임하시겠습니까?`,
        onConfirm: async () => {
            const res = await fetch(`/api/community/delegate/${communityId}?email=${email}`, { method: 'POST' });
            showToast(await res.text());
        }
    });
}
