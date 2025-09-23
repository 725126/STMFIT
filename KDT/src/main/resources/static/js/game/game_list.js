// 무한 스크롤 처리
let currentPage = 1;
let isLoading = false;
let hasNextPage = true;
let selectedTag = [];
let dCheck = false;
let cCheck = false;
let kCheck = false;
let checkedPoint = '';

// 드롭다운 필터 상태
const selectedValues = {
    sort: '최신',
    status: '전체',
    price: '전체',
    keyword: ''
};

function openBottomSheet(type) {
    closeAllSheets();
    document.getElementById("overlay").classList.remove("hidden");
    document.getElementById(`sheet-${type}`).classList.remove("hidden");

    document.querySelectorAll(`#sheet-${type} .sheet-option`).forEach(el => {
        el.classList.toggle('selected', el.textContent.trim() === selectedValues[type]);
    });
}

function closeAllSheets() {
    document.getElementById("overlay").classList.add("hidden");
    ['sort', 'status', 'price'].forEach(id => {
        document.getElementById(`sheet-${id}`).classList.add("hidden");
    });
}

function restAllSheets() {
    // 무한 스크롤 처리
    currentPage = 1;
    isLoading = false;
    hasNextPage = true;
    selectedTag = [];
    dCheck = false;
    cCheck = false;
    kCheck = false;

// 드롭다운 필터 상태
    selectedValues['sort'] = '최신';
    selectedValues['status'] = '전체';
    selectedValues['price'] = '전체';
    selectedValues['keyword'] = '';
    sessionStorage.setItem('selectedValues', JSON.stringify(selectedValues));
    selectOption('sort', selectedValues['sort']);
    selectOption('status', selectedValues['status']);
    selectOption('price', selectedValues['price']);

    document.getElementById('discountCheck').checked = false;
    document.getElementById('communityCheck').checked = false;
    document.getElementById('koreanSupportCheck').checked = false;

    fetchGames(1, selectedTag.tag);
}

function selectOption(type, value) {
    // (1) 변경 전의 현재 필터 값과 UI 텍스트를 저장
    const previousValue = selectedValues[type];
    const previousSelectedText = document.querySelector(`#btn-${type} .selected-text`).textContent;

    // (2) 필터 값을 업데이트하고 sessionStorage에 저장
    selectedValues[type] = value;
    sessionStorage.setItem('selectedValues', JSON.stringify(selectedValues));
    document.querySelector(`#btn-${type} .selected-text`).textContent = value; // UI 텍스트 업데이트

    // (3) 필터 상태를 이전으로 되돌릴 콜백 함수 정의
    const revertCallback = () => {
        selectedValues[type] = previousValue; // 필터 값 되돌리기
        sessionStorage.setItem('selectedValues', JSON.stringify(selectedValues)); // sessionStorage 업데이트
        document.querySelector(`#btn-${type} .selected-text`).textContent = previousSelectedText; // UI 텍스트 되돌리기
        // 시트가 다시 열리면 openBottomSheet에서 'selected' 클래스를 올바르게 설정해줄 것이므로, 여기서 추가 UI 조작은 필요 없음
        alert('해당 필터에 적합한 게임이 없습니다.')
        console.log(`${type} 필터가 이전 상태로 되돌려졌습니다:`, previousValue);
    };

    // (4) 'status'와 'discountCheck' 충돌 예외 처리
    if (type === 'status' && value === '출시예정' && document.getElementById('discountCheck').checked) {
        alert('할인 필터를 사용 중일 때는 출시 예정 게임을 볼 수 없습니다.');
        revertCallback(); // 경고 후 바로 이전 상태로 되돌림
        closeAllSheets(); // 시트 닫기
        return; // 함수 실행 중단
    }

    // (5) 'price' 필터의 '직접 입력' 옵션 처리
    if (type === 'price' && value === '직접 입력') {
        document.getElementById('price-custom-input').classList.remove('hidden'); // 커스텀 입력 필드 보이기
        openBottomSheet(type);
        return; // fetchGames는 applyCustomPrice에서 호출되므로 여기서 중단
    }

    // (6) 'price' 필터가 '직접 입력'이 아닐 경우 커스텀 입력 필드 숨기기
    if (type === 'price') {
        document.getElementById('price-custom-input').classList.add('hidden');
    }

    closeAllSheets(); // 모든 시트 닫기
    currentPage = 1; // 필터 변경 시 페이지 초기화
    hasNextPage = true;
    fetchGames(currentPage, selectedTag.tag, revertCallback); // (7) 콜백 함수 전달
}


