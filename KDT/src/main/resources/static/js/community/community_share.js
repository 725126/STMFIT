function openShareOptions() {
    const box = document.getElementById("shareOptions");
    box.classList.toggle("hidden");

    const url = window.location.href;
    const encodedUrl = encodeURIComponent(url);

    document.getElementById("twitterShare").href =
        `https://twitter.com/intent/tweet?url=${encodedUrl}&text=SteamFit 공유`;
    document.getElementById("emailShare").href =
        `mailto:?subject=SteamFit 공유&body=${encodedUrl}`;
}

async function copyPostUrl() {
    try {
        await navigator.clipboard.writeText(window.location.href);
        showToast("링크가 복사되었습니다");
        document.getElementById("shareOptions").classList.add("hidden");
    } catch (err) {
        showToast("복사 실패", null, { type: 'error', timeout: 5000 });
    }
}

// 공유창 외부 클릭 시 닫기
document.addEventListener("click", function (e) {
    const target = e.target;
    if (
        !target.closest("#shareOptions") &&
        !target.closest("#shareButton")
    ) {
        document.getElementById("shareOptions")?.classList.add("hidden");
    }
});