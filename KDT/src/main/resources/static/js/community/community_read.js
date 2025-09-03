/**
 * 삭제 확인 → 삭제 요청 → 결과 토스트 → 이동
 * - 중복 클릭 방지
 * - 네트워크 타임아웃(AbortController)
 * - 응답이 JSON이 아닐 때 대비
 * - 실패시 상세 메시지 노출
 * - appid 없을 때 폴백 이동 (lastPageUrl → history.back)
 */
function confirmDelete(pid) {
    // 재진입 방지(중복 클릭)
    if (confirmDelete._busy) return;

    showConfirmModal({
        message: "정말 이 글을 삭제하시겠습니까?",
        onConfirm: () => {
            confirmDelete._busy = true;

            const controller = new AbortController();
            const timeoutMs = 8000; // 8초 타임아웃
            const to = setTimeout(() => controller.abort(), timeoutMs);

            const safeParseJson = async (res) => {
                const ct = res.headers.get('content-type') || '';
                const text = await res.text();
                if (ct.includes('application/json')) {
                    try { return JSON.parse(text); } catch { return null; }
                }
                // JSON 아니면 원문을 메시지 용도로 보관
                return { _raw: text };
            };

            fetch(`/api/post/delete/${pid}`, {
                method: 'DELETE',
                headers: { 'Accept': 'application/json' },
                signal: controller.signal
            })
                .then(async (res) => {
                    clearTimeout(to);

                    const body = await safeParseJson(res);

                    if (!res.ok) {
                        // 서버가 전달한 메시지 우선 사용
                        const msg =
                            (body && (body.message || body.error || body._raw)) ||
                            `요청 실패 (HTTP ${res.status})`;
                        throw new Error(msg);
                    }

                    // 성공 처리
                    const appid = body && body.appid;
                    showToast("삭제 완료!", null, { type: 'success' });

                    setTimeout(() => {
                        if (appid) {
                            location.href = `/community/list/${appid}`;
                        } else if (window.lastPageUrl) {
                            location.href = window.lastPageUrl;
                        } else {
                            history.back();
                        }
                    }, 1000);
                })
                .catch((err) => {
                    // Abort(타임아웃) 구분
                    const isAbort = (err && (err.name === 'AbortError' || /abort/i.test(err.message)));
                    const msg = isAbort
                        ? '응답 지연으로 요청 취소.<br>다시 시도해주세요.'
                        : (err?.message || "알 수 없는 오류가 발생했어요.");

                    showToast("삭제 실패: " + msg, null, { type: 'error' });
                })
                .finally(() => {
                    clearTimeout(to);
                    confirmDelete._busy = false;
                });
        }
    });
}
// 재진입 방지 플래그
confirmDelete._busy = false
// function confirmDelete(pid) {
//     showConfirmModal({
//         message: "정말 이 글을 삭제하시겠습니까?",
//         onConfirm: () => {
//             fetch(`/api/post/delete/${pid}`, {
//                 method: 'DELETE'
//             })
//                 .then(res => res.json())
//                 .then(data => {
//                     showToast("삭제 완료!");
//                     setTimeout(() => {
//                         location.href = `/community/list/${data.appid}`;
//                     }, 1000);
//                 })
//                 .catch(err => {
//                     showToast("에러 발생: " + err);
//                 });
//         }
//     });
// }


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
        .catch(() => {
            showToast('로그인 후 이용해 주세요.', null, { type: 'warning', timeout: 5000 });
            window.location.href = "/homePage/login";
        });
}

function goBackToPrevOrList(appid) {
    const prevUrl = sessionStorage.getItem('prevUrl');

    if (prevUrl) {
        if (prevUrl.includes('/community/list/')) {
            // 게시판 페이지였으면 해당 URL로 이동
            window.location.href = prevUrl;
        }
    }

    // 기본 커뮤니티 리스트로 이동
    window.location.href = `/community/list/${appid}`;
}






