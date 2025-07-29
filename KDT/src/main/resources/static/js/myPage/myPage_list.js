let currentPage = 1;
let hasNextPage = true;
let currentTab = 'posts'; // 기본 탭

// 프로필 이미지 변경
function changeProfileImage(event) {
    const file = event.target.files[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = function (e) {
        document.getElementById('profileImage').src = e.target.result;
    };
    reader.readAsDataURL(file);
}

// 탭 스크립트
function showTab(tabId, clickedBtn) {
    const contents = document.querySelectorAll('.tab-content');
    contents.forEach(c => c.classList.add('hidden'));

    const target = document.getElementById(`tab-${tabId}`);
    if (target) {
        target.classList.remove('hidden');
    } else {
        console.error(`탭 id가 'tab-${tabId}' 로 존재하지 않습니다.`);
    }

    // 버튼 스타일 토글
    const buttons = document.querySelectorAll('#profileTabs button');
    buttons.forEach(btn => btn.classList.remove('border-black', 'font-semibold', 'text-black'));

    if (clickedBtn) {
        clickedBtn.classList.add('border-black', 'font-semibold');
        clickedBtn.classList.remove('text-gray-500');
    }

    // 새 탭 클릭 시 초기화
    currentTab = tabId;
    currentPage = 1;
    hasNextPage = true;
    loadPage(1);
}

function openMyProfileModal(button) {
    const userJson = button.getAttribute('data-user');
    const userObj = JSON.parse(userJson);

    // 모달 제목 설정
    // userObj.uname은 없을 경우를 대비하여 기본값 설정
    document.getElementById('myProfileModalTitle').innerHTML = `<span class="truncate block w-full"><i class="bi bi-person-fill pe-2"></i>${userObj.uname || '사용자 정보 수정'}</span>`;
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
        if (document.getElementById('genderMale').checked) {
            updateGender = '남';
        } else if (document.getElementById('genderFemale').checked) {
            updateGender = '여';
        }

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
    const params = new URLSearchParams({
        uId: window.myUId,
        page: pageNumber,
        size: 5,
        myPageListType: currentTab,
    });

    fetch(`/api/myPage/list?${params.toString()}`)
        .then(res => {
            // 이 res 객체가 가진 정보들을 console.log로 찍어봐
            console.log('응답 헤더:', res.headers);
            console.log('응답 상태:', res.status);
            console.log('응답 URL:', res.url);

            // 그리고 이 부분이 제일 중요해!
            return res.text(); // JSON 파싱 실패하니 일단 텍스트로 받아보자
        })
        .then(text => {
            console.log('--- 서버 응답 원본 텍스트 ---');
            console.log(text); // 이 text에 문제가 되는 ']' 같은 게 보일 거야!
            console.log('---------------------------');

            // 텍스트를 받아서 강제로 JSON 파싱 시도 (여기서도 에러가 나겠지)
            try {
                const data = JSON.parse(text);

                // 이후의 로직은 원래대로
                if (!data.dtoList || !Array.isArray(data.dtoList)) {
                    console.error('dtoList가 배열이 아닙니다:', data.dtoList);
                    return;
                }
                document.getElementById(`tab-${currentTab}`).innerHTML = '';
                data.dtoList.forEach(item => {
                    const el = createItemElement(item, currentTab);
                    document.getElementById(`tab-${currentTab}`).appendChild(el);
                });
                hasNextPage = data.hasNext;
                updatePagination(pageNumber, !data.hasNext);

            } catch (e) {
                console.error('JSON 파싱 실패! 원본 텍스트를 다시 봐, 바~보야:', e);
            }
        })
        .catch(err => console.error('페이지 로딩 오류 (fetch 자체 오류):', err));
}

document.getElementById('pagination').addEventListener('click', (e) => {
    const target = e.target;

    if (target.matches('#prevPageBtn')) {
        if (currentPage > 1) {
            currentPage--;
            loadPage(currentPage);
        }
    }

    if (target.matches('#nextPageBtn')) {
        if (!hasNextPage) return;
        currentPage++;
        loadPage(currentPage);
    }
});

function updatePagination(currentPage, isLastPage) {
    const container = document.getElementById('pagination');
    container.innerHTML = '';

    const prev = document.createElement('button');
    prev.id = 'prevPageBtn';
    prev.textContent = '이전';
    prev.disabled = currentPage <= 1;
    prev.onclick = () => loadPage(currentPage - 1);
    container.appendChild(prev);

    const pageNum = document.createElement('span');
    pageNum.textContent = ` ${currentPage} `;
    container.appendChild(pageNum);

    const next = document.createElement('button');
    next.id = 'nextPageBtn';
    next.textContent = '다음';
    next.disabled = isLastPage;
    next.onclick = () => loadPage(currentPage + 1);
    container.appendChild(next);
}

function createItemElement(item, tab) {
    const div = document.createElement('div');
    div.className = 'space-y-4 pt-4';

    if (tab === 'posts' || tab === 'likePost') {
        div.innerHTML = `
            <a href="/community/read/findMyPost/${item.pId}" class="block">
                <div class="flex items-start border-b pb-3">
                    <div class="mr-3 shrink-0">
                        <img src="${item.thumbnailUrl}" alt="썸네일" class="rounded w-16 h-16 object-cover"/>
                    </div>
                    <div class="flex-1 min-w-0">
                        <p class="block w-full font-semibold truncate shortContent">${item.title}</p>
                        <span class="shortContent">${item.content}</span>
                        <div class="text-xs text-gray-500 mt-1">
                            ${item.timeAgo} · <i class="bi bi-chat"></i> ${item.commentCount}
                        </div>
                    </div>
                </div>
            </a>
        `;
    } else if (tab === 'comment') {
        div.innerHTML = `
            <a href="/community/read/findMyPost/${item.postId}" class="block">
                <div class="flex items-start border-b pb-3">
                    <div class="mr-3 shrink-0">
                        <img src="${item.thumbnailUrl}" alt="썸네일" class="rounded w-16 h-16 object-cover"/>
                    </div>
                    <div class="flex-1 min-w-0">
                        <p class="block w-full font-semibold truncate shortContent">${item.postTitle}</p>
                        <div class="text-sm text-gray-800 mt-0.5 shortContent">${item.content}</div>
                        <div class="text-xs text-gray-500 mt-1">
                            ${item.timeAgo} · 좋아요 ${item.recommendCount}
                        </div>
                    </div>
                </div>
            </a>
        `;
    }

    const elements = document.querySelectorAll('.shortContent');
    elements.forEach(el => {
        const text = el.textContent;
        el.textContent = text.length > 20 ? text.slice(0, 20) + '...' : text;
    });

    return div;
}
