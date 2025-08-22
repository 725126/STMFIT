/**
 * BackNav: 모바일 친화 뒤로가기/이동 헬퍼
 * - BackNav.back({ fallback: '/community/home', confirmIfDirty: true })
 * - BackNav.navigate(url, { rememberReturn: true })
 * - BackNav.initButtons('[data-back]', { fallback: '/community/home' })
 */

const BackNav = (() => {
    const KEY = 'returnTo';

    function sameOriginReferrer() {
        try {
            if (!document.referrer) return false;
            const r = new URL(document.referrer);
            return r.origin === location.origin;
        } catch { return false; }
    }

    function getQueryBack() {
        const url = new URL(location.href);
        return url.searchParams.get('back') || null;
    }

    function getStoredReturn() {
        return sessionStorage.getItem(KEY);
    }

    function setStoredReturn(url) {
        try { sessionStorage.setItem(KEY, url); } catch {}
    }

    function clearStoredReturn() {
        try { sessionStorage.removeItem(KEY); } catch {}
    }

    function go(url, { replace = false } = {}) {
        if (replace) location.replace(url);
        else location.href = url;
    }

    // 외부에서 호출하는 뒤로가기
    function back({ fallback = '/', confirmIfDirty = false } = {}) {
        const execBack = () => {
            // 1) URL 쿼리로 back이 온 경우 최우선
            const qBack = getQueryBack();
            if (qBack) return go(qBack, { replace: true });

            // 2) 세션에 저장된 returnTo가 있으면 사용
            const stored = getStoredReturn();
            if (stored) {
                clearStoredReturn();
                return go(stored, { replace: true });
            }

            // 3) 브라우저 히스토리/동일오리진 레퍼러가 있으면 go back
            if (sameOriginReferrer() && history.length > 1) {
                return history.back();
            }

            // 4) 마지막 폴백
            return go(fallback, { replace: true });
        };

        // 미저장 가드 연동(이미 네 프로젝트에 UnsavedGuard/ isDirty 같은 플래그가 있으면 사용)
        const isDirty = (window.UnsavedGuard?.isDirty === true) || (window.isDirty === true);
        if (confirmIfDirty && isDirty) {
            showConfirmModal({
                message: "작성 중인 내용이 저장되지 않았습니다. 이동할까요?",
                onConfirm: execBack
            });
        } else {
            execBack();
        }
    }

    // 현재 페이지를 returnTo로 저장하고 이동 (목록→상세 이동 버튼 등에 사용)
    function navigate(url, { rememberReturn = false, replace = false } = {}) {
        if (rememberReturn) setStoredReturn(location.href);
        go(url, { replace });
    }

    // data-back 버튼을 자동으로 뒤로가기에 연결
    function initButtons(selector = '[data-back]', { fallback = '/', confirmIfDirty = true } = {}) {
        document.querySelectorAll(selector).forEach(btn => {
            btn.addEventListener('click', (e) => {
                e.preventDefault();
                back({ fallback, confirmIfDirty });
            });
        });
    }

    // 페이지 진입 시 한번 호출(선택): 돌아온 뒤엔 returnTo 정리
    function clearOnceOnLoad() {
        // 필요 시 정책에 맞게 유지/정리 선택
        // 예) 상세→수정→저장→리스트로 돌아오면 정리
        // clearStoredReturn();
    }

    return { back, navigate, initButtons, setStoredReturn, clearStoredReturn, clearOnceOnLoad };
})();