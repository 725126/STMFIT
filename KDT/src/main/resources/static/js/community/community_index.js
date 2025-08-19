// *** 아코디언 여닫기 ***
function toggleAccordion(button) {
    const targetId = button.getAttribute("data-target");
    const iconId = button.getAttribute("data-icon");

    const content = document.getElementById(targetId);
    const icon = document.getElementById(iconId);
    const isOpen = content.classList.contains("open");

    if (isOpen) {
        content.classList.remove("open");
        icon.classList.remove("rotate-180");
        content.style.maxHeight = null;
    } else {
        content.classList.add("open");
        icon.classList.add("rotate-180");
        content.style.maxHeight = content.scrollHeight + 'px';
    }
}

// 외부 클릭 시 모든 아코디언 닫기
document.addEventListener("click", function (e) {
    const cancelModal = document.getElementById("cancelModal");
    // 모달이 열려 있으면 아코디언 닫기 로직 실행 안 함
    if (!cancelModal.classList.contains("hidden")) {
        return;
    }

    document.querySelectorAll(".accordion-content.open").forEach((content) => {
        const iconId = content.getAttribute("data-icon");
        const icon = document.getElementById(iconId);

        const relatedButton = document.querySelector(`[data-target="${content.id}"]`);
        const isInside = content.contains(e.target) || relatedButton.contains(e.target);

        if (!isInside) {
            content.classList.remove("open");
            content.style.maxHeight = null;
            if (icon) {
                icon.classList.remove("rotate-180");
            }
        }
    });
});

// *** 디스코드 링크 편집 ***
document.addEventListener('DOMContentLoaded', () => {
    const input = document.getElementById('discordInviteUrl');
    const initialValue = document.getElementById("inviteLink").textContent;

    input.addEventListener('input', () => {
        if (input.value !== initialValue) {
            input.dataset.changed = "true";
            const discordSaveBtn = document.getElementById('discordSaveBtn');
            enableSaveButton(discordSaveBtn);
        } else {
            input.dataset.changed = "false";
            document.getElementById('discordSaveBtn').disabled = true;
        }
    });
});

// 디스코드 편집창 보이기
function showInviteEdit() {
    document.getElementById("inviteDisplay").classList.add("hidden");
    document.getElementById("inviteEditBtn").classList.add("hidden");
    document.getElementById("inviteInputArea").classList.remove("hidden");

    updateAccordionHeight('accordionContent2');
}

// 유효성 검사 메세지 보임 여부 검사하여 아코디언 높이 재설정
function observeHelpText(helpTextId, contentId) {
    const target = document.getElementById(helpTextId);
    if (!target) return;

    const observer = new MutationObserver(() => {
        updateAccordionHeight(contentId);
    });

    observer.observe(target, {attributes: true, attributeFilter: ['class']});
}

// 초기 실행
observeHelpText('discordLinkHelp', 'accordionContent2');

// 편집 취소
function cancelInviteEdit() {
    document.getElementById("inviteInputArea").classList.add("hidden");
    document.getElementById("inviteDisplay").classList.remove("hidden");
    document.getElementById("inviteEditBtn").classList.remove("hidden");

    document.getElementById('discordInviteUrl').value = document.getElementById("inviteLink").textContent;
}

// 저장 버튼 클릭 시
function confirmInviteDelete(cid) {
    showConfirmModal({
        message: "디스코드 연동을 해제하시겠습니까?",
        onConfirm: () => confirmInviteEdit(cid, true)
    });
}

// 편집 적용
function confirmInviteEdit(cid, deleted) {
    const input = document.getElementById("discordInviteUrl");
    let inputValue = input.value.trim();

    if (!isDiscordLinkValid()) {
        input.focus();
        return;
    }

    if (deleted) {
        inputValue = null;
    }

    // 서버 전송
    fetch(`/api/community/invite-url/save/${cid}`, {
        method: 'PUT',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({inviteUrl: inputValue})
    })
        .then(res => {
            if (res.ok) {
                showToast("[디코 URL] 저장 완료!");
                // 저장 완료 후 비활성화
                document.getElementById('discordSaveBtn').disabled = true;
                if (deleted) {
                    document.getElementById('discordInviteUrl').value = "";
                    document.getElementById("inviteLink").textContent = "";
                    document.getElementById("inviteDeleteBtn").disabled = true;
                    document.getElementById("inviteEditBtn").textContent = "초대링크 등록";
                    document.getElementById("copyBtn").classList.add("hidden");
                } else {
                    document.getElementById('discordInviteUrl').value = `${inputValue}`;
                    document.getElementById("inviteLink").textContent = `${inputValue}`;
                    document.getElementById("inviteDeleteBtn").disabled = false;
                    document.getElementById("inviteEditBtn").textContent = "초대링크 수정";
                    document.getElementById("copyBtn").classList.remove("hidden");
                }
                document.getElementById("inviteInputArea").classList.add("hidden");
                document.getElementById("inviteDisplay").classList.remove("hidden");
                document.getElementById("inviteEditBtn").classList.remove("hidden");
            } else {
                showToast('[디코 URL] 저장 실패.', null, { type: 'error', timeout: 5000 });
            }
        })
        .catch(err => {
            showToast('[디코 URL] 에러 발생: ' + err, null, { type: 'error', timeout: 5000 });
        });
}

