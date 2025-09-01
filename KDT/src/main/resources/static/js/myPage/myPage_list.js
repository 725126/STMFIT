let currentPage = 1;
let hasNextPage = true;
let currentTab = 'posts'; // 기본 탭

// 프로필 이미지 변경
function changeProfileImage(event) {
    const file = event.target.files[0];  // 선택한 파일 가져오기
    if (!file) return;

    const formData = new FormData();
    formData.append("profileImage", file);  // key: profileImage

    fetch("/api/myPage/uploadProfile", {
        method: "POST",
        body: formData
    })
        .then(res => res.json())
        .then(data => {
            // 서버에서 반환한 이미지 URL로 프로필 이미지 교체
            document.getElementById('profileImage').src = data.url;
        })
        .catch(err => {
            console.error("업로드 오류:", err);
            alert("이미지 업로드에 실패했습니다.");
        });
}

// 탭 스크립트
function showTab(tabId, clickedBtn) {
    const contents = document.querySelectorAll('.tab-content');
    const paginationUI = document.getElementById('pagination');
    contents.forEach(c => c.classList.add('hidden'));

    const target = document.getElementById(`tab-${tabId}`);
    if (target) {
        target.classList.remove('hidden');
    } else {
        console.error(`탭 id가 'tab-${tabId}' 로 존재하지 않습니다.`);
    }

    // 버튼 스타일 토글
    const tabBtns = document.querySelectorAll('#profileTabs button');
    tabBtns.forEach(btn => btn.addEventListener('click', () => {
        const name = btn.dataset.tab;
        tabBtns.forEach(b => {
            b.classList.remove('text-[#123458]','border-b-2','border-[#123458]', 'font-semibold');
            b.classList.add('text-gray-500'); });
        btn.classList.add('text-[#123458]','border-b-2','border-[#123458]', 'font-semibold');
        btn.classList.remove('text-gray-500');
        document.getElementById('tab-' + name).classList.remove('hidden');
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }));

    // buttons.forEach(btn => btn.classList.remove('border-black', 'font-semibold', 'text-black'));

    // if (clickedBtn) {
    //     clickedBtn.classList.add('border-black', 'font-semibold');
    //     clickedBtn.classList.remove('text-gray-500');
    // }

    if(tabId === "bookmarks"){
        paginationUI.classList.add('hidden');
        return;
    }

    paginationUI.classList.remove('hidden');

    // 새 탭 클릭 시 초기화
    currentTab = tabId;
    currentPage = 1;
    hasNextPage = true;
    console.log(`탭 id가 ${tabId}, ${currentTab}, ${currentPage}, ${hasNextPage}`);
    loadPage(1);
}

function openMyProfileModal(button) {
    const userJson = button.getAttribute('data-user');
    const userObj = JSON.parse(userJson);

    // 모달 제목 설정
    // userObj.uname은 없을 경우를 대비하여 기본값 설정
    // document.getElementById('myProfileModalTitle').innerHTML = `<span class="truncate block w-full"><i class="bi bi-person-fill pe-2"></i>${userObj.uname || '사용자 정보 수정'}</span>`;
    // 입력 필드에 데이터 채우기
    document.getElementById('modalUIdInput').value = userObj.uid || ''; // uid는 읽기 전용으로 가정
    document.getElementById('modalUNameInput').value = userObj.uname || '';
    // 모달 표시
    document.getElementById('myProfileModal').classList.remove('hidden');

    // (선택 사항) 폼 제출 이벤트 리스너 추가
    // 이 부분에서 AJAX 요청을 통해 사용자 정보를 서버로 전송할 수 있음
    const myProfileForm = document.getElementById('myProfileForm');
    myProfileForm.onsubmit = function(event) {
        event.preventDefault(); // 기본 폼 제출 방지

        const updatedUName = document.getElementById('modalUNameInput').value;
        const updatedBirthday = document.getElementById('modalBirthdayInput').value;
        const modalPhoneInput = document.getElementById('modalPhoneInput').value;

        let updateGender = null;
        const genderEl = document.querySelector('input[name="gender"]:checked');
        if (genderEl) {
            updateGender = genderEl.value; // value="male" 또는 value="female"
        }

        // 한글로 매핑
        if (updateGender === 'male') {
            updateGender = '남';
        } else if (updateGender === 'female') {
            updateGender = '여';
        }

        // let updateGender = null;
        // if (document.getElementById('genderMale').checked) {
        //     updateGender = '남';
        // } else if (document.getElementById('genderFemale').checked) {
        //     updateGender = '여';
        // }

        console.log('업데이트 요청 데이터:', {
            uid: userObj.uid,
            uname: updatedUName,
            birthday: updatedBirthday,
            uPhone: modalPhoneInput,
            gender: updateGender
        });
        alert('정보 수정 로직 (콘솔 확인)');
        document.getElementById('myProfileModal').classList.add('hidden'); // 테스트용으로 모달 닫기
    };
}

