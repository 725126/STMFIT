let selectedUserId = null;

function blockUser(userId) {
    selectedUserId = userId;
    document.getElementById("blockConfirmModal").classList.remove("hidden");
    document.getElementById("blockConfirmModal").classList.add("flex");
}

function closeModal() {
    document.getElementById("blockConfirmModal").classList.add("hidden");
    document.getElementById("blockConfirmModal").classList.remove("flex");
}

document.getElementById("confirmBlockBtn").addEventListener("click", () => {
    closeModal();
    console.log(`✅ 차단 처리: ${selectedUserId}`);
    // TODO: fetch(`/api/community/block/${selectedUserId}`, { method: 'POST' }) 등으로 처리
});