function applyCustomPrice() {
    const min = document.getElementById('min-price').value;
    const max = document.getElementById('max-price').value;

    // (1) 변경 전의 현재 가격 필터 값과 UI 텍스트를 저장
    const previousPriceValue = selectedValues['price'];
    const previousPriceText = document.querySelector(`#btn-price .selected-text`).textContent;

    if (!min || !max || parseInt(min) > parseInt(max)) {
        alert('올바른 금액 범위를 입력하세요.');
        // 이 경우 selectedValues['price']가 업데이트되지 않았으므로 revertCallback 호출 불필요
        return;
    }

    const formatted = `${Number(min).toLocaleString()}원 ~ ${Number(max).toLocaleString()}원`;
    selectedValues['price'] = formatted; // 필터 값 업데이트
    sessionStorage.setItem('selectedValues', JSON.stringify(selectedValues)); // sessionStorage 업데이트
    document.querySelector(`#btn-price .selected-text`).textContent = formatted; // UI 텍스트 업데이트

    // (2) 필터 상태를 이전으로 되돌릴 콜백 함수 정의
    const revertCallback = () => {
        selectedValues['price'] = previousPriceValue; // 가격 필터 값 되돌리기
        sessionStorage.setItem('selectedValues', JSON.stringify(selectedValues)); // sessionStorage 업데이트
        document.querySelector(`#btn-price .selected-text`).textContent = previousPriceText; // UI 텍스트 되돌리기

        // 이전 가격이 '직접 입력'이었다면 커스텀 입력 필드를 다시 보여줘야 함
        // (예: '10,000원 ~ 20,000원' 같은 형식으로 시작하는 경우)
        if (previousPriceValue.includes('원 ~ ') || previousPriceValue.includes('원 이상') || previousPriceValue.includes('원 이하') || previousPriceValue === '직접 입력') {
            document.getElementById('price-custom-input').classList.remove('hidden');
        } else {
            document.getElementById('price-custom-input').classList.add('hidden');
        }
        console.log("가격 필터가 이전 상태로 되돌려졌습니다:", previousPriceValue);
    };

    document.getElementById('price-custom-input').classList.add('hidden'); // 커스텀 입력 필드 숨기기
    closeAllSheets(); // 모든 시트 닫기
    currentPage = 1; // 필터 변경 시 페이지 초기화
    hasNextPage = true;
    fetchGames(currentPage, selectedTag.tag, revertCallback); // (3) 콜백 함수 전달
}


// 장르 버튼 클릭
document.querySelectorAll(".genre-btn").forEach(btn => {
    btn.addEventListener("click", () => {
        const genre = btn.textContent.trim();

        selectedTag.tag = genre;
        sessionStorage.setItem('selectedTag', genre);

        // UI 업데이트: 모든 버튼에서 selected 클래스 제거 후 선택된 버튼만 추가
        document.querySelectorAll(".genre-btn").forEach(b => {
            b.classList.toggle('selected', b.textContent.trim() === selectedTag.tag);
        });

        // 페이지 초기화
        sessionStorage.removeItem('scrollPos');
        sessionStorage.removeItem('currentPage');
        currentPage = 1;
        hasNextPage = true;

        fetchGames(1, selectedTag.tag);
    });
});

// 할인 체크 확인
document.getElementById('discountCheck').addEventListener('change', async () => {
    dCheck = document.getElementById('discountCheck').checked;
    checkedPoint = 'dCheck';
    sessionStorage.setItem('discountCheck', dCheck);
    const status = selectedValues.status;

    // 출시예정 + 할인 조합이면 막기
    if (status === '출시예정' && document.getElementById('discountCheck').checked) {
        alert('출시 예정 게임에는 할인 필터를 적용할 수 없습니다.');
        document.getElementById('discountCheck').checked = false;
        return;
    }

    sessionStorage.removeItem('scrollPos');
    sessionStorage.removeItem('currentPage');
    currentPage = 1;
    hasNextPage = true;

    await fetchGames(1, selectedTag.tag);
});

