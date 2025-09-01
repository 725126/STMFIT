document.getElementById('reportStatus').addEventListener('change', function () {
    const hiddenBadge = document.getElementById('badgeHidden');
    const deletedBadge = document.getElementById('badgeDeleted');

    // 일단 전부 숨기기
    hiddenBadge.classList.add('hidden');
    deletedBadge.classList.add('hidden');

    const val = this.value;
    if (val === 'HIDDEN') {
        showConfirmModal({
            message: '게시글을 숨김 처리 하시겠습니까?',
            onConfirm: () => hiddenBadge.classList.remove('hidden')
        });
    } else if (val === 'DELETED') {
        showConfirmModal({
            message: '게시글을 삭제 처리 하시겠습니까?',
            onConfirm: () => deletedBadge.classList.remove('hidden')
        });
    }
});

document.getElementById("saveMemoBtn").addEventListener("click", () => {
    const status = document.getElementById("reportStatus").value;
    const statusText = document.querySelector("#reportStatus option:checked").text;
    const memo = document.getElementById("description").value.trim();
    const forceReject = document.getElementById('forceReject').checked;

    const msg = '해당 신고를 ' + statusText + '(' + status + ')하시겠습니까?';


    if (!status || status === 'PENDING') {
        showToast("처리 상태를 선택해주세요.");
        return;
    }

    if (status === 'DELETED') {
        showConfirmModal({
            message: '신고 승인 시 해당 게시글은 삭제 대상으로 분류되어 사용자에게 보이지 않으며, 30일 후 삭제됩니다. 삭제 전까지는 신고 처리 내용을 수정할 수 있습니다.',
            onConfirm: () => {
                showConfirmModal({
                    message: msg,
                    onConfirm: () => updateReportStatus(prId, status, memo, forceReject)
                });
            }
        });
        return;
    }

    showConfirmModal({
        message: msg,
        onConfirm: () => updateReportStatus(prId, status, memo, forceReject)
    });
});

async function updateReportStatus(prId, status, memo, forceReject) {
    try {
        const res = await fetch(`/api/reports/${prId}/status`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ status, memo, forceReject })
        });

        const data = await res.json(); // 항상 JSON 응답

        if (res.ok && data.result === "success") {
            showToast(data.message || "신고 처리 완료!");

            // 잠그고 로딩 표시
            document.getElementById("overlayBlocker").classList.remove("hidden");

            setTimeout(() => {
                document.getElementById("overlayBlocker").classList.add("hidden");
                location.reload();
            }, 1000);

            // // UI 업데이트
            // document.getElementById("memoContentDisplay").textContent =
            //     memo?.trim() || "저장된 메모가 없습니다.";
            // document.getElementById("memoEditArea").classList.add("hidden");
            // document.getElementById("memoDisplayArea").classList.remove("hidden");

            // if (data.hasReports) {
            //     document.getElementById('hasReportsMsg').classList.remove("hidden");
            //
            // }
        } else {
            showToast(data.message || "저장 실패 😢");
        }
    } catch (err) {
        showToast("에러 발생: " + err.message);
    }
}

document.getElementById("editMemoBtn")?.addEventListener("click", () => {
    document.getElementById("memoEditArea").classList.remove("hidden");
    document.getElementById("memoDisplayArea").classList.add("hidden");
});

document.getElementById("cancelMemoBtn")?.addEventListener("click", () => {
    document.getElementById("memoEditArea").classList.add("hidden");
    document.getElementById("memoDisplayArea").classList.remove("hidden");
});