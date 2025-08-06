// 글자 수 표시
const desc = document.getElementById('description');
const charCount = document.getElementById('charCount');
desc.addEventListener('input', () => {
    charCount.textContent = desc.value.length;
});

// 제출 이벤트
document.getElementById("reportForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const reason = document.querySelector('input[name="reason"]:checked').value;
    const description = document.getElementById('description').value.trim();

    const res = await fetch('/api/report/post', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ pid, reason, description })
    });

    if (res.ok) {
        showToast("신고가 접수되었습니다.");
        setTimeout(() => location.href = `/community/read/${pid}`, 1000);
    } else {
        showToast("신고 처리 중 오류 발생.");
    }
});