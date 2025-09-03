(function() {
    const BACK_STACK_KEY = "pageStackV2";
    const MAX_STACK = 50;

    // ① "경로만 같으면 덮어쓰기"를 강제할 페이지 패턴들
    //    예) /community/list/1671210  (뒤의 숫자 커뮤니티ID 포함)
    //    필요 시 패턴 추가하면 됨.
    const COALESCE_BY_PATH_PATTERNS = [
        /^\/community\/list\/\d+$/,       // 커뮤니티 게시판(특정 appid)
        /^\/community\/list\/?$/,         // 혹시 id 없이 목록이 있는 경우 대비
        /^\/community\/comment\/\d+$/,    // 댓글 목록 (특정 pid)
        /^\/community\/comment\/?$/
    ];

    // ② 일반 페이지에서만 사용할 "페이지네이션/필터 계열 키"
    //    (list 계열 외에는 이 키들만 달라지면 덮어쓰기)
    const COALESCE_QUERY_KEYS = new Set([
        'page','size','sort',             // 페이지네이션
        'category','keyword','q','filter','tab' // 흔한 필터 키들
    ]);

    const readStack = () => {
        try { return JSON.parse(sessionStorage.getItem(BACK_STACK_KEY)) || []; }
        catch { return []; }
    };
    const writeStack = (stack) => {
        sessionStorage.setItem(BACK_STACK_KEY, JSON.stringify(stack.slice(-MAX_STACK)));
    };

    const sameOrigin = (url) => {
        try { return new URL(url, location.origin).origin === location.origin; }
        catch { return false; }
    };

    const normalizePath = (p) => p.endsWith('/') && p !== '/' ? p.slice(0, -1) : p;
    const getCurrentHref = () => normalizePath(location.pathname) + location.search + location.hash;

    const isPathForceCoalesce = (pathname) => {
        const np = normalizePath(pathname);
        return COALESCE_BY_PATH_PATTERNS.some(re => re.test(np));
    };

    // === 핵심 판단 로직 ===
    // last와 cur가 같은 pathname일 때,
    //  - /community/list/* 이라면: 파라미터가 어떻게 바뀌든 "무조건 덮어쓰기"
    //  - 그 외 페이지라면: COALESCE_QUERY_KEYS 안에서만 달라지면 "덮어쓰기"
    const shouldCoalesceSamePath = (lastHref, curHref) => {
        const last = new URL(lastHref, location.origin);
        const cur  = new URL(curHref,  location.origin);

        const lastPath = normalizePath(last.pathname);
        const curPath  = normalizePath(cur.pathname);
        if (lastPath !== curPath) return false;

        // (A) /community/list/* : 경로만 같으면 무조건 덮어쓰기
        if (isPathForceCoalesce(curPath)) return true;

        // (B) 일반 페이지: 페이지네이션/필터 계열 키만 달라진 경우에만 덮어쓰기
        const lastParams = new URLSearchParams(last.search);
        const curParams  = new URLSearchParams(cur.search);
        const allKeys = new Set([...lastParams.keys(), ...curParams.keys()]);
        for (const k of allKeys) {
            const lv = lastParams.get(k);
            const cv = curParams.get(k);
            if (lv === cv) continue;
            if (!COALESCE_QUERY_KEYS.has(k)) return false; // 다른 키 바뀌면 새 이력
        }
        return true;
    };

    // ===== push =====
    window.pushPageToStack = function() {
        const stack = readStack();
        const cur = getCurrentHref();

        if (stack.length === 0 && document.referrer && sameOrigin(document.referrer)) {
            try {
                const r = new URL(document.referrer);
                const ref = normalizePath(r.pathname) + r.search + r.hash;
                stack.push(ref);
            } catch {}
        }

        const last = stack[stack.length - 1];

        if (!last) {
            stack.push(cur);
            writeStack(stack);
            return;
        }
        if (last === cur) return;

        if (shouldCoalesceSamePath(last, cur)) {
            // 마지막 항목을 현재 URL로 "덮어쓰기"
            stack[stack.length - 1] = cur;
            writeStack(stack);
            return;
        }

        stack.push(cur);
        writeStack(stack);
    };

    // ===== back =====
    window.goBackWithStack = function(fallbackUrl = "/") {
        const stack = readStack();
        const btn = document.getElementById('goBackBtn');
        const finalFallback = btn?.dataset?.fallback || fallbackUrl || "/";

        if (stack.length > 1) {
            stack.pop();               // 현재 제거
            const prev = stack.pop();  // 이전 이동 대상
            writeStack(stack);
            location.href = prev;
        } else {
            if (document.referrer && sameOrigin(document.referrer)) {
                location.href = document.referrer;
                return;
            }
            if (typeof showToast === 'function') {
                showToast('이전 기록이 없어 메인으로 이동합니다.', null, { type: 'warning' });
            }
            location.href = finalFallback;
        }
    };

    document.addEventListener("DOMContentLoaded", () => {
        pushPageToStack();
    });
})();