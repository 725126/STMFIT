// ====== Config ======
// const CONTACT_EMAIL = 'help@steamfit.app'; // 필요 시 원하는 주소로 교체
const BRAND_NAME = '스팀핏';

// ====== Data (샘플 FAQ, 필요 시 API 연동으로 교체) ======
/** category: 계정/로그인, 커뮤니티, 게임 정보, 기타 */
const FAQS = [
    {
        id: 'login-001',
        category: '계정/로그인',
        q: '회원가입은 어떻게 하나요?',
        a: `${BRAND_NAME}은 별도 회원가입 없이 Google / Kakao / Steam 계정으로 간편 로그인할 수 있습니다.`,
        tags: ['로그인','소셜','회원가입','계정']
    },
    {
        id: 'login-002',
        category: '계정/로그인',
        q: '로그인이 안 돼요',
        a: '브라우저의 팝업 차단을 해제하고, 다른 브라우저(크롬/엣지)로도 시도해주세요. 그래도 실패하면 스크린샷과 함께 문의부탁드립니다.',
        tags: ['에러','로그인','팝업']
    },
    {
        id: 'community-001',
        category: '커뮤니티',
        q: '커뮤니티는 어떻게 만드나요?',
        a: `게임 카드에서 <b>커뮤니티</b> 버튼을 누르면, 커뮤니티가 없는 경우 생성 페이지로 이동합니디.<br>그곳에서 개설을 진행해주세요.
            <br><small class="text-red-600">※ 개인당 최대 운영 가능 커뮤니티 수:<br>매니저 - 5개, 부매니저 - 10개</small>`,
        tags: ['커뮤니티','생성','개설']
    },
    {
        id: 'community-002',
        category: '커뮤니티',
        q: '디스코드 초대링크 등록은 어떻게 하나요?',
        a: `커뮤니티 생성 시 등록할 수 있고, 이후에는 <b>커뮤니티 관리 → 디스코드 초대 링크</b>에서 수정할 수 있습니다. (권한: 매니저/부매니저)`,
        tags: ['디스코드','초대','관리']
    },
    {
        id: 'community-003',
        category: '커뮤니티',
        q: '특정 카테고리를 매니저/부매니저만 글을 쓸 수 있게 하고 싶어요',
        a: `<b>카테고리 관리</b>에서 <i data-lucide="shield" class="inline w-4 h-4 align-text-bottom"></i> 옵션을 활성화해주세요. (권한: 매니저/부매니저)`,
        tags: ['권한','카테고리','매니저/부매니저']
    },
    {
        id: 'game-001',
        category: '게임 정보',
        q: '사이트의 게임 정보가 스팀 페이지와 달라요',
        a: `${BRAND_NAME}은 게임 정보를 <b>월 1회</b> 전체 업데이트합니다. 업데이트 간격 사이에는 이전 정보가 보일 수 있습나다.<br>대신 특정 게임 카드의 <b>새로고침</b>을 누르면 해당 게임만 즉시 최신 정보로 반영됩니다.`,
        tags: ['업데이트','정보','스팀']
    },
    {
        id: 'game-002',
        category: '게임 정보',
        q: '한국어 지원 여부는 어떻게 확인할 수 있나요?',
        a: '홈에서는 한국어를 지원하는 게임 카드에 아이콘 <i data-lucide="languages" class="inline w-4 h-4 align-text-bottom text-emerald-600"></i>이 표시됩니다. ' +
            '<br>게임 페이지에서는 필터로 한국어 지원 게임을 한번에 확인할 수 있습니다.',
        tags: ['한국어','언어','필터']
    },
    {
        id: 'etc-001',
        category: '기타',
        q: '다른 문의는 어디로 하면 되나요?',
        a: `페이지 하단의 메일 주소로 문의 부탁드립니다.`,
        tags: ['문의','이메일','고객센터']
    }
];

const CATEGORIES = [
    { key: 'all', label: '전체' },
    { key: '계정/로그인', label: '계정/로그인' },
    { key: '커뮤니티', label: '커뮤니티' },
    { key: '게임 정보', label: '게임 정보' },
    { key: '기타', label: '기타' },
];

