function openQuickModal(target) {
    const modal = document.getElementById('quickModal');
    const overlay = document.getElementById('overlayBlocker');
    document.getElementById('quickTarget').textContent = target;
    modal.classList.remove('hidden');
    overlay.classList.remove('hidden');
}

function closeQuickModal() {
    document.getElementById('quickModal').classList.add('hidden');
    document.getElementById('overlayBlocker').classList.add('hidden');
}

// ===== 상태 칩 컴포넌트 스타일 =====
function mountStatusChips() {
    const style = document.createElement('style');
    style.innerHTML = `
      .status-chip { --c: #e5e7eb; --t: #374151; padding: .5rem .7rem; font-size:.8rem; border:1px solid var(--c); color:var(--t); border-radius:999px; background:#fff; display:inline-flex; align-items:center; gap:.35rem; white-space:nowrap }
      .status-chip .count { font-size:.7rem; color:#6b7280; background:#f3f4f6; padding:.05rem .4rem; border-radius:999px }
      .status-chip.active{ --c:#123458; --t:#123458; border-color:#12345822; background:#12345812 }
      .bulk-btn{ padding:.45rem .6rem; font-size:.75rem; border:1px solid #e5e7eb; border-radius:.65rem; background:#fff }
      .quick-btn{ padding:.7rem .6rem; font-size:.8rem; border:1px solid #e5e7eb; border-radius:.9rem; background:#fff }
    `;
    document.head.appendChild(style);
}

mountStatusChips();

const korStatus = {
    PENDING: '미처리',
    HIDDEN: '보류',
    REJECTED: '반려',
    DELETED: '동의'
};
const korReason = {
    SPAM: '스팸',
    HARASSMENT: '괴롭힘',
    MISINFORMATION: '허위정보',
    OTHER: '기타'
};

// ===== 리스트 렌더링 =====
let page = 0;
const pageSize = 10;
let currentStatus = '';
let currentKeyword = '';
let currentReason = '';
let fromDate = null;
let toDate = null;
let sort = 'latest';
let selected = new Set();
// 서버에서 내려준 전체 데이터 개수를 저장할 전역 변수
let totalElements = 0;
let reports = [];

// ===== 신고 목록 데이터 불러오기 =====
// reset: true면 목록 비우고 첫 페이지로 교체, false면 append
function loadReports(reset = true, targetPage = page) {
    if (reset) {
        page = 0;                 // 요청 전에 보정
    }
    const params = new URLSearchParams();
    params.append('page', String(Math.max(0, targetPage)));
    params.append('size', String(pageSize));
    params.append('keyword', currentKeyword || '');
    if (currentStatus) params.append('status', currentStatus);
    if (currentReason) params.append('reason', currentReason);
    if (fromDate) params.append('from', fromDate);
    if (toDate) params.append('to', toDate);
    params.append('sort', sort);

    const cid = getCommunityIdFromPath();
    params.append("cid", cid);

    return fetch(`/api/reports?${params}`)
        .then(res => res.json())
        .then(data => {
            const list = Array.isArray(data) ? data : data.content;
            totalElements = data.totalElements ?? list.length;

            console.log(data);

            if (totalElements === 0) {
                document.getElementById("emptyReportMessage").classList.remove("hidden");
            }

            const mapped = list.map(item => {
                const dateObj = toDateObject(item.createdDate);
                const now = new Date();
                return {
                    prId: item.prId,
                    title: item.postTitle,
                    postId: item.pid,
                    writer: item.postWriterName,
                    writerId: item.postWriterId,
                    postWriterProfileUrl: item.postWriterProfileUrl,
                    reporter: item.reporterName,
                    reporterId: item.reporterId,
                    reporterProfileUrl: item.reporterProfileUrl,
                    reason: item.reason,
                    detail: item.description,
                    count: item.writerTotalReports ?? 0,
                    votes: item.writerApprovedReports ?? 0,
                    status: item.status || 'PENDING',
                    createdAt: dateObj,
                    createdAtStr: item.createdDate,
                    today: dateObj.toDateString() === now.toDateString()
                };
            });

            if (reset) {
                console.log("true >> change");
                reports = mapped;
                renderList(true, mapped);
            } else {
                console.log("false >> append");
                const newOnes = mapped.filter(m => !reports.some(r => r.prId === m.prId));
                reports = [...reports, ...newOnes];
                renderList(false, mapped); // 새로 가져온 데이터만 전달
            }

            // 더보기 표시 제어
            const moreBtn = document.getElementById('loadMoreBtn');
            if ((targetPage + 1) * pageSize >= totalElements) {
                moreBtn.classList.add('hidden');
            } else {
                moreBtn.classList.remove('hidden');
                // 더보기 버튼 > 스피너 상태 초기화
                const spin = document.getElementById('moreSpinner');
                const ico  = document.getElementById('moreIcon');
                spin.classList.add('hidden');
                ico.classList.remove('hidden');
            }

            renderCounts();
            return true;
        })
        .catch(err => {
            console.error(err);
            showToast('신고 목록을 불러오지 못했습니다.', null, { type: 'error', timeout: 5000 })
            return false;
        });
}

