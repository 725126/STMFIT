// 마이페이지 JS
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
    // 모든 탭 콘텐츠 숨김
    document.querySelectorAll('.tab-content').forEach(el => el.classList.add('hidden'))

    // 선택한 탭만 표시
    document.getElementById('tab-' + tabId).classList.remove('hidden')

    // 탭 버튼 스타일 초기화
    document.querySelectorAll('#profileTabs button').forEach(btn => {
        btn.classList.remove('font-semibold', 'border-b-2', 'border-black')
        btn.classList.add('text-gray-500')
    })

    // 클릭한 버튼 스타일 적용
    clickedBtn.classList.add('font-semibold', 'border-b-2', 'border-black')
    clickedBtn.classList.remove('text-gray-500')
}