// 커뮤니티 체크 확인
document.getElementById('communityCheck').addEventListener('change', async () => {
    cCheck = document.getElementById('communityCheck').checked;
    checkedPoint = 'cCheck';
    sessionStorage.setItem('communityCheck', cCheck);

    sessionStorage.removeItem('scrollPos');
    sessionStorage.removeItem('currentPage');
    currentPage = 1;
    hasNextPage = true;
    await fetchGames(1, selectedTag.tag);
});

// 한국어지원 체크 확인
document.getElementById('koreanSupportCheck').addEventListener('change', async () => {
    kCheck = document.getElementById('koreanSupportCheck').checked;
    checkedPoint = 'kCheck';
    sessionStorage.setItem('koreanSupportCheck', kCheck);

    sessionStorage.removeItem('scrollPos');
    sessionStorage.removeItem('currentPage');
    currentPage = 1;
    hasNextPage = true;
    console.log(selectedTag.tag);
    await fetchGames(1, selectedTag.tag);
});


// 게임 리스트 가져오기1
async function fetchGames(page, genre = selectedTag.tag, revertFilterCallback = null) {
    if (isLoading) return; // 이미 로딩 중이면 중복 호출 방지
    isLoading = true;

    const data = {
        page: page,
        size: 15,
        sort: selectedValues.sort,
        status: selectedValues.status,
        price: selectedValues.price,
        keyword: selectedValues.keyword,
        tags: genre ? [genre] : undefined,
        discount: dCheck,
        communityCheck: cCheck,
        koreanSupport: kCheck,
        // 필요한 추가 필드가 있으면 여기에 추가
    };

    const params = new URLSearchParams();

    for (const [key, value] of Object.entries(data)) {
        if (value !== undefined && value !== null && value !== '') {
            // tags는 배열이므로 처리
            if (Array.isArray(value)) {
                value.forEach(v => params.append(key, v));
            } else {
                params.append(key, value);
            }
        }
    }

    const url = '/game/list/data?' + params.toString();

    try {
        const res = await fetch(url);
        const resClone = res.clone();

        if (!res.ok) {
            const errorText = await resClone.text();
            console.error("서버 오류 응답:", errorText);
            alert('게임 검색 중 서버 오류가 발생했습니다. 다시 시도해주세요.');
            if (revertFilterCallback) revertFilterCallback();
            hasNextPage = false;
            return;
        }

        let dataResponse;
        try {
            dataResponse = await res.json();
        } catch (e) {
            const raw = await resClone.text();
            console.error("JSON 파싱 실패. 원문:", raw);
            alert('게임 데이터를 처리하는 중 오류가 발생했습니다. 다시 시도해주세요.');
            if (revertFilterCallback) revertFilterCallback();
            hasNextPage = false;
            return;
        }

        console.log("받은 게임 개수:", dataResponse.dtoList?.length);

        // dtoList가 없거나 배열이 비었을 때
        if (!Array.isArray(dataResponse.dtoList) || dataResponse.dtoList.length === 0) {
            // 키워드 검색 중일 때만 알림
            if (selectedValues['keyword'] !== '') {
                alert('검색어에 해당하는 게임이 없습니다.');
            }

            // 체크박스 필터 적용 후 아무것도 안 나올 때 → 체크 해제
            if (checkedPoint !== '') {
                switch (checkedPoint) {
                    case 'dCheck':
                        document.getElementById('discountCheck').checked = false;
                        dCheck = false;
                        break;
                    case 'cCheck':
                        document.getElementById('communityCheck').checked = false;
                        cCheck = false;
                        break;
                    case 'kCheck':
                        document.getElementById('koreanSupportCheck').checked = false;
                        kCheck = false;
                        break;
                }
                checkedPoint = '';
                fetchGames(1, selectedTag.tag);
            }

            console.warn("게임 데이터 없음:", dataResponse);
            if (revertFilterCallback) revertFilterCallback();
            hasNextPage = false;
            return;
        }

        // 다음 페이지 여부 판단
        hasNextPage = dataResponse.dtoList.length >= data.size;

        // 카드 리스트 컨테이너
        const cardList = document.getElementById('cardList');
        if (!cardList) {
            console.warn("#cardList 요소를 찾을 수 없습니다.");
            return;
        }

        // 첫 페이지일 경우 리스트 초기화
        if (page === 1) {
            cardList.innerHTML = '';
        }

        // 카드 렌더링
        dataResponse.dtoList.forEach(game => {
            const {
                appid,
                name,
                thumbnailUrl,
                gameUrl,
                modDate,
                price,
                discount,
                originalPrice,
                releaseDate
            } = game;

            function checkReleaseStatus(dateString, originalPriceValue, currentPriceValue) {
                const releaseDateObj = new Date(dateString);
                if (isNaN(releaseDateObj.getTime())) {
                    return '출시예정';
                }
                const today = new Date();
                today.setHours(0, 0, 0, 0);
                releaseDateObj.setHours(0, 0, 0, 0);

                if (releaseDateObj > today) {
                    return '출시예정';
                }
                return originalPriceValue === '0' ? '무료' : '₩ ' + currentPriceValue;
            }

            const cardDiv = document.createElement('div');
            cardDiv.className = 'cardListInner bg-white rounded-lg shadow cursor-pointer overflow-hidden';

            cardDiv.innerHTML = `
                <div class="aspect-[4/3] w-full bg-gray-100 relative">
                    <button type="button"
                        class="absolute top-1 left-1 bg-[#123458] bg-opacity-80 text-white text-[0.7rem] px-1.5 py-0.5 rounded-full z-10 flex items-center gap-1 hover:bg-opacity-80 transition"
                        data-id="${appid}"
                       onclick="sessionStorage.setItem('scrollPos', window.scrollY); sessionStorage.setItem('currentPage', currentPage); location.href='/steam/update/game?gameid=${appid}&returnUrl=' + window.location.pathname;">
                        <i class="bi bi-arrow-clockwise"></i>
                        <span>${dateDiffFromNowSelf(modDate)}일전</span>
                    </button>

                    <div class="absolute bottom-1 right-1 text-white text-[10px] font-bold z-10 flex flex-col items-end shadow space-y-0.5">
                        ${(discount !== '0' && discount !== '')
                ? `<div class="bg-red-800 bg-opacity-40 px-1.5 py-0.5 rounded line-through text-[9px] text-gray-300">₩ ${originalPrice}</div>`
                : ''}
                        <div class="bg-red-800 bg-opacity-70 px-1.5 py-0.5 rounded text-[10px]">
                            ${checkReleaseStatus(releaseDate, originalPrice, price)}
                        </div>
                    </div>

                    <img src="${thumbnailUrl}" alt="${name}" 
                        data-name="${name}" data-url="${gameUrl}" data-appid="${appid}"
                        onclick="openGameModal(this.dataset.name, this.dataset.url, this.dataset.appid)" 
                        onerror="this.onerror=null; this.src='${defaultThumbnail}'" 
                        class="w-full h-full object-cover cursor-pointer"/>
                </div>
                <div class="px-2 py-1 space-y-0.5">
                    <div class="text-[12px] font-semibold text-gray-800 truncate">${name}</div>
                     <div class="text-[10px] text-gray-500 flex items-center gap-1">
                        <i data-lucide="calendar" class="w-2.5 h-2.5"></i>
                        <span>${formatDateSelf(releaseDate, 'yyyy-MM-dd')}</span>
                    </div>
                </div>
            `;

            if (window.lucide?.createIcons) {
                lucide.createIcons();
            }

            cardList.appendChild(cardDiv);
        });

        // 선택된 게임 hidden input 추가
        const modalForm = document.querySelector('#ModifyModal form');
        if (modalForm) {
            modalForm.querySelectorAll('input.dynamic-hidden').forEach(input => input.remove());
            dataResponse.dtoList.forEach(game => {
                const input = document.createElement('input');
                input.type = 'hidden';
                input.name = 'selectedGames';
                input.value = game.appid;
                input.classList.add('dynamic-hidden');
                modalForm.appendChild(input);
            });
        }
    } catch (err) {
        console.error("fetchGames 처리 중 오류:", err);
        if (revertFilterCallback) revertFilterCallback();
    } finally {
        isLoading = false; // 요청 끝났으니 해제
    }
}

