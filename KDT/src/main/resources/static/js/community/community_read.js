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