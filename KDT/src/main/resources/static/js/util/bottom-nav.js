(function () {
    const path = window.location.pathname; // 쿼리스트링 제외
    const tabs = document.querySelectorAll('nav[aria-label="하단 탭 바"] a[role="tab"]');

    function isMatch(pathname, patterns) {
        // 패턴 문자열 배열을 정규식으로 처리
        return patterns.some(p => {
            try {
                const re = new RegExp(p);
                return re.test(pathname);
            } catch {
                return pathname.startsWith(p);
            }
        });
    }

    let activated = false;

    tabs.forEach(tab => {
        const patterns = JSON.parse(tab.getAttribute('data-patterns') || '[]');
        const active = isMatch(path, patterns);

        tab.setAttribute('data-active', active ? 'true' : 'false');
        tab.setAttribute('aria-current', active ? 'page' : 'false');
        if (active) activated = true;
    });

    // 홈 대체(루트 미매칭 시): 필요하면 첫 탭을 기본 활성화하고 싶을 때 사용
    if (!activated) {
        // 아무 탭도 못 찾았으면 규칙상 비활성 유지(필요 시 아래 주석 해제)
        // const home = document.querySelector('a[data-key="home"]');
        // if (home) { home.setAttribute('data-active', 'true'); home.setAttribute('aria-current', 'page'); }
    }

    // Lucide 아이콘 렌더 (사용자 환경 기준)
    document.addEventListener('DOMContentLoaded', () => {
        if (window.lucide?.createIcons) {
            window.lucide.createIcons();
        }
    });

    // SPA처럼 pushState 사용하는 경우 대비: 활성화 재평가 훅
    window.__setActiveTab = (pathname = window.location.pathname) => {
        tabs.forEach(tab => {
            const patterns = JSON.parse(tab.getAttribute('data-patterns') || '[]');
            const active = isMatch(pathname, patterns);
            tab.setAttribute('data-active', active ? 'true' : 'false');
            tab.setAttribute('aria-current', active ? 'page' : 'false');
        });
        if (window.lucide?.createIcons) window.lucide.createIcons();
    };

    window.addEventListener('popstate', () => window.__setActiveTab());
})();