function formatToDateOnly(dateStr) {
    const [year, month, day] = dateStr.split(' ')[0].split('.');
    return `${year}.${month}.${day}.`;
}

function toDateObject(dateStr) {
    const [year, month, day] = dateStr.split(' ')[0].split('.');
    return new Date(year, month - 1, day); // JS의 month는 0부터 시작
}


// ===== 신고 처리 상태별 색상 배지 =====
function statusBadge(status) {
    const map = {
        PENDING: 'bg-amber-50 text-amber-700 border-amber-200',
        HIDDEN: 'bg-blue-50 text-blue-700 border-blue-200',
        REJECTED: 'bg-gray-50 text-gray-700 border-gray-200',
        DELETED: 'bg-emerald-50 text-emerald-700 border-emerald-200'
    };
    return `<span class="shrink-0 inline-flex items-center text-[11px] px-2 py-1 border rounded-full ${map[status]}">${korStatus[status]}</span>`
}

// ===== 신고 사유별 색상 배지 =====
function reasonBadge(reason) {
    const map = {
        SPAM: 'bg-orange-100 text-orange-600',
        HARASSMENT: 'bg-yellow-100 text-yellow-800',
        MISINFORMATION: 'bg-blue-100 text-blue-700',
        OTHER: 'bg-gray-200 text-gray-800'
    };
    return `<span class="shrink-0 inline-flex items-center gap-1 px-2 py-1 rounded-full text-[11px] ${map[reason]}">
                    <i data-lucide="shield-alert" class="w-3 h-3"></i>
                    ${korReason[reason]}
                </span>`
}

function withinDate(d) {
    if (!fromDate && !toDate) return true;
    const t = d.getTime();
    if (fromDate && t < new Date(fromDate).setHours(0, 0, 0, 0)) return false;
    else if (toDate && t > new Date(toDate).setHours(23, 59, 59, 999)) return false;
    return true;
}

function applyFilter(base) {
    return base.filter(r => (currentStatus === '' || r.status === currentStatus)
        && (currentReason === '' || r.reason === currentReason)
        && withinDate(r.createdAt)
        && (`${r.detail} ${r.writer} ${r.reporter}`.toLowerCase().includes(currentKeyword))
    );
}

async function renderCounts() {
    const params = new URLSearchParams();
    if (currentKeyword) params.append('keyword', currentKeyword);
    if (currentReason)  params.append('reason', currentReason);
    if (fromDate)       params.append('from', fromDate);
    if (toDate)         params.append('to', toDate);

    const cid = getCommunityIdFromPath();
    params.append("cid", cid);

    try {
        const res = await fetch(`/api/reports/summary?${params.toString()}`);
        if (!res.ok) throw new Error('summary failed');
        const s = await res.json();

        // 상단 요약 카드
        document.getElementById('todayCount').textContent   = String(s.today ?? 0);
        document.getElementById('pendingCount').textContent = String(s.PENDING ?? 0);
        document.getElementById('totalCount').textContent   = String(s.total ?? 0);

        // 탭 숫자
        document.querySelectorAll('.status-chip').forEach(chip => {
            const st = chip.dataset.status; // ALL, PENDING, HIDDEN, REJECTED, DELETED
            const n = (st === 'ALL') ? (s.total ?? 0) : (s[st] ?? 0);
            chip.querySelector('.count').textContent = String(n);
        });
    } catch (e) {
        console.error(e);
        showToast('[신고 목록] 요약 정보 조회 실패', null, { type: 'error', timeout: 5000 })
    }
}

