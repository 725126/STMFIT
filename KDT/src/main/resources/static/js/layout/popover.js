// 공용 팝오버 스크립트
(function(){
    const STATE = { openId: null };
    const MARGIN = 8; // 뷰포트 여백

    function createRect(el){
        const r = el.getBoundingClientRect();
        return { x: r.left, y: r.top, w: r.width, h: r.height, right: r.right, bottom: r.bottom };
    }

    function pickAutoPlacement(triggerRect, popRect){
        const vw = window.innerWidth, vh = window.innerHeight;
        const spaces = {
            top: triggerRect.y,
            bottom: vh - triggerRect.bottom,
            left: triggerRect.x,
            right: vw - triggerRect.right
        };
        // 가장 넓은 공간 선택
        return Object.entries(spaces).sort((a,b)=>b[1]-a[1])[0][0];
    }

    function clamp(val, min, max){ return Math.max(min, Math.min(max, val)); }

    function position(trigger, pop, placement, offset){
        const t = createRect(trigger);
        const p = createRect(pop);
        const vw = window.innerWidth, vh = window.innerHeight;
        let side = placement === 'auto' ? pickAutoPlacement(t, p) : placement;

        let top = 0, left = 0;
        const gap = Number(trigger.dataset.popoverOffset || offset || 10);

        switch(side){
            case 'top':
                top = t.y - p.h - gap; left = t.x + (t.w/2) - (p.w/2); break;
            case 'bottom':
                top = t.bottom + gap; left = t.x + (t.w/2) - (p.w/2); break;
            case 'left':
                top = t.y + (t.h/2) - (p.h/2); left = t.x - p.w - gap; break;
            case 'right':
                top = t.y + (t.h/2) - (p.h/2); left = t.right + gap; break;
        }

        // 뷰포트 클램프
        top = clamp(top, MARGIN, vh - p.h - MARGIN);
        left = clamp(left, MARGIN, vw - p.w - MARGIN);

        pop.style.top = top + 'px';
        pop.style.left = left + 'px';
        pop.dataset.placement = side;

        // 화살표 위치
        const arrow = pop.querySelector('.popover-arrow');
        if(arrow){
            const rect = createRect(pop);
            arrow.style.removeProperty('top');
            arrow.style.removeProperty('bottom');
            arrow.style.removeProperty('left');
            arrow.style.removeProperty('right');
            if(side === 'top' || side === 'bottom'){
                const cx = clamp(t.x + t.w/2 - rect.x, 12, rect.w - 12);
                arrow.style.left = (cx - 5) + 'px';
            } else {
                const cy = clamp(t.y + t.h/2 - rect.y, 12, rect.h - 12);
                arrow.style.top = (cy - 5) + 'px';
            }
        }
    }

    function getTarget(trigger){
        const id = trigger?.dataset?.popoverTarget;
        if(!id) return null;
        return document.getElementById(id);
    }

    function isOpen(pop){ return pop?.hasAttribute('data-show'); }

    function open(trigger){
        const pop = getTarget(trigger);
        if(!pop) return;
        // 단일 오픈 정책
        if(STATE.openId && STATE.openId !== pop.id){ closeById(STATE.openId); }

        // 위치 계산 후 표시
        pop.style.position = 'fixed';
        pop.setAttribute('data-show', '');
        pop.removeAttribute('aria-hidden');
        trigger.setAttribute('aria-expanded', 'true');
        position(trigger, pop, trigger.dataset.popoverPlacement || 'auto', trigger.dataset.popoverOffset || 10);
        STATE.openId = pop.id;

        // 포커스 관리 (첫 포커서블)
        setTimeout(()=>{
            const focusable = pop.querySelector('button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])');
            if(focusable) focusable.focus({ preventScroll:true });
        }, 0);

        document.dispatchEvent(new CustomEvent('popover:open', { detail: { id: pop.id } }));
    }

    function close(trigger){
        const pop = getTarget(trigger);
        if(!pop) return;
        pop.removeAttribute('data-show');
        pop.setAttribute('aria-hidden', 'true');
        trigger.setAttribute('aria-expanded', 'false');
        if(STATE.openId === pop.id) STATE.openId = null;
        document.dispatchEvent(new CustomEvent('popover:close', { detail: { id: pop.id } }));
    }

    function closeById(id){
        const pop = document.getElementById(id);
        if(!pop) return;
        const trigger = document.querySelector(`[data-popover-target="${id}"]`);
        if(!trigger) return;
        close(trigger);
    }

    function toggle(trigger){ isOpen(getTarget(trigger)) ? close(trigger) : open(trigger); }

    // 외부 클릭 닫기, ESC 닫기, 스크롤/리사이즈 재배치
    document.addEventListener('click', (e)=>{
        // close 버튼
        const closeBtn = e.target.closest('[data-popover-close]');
        if(closeBtn){
            const pop = closeBtn.closest('.popover');
            if(pop) closeById(pop.id);
            return;
        }

        const trigger = e.target.closest('[data-popover-target]');
        if(trigger){
            const mode = trigger.dataset.popoverTrigger || 'click';
            if(mode === 'click'){
                e.preventDefault();
                toggle(trigger);
            }
            return; // 트리거 클릭시 종료
        }

        // 열린 팝오버 외부 클릭 시 닫기
        if(STATE.openId){
            const current = document.getElementById(STATE.openId);
            if(current && !current.contains(e.target)){
                // 트리거도 아닌 경우에만 닫기
                const t = document.querySelector(`[data-popover-target="${STATE.openId}"]`);
                if(t && !t.contains(e.target)) closeById(STATE.openId);
            }
        }
    });

    document.addEventListener('keydown', (e)=>{
        if(e.key === 'Escape' && STATE.openId){ closeById(STATE.openId); }
    });

    window.addEventListener('scroll', ()=>{
        if(!STATE.openId) return;
        const t = document.querySelector(`[data-popover-target="${STATE.openId}"]`);
        const p = document.getElementById(STATE.openId);
        if(t && p) position(t, p, t.dataset.popoverPlacement || 'auto', t.dataset.popoverOffset || 10);
    }, { passive: true });

    window.addEventListener('resize', ()=>{
        if(!STATE.openId) return;
        const t = document.querySelector(`[data-popover-target="${STATE.openId}"]`);
        const p = document.getElementById(STATE.openId);
        if(t && p) position(t, p, t.dataset.popoverPlacement || 'auto', t.dataset.popoverOffset || 10);
    });

    // Hover/Focus 트리거
    function attachHoverAndFocus(){
        document.querySelectorAll('[data-popover-target]').forEach(trigger=>{
            const mode = trigger.dataset.popoverTrigger;
            const interactive = trigger.dataset.popoverInteractive === 'true';
            const pop = getTarget(trigger);
            if(!pop) return;

            if(mode === 'hover'){
                let overTimer = null, outTimer = null;
                const enter = ()=>{ clearTimeout(outTimer); overTimer = setTimeout(()=>open(trigger), 40); };
                const leave = ()=>{ clearTimeout(overTimer); outTimer = setTimeout(()=>close(trigger), 120); };
                trigger.addEventListener('mouseenter', enter);
                trigger.addEventListener('mouseleave', leave);
                if(interactive){
                    pop.addEventListener('mouseenter', ()=>{ clearTimeout(outTimer); });
                    pop.addEventListener('mouseleave', ()=>{ outTimer = setTimeout(()=>close(trigger), 120); });
                }
            }

            if(mode === 'focus'){
                trigger.addEventListener('focus', ()=>open(trigger));
                trigger.addEventListener('blur', ()=>close(trigger));
            }
        });
    }

    // 전역 API
    window.Popover = {
        open: (id)=>{ const t = document.querySelector(`[data-popover-target="${id}"]`); if(t) open(t); },
        close: (id)=> closeById(id),
        toggle: (id)=>{ const t = document.querySelector(`[data-popover-target="${id}"]`); if(t) toggle(t); },
        closeAll: ()=>{ if(STATE.openId) closeById(STATE.openId); }
    };

    // 초기 아이콘 렌더링 및 바인딩
    document.addEventListener('DOMContentLoaded', ()=>{
        if(window.lucide?.createIcons) window.lucide.createIcons();
        attachHoverAndFocus();
        // 삭제 확인 버튼 데모
        const delBtn = document.getElementById('confirmDeleteBtn');
        delBtn?.addEventListener('click', ()=>{
            Popover.close('popover-confirm');
            // 여기에 토스트/모달 등 연결
            console.log('삭제가 확정되었습니다. (여기서 showToast 호출 가능)');
        });
    });
})();