//무한스크롤 전용 자동 앵커
window.addEventListener('load', async () => {

    // --- 장르 복원 및 이벤트 리스너 등록 (기존 코드 수정) ---
    const storedTag = sessionStorage.getItem('selectedTag');
    if (storedTag) {
        selectedTag.tag = storedTag;

        // UI 업데이트 및 이벤트 리스너 등록
        document.querySelectorAll(".genre-btn").forEach(btn => {
            const isSelected = btn.textContent.trim() === storedTag;
            btn.classList.toggle('selected', isSelected);

            // 장르 버튼 클릭 이벤트 리스너
            btn.addEventListener('click', function() {
                const previousSelectedTag = selectedTag.tag; // 변경 전 상태 저장

                // UI 업데이트 (선택된 태그에만 'selected' 클래스 추가)
                document.querySelectorAll(".genre-btn").forEach(b => {
                    b.classList.remove('selected');
                });
                if (selectedTag.tag) {
                    this.classList.add('selected');
                }

                const revertCallback = () => {
                    selectedTag.tag = previousSelectedTag; // 전역 변수 되돌리기
                    // UI도 이전 상태로 되돌리기
                    document.querySelectorAll(".genre-btn").forEach(b => {
                        b.classList.remove('selected');
                        if (b.textContent.trim() === previousSelectedTag) {
                            b.classList.add('selected');
                        }
                    });
                    console.log("장르 필터가 이전 상태로 되돌려졌습니다:", selectedTag.tag);
                };
                currentPage = 1; // 필터 변경 시 페이지 초기화
                hasNextPage = true;
                fetchGames(currentPage, selectedTag.tag, revertCallback);
            });
        });
    } else { // 페이지 로드 시 저장된 태그가 없을 경우, 모든 장르 버튼에 이벤트 리스너 등록
        document.querySelectorAll(".genre-btn").forEach(btn => {
            btn.addEventListener('click', function() {
                const previousSelectedTag = selectedTag.tag; // 변경 전 상태 저장
                const newTag = this.textContent.trim();

                if (selectedTag.tag === newTag) {
                    selectedTag.tag = null;
                } else {
                    selectedTag.tag = newTag;
                }

                document.querySelectorAll(".genre-btn").forEach(b => {
                    b.classList.remove('selected');
                });
                if (selectedTag.tag) {
                    this.classList.add('selected');
                }

                const revertCallback = () => {
                    selectedTag.tag = previousSelectedTag;
                    document.querySelectorAll(".genre-btn").forEach(b => {
                        b.classList.remove('selected');
                        if (b.textContent.trim() === previousSelectedTag) {
                            b.classList.add('selected');
                        }
                    });
                    console.log("장르 필터가 이전 상태로 되돌려졌습니다:", selectedTag.tag);
                };
                currentPage = 1;
                hasNextPage = true;
                fetchGames(currentPage, selectedTag.tag, revertCallback);
            });
        });
    }

    // --- 드롭다운 필터 상태 복원 및 UI 업데이트 ---
    const storedSelectedValues = sessionStorage.getItem('selectedValues');
    if (storedSelectedValues) {
        Object.assign(selectedValues, JSON.parse(storedSelectedValues)); // selectedValues 객체 업데이트

        // UI 업데이트: 각 드롭다운 버튼의 텍스트 설정
        // 해당 요소가 존재하는지 확인 후 업데이트
        const sortBtnText = document.querySelector('#btn-sort .selected-text');
        if (sortBtnText) sortBtnText.textContent = selectedValues.sort;

        const statusBtnText = document.querySelector('#btn-status .selected-text');
        if (statusBtnText) statusBtnText.textContent = selectedValues.status;

        const priceBtnText = document.querySelector('#btn-price .selected-text');
        if (priceBtnText) priceBtnText.textContent = selectedValues.price;

        const searchInput = document.getElementById('gameInput');
        console.log(selectedValues.keyword)
        if (searchInput && selectedValues.keyword) {
            searchInput.value = selectedValues.keyword;
        }

        // 만약 복원된 가격이 '직접 입력' 형식이었다면, 커스텀 입력 필드를 보여줘야 함
        if (selectedValues.price.includes('원 ~ ') || selectedValues.price.includes('원 이상') || selectedValues.price.includes('원 이하')) {
            const priceCustomInput = document.getElementById('price-custom-input');
            if (priceCustomInput) {
                priceCustomInput.classList.remove('hidden');
                // TODO: min-price, max-price input 필드에 값도 채워주려면 여기서 추가 로직 필요
                // (예: selectedValues.price를 파싱해서 min/max input에 넣어주는 로직)
            }
        }
    }

    // --- 무한스크롤 위치 및 페이지 복원 (기존 코드 유지) ---
    const scrollPos = sessionStorage.getItem('scrollPos');
    const savedPage = sessionStorage.getItem('currentPage');

    if (scrollPos && savedPage) {
        currentPage = parseInt(savedPage);
        // 복원된 필터 상태를 사용하여 fetchGames 호출
        for (let p = 1; p <= currentPage; p++) {
            await fetchGames(p, selectedTag.tag); // 이 호출은 복원된 selectedValues를 사용
        }
        window.scrollTo(0, parseInt(scrollPos));
        sessionStorage.removeItem('scrollPos');
        sessionStorage.removeItem('currentPage');
    } else {
        // 초기 로드 시 복원된 필터 상태를 반영하여 게임 로드
        fetchGames(1, selectedTag.tag); // 이 호출은 복원된 selectedValues를 사용
    }
});