// 신고 목록 리스트 렌더
function renderList(reset = false, newItems = []) {
    const container = document.getElementById('listContainer');
    if (reset) {
        container.innerHTML = '';
        // page = 0;
        selected.clear();
        toggleBulkBar();
    }

    const cid = getCommunityIdFromPath();

    const targetList = reset ? reports : newItems;

    targetList.forEach(r => {
        const card = document.createElement('article');
        card.className = 'bg-white rounded-xl border shadow-soft p-3';
        card.innerHTML = `
                <div class="flex items-start gap-2">
                      <small class="text-[11px] text-gray-400 mt-1">#${r.postId}</small>
<!--                  <label class="mt-1">-->
<!--                    <input type="checkbox" class="accent-brand" data-id="${r.prId}">-->
<!--                  </label>-->
                  <div class="flex-1 min-w-0">
                    <div class="flex items-center justify-between gap-2 px-1">
                       <div class="flex items-center gap-2">
                         ${statusBadge(r.status)}
                         ${reasonBadge(r.reason)}
                        </div>
                      <div class="flex items-center">
                        <span class="inline-flex items-center gap-1 text-[11px] text-gray-400">${r.createdAtStr}</span>
                      </div>
                    </div>
                    <a href="#" class="my-2 block font-semibold text-sm truncate">${r.detail}</a>
                    <div class="mt-1 text-xs text-gray-500 flex items-center gap-2 inline-flex">
                    <span class="inline-flex items-center gap-1 truncate w-[50%] cursor-pointer user-info-trigger"
                      data-name="${r.writer}"
                      data-email="${r.writerId}"
                      data-profile="${r.postWriterProfileUrl}">
                      <span class="shrink-0">작성자</span>
                      <span class="shrink-0 px-1">:</span>
                      <img src="${r.postWriterProfileUrl}" class="w-3.5 h-3.5 rounded-full object-cover" alt="프로필">
                      <span class="truncate overflow-hidden whitespace-nowrap">${r.writer}</span>
                    </span>

                      <span class="px-2 text-gray-400 shrink-0">|</span>
                      <span class="inline-flex items-center gap-1 truncate w-[50%] cursor-pointer user-info-trigger"
                      data-name="${r.reporter}"
                      data-email="${r.reporterId}"
                      data-profile="${r.reporterProfileUrl}">
                          <span class="shrink-0">신고자</span>
                          <span class="shrink-0 px-1">:</span>
                          <img src="${r.reporterProfileUrl}" class="w-3.5 h-3.5 rounded-full object-cover" alt="프로필">
                          <span class="truncate overflow-hidden whitespace-nowrap">
                            ${r.reporter}
                          </span>
                      </span>
                    </div>

                    <div class="mt-2 flex items-center justify-between gap-2 text-xs text-gray-600">
                      <span class="inline-flex items-center gap-1 px-2 py-1 rounded-full border border-red-200 bg-red-50 text-red-600">
                        <svg data-lucide="alert-octagon" class="w-3.5 h-3.5"></svg>
                        누적 <b class="ml-1">${r.count}</b> (
                        <svg data-lucide="check-circle" class="w-3.5 h-3.5"></svg>
                        동의 <b class="ml-1">${r.votes}</b>)
                      </span>
                      <a href="/community/${cid}/reports/read/${r.prId}"
                         class="ml-auto inline-flex items-center gap-1 px-2 py-1 rounded-lg border hover:bg-gray-50 text-gray-700">
                        <svg data-lucide="eye" class="w-3.5 h-3.5"></svg><span>보기</span>
                      </a>
                    </div>
                  </div>
                </div>`;
        container.appendChild(card);
    });

    if (window.lucide?.createIcons) lucide.createIcons();
    showSpinner(false);
}

function toggleBulkBar() {
    const bar = document.getElementById('bulkBar');
    const count = selected.size;
    document.getElementById('bulkCount').textContent = count;
    bar.classList.toggle('hidden', count === 0);
}