document.addEventListener('DOMContentLoaded', () => {
    const defaultBtn = document.querySelector('#profileTabs button');
    if (defaultBtn) {
        showTab('posts', defaultBtn);  // 또는 defaultBtn.dataset.tabId 등
    } else {
        console.warn('초기 탭 버튼을 찾을 수 없습니다.');
    }
});

function loadPage(pageNumber) {

    currentPage = pageNumber;
    const userManageUId = getUserManageUId();
    console.log("userManageUId:", userManageUId);

    const params = new URLSearchParams({
        uId: userManageUId,
        page: pageNumber,
        size: 5,
        myPageListType: currentTab,
    });

    fetch(`/api/myPage/list?${params.toString()}`)
        .then(res => {
            if (!res.ok) {
                console.log('응답 헤더:', res.headers);
                console.log('응답 상태:', res.status);
                console.log('응답 URL:', res.url);
                return res.text().then(text => {
                    throw new Error('서버 응답 오류: ' + text);
                });
            }
            return res.json();
        })
        .then(wrapperData => {
            console.log('응답 내용:', wrapperData);

            if (!wrapperData) {
                console.error("wrapperData가 비어 있습니다.");
                updatePagination(1, 0, 5);
                return;
            }

            let pageInfo;
            let listData = [];

            if (currentTab === 'comments') {
                pageInfo = wrapperData.pageResponseComment || { dtoList: [], total: 0, size: 5, page: 1, hasNext: false };
                listData = pageInfo.dtoList;
            } else if (currentTab === 'posts' || currentTab === 'likes') {
                pageInfo = wrapperData.pageResponse || { dtoList: [], total: 0, size: 5, page: 1, hasNext: false };
                listData = wrapperData.dataList || [];
            } else {
                console.error('알 수 없는 탭 타입:', currentTab);
                updatePagination(1, 0, 5); // 알 수 없는 타입일 경우 페이지네이션 초기화
                return;
            }

            const tabContentDiv = document.getElementById(`tab-${currentTab}`);
            if (!tabContentDiv) return;

            tabContentDiv.innerHTML = '';

            const totalCountDiv = document.createElement('div');
            totalCountDiv.className = 'flex justify-between items-center text-sm text-gray-500 py-2';
            totalCountDiv.innerHTML = `<span>총 <strong>${pageInfo.total}</strong>건</span>`;
            tabContentDiv.appendChild(totalCountDiv);

            if (listData.length === 0) {
                const noDataMessage = document.createElement('div');
                noDataMessage.className = 'text-center text-gray-500 py-10';
                noDataMessage.textContent = '아직 작성된 내용이 없습니다.';
                tabContentDiv.appendChild(noDataMessage);
            } else {
                listData.forEach(item => {
                    console.log(item);
                    const itemEl = createItemElement(item, currentTab);
                    tabContentDiv.appendChild(itemEl);
                });
            }
            hasNextPage = pageInfo.hasNext;
            updatePagination(pageInfo.page, pageInfo.total, pageInfo.size);

        })
        .catch(err => console.error('페이지 로딩 오류 (fetch 자체 오류):', err));
}

document.getElementById('pagination').addEventListener('click', (e) => {
    const target = e.target;

    if (target.matches('#prevPageBtn')) {
        if (currentPage > 1) {
            loadPage(currentPage - 1); // 전역 변수 currentPage를 기준으로 다음 페이지 로드
        }
    }

    if (target.matches('#nextPageBtn')) {
        if (!hasNextPage) return; // 다음 페이지가 없으면 리턴

        loadPage(currentPage + 1); // 전역 변수 currentPage를 기준으로 다음 페이지 로드
    }
});

