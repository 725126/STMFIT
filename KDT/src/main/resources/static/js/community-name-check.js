// 커뮤니티명 유효성 검사 로직
function isCommunityNameValid() {
    const input = document.getElementById("communityNameInput");
    const helpText = document.getElementById("communityNameHelp");
    const name = input.value.trim();

    if (!helpText) return true;

    // 2~20자의 한글/영문/숫자/공백 허용 (특수문자 제한)
    const nameRegex = /^[가-힣a-zA-Z0-9 ]{2,20}$/;

    if (name === "") {
        helpText.textContent = "커뮤니티 이름을 입력해주세요.";
        helpText.classList.remove("hidden");
        input.classList.add("border-red-500");
        return false;
    }

    if (!nameRegex.test(name)) {
        helpText.textContent = "2~20자의 한글, 영문, 숫자만 입력해주세요. (특수문자 제외)";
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