// *** 디스코드 링크 복사 ***
function copyInviteLink() {
    const linkText = document.getElementById("inviteLink").textContent.replace("초대링크: ", "").trim();

    navigator.clipboard.writeText(linkText).then(() => {
        showToast("복사되었습니다.");
    }).catch(err => {
        showToast('복사에 실패했습니다. 다시 시도해주세요.', null, { type: 'error', timeout: 5000 });
        console.error(err);
    });
}

// *** 카테고리 수정 ***
const categoryList = document.getElementById('categoryList');
const MAX_CATEGORIES = 15;

document.addEventListener('DOMContentLoaded', () => {
    bindDeleteButtons();
    bindEditButtons();
    new Sortable(categoryList, {
        animation: 150,
        handle: '.category-box',
        onEnd: updateOrderNumbers
    });
});

// 카테고리 정렬 순서 변경
function updateOrderNumbers() {
    const saveBtn = document.getElementById('saveBtn');
    enableSaveButton(saveBtn);

    const orderNumbers = categoryList.querySelectorAll('.order-number');
    orderNumbers.forEach((el, i) => {
        el.textContent = `${i + 1}.`;
    });
}

// 카테고리명 변경
function bindEditButtons() {
    document.querySelectorAll('.edit-btn').forEach(btn => {
        btn.onclick = function (e) {
            e.stopPropagation();
            const container = btn.closest('div');
            const row = container.closest('.category-box');
            const nameSpan = row.querySelector('.category-name');
            const input = row.querySelector('.edit-input');
            const confirmBtn = row.querySelector('.confirm-btn');
            const cancelBtn = row.querySelector('.cancel-btn');
            const operatorBox = row.querySelector('.operator-box');

            input.value = nameSpan.textContent.trim();
            nameSpan.classList.add('hidden');
            input.classList.remove('hidden');
            btn.classList.add('hidden');
            confirmBtn.classList.remove('hidden');
            cancelBtn.classList.remove('hidden');
            operatorBox.classList.add('hidden');
        };
    });

    document.querySelectorAll('.confirm-btn').forEach(btn => {
        btn.onclick = function (e) {
            e.stopPropagation();
            const row = btn.closest('.category-box');
            const nameSpan = row.querySelector('.category-name');
            const input = row.querySelector('.edit-input');
            const editBtn = row.querySelector('.edit-btn');
            const cancelBtn = row.querySelector('.cancel-btn');
            const operatorBox = row.querySelector('.operator-box');

            const newName = input.value.trim().replace(/\s+/g, '');

            if (newName) {
                nameSpan.textContent = newName;
                row.setAttribute('data-name', newName);
                const saveBtn = document.getElementById('saveBtn');
                enableSaveButton(saveBtn);
            } else {
                showToast("카테고리명을 입력해주세요.");
                return;
            }

            nameSpan.classList.remove('hidden');
            input.classList.add('hidden');
            btn.classList.add('hidden');
            cancelBtn.classList.add('hidden');
            editBtn.classList.remove('hidden');
            operatorBox.classList.remove('hidden');
        };
    });

    document.querySelectorAll('.cancel-btn').forEach(btn => {
        btn.onclick = function (e) {
            e.stopPropagation();
            const row = btn.closest('.category-box');
            const nameSpan = row.querySelector('.category-name');
            const input = row.querySelector('.edit-input');
            const editBtn = row.querySelector('.edit-btn');
            const confirmBtn = row.querySelector('.confirm-btn');
            const operatorBox = row.querySelector('.operator-box');

            nameSpan.classList.remove('hidden');
            input.classList.add('hidden');
            btn.classList.add('hidden');
            confirmBtn.classList.add('hidden');
            editBtn.classList.remove('hidden');
            operatorBox.classList.add('hidden');
        };
    });
}