function updatePagination(currentPage, totalElements, pageSize) {
    const container = document.getElementById('pagination');
    if (!container) return;

    container.innerHTML = '';

    const totalPages = Math.ceil(totalElements / pageSize);
    const isLastPage = (currentPage === totalPages) || (totalPages === 0);

    // --- 이전 버튼 ---
    const prev = document.createElement('button');
    prev.id = 'prevPageBtn';
    prev.innerHTML = '<i data-lucide="chevron-left" class="w-4 h-4"></i>';
    prev.disabled = currentPage <= 1;
    prev.className = "p-2 rounded-lg border bg-white text-gray-500 hover:bg-gray-50 disabled:opacity-40 disabled:cursor-not-allowed";
    prev.onclick = () => loadPage(currentPage - 1);
    container.appendChild(prev);
    // const prev = document.createElement('button');
    // prev.id = 'prevPageBtn';
    // prev.textContent = '이전';
    // prev.disabled = currentPage <= 1;
    // prev.onclick = () => loadPage(currentPage - 1);
    // container.appendChild(prev);

    const pageGroupSize = 5; // 한 번에 보여줄 페이지 번호 개수 (예: 1 2 3 4 5)
    const currentGroup = Math.ceil(currentPage / pageGroupSize); // 현재 페이지 그룹
    let startPage = (currentGroup - 1) * pageGroupSize + 1; // 현재 그룹의 시작 페이지 번호
    let endPage = Math.min(startPage + pageGroupSize - 1, totalPages); // 현재 그룹의 끝 페이지 번호

    if (totalPages === 0) { // 총 페이지가 0일 때 (게시글이 없을 때)
        startPage = 1;
        endPage = 1;
    }

    for (let i = startPage; i <= endPage; i++) {
        const pageBtn = document.createElement('button');
        pageBtn.textContent = i;
        pageBtn.className = (i === currentPage)
            ? "w-8 h-8 shrink-0 rounded-full bg-[#123458] text-white text-sm font-semibold"
            : "w-8 h-8 shrink-0 rounded-full bg-white border text-gray-700 hover:bg-gray-50 text-sm";
        pageBtn.onclick = () => loadPage(i);
        if (i === currentPage) {
            pageBtn.disabled = true; // 현재 페이지는 클릭 비활성화
        }
        container.appendChild(pageBtn);
    }
    // for (let i = startPage; i <= endPage; i++) {
    //     const pageBtn = document.createElement('button');
    //     pageBtn.textContent = i;
    //     pageBtn.onclick = () => loadPage(i);
    //     if (i === currentPage) {
    //         pageBtn.disabled = true; // 현재 페이지는 클릭 비활성화
    //         pageBtn.style.fontWeight = 'bold'; // 현재 페이지 강조
    //     }
    //     container.appendChild(pageBtn);
    // }

    // --- 다음 버튼 ---
    const next = document.createElement('button');
    next.id = 'nextPageBtn';
    next.innerHTML = '<i data-lucide="chevron-right" class="w-4 h-4"></i>';
    next.disabled = isLastPage;
    next.className = "p-2 rounded-lg border bg-white text-gray-500 hover:bg-gray-50 disabled:opacity-40 disabled:cursor-not-allowed";
    next.onclick = () => loadPage(currentPage + 1);
    container.appendChild(next);
    // const next = document.createElement('button');
    // next.id = 'nextPageBtn';
    // next.textContent = '다음';
    // next.disabled = isLastPage;
    // next.onclick = () => loadPage(currentPage + 1);
    // container.appendChild(next);

    // Lucide 아이콘 렌더링
    if (window.lucide?.createIcons) lucide.createIcons();
}

function extractText(html, maxLength = 100) {
    // HTML 태그 제거
    const tmp = document.createElement("div");
    tmp.innerHTML = html;
    const text = tmp.textContent || tmp.innerText || "";

    // 지정한 길이까지만 잘라내기
    return text.length > maxLength ? text.substring(0, maxLength) + "…" : text;
}