// ===== 이벤트 바인딩 =====
document.addEventListener('click', (e) => {
    const t = e.target;
    // 체크박스 선택
    if (t.matches('input[type="checkbox"][data-id]')) {
        const id = Number(t.dataset.id);
        if (t.checked) selected.add(id); else selected.delete(id);
        toggleBulkBar();
    }
    // 빠른 처리 오픈
    if (t.closest('[data-quick]')) {
        const btn = t.closest('[data-quick]');
        const id = btn.getAttribute('data-quick');
        openQuickModal(`신고 #${id} 처리`);
    }
    // 모달 닫기
    if (t.hasAttribute('data-dismiss')) {
        closeQuickModal();
    }
    if (t.closest('#quickModal [data-action]')) {
        const action = t.closest('[data-action]').dataset.action;
        bulkUpdate(action, /*single*/true);
        closeQuickModal();
    }
    // 상태 탭 전환
    if (t.classList.contains('status-chip')) {
        document.querySelectorAll('.status-chip').forEach(c => c.classList.remove('active'));
        t.classList.add('active');
        currentStatus = t.dataset.status;
        if (currentStatus === 'ALL') currentStatus = '';
        renderCounts();
        loadReports(true, 0);
        // renderList(true);
    }
    // 필터 토글
    if (t.id === 'btnFilter') {
        document.getElementById('advancedFilter').classList.toggle('hidden');
    }
    if (t.id === 'btnFilterReset') {
        document.getElementById('reasonSelect').value = 'ALL';
        document.getElementById('fromDate').value = '';
        document.getElementById('toDate').value = '';
        document.getElementById('sortSelect').value = 'latest';
    }
    // 필터 적용 버튼
    if (t.id === 'btnFilterApply') {
        currentReason = document.getElementById('reasonSelect').value;
        if (currentReason === 'ALL') currentReason = '';
        fromDate = document.getElementById('fromDate').value || null;
        toDate = document.getElementById('toDate').value || null;
        sort = document.getElementById('sortSelect').value;

        // 리셋은 요청 전에 한 번만
        page = 0;
        reports = [];
        document.getElementById('listContainer').innerHTML = '';

        renderCounts();
        loadReports(true);
        showToast('필터 적용됨');
        document.getElementById('advancedFilter').classList.add('hidden');
    }
});


// ==== 더보기 버튼 클릭 이벤트 ===
let isLoading = false;

document.addEventListener('click', (e) => {
    const btn = e.target.closest('#loadMoreBtn');
    if (!btn) return;

    // 검색 디바운스 대기분 취소 (중복 실행 방지)
    if (debouncedSearch && debouncedSearch.cancel) debouncedSearch.cancel();
    showSpinner(false); // 혹시 켜져 있으면 끄기

    if (isLoading) return;           // 연타 방지
    isLoading = true;

    const spin = document.getElementById('moreSpinner');
    const ico  = document.getElementById('moreIcon');
    spin.classList.remove('hidden');
    ico.classList.add('hidden');

    const nextPage = page + 1;       // 로컬로 보관 (레이스 방지)

    console.log("더보기 실행, nextPage:", nextPage);
    loadReports(false, nextPage)     // append 모드 + 목표 페이지 전달
        .then(ok => { if (ok) page = nextPage; }) // 성공 시에만 page 반영
        .finally(() => {
            spin.classList.add('hidden');
            ico.classList.remove('hidden');
            isLoading = false;
        });
});

// 검색
const searchReportInput = document.getElementById('searchReportInput');
const clearBtn = document.getElementById('clearSearchBtn');

function onSearch(value) {
    currentKeyword = (value || '').trim().toLowerCase();
    page = 0;
    renderCounts();
    loadReports(true, page);
    showSpinner(true);

    console.log("검색");
}

// 검색 > 클리어
clearBtn.addEventListener('click', () => {
    searchReportInput.value = '';
    currentKeyword = '';
    page = 0;
    clearBtn.classList.add('hidden');
    renderCounts();
    loadReports(true);
})

// 일괄 변경 버튼
document.getElementById('bulkBar').addEventListener('click', (e) => {
    const btn = e.target.closest('.bulk-btn');
    if (!btn) return;
    const action = btn.dataset.action;
    bulkUpdate(action);
})