// 카테고리 삭제
function bindDeleteButtons() {
    const saveBtn = document.getElementById('saveBtn');
    enableSaveButton(saveBtn);

    document.querySelectorAll('.delete-btn').forEach(btn => {
        btn.onclick = function (e) {
            e.stopPropagation();
            const item = e.target.closest('.category-box');
            if (!item) return;

            // 1순위: data-name, 2순위: .category-name 텍스트, 최종 기본값
            const rawName =
                (item.dataset.name ?? item.querySelector('.category-name')?.textContent ?? '카테고리').trim();

            showConfirmModal({
                message: `[${escapeHtml(rawName)}]을(를) 삭제하시겠습니까?<br><small class="text-red-500">※ 해당 카테고리의 모든 게시물이 삭제됩니다.</small>`,
                onConfirm: () => {
                    categoryList.removeChild(item);
                    updateOrderNumbers();
                }
            });
        };
    });

    updateAccordionHeight('accordionContent1');
}

// HTML 이스케이프(모달에 HTML로 꽂을 때 XSS 방지)
function escapeHtml(str = '') {
    return str.replace(/[&<>"']/g, m => ({
        '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'
    }[m]));
}

// 카테고리 추가
function addCategory() {
    const saveBtn = document.getElementById('saveBtn');
    enableSaveButton(saveBtn);

    const input = document.getElementById('newCategory');
    const value = input.value.trim().replace(/\s+/g, '');
    if (!value) {
        showToast('카테고리명을 입력해주세요.', null, { type: 'error', timeout: 5000 });
        return;
    }

    const totalCount = categoryList.children.length + hiddenCount;
    if (totalCount >= MAX_CATEGORIES) {
        showToast(`카테고리는 최대 ${MAX_CATEGORIES}개까지 추가할 수 있어요.`, null, { type: 'error', timeout: 5000 });
        return;
    }

    const index = categoryList.children.length + 1;
    const div = document.createElement('div');
    div.setAttribute('data-id', '');
    div.setAttribute('data-name', value);
    div.className = 'flex justify-between items-center bg-white p-3 rounded border category-box';
    div.innerHTML = `
         <span><span class="order-number me-2">${index}.</span> ${value}</span>
         <div class="flex justify-between items-center gap-4">
                <div class="flex items-center operator-box">
                  <i data-lucide="shield" class="w-4 h-4 stroke-[1.5] text-gray-400 mr-1 shield-icon"></i>
                  <label class="relative inline-flex items-center cursor-pointer">
                      <input type="checkbox"
                             class="sr-only peer operator-only-checkbox">
                      <div class="w-9 h-5 bg-gray-200 rounded-full peer peer-checked:bg-[#123458] transition-colors duration-200"></div>
                      <div class="absolute left-0.5 top-0.5 w-4 h-4 bg-white border border-gray-300 rounded-full transition-transform duration-200 peer-checked:translate-x-4"></div>
                  </label>
               </div>
                <button class="text-red-500 delete-btn"><i class="bi bi-trash"></i></button>
         </div>
      `;
    categoryList.appendChild(div);
    input.value = '';
    updateOrderNumbers();
    bindDeleteButtons();

    // 아코디언 콘텐츠 높이 재설정
    updateAccordionHeight('accordionContent1');
}

// 저장 버튼 클릭 시
function confirmCategorySave(cid) {
    showConfirmModal({
        message: "카테고리를 저장하시겠습니까?",
        onConfirm: () => saveCategories(cid)
    });
}

function saveCategories(cid) {
    const totalCount = categoryList.children.length + hiddenCount;

    if (totalCount < 1) {
        showToast("카테고리는 1개 이상 존재해야 해요.");
        return;
    }

    const list = document.querySelectorAll('#categoryList > div');
    const result = Array.from(list).map((el, i) => {
        const caId = el.dataset.id || null;
        const caName = el.dataset.name || null;
        const operatorOnly = el.querySelector(".operator-only-checkbox")?.checked || false;

        return {
            cid,
            caId,
            sortOrder: i + 1,
            caName,
            operatorOnly
        };
    });

    console.log(result);

    fetch(`/api/community/category/save/${cid}`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(result)
    })
        .then(res => {
            if (res.ok) {
                showToast('[카테고리] 저장 완료!', null, { type: 'success', timeout: 5000 });

                setTimeout(() => {
                    location.reload();
                }, 1000);

                // 저장 완료 후 비활성화
                document.getElementById('saveBtn').disabled = true;
            } else {
                showToast('[카테고리] 저장 실패.', null, { type: 'error', timeout: 5000 });
            }
        })
        .catch(err => {
            showToast('[카테고리] 에러 발생: ' + err, null, { type: 'error', timeout: 5000 });
        });
}

// 저장 버튼 활성화
function enableSaveButton(button) {
    button.disabled = false;
}

// 아코디언 콘텐츠 높이 재설정
function updateAccordionHeight(contentId) {
    const accordionContent = document.getElementById(contentId);
    if (accordionContent && accordionContent.classList.contains('open')) {
        accordionContent.style.maxHeight = accordionContent.scrollHeight + 'px';
    }
}


