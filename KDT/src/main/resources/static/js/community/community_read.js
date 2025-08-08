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

// 댓글 입력창 클릭 시 댓글 페이지로 이동
document.addEventListener("DOMContentLoaded", () => {
    const commentInput = document.getElementById("commentInput");
    if (commentInput && commentInput.hasAttribute("readonly")) {
        commentInput.addEventListener("click", () => {
            // slideAndNavigate(`/community/comment/${pid}`);
            window.location.href = `/community/comment/${pid}`;
        });
    }
});

const nextComment = document.getElementById("nextComment");
// 댓글 목록으로
if (nextComment != null) {
    nextComment.addEventListener("click", (e) => {
        window.location.href = `/community/comment/${pid}`;
    });
}

// 마지막 댓글로
const goToLastComment = document.getElementById("goToLastComment");
if (goToLastComment != null) {
    goToLastComment.addEventListener("click", (e) => {
        location.href = lastPageUrl.toString();
    });
}

document.addEventListener("DOMContentLoaded", () => {
    const pid = document.getElementById("likeBtn").dataset.pid;

    fetch(`/api/post/like/count/${pid}`)
        .then(res => res.json())
        .then(count => {
            document.getElementById("likeCount").textContent = count;
        });

    fetch(`/api/post/like/check/${pid}`)
        .then(res => res.json())
        .then(isLiked => {
            if (isLiked) {
                document.getElementById("heartIcon").setAttribute("data-lucide", "heart");
                document.getElementById("heartIcon").classList.add("fill-pink-500", "stroke-pink-500");
            }
            lucide.createIcons();
        });
});

function toggleLike() {
    const pid = document.getElementById("likeBtn").dataset.pid;

    fetch(`/api/post/like/${pid}`, {method: "POST"})
        .then(res => res.json())
        .then(data => {
            const icon = document.getElementById("heartIcon");
            const countSpan = document.getElementById("likeCount");

            countSpan.textContent = data.likeCount;

            if (data.liked) {
                icon.classList.add("fill-pink-500", "stroke-pink-500");
            } else {
                icon.classList.remove("fill-pink-500", "stroke-pink-500");
                showToast("좋아요를 취소했어요.");
            }
            lucide.createIcons();
        })
        .catch(() => showToast("로그인이 필요해요."));
}

function goBackToPrevOrList(appid) {
    const prevUrl = sessionStorage.getItem('prevUrl');

    if (prevUrl) {
        if (prevUrl.includes('/community/list/')) {
            // 게시판 페이지였으면 해당 URL로 이동
            window.location.href = prevUrl;
        }
    } else {
        // 기본 커뮤니티 리스트로 이동
        window.location.href = `/community/list/${appid}`;
    }
}

function openShareOptions() {
    const box = document.getElementById("shareOptions");
    box.classList.toggle("hidden");

    const url = window.location.href;
    const encodedUrl = encodeURIComponent(url);

    document.getElementById("twitterShare").href =
        `https://twitter.com/intent/tweet?url=${encodedUrl}&text=SteamFit 커뮤니티 게시글 공유`;
    document.getElementById("emailShare").href =
        `mailto:?subject=SteamFit 게시글 공유&body=${encodedUrl}`;
}

async function copyPostUrl() {
    try {
        await navigator.clipboard.writeText(window.location.href);
        showToast("링크가 복사되었습니다");
        document.getElementById("shareOptions").classList.add("hidden");
    } catch (err) {
        showToast("복사 실패 😢");
    }
}

// // *** 자바스크립트 키 초기화 ***
// if (!Kakao.isInitialized()) {
//     // Kakao.init("3c13bfa6949d3bc10bcf20e9fa7b2bdd");
// }
//
// function shareToKakao() {
//     const url = window.location.href;
//
//     const encodedText = encodeURIComponent("스팀핏 공유");
//
//     Kakao.Share.sendDefault({
//         objectType: 'feed',
//         content: {
//             title: 'SteamFit 커뮤니티 게시글 공유',
//             description: '이 게시글을 확인해보세요!',
//             imageUrl: `https://placehold.co/600x400/123458/ffffff?text=${encodedText}`,
//             link: {
//                 mobileWebUrl: url,
//                 webUrl: url
//             }
//         },
//         buttons: [
//             {
//                 title: '게시글 보기',
//                 link: {
//                     mobileWebUrl: url,
//                     webUrl: url
//                 }
//             }
//         ]
//     });
// }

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




