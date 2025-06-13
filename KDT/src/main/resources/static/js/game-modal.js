function openGameModal(title, steamUrl, communityId) {
    document.getElementById('gameModalTitle').innerHTML = `<i class="bi bi-controller pe-2"></i>${title}`;
    const actionsDiv = document.getElementById('gameModalActions');
    actionsDiv.innerHTML = '';
    actionsDiv.innerHTML += `<a href="${steamUrl}" target="_blank" class="block w-full bg-gray-100 rounded px-4 py-2 text-sm hover:bg-gray-200"><i class="bi bi-link-45deg pe-2"></i>
 스팀 페이지 보기</a>`;
    actionsDiv.innerHTML += `<a href="/community/${communityId}" class="block w-full bg-[#123458] text-white rounded px-4 py-2 text-sm hover:opacity-90"><i class="bi bi-people-fill pe-2"></i>
 커뮤니티</a>`;

    document.getElementById('gameModal').classList.remove('hidden');
}
function closeGameModal() {
    document.getElementById('gameModal').classList.add('hidden');
}