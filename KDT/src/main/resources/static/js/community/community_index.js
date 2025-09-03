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
                showToast('[디코 URL] 저장 완료!', null, {type: 'success', timeout: 5000});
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

                UnsavedGuard.markClean();
                isDirty = false;
            } else {
                showToast('[디코 URL] 저장 실패.', null, {type: 'error', timeout: 5000});
            }
        })
        .catch(err => {
            showToast('[디코 URL] 에러 발생: ' + err, null, {type: 'error', timeout: 5000});
        });
}

// *** 디스코드 링크 복사 ***
function copyInviteLink() {
    const linkText = document.getElementById("inviteLink").textContent.replace("초대링크: ", "").trim();

    navigator.clipboard.writeText(linkText).then(() => {
        showToast("복사되었습니다.");
    }).catch(err => {
        showToast('복사에 실패했습니다. 다시 시도해주세요.', null, {type: 'error', timeout: 5000});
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
            const oldName = nameSpan.textContent.trim();
            const newName = input.value.trim()
                .replace(/\s+/g, '') // 공백 제거
                .replace(/[^a-zA-Z0-9가-힣]/g, ''); // 특수문자 제거

            if (newName) {
                const result = isCategoryDuplicate(newName);
                if (result.duplicate) {
                    if (result.type === "existing") {
                        showToast('이미 존재하는 카테고리 이름입니다.', null, {type: 'error', timeout: 5000});
                        return;
                    } else if (result.type === "deleted") {
                        showToast('삭제 예정 카테고리와 동일한 이름입니다.', null, {type: 'error', timeout: 5000});
                        return;
                    }
                }

                // 글자 수 체크 (한글 최대 4자)
                // 한글만 허용 (가-힣)
                if (!validateKoreanInput(newName)) {
                    return; // 유효성 실패 → 실행 중단
                }

                nameSpan.textContent = newName;
                row.setAttribute('data-name', newName);
                const saveBtn = document.getElementById('saveBtn');
                enableSaveButton(saveBtn);
            } else {
                showToast('카테고리명을 입력해주세요.', null, {type: 'error', timeout: 5000});
                return;
            }

            nameSpan.classList.remove('hidden');
            input.classList.add('hidden');
            btn.classList.add('hidden');
            cancelBtn.classList.add('hidden');
            editBtn.classList.remove('hidden');
            operatorBox.classList.remove('hidden');

            showToast(`[${escapeHtml(oldName)}]>[${newName}]<br>(으)로 변경되었습니다.<br>※ 저장해야 적용됩니다.`);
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
            e.preventDefault();
            e.stopPropagation();

            const item = e.target.closest('.category-box');
            if (!item) return;

            // 1순위: data-name, 2순위: .category-name 텍스트, 최종 기본값
            const rawName =
                (item.dataset.name ?? item.querySelector('.category-name')?.textContent ?? '카테고리').trim();

            if(item.dataset.id === null || item.dataset.id === '') { // 새로 추가 && 저장 안된 카테고리
                categoryList.removeChild(item); // 요소만 삭제
                showToast(`${escapeHtml(rawName)}가 삭제되었습니다.`);
            } else {
                showConfirmModal({
                    message: `[${escapeHtml(rawName)}]을(를) 삭제하시겠습니까?<br><small class="text-red-500">※ 해당 카테고리의 모든 게시물이 삭제됩니다.<br>※ 삭제 후 7일간 복원 가능하며, 이후에는 완전 삭제됩니다.(복구불가)</small>`,
                    onConfirm: () => {
                        categoryList.removeChild(item);
                        updateOrderNumbers();

                        showToast(`${escapeHtml(rawName)}가 삭제되었습니다.<br>※ 저장해야 적용됩니다.`);
                    }
                });
            }
        };
    });

    updateAccordionHeight('accordionContent1');
}

