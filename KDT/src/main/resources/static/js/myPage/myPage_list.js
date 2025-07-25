let currentPage = 1;
let isLoading = false;
let hasNextPage = true;
let viewType = ['post', 'comment', 'likePost', 'favorite'];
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
    document.querySelectorAll('.tab-content').forEach(div => div.classList.add('hidden'));
    document.querySelectorAll('#profileTabs button').forEach(btn => {
        btn.classList.remove('border-black', 'font-semibold');
        btn.classList.add('text-gray-500');
    });

    document.getElementById(`tab-${tabId}`).classList.remove('hidden');
    clickedBtn.classList.add('border-black', 'font-semibold');
    clickedBtn.classList.remove('text-gray-500');

    // 새 탭 클릭 시 초기화
    currentTab = tabId;
    currentPage = 1;
    hasNextPage = true;
}

function openMyProfileModal(button) {
    const userJson = button.getAttribute('data-user');
    const userObj = JSON.parse(userJson);

    console.log(userObj); // userObj 내용 확인

    // 모달 제목 설정
    // userObj.uname은 없을 경우를 대비하여 기본값 설정
    document.getElementById('myProfileModalTitle').innerHTML = `<span class="truncate block w-full"><i class="bi bi-person-fill pe-2"></i>${userObj.uname || '사용자 정보 수정'}</span>`;

    // 입력 필드에 데이터 채우기
    document.getElementById('modalUIdInput').value = userObj.uid || ''; // uid는 읽기 전용으로 가정
    document.getElementById('modalUNameInput').value = userObj.uname || '';

    // 기존의 스팀 페이지 이동 버튼과 커뮤니티 버튼은
    // 정보 수정 모달에서는 필요 없을 수 있으므로 actionsDiv를 재구성
    const actionsDiv = document.getElementById('myProfileModalActions');
    // actionsDiv.innerHTML = ''; // form 태그 안에 버튼이 있으므로 비울 필요 없음

    // (선택 사항) 스팀 페이지 이동 링크를 모달 안에 다른 방식으로 표시하고 싶다면:
    // 예:
    // if (userObj.url2) { // userObj.url2가 Steam Profile URL이라고 가정
    //     const steamLinkDiv = document.getElementById('myProfileModalSteamLink'); // 모달 내부에 별도 div 필요
    //     if (steamLinkDiv) {
    //         steamLinkDiv.innerHTML = `<a href="${userObj.url2}" target="_blank" class="text-blue-600 hover:underline">스팀 프로필 보기</a>`;
    //     }
    // }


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

        // TODO: 여기에 서버로 업데이트된 정보를 전송하는 AJAX 로직을 구현
        // 예: fetch('/api/user/update', {
        //     method: 'POST',
        //     headers: { 'Content-Type': 'application/json' },
        //     body: JSON.stringify({
        //         uid: userObj.uid, // 수정 불가 ID는 그대로 전송
        //         uname: updatedUName,
        //         uemail: updatedUEmail,
        //         upw: newPassword // 새 비밀번호가 있을 경우만 전송
        //     })
        // })
        // .then(response => response.json())
        // .then(data => {
        //     alert('정보가 성공적으로 업데이트되었습니다!');
        //     document.getElementById('myProfileModal').classList.add('hidden');
        //     // 필요하다면 페이지의 다른 UI도 업데이트 (예: 닉네임 표시)
        // })
        // .catch(error => {
        //     console.error('정보 업데이트 실패:', error);
        //     alert('정보 업데이트에 실패했습니다.');
        // });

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

function closeMyProfileModal() {
    document.getElementById('myProfileModal').classList.add('hidden');
}

document.addEventListener('DOMContentLoaded', () => {
    const elements = document.querySelectorAll('.shortContent');
    elements.forEach(el => {
        const text = el.textContent;
        el.textContent = text.length > 20 ? text.slice(0, 20) + '...' : text;
    });
});

window.addEventListener('scroll', () => {
    if (isLoading || !hasNextPage) return;

    const scrollTop = window.scrollY;
    const windowHeight = window.innerHeight;
    const fullHeight = document.documentElement.scrollHeight;

    if (scrollTop + windowHeight >= fullHeight - 100) {
        loadMoreData();
    }
});

function loadMoreData() {
    isLoading = true;
    const url = `/myPage/${currentTab}?page=${currentPage + 1}`;

    fetch(url)
        .then(res => res.json())
        .then(data => {
            if (!data || data.length === 0) {
                hasNextPage = false;
                return;
            }

            currentPage++;
            const container = document.getElementById(`tab-${currentTab}`);
            data.forEach(item => {
                const el = createItemElement(item, currentTab);
                container.appendChild(el);
            });
        })
        .catch(err => console.error('무한스크롤 오류:', err))
        .finally(() => {
            isLoading = false;
        });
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
                            ${item.timeAgo} · <i class="bi bi-chat"></i> ${item.commentCount} · <i>${item.categoryName}</i>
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
                            ${item.timeAgo} · 좋아요 ${item.recommendCount} · ${item.categoryName}
                        </div>
                    </div>
                </div>
            </a>
        `;
    }
    return div;
}