// ====== Helpers ======
const $ = sel => document.querySelector(sel);
const $$ = sel => Array.from(document.querySelectorAll(sel));
const escapeHtml = s => s.replace(/[&<>"]+/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c]));
function debounce(fn, ms=250){ let t; return (...args)=>{ clearTimeout(t); t=setTimeout(()=>fn(...args), ms); } }
const params = new URLSearchParams(location.search);

// ====== Render: Chips ======
function renderChips(){
    const el = $('#chips');
    el.innerHTML = '';
    const selected = params.get('cat') || 'all';
    CATEGORIES.forEach(cat=>{
        const chip = document.createElement('button');
        chip.type = 'button';
        chip.dataset.cat = cat.key;
        chip.className = `px-3 py-1.5 rounded-full text-sm border shrink-0 ${selected===cat.key? 'bg-brand-600 text-white border-brand-600' : 'bg-white border-gray-200 text-gray-700 hover:bg-gray-50'}`;
        chip.textContent = cat.label;
        chip.addEventListener('click', ()=>{
            if(cat.key==='all') params.delete('cat'); else params.set('cat', cat.key);
            history.replaceState(null,'',`?${params.toString()}`);
            filterAndRender();
            renderChips();
            scrollTo({top: 0, behavior: 'smooth'});
        });
        el.appendChild(chip);
    });
}

// ====== Render: FAQ List ======
function renderFaqList(list){
    const wrap = $('#faqList');
    if(!list.length){
        wrap.innerHTML = `
          <div class="text-center py-16 text-gray-500">
            <i data-lucide="help-circle" class="w-8 h-8 mx-auto mb-2"></i>
            <p class="font-medium">검색 결과가 없어</p>
            <p class="text-sm">키워드를 바꾸거나 카테고리를 확인해줘.</p>
          </div>`;
        lucide.createIcons();
        return;
    }

    wrap.innerHTML = list.map(item=>{
        const anchor = `#${item.id}`;
        return `
          <article id="${item.id}" class="mb-3 bg-white border border-gray-200 rounded-2xl overflow-hidden fade-in">
            <button type="button" class="group w-full text-left p-4 flex items-start gap-3" aria-expanded="false" aria-controls="panel-${item.id}">
              <div class="mt-0.5 shrink-0">
                <i data-lucide="message-circle-question" class="w-5 h-5 text-brand-600"></i>
              </div>
              <div class="flex-1 min-w-0">
                <h3 class="text-gray-900 text-start">${escapeHtml(item.q)}</h3>
                <div class="mt-1 text-xs text-gray-500 flex items-center gap-2">
                  <span class="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-gray-100 text-gray-600"><i data-lucide="bookmark" class="w-3.5 h-3.5"></i>${item.category}</span>
                  <span class="hidden sm:inline">·</span>
                </div>
              </div>
              <i data-lucide="chevron-down" class="w-5 h-5 text-gray-400 group-aria-expanded:rotate-180 transition-transform"></i>
            </button>
            <div id="panel-${item.id}" class="hidden border-t border-gray-100 bg-gradient-to-b from-white to-gray-50">
              <div class="p-4 text-sm leading-6 text-gray-700 prose prose-sm max-w-none">
                ${item.a}
              </div>
            </div>
          </article>`;
    }).join('');

    // Bind behaviors
    $$('#faqList article > button').forEach(btn=>{
        btn.addEventListener('click', ()=>{
            const expanded = btn.getAttribute('aria-expanded') === 'true';
            btn.setAttribute('aria-expanded', String(!expanded));
            const panel = btn.parentElement.querySelector('[id^="panel-"]');
            panel.classList.toggle('hidden', expanded);
        });
    });

    lucide.createIcons();
}

// ====== Filtering ======
function filterAndRender(){
    const q = ($('#searchInput').value || '').trim().toLowerCase();
    const cat = params.get('cat');
    const filtered = FAQS.filter(item=>{
        const inCat = !cat || item.category === cat;
        const hay = (item.q + ' ' + item.a + ' ' + (item.tags||[]).join(' ')).toLowerCase();
        const inText = !q || hay.includes(q);
        return inCat && inText;
    });
    $('#resultCount').textContent = String(filtered.length);
    renderFaqList(filtered);
    $('#clearSearch').classList.toggle('hidden', !q);
}

// ====== UI: Toast ======
function showToast(){
    const t = $('#toast');
    t.classList.remove('hidden');
    setTimeout(()=> t.classList.add('hidden'), 1200);
}

// // ====== Mail Helper ======
// function buildMailto(){
//     const subject = encodeURIComponent(`[${BRAND_NAME} 문의] FAQ 관련 문의`);
//     const body = encodeURIComponent(`안녕하세요, ${BRAND_NAME}팀\n\n문의 내용: \n- (가능하면 문제 화면 스크린샷 첨부)\n\n환경 정보:\n- URL: ${location.href}\n- User-Agent: ${navigator.userAgent}\n\n감사합니다.`);
//     return `mailto:${CONTACT_EMAIL}?subject=${subject}&body=${body}`;
// }

// ====== Init ======
document.addEventListener('DOMContentLoaded', () => {
    // Icons
    lucide.createIcons();

    // Back button (with fallback)
    // $('#backBtn').addEventListener('click', ()=>{
    //     if (document.referrer) history.back(); else location.href = '/';
    // });

    // Chips
    renderChips();

    // Search
    const initialQuery = params.get('q') || '';
    if(initialQuery) $('#searchInput').value = initialQuery;
    const onSearch = debounce(()=>{
        const val = $('#searchInput').value;
        if(val) params.set('q', val); else params.delete('q');
        history.replaceState(null,'',`?${params.toString()}${location.hash}`);
        filterAndRender();
    }, 200);
    $('#searchInput').addEventListener('input', onSearch);
    $('#clearSearch').addEventListener('click', ()=>{ $('#searchInput').value=''; onSearch(); $('#searchInput').focus(); });

    // Expand/Collapse all
    $('#expandAllBtn').addEventListener('click', ()=>{
        $$('#faqList article > button').forEach(btn=>{
            btn.setAttribute('aria-expanded', 'true');
            btn.parentElement.querySelector('[id^="panel-"]').classList.remove('hidden');
        });
    });
    $('#collapseAllBtn').addEventListener('click', ()=>{
        $$('#faqList article > button').forEach(btn=>{
            btn.setAttribute('aria-expanded', 'false');
            btn.parentElement.querySelector('[id^="panel-"]').classList.add('hidden');
        });
    });

    // Email button
    // const mail = buildMailto();
    // $('#emailBtn').setAttribute('href', mail);

    // Scroll top
    // $('#scrollTopBtn').addEventListener('click', ()=> scrollTo({ top: 0, behavior: 'smooth' }));

    // Initial render & deep-link open
    filterAndRender();
    if(location.hash){
        const id = location.hash.slice(1);
        const targetBtn = document.querySelector(`#${CSS.escape(id)} > button`);
        const panel = document.querySelector(`#panel-${CSS.escape(id)}`);
        if(targetBtn && panel){
            targetBtn.setAttribute('aria-expanded','true');
            panel.classList.remove('hidden');
            setTimeout(()=> document.getElementById(id).scrollIntoView({behavior:'smooth', block:'start'}), 60);
        }
    }
});

// --- Mobile-safe footer spacer (handles iOS fixed/sticky overlap) ---
function applyFooterSafePadding(){
    const footer = document.querySelector('footer');
    if(!footer) return;
    const h = footer.offsetHeight || 0;
    // reserve space so content doesn't get covered
    document.body.style.paddingBottom = `calc(${h}px + var(--safe-area-inset-bottom, 0px))`;
}
window.addEventListener('resize', applyFooterSafePadding, { passive: true });
document.addEventListener('DOMContentLoaded', applyFooterSafePadding);

// Tailwind customizations (brand-ish palette)
tailwind.config = {
    theme: {
        extend: {
            colors: {
                brand: {
                    50: '#eef2f8',
                    100: '#d9e2f2',
                    200: '#b6c9e6',
                    300: '#8eaddb',
                    400: '#5b86ca',
                    500: '#3f6fb8', // close to #123458
                    600: '#2f5aa2',
                    700: '#294c84',
                    800: '#233e69',
                    900: '#1d3456',
                },
            },
            boxShadow: {
                'soft': '0 10px 20px rgba(0,0,0,0.04), 0 2px 6px rgba(0,0,0,0.06)'
            }
        }
    }
}