// HTML 이스케이프(모달에 HTML로 꽂을 때 XSS 방지)
function escapeHtml(str = '') {
    return str.replace(/[&<>"']/g, m => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[m]));
}

// 카테고리 추가
function addCategory() {
    const saveBtn = document.getElementById('saveBtn');
    enableSaveButton(saveBtn);

    const input = document.getElementById('newCategory');
    const value = input.value.trim()
        .replace(/\s+/g, '') // 공백 제거
        .replace(/[^a-zA-Z0-9가-힣]/g, ''); // 특수문자 제거
    const totalCount = categoryList.children.length + hiddenCount;

    if (totalCount >= MAX_CATEGORIES) {
        showToast(`카테고리는 최대 ${MAX_CATEGORIES}개까지 추가할 수 있어요.`, null, {type: 'warning', timeout: 5000});
        return;
    }

    if (!value) {
        showToast('올바른 카테고리명을 입력해주세요.', null, {type: 'warning', timeout: 5000});
        return;
    }

    const result = isCategoryDuplicate(value);
    if (result.duplicate) {
        if (result.type === "existing") {
            showToast('이미 존재하는 카테고리 이름입니다.', null, {type: 'warning', timeout: 5000});
            return;
        } else if (result.type === "deleted") {
            showToast('삭제 예정 카테고리와 동일한 이름입니다.', null, {type: 'warning', timeout: 5000});
            return;
        }
    }

    // 글자 수 체크 (한글 4자, 영문 최대 8자)
    // 한글만 허용 (가-힣)
    if (!validateKoreanInput(value)) {
        return; // 유효성 실패 → 실행 중단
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
                      <div class="w-9 h-5 bg-gray-200 rounded-full peer peer-checked:bg-[#33A1E0] transition-colors duration-200"></div>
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

    // Lucide 아이콘 렌더링 (새 div만)
    if (window.lucide?.createIcons) {
        lucide.createIcons({ icons: window.lucide.icons }, div);
    }

    showToast(`${escapeHtml(value)}가 추가되었습니다.<br>※ 저장해야 적용됩니다.`);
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
        showToast('카테고리는 1개 이상 존재해야 해요.', null, {type: 'error', timeout: 5000});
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
                showToast('[카테고리] 저장 완료!', null, {type: 'success', timeout: 5000});

                UnsavedGuard.markClean();
                isDirty = false;

                setTimeout(() => {
                    location.reload();
                }, 1000);

                // 저장 완료 후 비활성화
                document.getElementById('saveBtn').disabled = true;
            } else {
                showToast('[카테고리] 저장 실패.', null, {type: 'error', timeout: 5000});
            }
        })
        .catch(err => {
            showToast('[카테고리] 에러 발생: ' + err, null, {type: 'error', timeout: 5000});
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

// === [초기화 예시] ===
// 폼 기반 화면일 때:
document.addEventListener('DOMContentLoaded', () => {
    UnsavedGuard.init({
        watchSelectors: 'input, textarea, select, [contenteditable=true]',
        saveBtnSelector: '#saveBtn'     // 저장 버튼 id로 교체
    });
});

// 카테고리 권한 체크박스 이벤트 바인딩
document.querySelectorAll('.operator-only-checkbox').forEach(cb => {
    cb.addEventListener('change', (e) => {
        const checkbox = e.target;

        // 카테고리 div 찾기
        const categoryBox = checkbox.closest('.category-box');
        const categoryId = categoryBox.dataset.id;
        const categoryName = categoryBox.querySelector('.category-name').textContent.trim();
        const isChecked = checkbox.checked;

        // 여기서 원하는 동작 실행
        console.log(`[카테고리 권한 변경] id=${categoryId}, name=${categoryName}, checked=${isChecked}`);

        // 예시: 토스트 메시지 띄우기
        showToast(`[${categoryName}] 운영진 전용 카테고리 권한이 ${isChecked ? "ON" : "OFF"} 상태로 변경되었습니다.<br>※ 저장해야 적용됩니다.`);
    });
});

// 1) 현재 화면의 카테고리 이름만 배열로 추출
function getCategoryNames() {
    const list = document.querySelectorAll('#categoryList > div');
    return Array.from(list).map(el => el.dataset.name?.trim() || "");
}

// 2) 중복 확인 함수
function isCategoryDuplicate(value) {
    const existingNames = getCategoryNames().map(n => n.replace(/\s+/g, ''));
    const deletedNames = deletedCategoryNames.map(n => n.replace(/\s+/g, ''));

    // 현재 화면에 있는 카테고리와 중복 OR 삭제된 카테고리와 중복
    if (existingNames.includes(value)) {
        return {duplicate: true, type: "existing"};
    }
    if (deletedNames.includes(value)) {
        return {duplicate: true, type: "deleted"};
    }
    return {duplicate: false};
}

// === 카테고리 삭제 취소(복원) ===
document.addEventListener("DOMContentLoaded", () => {
    let pressTimer;
    const cancelModal = document.getElementById("cancelModal");
    const cancelModalClose = document.getElementById("cancelModalClose");
    const confirmCancel = document.getElementById("confirmCancel");
    const modalCategoryName = document.getElementById("modalCategoryName");
    let targetCategory = null;

    // 롱프레스 이벤트 등록
    document.querySelectorAll(".category-delete-item").forEach(item => {
        item.addEventListener("touchstart", (e) => {
            pressTimer = setTimeout(() => {
                targetCategory = item;
                const name = item.dataset.name || item.querySelector(".font-medium").textContent.trim();
                modalCategoryName.textContent = `${name}`; // 모달에 카테고리 이름 표시
                cancelModal.classList.remove("hidden");
            }, 600); // 0.6초 이상 누르면 실행
        });

        item.addEventListener("touchend", () => clearTimeout(pressTimer));
        item.addEventListener("touchmove", () => clearTimeout(pressTimer));
    });

    // 모달 닫기
    cancelModalClose.addEventListener("click", (e) => {
        e.stopPropagation();
        cancelModal.classList.add("hidden");
    });

    // 삭제 취소 실행
    confirmCancel.addEventListener("click", async () => {
        const caId = targetCategory.dataset.id;
        const name = modalCategoryName.textContent;
        // 서버에 요청
        const res = await fetch(`/api/community/categories/${caId}/restore`, {
            method: "PUT",
            headers: {"Content-Type": "application/json"}
        });

        let data = null;

        try {
            data = await res.json();
        } catch (_) {
            // JSON 파싱 실패 시 대비
            data = null;
        }

        if (res.ok && data?.success) {
            const restoredCount = Number.isFinite(data.restoredPostCount) ? data.restoredPostCount : 0;
            const msg = `${escapeHtml(name)}가 삭제 취소되었습니다.
                                <br>※ 7일 후 복원됩니다.
                                <br>※ 복원 예정 게시글: ${restoredCount.toLocaleString()}건`;

            showToast(
                `${msg}`,
                null,
                {type: 'success', timeout: 5000}
            );

            cancelModal.classList.add("hidden");

            setTimeout(() => {
                document.getElementById("overlayBlocker").classList.add("hidden");
                location.reload();
            }, 2000);
        } else {
            // 404/409 포함 에러 메시지 표시
            const errMsg =
                (data && data.message)
                || (res.status === 404 ? "해당 카테고리를 찾을 수 없습니다."
                    : res.status === 409 ? "이미 복원된 카테고리입니다."
                        : "실패했습니다. 다시 시도해주세요.");

            showToast(errMsg, null, {type: 'error', timeout: 5000});
        }
    });
});

///

(function () {
    const HOLD_MS = 550; // 길게 누르기 판정 시간
    const categoryList = document.getElementById('categoryList');

    const modal = document.getElementById('colorModal');
    const closeEls = modal.querySelectorAll('[data-close-modal]');
    const hexInput = document.getElementById('hexInput');
    const colorPreview = document.getElementById('colorPreview');
    const hexError = document.getElementById('hexError');
    const saveBtn = document.getElementById('saveColorBtn');
    const colorCategoryName = document.getElementById('colorCategoryName');

    let holdTimer = null;
    let targetBox = null;   // 현재 색 설정할 .category-box
    let targetId = null;    // data-id
    let targetName = null;    // data-name
    let originalHex = null; // 취소 시 복원용(실제 반영은 확인 누를 때만)

    // ===== 유틸: HEX 검증 & 정규화 =====
    const HEX_RE = /^[0-9a-fA-F]{3}$|^[0-9a-fA-F]{6}$/;

    function validHex(v) {
        return HEX_RE.test(v);
    }

    function normalizeHex(v) {
        // 3자리면 6자리로 확장
        if (v.length === 3) {
            return v.split('').map(ch => ch + ch).join('');
        }
        return v.toLowerCase();
    }

    function openModalFor(box) {
        // targetId = box?.getAttribute('data-id');
        targetBox = box;
        targetName = box?.getAttribute('data-name');

        // 기존 색 있으면 읽기
        const current = box?.style.getPropertyValue('--cat-color') || '';
        let hex = '';
        if (current && current.trim().startsWith('#')) {
            hex = current.trim().slice(1); // # 제거
        }
        originalHex = hex;

        hexInput.value = hex;
        colorCategoryName.textContent = targetName;
        colorCategoryName.classList.add('text-blue-500');
        updatePreview();
        saveBtn.disabled = !validHex(hex || '');
        modal.classList.remove('hidden');
    }

    function closeModal() {
        modal.classList.add('hidden');
        // 입력 초기화
        hexInput.value = '';
        hexError.classList.add('hidden');
    }

    function updatePreview() {
        const raw = (hexInput.value || '').trim();
        const ok = validHex(raw);
        if (ok) {
            hexError.classList.add('hidden');
            const hex6 = normalizeHex(raw);
            colorPreview.style.backgroundColor = `#${hex6}`;
            colorCategoryName.classList.remove('text-blue-500');
            colorCategoryName.style.color = `#${hex6}`;

        } else {
            if (raw.length > 0) hexError.classList.remove('hidden');
            else hexError.classList.add('hidden');
            colorPreview.style.backgroundColor = 'transparent';
            colorCategoryName.style.color = '';
            colorCategoryName.classList.add('text-blue-500');
        }
    }

    hexInput.addEventListener('input', () => {
        // # 제거 입력 유도: 사용자가 # 붙여도 문제없게 처리
        if (hexInput.value.startsWith('#')) {
            hexInput.value = hexInput.value.slice(1);
        }
        updatePreview();
        saveBtn.disabled = !validHex((hexInput.value || '').trim());
    });

    // 스크립트에 추가
    const dialog = document.getElementById('colorDialog');

    // 모달 내부에서 발생하는 이벤트는 바깥으로 못 나가게
    ['click', 'mousedown', 'mouseup', 'touchstart', 'touchend', 'pointerdown', 'pointerup']
    .forEach(evt => dialog.addEventListener(evt, e => {
        e.stopPropagation();
    }));

    // 닫기 버튼들에 이벤트 바인딩
    closeEls.forEach(el => el.addEventListener('click', (e) => {
        e.stopPropagation();      // 문서로 못 올라가게
        e.preventDefault();       // 필요시 기본동작 차단
        closeModal();
    }, { capture: true }));     // 캡쳐 단계에서 먼저 먹게

    saveBtn.addEventListener('click', async () => {
        const raw = (hexInput.value || '').trim();
        if (!validHex(raw)) {
            hexError.classList.remove('hidden');
            return;
        }
        const hex6 = normalizeHex(raw);
        // 1) UI 반영
        if (targetBox) {
            targetBox.style.setProperty('--cat-color', `#${hex6}`);
            // 배경/보더 톤 살짝 강조
            targetBox.classList.add('border');
            targetBox.style.borderColor = `#${hex6}20`; // 12.5% 투명도
            targetBox.style.background = `linear-gradient(90deg, #${hex6}0A, transparent 120px)`;
        }

        // 2) 서버 저장(RESTful PUT): /api/categories/{id}/color  예시
        // application.properties 기준 기본 JSON 수용 컨트롤러로 가정
        // 필요시 CSRF/헤더 조정
        if (targetId) {
            try {
                const res = await fetch(`/api/community/categories/${targetId}/color`, {
                    method: 'PUT',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({colorHex: `#${hex6}`}),
                    credentials: 'include'
                });
                if (!res.ok) throw new Error('HTTP ' + res.status);
                showToast(`[${targetName}] 카테고리 색상 저장 완료`, null, { type: 'success', timeout: 5000 });
            } catch (e) {
                // 실패 시 UI 롤백
                if (targetBox) {
                    if (originalHex) {
                        targetBox.style.setProperty('--cat-color', `#${originalHex}`);
                    } else {
                        targetBox.style.removeProperty('--cat-color');
                        targetBox.style.removeProperty('border-color');
                        targetBox.style.removeProperty('background');
                    }
                }
                showToast(`[${targetName}] 카테고리 색상 저장 실패`, null, { type: 'error', timeout: 5000 });
            }
        }
        closeModal();
    });

    // ===== 길게 누르기 핸들러 =====
    function bindHold(box) {
        const start = () => {
            clearTimeout(holdTimer);
            // holdTimer = setTimeout(() => openModalFor(box), HOLD_MS);
            holdTimer = setTimeout(() => {
                targetId = box?.getAttribute('data-id');
                if (targetId === null || targetId === '') {
                    showToast('색상은 저장 후에 변경 가능합니다.', null, { type: 'warning', timeout: 5000 });
                    return; // ❌ 모달 안 열림
                }
                openModalFor(box);   // ✅ 정상일 때만 모달 열기
            }, HOLD_MS);
        };
        const cancel = () => {
            clearTimeout(holdTimer);
            holdTimer = null;
        };

        // 마우스
        box.addEventListener('mousedown', (e) => {
            // 드래그 정렬(커서 모양)과 충돌 피하려면 왼쪽 버튼만
            if (e.button === 0) start();
        });
        ['mouseup', 'mouseleave'].forEach(evt => box.addEventListener(evt, cancel));

        // 터치
        box.addEventListener('touchstart', start, {passive: true});
        ['touchend', 'touchcancel', 'touchmove'].forEach(evt => box.addEventListener(evt, cancel));
    }

    // 초기 바인딩
    Array.from(categoryList.querySelectorAll('.category-box')).forEach(bindHold);

    // 만약 카테고리 DOM이 동적으로 변한다면, 아래처럼 MutationObserver로 자동 바인딩(선택)
    const mo = new MutationObserver((recs) => {
        for (const rec of recs) {
            rec.addedNodes.forEach(node => {
                if (node.nodeType === 1 && node.classList.contains('category-box')) {
                    bindHold(node);
                }
            });
        }
    });
    mo.observe(categoryList, {childList: true, subtree: false});
})();

document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.category-box').forEach(box => {
        const color = box.dataset.color;
        if (color) {
            box.style.setProperty('--cat-color', color);
            box.classList.add('border');
            box.style.borderColor = `${color}20`; // 12.5% 투명도
            box.style.background = `linear-gradient(90deg, ${color}0A, transparent 120px)`;
        }
    });
});

function validateKoreanInput(value) {
    const onlyKorean = /^[가-힣]+$/;

    // 한글만 입력 허용
    if (!onlyKorean.test(value)) {
        showToast('한글만 입력 가능합니다. (최대 4자)', null, { type: 'error', timeout: 5000 });
        return false;
    }

    // 최대 4자 제한
    if (value.length > 4) {
        showToast('한글 4자까지 입력 가능합니다.', null, { type: 'error', timeout: 5000 });
        return false;
    }

    return true; // 검증 통과
}









