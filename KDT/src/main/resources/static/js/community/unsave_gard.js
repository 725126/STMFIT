// === [미저장 경고 가드] =========================================
// 사용법 요약:
// 1) initUnsavedGuard({ watchSelectors: 'input, textarea, [contenteditable=true]', formSelector: '#postForm', saveBtnSelector: '#saveBtn' });
// 2) 저장 성공 시: UnsavedGuard.markClean(); (이걸 호출하면 경고 없이 이동 가능)
// 3) 내부 이동 시 a태그 클릭/커스텀 버튼 클릭도 자동 가로채서 모달 띄움
// ============================================================

let isDirty = false;

const UnsavedGuard = (() => {
    let enabled = false;
    let pendingHref = null;  // 사용자가 이동하려던 주소
    let popstateTriggered = false; // 뒤로가기를 눌렀는지 플래그

    function markDirty() { if (enabled) isDirty = true; }
    function markClean() { isDirty = false; }
    function disable()   { enabled = false; }
    function enable()    { enabled = true; }

    // 브라우저 새로고침/닫기 가드 (커스텀 모달 불가, 기본 경고만)
    function beforeUnloadHandler(e) {
        if (!enabled || !isDirty) return;
        e.preventDefault();
        e.returnValue = ''; // 크롬 등 표준 동작
        return '';
    }

    // 내부 링크 클릭 가드 (커스텀 모달)
    function onDocumentClick(e) {
        if (!enabled || !isDirty) return;
        const anchor = e.target.closest('a[href]');
        if (!anchor) return;

        const href = anchor.getAttribute('href');

        // 새창/해시/자기 자신 등은 패스
        const newWindow = anchor.target && anchor.target !== '_self';
        const isHash = href && href.startsWith('#');
        if (newWindow || isHash) return;

        // 파일 다운로드, 메일/전화 링크 패스
        if (/^(mailto:|tel:|javascript:)/i.test(href)) return;

        // 같은 주소로의 이동 방지
        if (href === window.location.pathname + window.location.search + window.location.hash) return;

        // a태그 이동 가로채기
        e.preventDefault();
        pendingHref = href;

        // 커스텀 확인 모달 오픈
        showConfirmModal({
            title: '페이지를 떠나시겠어요?',
            message: '저장하지 않은 변경사항이 사라져요.',
            confirmText: '나가기',
            cancelText: '머무르기',
            theme: 'warning',
            onConfirm: () => {
                // 진짜 나가기로 하면 가드 잠시 해제 후 이동
                isDirty = false;
                window.removeEventListener('beforeunload', beforeUnloadHandler);
                window.location.href = pendingHref;
            }
        });
    }

    // 뒤로가기/앞으로가기 대응(popstate)
    function onPopState(e) {
        if (!enabled || !isDirty) return;
        // 브라우저 히스토리 이동을 가로채려면, 그냥 즉시 다시 앞으로가고 모달을 띄운 뒤 사용자가 확인하면 뒤로가기 수행
        if (popstateTriggered) return; // 중복 방지
        popstateTriggered = true;

        // 원래 위치로 복귀
        history.go(1);

        showConfirmModal({
            title: '이전 페이지로 이동할까요?',
            message: '저장하지 않은 변경사항이 사라져요.',
            confirmText: '이동',
            cancelText: '취소',
            theme: 'warning',
            onConfirm: () => {
                // 확인 시: 가드 해제 후 실제 뒤로가기
                isDirty = false;
                window.removeEventListener('beforeunload', beforeUnloadHandler);
                history.go(-1);
            },
            onClose: () => { popstateTriggered = false; },
            onCancel: () => { popstateTriggered = false; }
        });
    }

    // 폼 제출/저장 버튼 클릭 시는 경고 없이 이동/새로고침 허용
    function wireSaveBypass({ formSelector, saveBtnSelector }) {
        if (formSelector) {
            const form = document.querySelector(formSelector);
            if (form) {
                form.addEventListener('submit', () => {
                    isDirty = false;
                    window.removeEventListener('beforeunload', beforeUnloadHandler);
                });
            }
        }
        if (saveBtnSelector) {
            const btn = document.querySelector(saveBtnSelector);
            if (btn) {
                btn.addEventListener('click', () => {
                    // 저장 버튼 누르면 잠시 언로드 가드 해제 (AJAX 저장일 경우 저장 성공 콜백에서 markClean() 권장)
                    window.removeEventListener('beforeunload', beforeUnloadHandler);
                    // 저장 실패 시 다시 붙이는 건 너의 저장 로직에서 처리 권장
                });
            }
        }
    }

    // 변경 감지(입력요소 + 에디터/커스텀)
    function watchChanges(watchSelectors) {
        const nodes = document.querySelectorAll(watchSelectors);
        nodes.forEach(el => {
            const type = (el.getAttribute('type') || '').toLowerCase();
            const evt = (type === 'checkbox' || type === 'radio' || type === 'file') ? 'change' : 'input';
            el.addEventListener(evt, markDirty, { passive: true });
            // contenteditable 지원
            if (el.isContentEditable) {
                el.addEventListener('input', markDirty, { passive: true });
            }
        });

        // 페이지 내 전역 변경을 앱에서 수동으로 표시하고 싶을 때:
        // window.addEventListener('editor:changed', markDirty);
    }

    function init({ watchSelectors = 'input, textarea, select, [contenteditable=true]', formSelector = null, saveBtnSelector = null } = {}) {
        enable();
        watchChanges(watchSelectors);

        // 브라우저 이탈/새로고침
        window.addEventListener('beforeunload', beforeUnloadHandler);

        // 내부 링크 가드
        document.addEventListener('click', onDocumentClick, true);

        // 뒤로가기/앞으로가기 가드
        window.addEventListener('popstate', onPopState);

        // 저장/전송 시 해제
        wireSaveBypass({ formSelector, saveBtnSelector });
    }

    // 외부에서 쓸 수 있는 API 노출
    return {
        init,
        markDirty,
        markClean,
        enable,
        disable
    };
})();


// === [초기화 예시] ===
// 폼 기반 화면일 때:
// document.addEventListener('DOMContentLoaded', () => {
//     UnsavedGuard.init({
//         watchSelectors: 'input, textarea, select, [contenteditable=true]',
//         formSelector: '#postForm',      // 네가 쓰는 폼 id로 교체
//         saveBtnSelector: '#saveBtn'     // 저장 버튼 id로 교체
//     });
// });

// === [AJAX 저장 시 예시] ===
// 저장 성공 콜백 안에서:
// UnsavedGuard.markClean();
// showToast('저장 완료!', 'success');