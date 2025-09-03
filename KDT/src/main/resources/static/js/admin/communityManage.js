// --- 전역 변수들 (페이지네이션 및 검색 상태 관리) ---
let currentPage = 0; // 0-based 인덱스
let totalPages = 1;  // 총 페이지 수 (기본 1)
let currentSearchQuery = ""; // 현재 검색어
let cIdWorld = '';

// --- onSearch 함수 (메인 데이터 로딩 함수) ---
function onSearch(query, page = 0, size = 5) {
    currentSearchQuery = query.trim();
    currentPage = page; // 페이지 인덱스 갱신

    const initialList = document.getElementById("initialCommunityList");
    const searchList = document.getElementById("searchResultList");
    const spinner = document.getElementById("loadingSpinner");
    const paginationBox = document.getElementById("paginationBox"); // 페이지네이션 박스

    // 검색어 없으면 기존 리스트 보여주고 첫 페이지 로드
    if (!currentSearchQuery) {
        initialList.style.display = "block";
        searchList.style.display = "none";
        // 기본 목록의 데이터를 AJAX로 가져오기 (초기 로드 포함)
        spinner.classList.remove("hidden");
        fetch(`/api/manage/findCommunity?query=&page=${currentPage}&size=${size}`)
            .then(res => res.json())
            .then(data => {
                // 이 API가 전체 목록 데이터를 줘야 합니다.
                renderList(initialList, data.content); // initialList에 렌더링
                totalPages = data.totalPages;
                currentPage = data.number; // 0-based 그대로 유지
                updatePaginationUI(); // 페이지네이션 UI 갱신
            })
            .catch(err => {
                console.error("기본 목록 로드 중 오류:", err);
                alert("기본 목록을 불러오는 데 실패했습니다. 잠시 후 다시 시도해 주세요.");
            })
            .finally(() => {
                spinner.classList.add("hidden");
                // totalPages가 0 이하이면 페이지네이션 박스 숨김
                if (totalPages <= 0) {
                    paginationBox.style.display = "none";
                } else {
                    paginationBox.style.display = "block";
                }
            });
        return; // 검색어가 없으면 여기서 함수 종료
    }

    // 검색어 있을 때 AJAX 요청
    spinner.classList.remove("hidden"); // 스피너 시작
    fetch(`/api/manage/findCommunity?query=${encodeURIComponent(currentSearchQuery)}&page=${currentPage}&size=${size}`)
        .then(res => res.json())
        .then(data => {
            // 서버에서 받은 페이지 정보 세팅
            totalPages = data.totalPages;
            currentPage = data.number; // 0-based 인덱스

            // 리스트 렌더링
            initialList.style.display = "none";
            searchList.style.display = "block";
            renderList(searchList, data.content);

            updatePaginationUI(); // 페이지네이션 UI 갱신
        })
        .catch(err => {
            console.error("검색 결과 로드 중 오류:", err);
            alert("검색 결과를 불러오는 데 실패했습니다. 잠시 후 다시 시도해 주세요.");
        })
        .finally(() => {
            spinner.classList.add("hidden"); // 스피너 종료
            // totalPages가 0 이하이면 페이지네이션 박스 숨김
            if (totalPages <= 0) {
                paginationBox.style.display = "none";
            } else {
                paginationBox.style.display = "block";
            }
        });
}

// 리스트 렌더링을 위한 헬퍼 함수
function renderList(targetElement, content) {
    targetElement.innerHTML = ""; // 기존 내용 초기화

    if (!content || content.length === 0) {
        targetElement.innerHTML = `<div class="text-center text-gray-500 py-10">결과가 없습니다.</div>`;
        return;
    }

    content.forEach(c => {
        const item = document.createElement("div");
        item.className = "bg-white rounded-2xl border border-gray-200 px-4 py-3 flex flex-col gap-3";

        const blockedHtml = !c.blocked
            ? `<i data-lucide="alert-circle" class="w-4 h-4"></i>차단`
            : "차단해제";

        item.innerHTML = `
            <div class="flex justify-between items-center">
              <a href="/community/list/${c.appid}" class="text-sm font-semibold text-gray-900 truncate max-w-[70%] flex items-center gap-1">
                <span class="ml-1 truncate">${c.name} - </span>
                <span class="ml-1 truncate">${c.gameName}</span>
              </a>
              <span class="text-[11px] text-gray-400 whitespace-nowrap">${formatDateAdmin(c.regDate)}</span>
            </div>
            <div class="flex justify-between items-center">
              <a onclick="dismissal(${c.cid}, '${c.managerName}')"
              class="inline-flex items-center gap-1 text-xs px-2 py-1 rounded-full bg-purple-100 text-black-600 font-medium">
                매니저 - ${c.managerName}
              </a>
            <a onclick="blockCommunity(${c.cid}, '${c.name}', ${c.blocked})" 
               class="inline-flex items-center gap-1 text-xs px-2 py-1 rounded-full bg-red-100 text-red-600 font-medium">
               ${blockedHtml}
            </a>
            </div>`;
        targetElement.appendChild(item);
    });
    // Lucide Icons 리프레시 (필요하다면)
    if (typeof lucide !== 'undefined') {
        lucide.createIcons();
    }
}

