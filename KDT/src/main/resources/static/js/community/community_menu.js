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
function showInviteEdit() {
    document.getElementById("inviteDisplay").classList.add("hidden");
    document.getElementById("inviteEditBtn").classList.add("hidden");
    document.getElementById("inviteInputArea").classList.remove("hidden");
    document.getElementById("inviteInput").value = ""; // 또는 기존 링크로 초기값 설정
}

// 편집 취소
function cancelInviteEdit() {
    document.getElementById("inviteInputArea").classList.add("hidden");
    document.getElementById("inviteDisplay").classList.remove("hidden");
    document.getElementById("inviteEditBtn").classList.remove("hidden");
}

function confirmInviteEdit() {
    const input = document.getElementById("inviteInput").value.trim();
    if (input === "") return showToast("초대링크를 입력해주세요.");

    document.getElementById("inviteLink").textContent = `초대링크: ${input}`;
    document.getElementById("inviteInputArea").classList.add("hidden");
    document.getElementById("inviteDisplay").classList.remove("hidden");
}

// *** 디스코드 링크 복사 ***
function copyInviteLink() {
    const linkText = document.getElementById("inviteLink").textContent.replace("초대링크: ", "").trim();

    navigator.clipboard.writeText(linkText).then(() => {
        showToast("복사되었습니다.");
    }).catch(err => {
        showToast("복사에 실패했습니다. 다시 시도해주세요.");
        console.error(err);
    });
}

// *** 카테고리 수정 ***
const categoryList = document.getElementById('categoryList');
const modal = document.getElementById('confirmModal');
const MAX_CATEGORIES = 15;

document.addEventListener('DOMContentLoaded', () => {
    bindDeleteButtons();
    new Sortable(categoryList, {
        animation: 150,
        handle: '.cursor-move',
        onEnd: updateOrderNumbers
    });
});

function updateOrderNumbers() {
    const orderNumbers = categoryList.querySelectorAll('.order-number');
    orderNumbers.forEach((el, i) => {
        el.textContent = `${i + 1}.`;
    });
}

function bindDeleteButtons() {
    document.querySelectorAll('.delete-btn').forEach(btn => {
        btn.onclick = function (e) {
            e.stopPropagation();
            const item = e.target.closest('.cursor-move');
            if (item) {
                categoryList.removeChild(item);
                updateOrderNumbers();
            }
        };
    });
}

function addCategory() {
    const input = document.getElementById('newCategory');
    const value = input.value.trim();
    if (!value) return;

    const totalCount = categoryList.children.length;
    if (totalCount >= MAX_CATEGORIES) {
        showToast(`카테고리는 최대 ${MAX_CATEGORIES}개까지 추가할 수 있어요.`);
        return;
    }

    const index = categoryList.children.length + 1;
    const div = document.createElement('div');
    div.setAttribute('data-id', '');
    div.setAttribute('data-name', value);
    div.className = 'flex justify-between items-center bg-white p-3 rounded border cursor-move';
    div.innerHTML = `
        <span><span class="order-number me-2">${index}.</span> ${value}</span>
        <button class="text-red-500 delete-btn"><i class="bi bi-trash"></i></button>
      `;
    categoryList.appendChild(div);
    input.value = '';
    updateOrderNumbers();
    bindDeleteButtons();

    // 아코디언 콘텐츠 높이 재설정
    const accordionContent = document.getElementById('accordionContent1');
    if (accordionContent.classList.contains('open')) {
        accordionContent.style.maxHeight = accordionContent.scrollHeight + 'px';
    }
}

function confirmSave() {
    modal.classList.remove('hidden');
    modal.classList.add('flex');
}

function closeModal() {
    modal.classList.remove('flex');
    modal.classList.add('hidden');
}

function saveCategories(cid) {
    closeModal();

    const list = document.querySelectorAll('#categoryList > div');
    const result = Array.from(list).map((el, i) => {
        const caId = el.dataset.id || null;
        const caName = el.dataset.name || null;
        return {
            cid,
            caId,
            sortOrder: i + 1,
            caName
        };
    });

    console.log(result);

    fetch(`/api/community/category/save/${cid}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(result)
    })
        .then(res => {
            if (res.ok) {
                showToast("저장 완료!");
            } else {
                showToast("저장 실패 😢");
            }
        })
        .catch(err => {
            showToast("에러 발생: " + err);
        });
}
