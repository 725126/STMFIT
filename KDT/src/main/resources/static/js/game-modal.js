/*
function openGameModal(title, steamUrl, communityId) {
    document.getElementById('gameModalTitle').innerHTML = `<span class="truncate block w-100" title="${title}"><i class="bi bi-controller pe-2"></i>${title}</span>`;
    const actionsDiv = document.getElementById('gameModalActions');
    actionsDiv.innerHTML = '';
    actionsDiv.innerHTML += `<a href="${steamUrl}" target="_blank" class="block w-full bg-gray-100 rounded px-4 py-2 text-sm hover:bg-gray-200"><i class="bi bi-link-45deg text-xl pe-2"></i>
 스팀 페이지 보기</a>`;
    actionsDiv.innerHTML += `<a href="/community/${communityId}" class="block w-full bg-[#123458] text-white rounded px-4 py-2 text-sm hover:opacity-90"><i class="bi bi-people-fill text-xl pe-2"></i>
 커뮤니티</a>`;

    document.getElementById('gameModal').classList.remove('hidden');
}
 */
document.addEventListener("DOMContentLoaded", () => {
    // 모달 HTML 삽입
    const modalHTML = `
<div id="communityConfirmModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50 hidden">
    <div class="bg-white rounded-xl shadow-lg p-6 w-full max-w-xs text-center">
        <h2 class="text-lg font-semibold mb-4">커뮤니티가 존재하지 않습니다</h2>
        <p class="text-sm text-gray-600 mb-6">커뮤니티를 만드시겠습니까?</p>
        <div class="flex justify-center gap-3">
            <button onclick="closeCommunityConfirm()" class="px-4 py-2 rounded bg-gray-200 text-gray-700 hover:bg-gray-300">취소</button>
            <button id="confirmCreateBtn" class="px-4 py-2 rounded bg-[#123458] text-white hover:bg-[#0f2e4a]">만들기</button>
        </div>
    </div>
</div>
`;
    document.body.insertAdjacentHTML("beforeend", modalHTML);

    // 버튼 이벤트 연결
    document.getElementById("confirmCreateBtn").addEventListener("click", () => {
        const url = `/game/create?appid=${pendingAppid}&name=${encodeURIComponent(pendingName)}`;
        location.href = url;
    });
});


function openGameModal(title, steamUrl, appid) {
    document.getElementById('gameModalTitle').innerHTML = `<span class="truncate block w-100" title="${title}"><i class="bi bi-controller pe-2"></i>${title}</span>`;

    const actionsDiv = document.getElementById('gameModalActions');
    actionsDiv.innerHTML = '';

    // 스팀 페이지 이동 버튼
    actionsDiv.innerHTML += `<a href="${steamUrl}" target="_blank" class="block w-full bg-gray-100 rounded px-4 py-2 text-sm hover:bg-gray-200">
        <i class="bi bi-link-45deg text-xl pe-2"></i> 스팀 페이지 보기</a>`;

    // 커뮤니티 이동 or 생성 버튼
    actionsDiv.innerHTML += `<button onclick="goToCommunity('${appid}', '${title}')" class="block w-full bg-[#123458] text-white rounded px-4 py-2 text-sm hover:opacity-90 text-left">
        <i class="bi bi-people-fill text-xl pe-2"></i> 커뮤니티</button>`;

    document.getElementById('gameModal').classList.remove('hidden');
}

let pendingAppid = "";
let pendingName = "";

function goToCommunity(appid, name) {
    fetch(`/api/community/check?appid=${appid}`)
        .then(res => res.json())
        .then(data => {
            if (data.exists) {
                // 서버에서 URL 직접 내려주는 경우
                location.href = data.url;
            } else {
                // 모달 방식
                pendingAppid = appid;
                pendingName = name;
                document.getElementById("communityConfirmModal").classList.remove("hidden");
            }
        });
}


function closeCommunityConfirm() {
    document.getElementById("communityConfirmModal").classList.add("hidden");
    pendingAppid = "";
    pendingName = "";
}

function closeGameModal() {
    document.getElementById('gameModal').classList.add('hidden');
}