//커뮤니티 차단
function blockCommunity(cId, communityName, isBlocked) {

    cIdWorld = cId;
    const action = isBlocked ? "차단해제" : "차단";

    if (!confirm(`${communityName} 커뮤니티를 ${action} 하시겠습니까?`)) {
        return;
    }

    console.log(`커뮤니티 ID ${communityName} ${action} 요청 시작...`);

    const url = `/api/manage/block/${cId}/${isBlocked}`;

    fetch(`${url}`)
        .then(response => {
            if (!response.ok) {
                // 서버에서 에러 메시지를 JSON 형태로 보내줄 경우를 대비
                return response.json().then(errorData => {
                    throw new Error(errorData.message || `서버 오류 발생: ${response.status}`);
                });
            }
            // 응답 본문이 없을 수 있으므로 (예: 204 No Content), JSON 파싱 전에 체크
            const contentType = response.headers.get("content-type");
            if (contentType && contentType.indexOf("application/json") !== -1) {
                return response.json(); // 응답이 JSON이면 파싱
            } else {
                return response.text(); // JSON이 아니면 텍스트로 읽음
            }
        })
        .then(data => {
            console.log(`커뮤니티 ID ${communityName} ${action} 성공!`, data);
            alert(`커뮤니티 ID ${communityName}가 성공적으로 ${action} 되었습니다.`);
            location.reload();
        })
        .catch(error => {
            // 4. 에러 처리
            console.error(`커뮤니티 ID ${communityName} ${action} 중 오류 발생:`, error);
            alert(`커뮤니티 ${action} 에 실패했습니다: ${error.message}`);
        });
}

//매니저 해임
function dismissal(cId, managerName) {
    cIdWorld = cId;

    if (!confirm(`정말로 매니저 ${managerName}를 해임하시겠습니까?\n\n이 작업은 되돌릴 수 없습니다.`)) {
        console.log(`매니저 ${managerName} 해임이 취소되었습니다.`);
        return;
    }

    const sub = `/api/manage/subManager/${cId}`;

    fetch(`${sub}`)
        .then(res => res.json())
        .then(data => {
            subManagers = data; // [{uId: 101, name: "홍길동"}, {uId: 102, name: "김철수"}]

            if (!subManagers || subManagers.length === 0) {
                showToast('부매니저가 없습니다. 해임을 취소합니다.', null, { type: 'error', timeout: 5000 });
                return;
            }

            // 2. 모달에 리스트 렌더링
            const listDiv = document.getElementById("subManagerList");
            listDiv.innerHTML = "";
            subManagers.forEach(m => {
                listDiv.innerHTML += `
                  <label class="flex items-center gap-2">
                    <input type="radio" name="subManager" value="${m.userId}">
                    <span>(ID: ${m.userId})</span>
                  </label>`;
            });

            // 3. 모달 열기
            document.getElementById("subManagerModal").classList.remove("hidden");
        })
        .catch(err => {
            console.error("부매니저 목록 불러오기 실패:", err);
            showToast('부매니저 목록을 불러올 수 없습니다.', null, { type: 'error', timeout: 5000 });
        });
}

function closeModal() {
    document.getElementById("subManagerModal").classList.add("hidden");
}

