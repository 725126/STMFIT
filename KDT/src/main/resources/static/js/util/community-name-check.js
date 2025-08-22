// 커뮤니티명 유효성 검사 로직
function isCommunityNameValid() {
    const input = document.getElementById("communityNameInput");
    const helpText = document.getElementById("communityNameHelp");
    const name = input.value.trim();

    if (!helpText) return true;

    const validPattern = /^[가-힣a-zA-Z0-9 ]+$/;

    if (name === "") {
        helpText.textContent = "커뮤니티 이름을 입력해주세요.";
        helpText.classList.remove("hidden");
        input.classList.add("border-red-500");
        return false;
    }

    // 1) 허용 문자 체크 (한글, 영문, 숫자, 공백만 허용)
    if (!validPattern.test(name)) {
        helpText.textContent = "한글, 영문, 숫자, 공백만 사용할 수 있습니다.";
        helpText.classList.remove("hidden");
        input.classList.add("border-red-500");
        return false;
    }

    // 2) 글자 수 체크 (한글 10자 = 20바이트, 영문 최대 20자)
    if (getByteLength(name) > 20) {
        helpText.textContent = "한글 10자, 영문 20자까지 입력 가능합니다.";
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
    const input = document.getElementById("communityNameInput");
    if (input) {
        input.addEventListener("input", () => {
            isCommunityNameValid();
        });
    }
})