window.addEventListener('scroll', () => {
    // 스크롤이 페이지 하단에 도달했는지 확인
    const {
        scrollTop,
        scrollHeight,
        clientHeight
    } = document.documentElement;

    // (1) 다음 페이지가 있는지, 그리고 로딩 중이 아닌지 확인
    // (로딩 중 상태를 관리하는 변수 isFetching 같은 것이 있다면 추가)
    if (scrollTop + clientHeight >= scrollHeight - 100 && hasNextPage && !isLoading) {
        currentPage++;
        fetchGames(currentPage, selectedTag.tag);
    }
});

function dateDiffFromNowSelf(dateStr) {
    if (!dateStr) return '-';

    const now = new Date();
    const target = new Date(dateStr);
    const diffTime = now - target;

    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24));
    return diffDays;
};

function formatDateSelf(dateStr, pattern) {
    const date = new Date(dateStr);
    if (isNaN(date)) return "";

    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0'); // 월은 0부터 시작
    const day = String(date.getDate()).padStart(2, '0');

    // 아주 간단한 포맷 치환
    return pattern
        .replace('yyyy', year)
        .replace('MM', month)
        .replace('dd', day);
}

// 게임등록창 버튼
function toggleRegister(show) {
    const registerBtn = document.getElementById('registerToggleBtn');
    const registerBox = document.getElementById('registerBox');

    if (show) {
        registerBtn.classList.add('invisible');
        registerBox.classList.remove('opacity-0', 'translate-y-4', 'invisible');
    } else {
        registerBtn.classList.remove('invisible');
        registerBox.classList.add('opacity-0', 'translate-y-4', 'invisible');
    }
}