function confirmPromotion() {
    const selected = document.querySelector('input[name="subManager"]:checked');
    if (!selected) {
        alert("승격시킬 부매니저를 선택하세요.");
        return;
    }

    const newManagerId = selected.value;

    if (!confirm(`정말로 기존 매니저 ${cIdWorld}를 해임하고, ${newManagerId}를 새 매니저로 승격하시겠습니까?`)) {
        return;
    }

    // 1. 매니저 해임 + 새 매니저 승격 API 호출
    fetch(`/api/manage/dismissal/${cIdWorld}/${encodeURIComponent(newManagerId)}`)
        .then(res => {
            if (!res.ok) throw new Error("서버 오류");
            return res.text();
        })
        .then(msg => {
            showToast(msg, null, {type: 'success', timeout:5000});
            closeModal();
        })
        .catch(err => {
            console.error(err);
            showToast('처리에 실패했습니다.', null, { type: 'error', timeout: 5000 });
        });
}


// --- 페이지네이션 UI 생성 함수 ---
function createPaginationButtons(total, current) { // total: totalPages, current: currentPage (0-based)
    const paginationContainer = document.getElementById("pagination");
    paginationContainer.innerHTML = ""; // 기존 버튼 제거

    // 페이지 번호 버튼 생성 헬퍼 함수 (0-based targetPage 인자 사용)
    const createBtn = (text, targetPageIdx, isActive = false) => {
        const btn = document.createElement("button");
        btn.textContent = text;
        // 현재 페이지는 1-based로 표시, 클릭 이벤트는 0-based로 전달
        btn.className = `truncate w-8 h-8 page-btn${isActive ? " active bg-[#123458] text-white rounded-full font-semibold" : " text-gray-800"}`;
        btn.title = `${targetPageIdx + 1}페이지로 이동`; // 툴팁은 1-based
        btn.onclick = () => {
            goToPage(targetPageIdx); // 0-based 페이지 인덱스 전달
        };
        return btn;
    };

    // maxVisiblePages: 중앙에 표시될 페이지 버튼 수
    const maxVisiblePages = (total <= 5) ? total : 5; // 전체 페이지가 5개 이하면 전부, 아니면 5개만
    let startPage = Math.max(0, current - Math.floor(maxVisiblePages / 2)); // 0-based 시작 인덱스
    let endPage = Math.min(total - 1, startPage + maxVisiblePages - 1); // 0-based 끝 인덱스

    // 범위 조정 (끝 페이지가 총 페이지에 붙어 있을 때)
    if (endPage - startPage + 1 < maxVisiblePages) {
        startPage = Math.max(0, endPage - maxVisiblePages + 1);
    }
    // 범위 조정 (시작 페이지가 0에 붙어 있을 때)
    if (startPage === 0) {
        endPage = Math.min(total - 1, maxVisiblePages - 1);
    }

    // 첫 페이지 항상 출력
    if (startPage > 0) { // 0 페이지가 아니라면 (1페이지 버튼 필요)
        paginationContainer.appendChild(createBtn(1, 0, current === 0)); // 1페이지 버튼, targetPageIdx는 0
        if (startPage > 1) { // 2페이지 이상 떨어져 있다면 ... 표시
            const dots = document.createElement("button");
            dots.className = "dots w-8 h-8 disabled:cursor-not-allowed text-gray-800";
            dots.textContent = "···";
            dots.disabled = true;
            paginationContainer.appendChild(dots);
        }
    }

    // 중심 페이지 출력 (1-based 텍스트, 0-based 인덱스)
    for (let i = startPage; i <= endPage; i++) {
        paginationContainer.appendChild(createBtn(i + 1, i, i === current));
    }

    // 마지막 페이지 항상 출력
    if (endPage < total - 1) { // 마지막 페이지가 전체 페이지의 바로 전 페이지가 아니라면
        if (endPage < total - 2) { // 2페이지 이상 떨어져 있다면 ... 표시
            const dots = document.createElement("button");
            dots.className = "dots w-8 h-8 disabled:cursor-not-allowed text-gray-800";
            dots.textContent = "···";
            dots.disabled = true;
            paginationContainer.appendChild(dots);
        }
        paginationContainer.appendChild(createBtn(total, total - 1, current === total - 1)); // 마지막 페이지 버튼, targetPageIdx는 total-1
    }
}


