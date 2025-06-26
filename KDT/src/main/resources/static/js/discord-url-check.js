// 디스코드 서버 초대링크 유효성 검사 로직
const discordUrlRegex = /^(https?:\/\/)?(discord\.gg|discord\.com\/invite)\/[a-zA-Z0-9]{5,32}$/;

function isDiscordLinkValid() {
    const checkbox = document.getElementById("discordCheckbox");
    const inviteUrlInput = document.getElementById("discordInviteUrl");
    const helpText = document.getElementById("discordLinkHelp");

    if (!checkbox || !inviteUrlInput || !helpText) return true;

    const isChecked = checkbox.checked;
    const url = inviteUrlInput.value.trim();
    const isValid = discordUrlRegex.test(url);

    if (!isChecked || url === "") {
        if (isChecked && url === "") {
            helpText.classList.remove("hidden");
            inviteUrlInput.classList.add("border-red-500");
            return false;
        }
        helpText.classList.add("hidden");
        inviteUrlInput.classList.remove("border-red-500");
        return true;
    }

    if (isValid) {
        helpText.classList.add("hidden");
        inviteUrlInput.classList.remove("border-red-500");
        return true;
    } else {
        helpText.classList.remove("hidden");
        inviteUrlInput.classList.add("border-red-500");
        return false;
    }
}

function getDiscordInviteLinkIfValid() {
    const checkbox = document.getElementById("discordCheckbox");
    const inviteUrlInput = document.getElementById("discordInviteUrl");
    if (!checkbox || !inviteUrlInput) return null;
    return checkbox.checked ? inviteUrlInput.value.trim() : null;
}

// 실시간 반응: input 입력마다 유효성 검사
document.addEventListener("DOMContentLoaded", () => {
    const checkbox = document.getElementById("discordCheckbox");
    const inviteUrlInput = document.getElementById("discordInviteUrl");
    const helpText = document.getElementById("discordLinkHelp");
    const container = document.getElementById("discordLinkInputContainer");

    if (checkbox && container && helpText && inviteUrlInput) {
        checkbox.addEventListener("change", function () {
            if (this.checked) {
                container.classList.remove("hidden");
            } else {
                container.classList.add("hidden");
                helpText.classList.add("hidden");
                inviteUrlInput.classList.remove("border-red-500");
            }
        });
    }

    if (inviteUrlInput) {
        inviteUrlInput.addEventListener("input", isDiscordLinkValid);
    }
});