// 검색창 버튼
function toggleSearch(show) {
    const searchBtn = document.getElementById('searchToggleBtn');
    const searchBox = document.getElementById('searchBox');

    if (show) {
        searchBtn.classList.add('invisible');
        searchBox.classList.remove('opacity-0', 'translate-y-4', 'invisible');
    } else {
        searchBtn.classList.remove('invisible');
        searchBox.classList.add('opacity-0', 'translate-y-4', 'invisible');
    }
}

async function submitGame() {
    const url = document.getElementById('gameUrlInput').value.trim();

    if (!url) {
        alert('url을 입력해주세요.');
        return;
    }

    const res = await fetch(`/api/games/register?url=${encodeURIComponent(url)}`);

    if(!res.ok){
        const errorData = await res.json();
        alert(errorData.name + "는 " + errorData.error);
        return;
    } else {
        alert('성공적으로 등록되었습니다.');
        toggleRegister(false);
    }
}

async function showSuggestions() {
    const input = document.getElementById("gameInput");

    const res = await fetch(`/api/games/findGames?query=${encodeURIComponent(input.value)}`);

    if (!res.ok) {
        const errorArray = await res.json();
        if (Array.isArray(errorArray) && errorArray[0]?.error) {
            alert(errorArray[0].error);
        } else {
            alert("알 수 없는 오류가 발생했습니다.");
        }
    } else {
        selectedValues['keyword'] = input.value;
        sessionStorage.setItem('selectedValues', JSON.stringify(selectedValues));
        await fetchGames(1, selectedTag.tag);
    }
}
