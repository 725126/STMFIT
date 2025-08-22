// 커뮤니티 생성 페이지 JS
// 커뮤니티 생성 > 연동 대상 게임 검색 시 자동완성
async function showSuggestions(value) {
    const list = document.getElementById("suggestions");
    const input = document.getElementById("gameInput");
    list.innerHTML = "";

    if (value.trim() === "") {
        list.classList.add("hidden");
        return;
    }

    const res = await fetch(`/api/games/autocomplete?query=${encodeURIComponent(value)}`);
    if (!res.ok) {
        list.classList.add("hidden");
        return;
    }

    const games = await res.json(); // [{name: "스타듀밸리", appid: "12345"}, ...]

    if (games.length === 0) {
        list.classList.add("hidden");
        return;
    }

    games.forEach(game => {
        const li = document.createElement("li");
        li.textContent = game.name;
        li.className = "px-4 py-2 text-sm hover:bg-gray-100 cursor-pointer";
        li.onclick = () => {
            input.value = game.name;
            input.dataset.appid = game.appid;
            list.classList.add("hidden");

            // 자동완성에서 선택한 경우에도 유효성 검사 강제 실행
            isGameAppidValid();

            // 커뮤니티 주소 input에 appid 세팅
            const urlInput = document.getElementById("communityUrlInput");
            if (urlInput) {
                urlInput.value = `http://localhost:8080/community/list/${game.appid}`;
            }
        };
        list.appendChild(li);
    });

    list.classList.remove("hidden");
}

// 게임 유효성 검사 로직
function isGameAppidValid() {
    const input = document.getElementById("gameInput");
    const helpText = document.getElementById("gameAppidHelp");
    const appid = input.dataset.appid;

    if (!appid || appid.trim() === "") {
        helpText.classList.remove("hidden");
        input.classList.add("border-red-500");
        return false;
    }

    helpText.classList.add("hidden");
    input.classList.remove("border-red-500");
    return true;
}

// 실시간 입력 시 유효성 검사
document.addEventListener("DOMContentLoaded", () => {
    const input = document.getElementById("gameInput");
    if (input) {
        input.addEventListener("input", () => {
            isGameAppidValid();
        });
    }
});

document.addEventListener('click', (e) => {
    if (!e.target.closest('#gameInput')) {
        document.getElementById("suggestions").classList.add("hidden");
    }
});

// 체크박스 클릭 시 입력창 뜨게
document.getElementById("discordCheckbox").addEventListener("change", function () {
    const inputContainer = document.getElementById("discordLinkInputContainer");
    if (this.checked) {
        inputContainer.classList.remove("hidden");
    } else {
        inputContainer.classList.add("hidden");
    }
});

document.querySelector('#createBtn').addEventListener('click', async () => {
    const name = document.querySelector('input[placeholder="커뮤니티 이름을 입력해주세요."]').value;
    const appid = document.getElementById('gameInput').dataset.appid; // 선택 시 appid 저장되게 수정 필요
    const discordLinked = document.querySelectorAll('input[type=checkbox]')[0].checked;

    // 유효성 검사
    const isGameValid = isGameAppidValid();
    const isDiscordValid = isDiscordLinkValid();
    const isNameValid = isCommunityNameValid();

    if (!isGameValid || !isDiscordValid || !isNameValid) return;

    const inviteUrl = getDiscordInviteLinkIfValid();

    const res = await fetch('/api/community/create', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({ name, appid, discordLinked, inviteUrl })
    });

    if (res.ok) {
        const data = await res.json();
        openSuccessModal(data.url);
    } else {
        const err = await res.json().catch(() => ({}));
        if (res.status === 409) {
            // 매니저 한도 초과 or 중복 커뮤니티 등
            showToast(err.error || '생성 조건을 충족하지 않습니다.', null, { type: 'error' });
        } else {
            showToast(err.error || '요청 처리 중 오류가 발생했습니다.', null, { type: 'error' });
        }
    }
});

// 모달 열기 함수
function openSuccessModal(redirectUrl) {
    const modal = document.getElementById('successModal');
    modal.classList.remove('hidden');

    // 저장
    window.__redirectUrl = redirectUrl;
}

// 이동 함수
function goToCreateCommunity() {
    const url = window.__redirectUrl || '/';
    window.location.href = url;
}