// --- 페이지네이션 UI 상태 갱신 함수 ---
function updatePaginationUI() {
    createPaginationButtons(totalPages, currentPage); // 버튼 재생성

    const prevBtn = document.getElementById("prevBtn");
    const nextBtn = document.getElementById("nextBtn");
    const gotoInput = document.getElementById("gotoInput");
    const totalPagesDisplay = document.getElementById("totalPagesDisplay");

    const isFirstPage = currentPage === 0; // 0-based
    const isLastPage = currentPage === totalPages - 1 || totalPages === 0; // 0-based, 또는 총 페이지가 0일 경우

    // prev 버튼 상태
    prevBtn.disabled = isFirstPage;
    prevBtn.classList.toggle("disabled:text-gray-300", isFirstPage);
    prevBtn.onclick = () => {
        if (!isFirstPage) goToPage(currentPage - 1);
    };

    // next 버튼 상태
    nextBtn.disabled = isLastPage;
    nextBtn.classList.toggle("disabled:text-gray-300", isLastPage);
    nextBtn.onclick = () => {
        if (!isLastPage) goToPage(currentPage + 1);
    };

    // 현재 페이지 값 입력창 반영 (1-based)
    gotoInput.value = currentPage + 1;
    // 총 페이지 수 표시
    totalPagesDisplay.textContent = totalPages;

    // Inputmask 설정 (totalPagest가 갱신될 때마다 max값 갱신)
    Inputmask({
        alias: "integer",
        allowMinus: false,
        min: 1,
        max: totalPages > 0 ? totalPages : 1, // 총 페이지가 0일 경우 최소 1로 설정
        rightAlign: false,
        placeholder: ""
    }).mask("#gotoInput");

    // 이동 버튼 클릭 이벤트 설정
    const goBtn = document.getElementById("goBtn");
    goBtn.onclick = () => {
        const value = parseInt(gotoInput.value);
        if (!isNaN(value) && value >= 1 && value <= totalPages) {
            goToPage(value - 1); // 0-based
        } else {
            showToast("1 ~ " + totalPages + " 사이 정수를 입력해 주세요", null, { type: 'warning', timeout: 5000 });
        }
    };
    // Lucide Icons 리프레시 (초기에만, 또는 필요할 때)
    if (typeof lucide !== 'undefined') {
        lucide.createIcons();
    }
}


// --- 페이지 이동 로직 (모든 페이지 이동은 이 함수를 통해) ---
function goToPage(targetPage) { // targetPage는 항상 0-based 인덱스
    // 검색 중이면 현재 검색 쿼리로 해당 페이지 검색
    // 검색 중이 아니면 (currentSearchQuery가 비어있으면) 기본 목록의 해당 페이지 로드
    onSearch(currentSearchQuery, targetPage);
}


// --- 유틸리티 함수 ---
function formatDateAdmin(dateOrObj) {
    if (!dateOrObj) return "";
    if (typeof dateOrObj === "string") {
        const d = new Date(dateOrObj);
        if (isNaN(d)) return dateOrObj;
        return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`;
    }
    if (typeof dateOrObj === "object" && dateOrObj.year) {
        return `${dateOrObj.year}.${String(dateOrObj.month).padStart(2, '0')}.${String(dateOrObj.day).padStart(2, '0')}`;
    }
    return "";
}

// --- 초기 로드 및 이벤트 리스너 설정 ---
document.addEventListener("DOMContentLoaded", () => {
    // Inputmask 라이브러리 로드 확인 (외부 스크립트로 로드되어야 함)
    if (typeof Inputmask === 'undefined') {
        console.error("Inputmask 라이브러리가 로드되지 않았습니다.");
        // 라이브러리가 없을 경우 폴백 처리 또는 에러 메시지
        document.getElementById("gotoInput").type = "number"; // 기본 HTML input 타입 변경
        document.getElementById("gotoInput").min = 1;
    }

    // 초기 로드시 첫 페이지의 기본 목록을 불러옴 (currentSearchQuery는 "" 일 것임)
    onSearch("", 0); // 쿼리 없이 0페이지 (첫 페이지) 로드

    // 검색 인풋창 이벤트 리스너 (기존과 동일)
    const searchInput = document.getElementById('search-input'); // 검색 인풋창 ID 확인
    if (searchInput) {
        searchInput.addEventListener('input', debounce(() => {
            onSearch(searchInput.value, 0); // 검색어가 변경되면 0페이지부터 다시 검색
        }, 300));
    }
});

// 디바운스 함수 (검색 인풋 시 불필요한 호출 방지)
function debounce(func, delay) {
    let timeout;
    return function (...args) {
        const context = this;
        clearTimeout(timeout);
        timeout = setTimeout(() => func.apply(context, args), delay);
    };
}