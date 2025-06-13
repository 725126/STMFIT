        // 장르 버튼 
        const genreButtons = document.querySelectorAll(".genre-btn");

        genreButtons.forEach((btn) => {
            btn.addEventListener("click", () => {
                genreButtons.forEach((b) => {
                    b.classList.remove("bg-[#123458]", "text-white", "border-[#123458]");
                    b.classList.add("bg-white", "text-gray-800", "border");
                });
                btn.classList.remove("bg-white", "text-gray-800", "border");
                btn.classList.add("bg-[#123458]", "text-white", "border-[#123458]");
            });
        });

        // 게임목록 클릭 시 알림창 (임시)
        function openGameModal(name, link, id) {
            alert(`${name}\n링크: ${link}\n게임 ID: ${id}`);
        }

        // 드롭다운 메뉴 
        const selectedValues = {
            sort: '최신',
            status: '전체',
            price: '전체'
        };

        function openBottomSheet(type) {
            closeAllSheets();
            document.getElementById("overlay").classList.remove("hidden");
            document.getElementById(`sheet-${type}`).classList.remove("hidden");

            document.querySelectorAll(`#sheet-${type} .sheet-option`).forEach(el => {
                el.classList.toggle('selected', el.textContent.trim() === selectedValues[type]);
            });
        }

        function closeAllSheets() {
            document.getElementById("overlay").classList.add("hidden");
            ['sort', 'status', 'price'].forEach(id => {
                document.getElementById(`sheet-${id}`).classList.add("hidden");
            });
        }

        function selectOption(type, value) {
            // 값 설정 및 UI 업데이트
            selectedValues[type] = value;
            document.querySelector(`#btn-${type} .selected-text`).textContent = value;

            // closeAllSheets();
            if (type === 'price' && value === '직접 입력') {
                document.getElementById('price-custom-input').classList.remove('hidden');
                return;
            }

            // 직접입력 폼 숨기기
            if (type === 'price') {
                document.getElementById('price-custom-input').classList.add('hidden');
            }

            closeAllSheets();
        }

        function applyCustomPrice() {
            const min = document.getElementById('min-price').value;
            const max = document.getElementById('max-price').value;

            if (!min || !max || parseInt(min) > parseInt(max)) {
                alert('올바른 금액 범위를 입력하세요.');
                return;
            }

            const formatted = `${Number(min).toLocaleString()}원 ~ ${Number(max).toLocaleString()}원`;

            selectedValues['price'] = formatted;
            document.querySelector(`#btn-price .selected-text`).textContent = formatted;

            document.getElementById('price-custom-input').classList.add('hidden');
            closeAllSheets();
        }