function createItemElement(item, tabType) {
    const itemContainerDiv = document.createElement('div');
    itemContainerDiv.className = 'border-b p-4';

    let innerHtmlContent = '';
    const defaultThumbnailUrl = '/images/default_thumbnail.png';

    if (tabType === 'posts') {
        const thumbnailUrl = item.postThumbnailUrl ? item.postThumbnailUrl : (item.gameThumbnailUrl ? item.gameThumbnailUrl : defaultThumbnailUrl);
        const rawContent = item.postContent;
        const shortText = extractText(rawContent, 50);

        innerHtmlContent = `
            <a href="/community/read/findMyPost/${item.postId}" class="block">
                <div class="flex items-start">
                    <div class="mr-3 shrink-0">
                        <img src="${thumbnailUrl}" alt="게임 섬네일" class="rounded w-16 h-16 object-cover"/>
                    </div>
                    <div class="flex-1 min-w-0">
                        <p class="block w-full font-semibold truncate shortContent">${item.postTitle}</p>
                        <span class="shortContent text-sm text-gray-600 block w-full truncate">${shortText}</span>
                        <div class="text-xs text-gray-500 mt-1 flex items-center gap-2">
                            <span class="shrink-0">${item.postTimeAgo}</span>
                            · 
                            <span class="shrink-0 inline-flex items-center gap-1">
                                <i data-lucide="message-circle" class="w-3.5 h-3.5"></i>
                                <span>${item.postCommentCount}</span>
                            </span>
                            · 
                            <span class="truncate max-w-[120px] inline-block align-bottom">
                                <i>${item.gameName || '게임 이름 없음'}</i>
                            </span>
                        </div>
                    </div>
                </div>
            </a>
        `;
    } else if (tabType === 'comments') {
        // const thumbnailUrl = item.profileUrl ? item.profileUrl : defaultThumbnailUrl;

        innerHtmlContent = `
            <a href="/community/read/findMyPost/${item.postId}" class="block">
                <div class="flex items-start">
                    <div class="mr-3 shrink-0">
                        <img src="${item.postDTO.gameUrl}"
                             alt="글쓴이 섬네일" class="rounded w-16 h-16 object-cover"/>
                    </div>
                    <div class="flex-1 min-w-0">
                        <p class="block w-full font-semibold truncate shortContent">${item.postDTO.title}</p>
                        <div class="text-sm text-gray-800 mt-0.5 shortContent">${item.content}</div>
                        <div class="text-xs text-gray-500 mt-1 flex items-center gap-2">
                            <span>${item.timeAgo}</span>
                            · 
                            <span class="inline-flex items-center gap-1">
                                <i data-lucide="heart" class="w-3.5 h-3.5"></i>
                                <span>${item.recommendCount || '0'}</span>
                            </span>
                            · 
                            <span>${item.postDTO.gameName || '게임 이름 없음'}</span>
                        </div>
                    </div>
                </div>
            </a>
        `;
    } else if(tabType === 'likes'){
        const thumbnailUrl = item.postThumbnailUrl ? item.postThumbnailUrl : (item.gameThumbnailUrl ? item.gameThumbnailUrl : defaultThumbnailUrl);

        innerHtmlContent = `
            <a href="/community/read/findMyPost/${item.postId}" class="block">
                <div class="flex items-start">
                    <div class="mr-3 shrink-0">
                        <img src="${thumbnailUrl}" alt="게임 섬네일" class="rounded w-16 h-16 object-cover"/>
                    </div>
                    <div class="flex-1 min-w-0">
                        <p class="block w-full font-semibold truncate shortContent">${item.postTitle}</p>
                        <span class="shortContent">${item.postContent}</span>
                         <div class="text-xs text-gray-500 mt-1 flex items-center gap-2">
                            <span>${item.postTimeAgo}</span>
                            · 
                            <span class="inline-flex items-center gap-1">
                                <i data-lucide="message-circle" class="w-3.5 h-3.5"></i>
                                <span>${item.postCommentCount}</span>
                            </span>
                            · 
                            <span class="truncate max-w-[120px] inline-block align-bottom">
                                <i>${item.gameName || '게임 이름 없음'}</i>
                            </span>
                        </div>
                    </div>
                    
                </div>
            </a>
        `;
    }

    itemContainerDiv.innerHTML = innerHtmlContent;

    const elements = itemContainerDiv.querySelectorAll('.shortContent');
    elements.forEach(el => {
        const text = el.textContent;
        // HTML 엔티티 (예: <p>)를 포함할 수 있으므로, .textContent 그대로 사용.
        // 실제로 보이는 텍스트 길이를 기준으로 하고 싶으면, DOM 파싱 후 계산하는 별도 로직 필요.
        if (text && text.length > 20) {
            el.textContent = text.slice(0, 20) + '...';
        }
    });

    return itemContainerDiv;
}

function submitUserProfileFix() {
    let uid = document.getElementById("modalUIdInput").value;
    let uname = document.getElementById("modalUNameInput").value;
    let birthday = document.getElementById("modalBirthdayInput").value;
    let gender = document.querySelector('input[name="gender"]:checked').value;

    fetch(`/api/myPage/fix`, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({ uid, uname, birthday, gender })
    })
        .then(res => {
            if (!res.ok) {
                return res.text().then(text => { throw new Error(text); });
            }
            return res.text();  // 서버에서 String을 반환하므로 json() 말고 text()
        })
        .then(msg => {
            alert(msg);   // "프로필 수정이 완료되었습니다."
        })
        .catch(err => {
            alert("미기입한 창목이 있습니다. : " + err.message);
        });
}

function getUserManageUId() {
    const urlParams = new URLSearchParams(window.location.search);
    let userManageUId = urlParams.get('userManageUId');

    // 이전 페이지 확인
    const referrer = document.referrer;

    if (!referrer.includes("/admin/userManage")) {
        const uidElement = document.querySelector("[data-uid]");
        if (uidElement) {
            userManageUId = uidElement.dataset.uid;
        }
    }

    return userManageUId;
}
