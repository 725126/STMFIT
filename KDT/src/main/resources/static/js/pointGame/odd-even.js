document.addEventListener('DOMContentLoaded', () => {
    if (window.lucide && typeof lucide.createIcons === 'function') {
        lucide.createIcons();
    }

    const btnOdd = document.getElementById('btnOdd');
    const btnEven = document.getElementById('btnEven');
    const resetBtn = document.getElementById('resetBtn');
    const mobileReset = document.getElementById('mobileReset');
    const resultNumberEl = document.getElementById('resultNumber');
    const resultLabelEl = document.getElementById('resultLabel');
    const resultDisplay = document.getElementById('resultDisplay');
    const placeholder = document.getElementById('placeholderDisplay');
    const feedback = document.getElementById('feedback');
    const historyList = document.getElementById('historyList');
    const emptyHistory = document.getElementById('emptyHistory');
    const mobileSummary = document.getElementById('mobileSummary');
    const diceArea = document.getElementById('diceArea');
    const animWrapper = document.getElementById('animWrapper');

    let history = [];
    let isPlaying = false;

    function updateHistoryUI() {
        if (!historyList) return;
        historyList.innerHTML = '';
        if (history.length === 0) {
            if (emptyHistory) {
                emptyHistory.style.display = 'block';
                historyList.appendChild(emptyHistory);
            }
            return;
        }
        if (emptyHistory) emptyHistory.style.display = 'none';
        history.slice(0, 5).forEach(function (h, i) {
            const card = document.createElement('div');
            card.className = 'flex items-center justify-between border rounded-lg p-3';

            const left = document.createElement('div');
            const time = new Date(h.timestamp).toLocaleTimeString('ko-KR');

            left.innerHTML = `
            <div class="text-sm">${time} <span class="ml-2 text-gray-500 text-xs">(${history.length - i}번째 시도)</span></div>
            <div class="font-semibold">${h.number} - ${h.oddEven}</div>
            <div class="text-xs text-gray-600">선택: ${h.userChoice}</div>
        `;

            const right = document.createElement('div');
            if (h.oddEven === h.userChoice) {
                right.innerHTML = '<div class="text-green-600 font-semibold">성공</div>';
            } else {
                right.innerHTML = '<div class="text-red-500 font-semibold">실패</div>';
            }

            card.appendChild(left);
            card.appendChild(right);
            historyList.appendChild(card);
        });
    }

    function setDisabled(state) {
        [btnOdd, btnEven].forEach(function (b) {
            if (!b) return;
            if (state) b.classList.add('disabled');
            else b.classList.remove('disabled');
        });
        isPlaying = state;
    }

    function getDieSVG(value) {
        const pipMap = {
            1: [[40, 40]],
            2: [[25, 25], [55, 55]],
            3: [[25, 25], [40, 40], [55, 55]],
            4: [[25, 25], [25, 55], [55, 25], [55, 55]],
            5: [[25, 25], [25, 55], [55, 25], [55, 55], [40, 40]],
            6: [[25, 25], [25, 40], [25, 55], [55, 25], [55, 40], [55, 55]]
        };
        let positions = pipMap[value] || [];
        let pips = positions.map(function (p) {
            return '<circle cx=\"' + p[0] + '\" cy=\"' + p[1] + '\" r=\"5\" fill=\"white\" stroke=\"#123458\" stroke-width=\"3\"/>';
        }).join('');
        let svg = ''
            + '<svg viewBox=\"0 0 80 80\" width=\"80\" height=\"80\" style=\"filter: border-radius:16px;\">'
            + '<defs>'
            + '<radialGradient id=\"dieGrad\" cx=\"50%\" cy=\"50%\" r=\"70%\">'
            + '<stop offset=\"0%\" stop-color=\"#f9fafb\"/>'
            + '<stop offset=\"100%\" stop-color=\"#d1d9e6\"/>'
            + '</radialGradient>'
            + '</defs>'
            + '<rect x=\"4\" y=\"4\" width=\"72\" height=\"72\" rx=\"14\" ry=\"14\" fill=\"url(#dieGrad)\" stroke=\"#b0bcd1\" stroke-width=\"3\"/>'
            + pips
            + '</svg>';
        return svg;
    }

    function play(choice) {
        let uId = document.querySelector('.userId').value;
        if (isPlaying) return;
        setDisabled(true);
        if (feedback) feedback.style.display = 'none';
        if (placeholder) placeholder.style.display = 'none';
        if (resultDisplay) resultDisplay.style.display = 'none';
        if (resultDisplay) resultDisplay.style.transform = '';
        if (diceArea) diceArea.innerHTML = '';

        let diceEl = document.getElementById('dice');
        if (!diceEl) {
            diceEl = document.createElement('div');
            diceEl.id = 'dice';
            diceEl.className = 'flex items-center justify-start w-24 h-24';
            if (diceArea) diceArea.appendChild(diceEl);
        }

        // 배팅금액 가져오기 (숫자로 변환, 없으면 기본 100)
        const betInput = document.getElementById('betAmount');
        let betAmount = 100;
        if (betInput) {
            betAmount = parseInt(betInput.value, 10);
            if (isNaN(betAmount) || betAmount < 1) betAmount = 100;
        }

        checkBalance(uId, betAmount)
            .then(isEnough => {
                if (!isEnough) return;

                let rollCount = 0;
                const maxRolls = 8;
                const interval = setInterval(() => {
                    const randomFace = Math.floor(Math.random() * 6) + 1;
                    diceEl.innerHTML = getDieSVG(randomFace);
                    rollCount++;
                    if (rollCount >= maxRolls) {
                        clearInterval(interval);
                        const finalDie = Math.floor(Math.random() * 6) + 1;
                        diceEl.innerHTML = getDieSVG(finalDie);
                        const odd = finalDie % 2 === 1;
                        const actual = odd ? '홀' : '짝';

                        if (resultNumberEl) resultNumberEl.textContent = finalDie;
                        if (resultLabelEl) resultLabelEl.textContent = actual;
                        if (resultDisplay) {
                            resultDisplay.style.display = 'flex';
                            resultDisplay.style.transform = 'scale(0.85)';
                            setTimeout(() => {
                                resultDisplay.style.transition = 'transform 300ms ease';
                                resultDisplay.style.transform = 'scale(1)';
                            }, 50);
                        }

                        let resultScore;
                        if (choice === actual) {
                            // 성공: 배팅금액 x2
                            resultScore = betAmount * 2;
                            if (feedback) {
                                feedback.innerHTML = `<span class="font-medium">나의 선택:</span> ${choice} <span class="ml-2 text-green-600 font-semibold">맞음</span><br>
                                          <span>획득 점수: +${resultScore} pts</span>`;
                            }
                        } else {
                            // 실패: 획득 0
                            resultScore = 0;
                            if (feedback) {
                                feedback.innerHTML = `<span class="font-medium">나의 선택:</span> ${choice} <span class="ml-2 text-red-600 font-semibold">틀림</span><br>
                                          <span>획득 점수: ${resultScore} pts</span>`;
                            }
                        }

                        feedback.style.display = 'block';

                        console.log(uId);

                        // 여기에 실제 잔액 반영 로직이 있다면 추가해야 함 (예: balance 업데이트)
                        fetch(`/api/point/odd?uId=${encodeURIComponent(uId)}&betAmount=${encodeURIComponent(betAmount)}&point=${encodeURIComponent(resultScore)}`)
                            .then(res => {
                                if (!res.ok) {
                                    console.log('응답 헤더:', res.headers);
                                    console.log('응답 상태:', res.status);
                                    console.log('응답 URL:', res.url);
                                    return res.text().then(text => {
                                        throw new Error('서버 응답 오류: ' + text);
                                    });
                                }
                                return res.text();
                            })
                            .then(data => {
                                const balanceEl = document.getElementById('balance-label');
                                if (balanceEl) {
                                    balanceEl.textContent = `${data} pts`; // 실시간으로 값 반영
                                }
                            })
                            .catch(err => console.error('페이지 로딩 오류 (fetch 자체 오류):', err));

                        history.unshift({
                            number: finalDie,
                            oddEven: actual,
                            userChoice: choice,
                            timestamp: Date.now(),
                            bet: betAmount,
                            score: resultScore
                        });
                        if (history.length > 50) history = history.slice(0, 50);
                        updateHistoryUI();
                        if (mobileSummary) mobileSummary.textContent = `최근 결과: ${finalDie} (${actual})`;
                        setDisabled(false);
                    }
                }, 100);
            });
    }

    if (btnOdd) btnOdd.addEventListener('click', function () {
        play('홀');
    });
    if (btnEven) btnEven.addEventListener('click', function () {
        play('짝');
    });
    if (resetBtn) resetBtn.addEventListener('click', function () {
        if (animWrapper) animWrapper.innerHTML = '';
        if (diceArea) diceArea.innerHTML = '';
        if (resultDisplay) resultDisplay.style.display = 'none';
        if (resultDisplay) resultDisplay.style.transform = '';
        if (placeholder) placeholder.style.display = 'flex';
        if (feedback) feedback.style.display = 'none';
        if (mobileSummary) mobileSummary.textContent = '최근 결과: 대기 중';
        history = [];
        updateHistoryUI();
        setDisabled(false);
    });
    if (mobileReset) mobileReset.addEventListener('click', function () {
        if (resetBtn) resetBtn.click();
    });

    updateHistoryUI();
});

function checkBalance(uId, betAmount) {
    return fetch(`/api/point/moneyCheck?uId=${encodeURIComponent(uId)}&betAmount=${encodeURIComponent(betAmount)}`)
        .then(res => {
            if (!res.ok) {
                return res.text().then(text => {
                    throw new Error('서버 응답 오류: ' + text);
                });
            }
            return res.json(); // Boolean 리턴
        })
        .then(result => {
            if (!result) {
                alert("잔액이 부족합니다.");
                return false;  // false로 반환
            }
            return true; // 잔액 충분
        })
        .catch(err => {
            console.error("잔액 확인 중 오류:", err);
            return false; // 오류 시 잔액 부족으로 처리
        });
}