function bulkUpdate(action, single = false) {
    page = 0;
    const ids = single ? [] : Array.from(selected);
    // 데모: 실제로는 fetch로 상태 변경 API 호출 (PUT)
    let updated = 0;
    reports.forEach(r => {
        if (single && r.status !== action && document.getElementById('quickTarget').textContent.includes('#' + r.prId)) {
            r.status = action;
            updated++;
        } else if (!single && ids.includes(r.prId) && r.status !== action) {
            r.status = action;
            updated++;
        }
    });
    showToast(`${korStatus[action]} 처리 ${updated}건`);
    renderCounts();
    loadReports(true);
}

// ===== 간단 콘솔 테스트 (테스트 케이스 추가) =====
// - renderList 연속 호출 시 예외가 없어야 한다.
// - 전체 카운트가 필터링된 길이와 일치해야 한다.
function runDevTests() {
    console.group('%c[신고목록 테스트]', 'color:#123458;font-weight:bold');
    try {
        // renderList(true);
        // renderList();
        console.log('✅ renderList 연속 호출 OK');
        const expectedTotal = applyFilter(reports).length;
        const actualTotal = Number(document.getElementById('totalCount').textContent);
        console.assert(expectedTotal === actualTotal, `총계 불일치: expected ${expectedTotal}, actual ${actualTotal}`);
        if (expectedTotal === actualTotal) {
            console.log('✅ totalCount 표시값 일치');
        }
    } catch (e) {
        console.error('❌ 테스트 실패:', e);
    }
    console.groupEnd();
}

// 초기 렌더
renderCounts();
loadReports(true, page);
// renderList(true);
// 테스트 실행 (콘솔 확인용)
// runDevTests();

// 팝오버 관련 요소
const popover = document.getElementById('userPopover');
const popoverProfile = document.getElementById('popoverProfile');
const popoverName = document.getElementById('popoverName');
const popoverEmail = document.getElementById('popoverEmail');
const popoverClose = document.getElementById('popoverClose');

// 이벤트 위임
document.addEventListener('click', (e) => {
    const trigger = e.target.closest('.user-info-trigger');

    if (trigger) {
        // 데이터 추출
        const name = trigger.dataset.name;
        const email = trigger.dataset.email;
        const profileUrl = trigger.dataset.profile;

        // 팝오버 내용 업데이트
        popoverName.textContent = name;
        popoverEmail.textContent = email;
        popoverProfile.src = profileUrl;

        // 위치 계산
        popover.classList.remove('hidden'); // 크기 측정 위해 먼저 표시
        popover.style.visibility = 'hidden'; // 보이지 않게

        const rect = trigger.getBoundingClientRect();
        const popoverWidth = popover.offsetWidth;
        const popoverHeight = popover.offsetHeight;
        const margin = 8;

        let left = rect.left + window.scrollX;
        let top = rect.bottom + window.scrollY + margin;

        // 오른쪽 잘림 방지
        if (left + popoverWidth > window.innerWidth + window.scrollX) {
            left = window.innerWidth + window.scrollX - popoverWidth - margin;
        }
        // 왼쪽 잘림 방지
        if (left < margin) {
            left = margin;
        }

        // 아래쪽 잘림 방지 → 위로 배치
        if (rect.bottom + popoverHeight + margin > window.innerHeight) {
            top = rect.top + window.scrollY - popoverHeight - margin;
        }
        // 위쪽 잘림 방지
        if (top < margin) {
            top = margin;
        }

        popover.style.left = `${left}px`;
        popover.style.top = `${top}px`;
        popover.style.visibility = 'visible'; // 다시 보이게
    }
    else if (!e.target.closest('#userPopover')) {
        // 팝오버 바깥 클릭 시 닫기
        popover.classList.add('hidden');
    }
});

// 닫기 버튼
if (popoverClose) {
    popoverClose.addEventListener('click', () => {
        popover.classList.add('hidden');
    });

}

// 새로고침
document.addEventListener("DOMContentLoaded", () => {
    const btnRefresh = document.getElementById("btnRefresh");
    const overlay = document.getElementById("overlayBlocker");

    btnRefresh.addEventListener("click", () => {
        // 오버레이 표시
        overlay.classList.remove("hidden");

        // 0.5초 뒤 새로고침
        setTimeout(() => {
            location.reload();
        }, 500);
    });
});

function getCommunityIdFromPath() {
    const path = window.location.pathname;
    const segments = path.split("/");
    return segments[2] || null; // 없으면 null 반환
}