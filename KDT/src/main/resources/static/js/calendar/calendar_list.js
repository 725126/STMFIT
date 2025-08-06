// 신작 캘린더 페이지 JS

// 장르 버튼 초기화
document.addEventListener("DOMContentLoaded", function () {
    const defaultBtn = document.querySelector('button.genre-btn[data-genre-en="All"]');
    if (defaultBtn) {
        defaultBtn.click();
    }
});

const calendarEl = document.getElementById('calendar');
const titleEl = document.getElementById('calendarTitle');
const modal = document.getElementById('modal');
const modalDate = document.getElementById('modal-date');
const modalItems = document.getElementById('modal-items');

let current = new Date();
let events = {};

let selectedGenre = "전체";
let demoFilter = false;
let koreanSupportFilter = false;

// 데모 유무 필터
document.querySelectorAll(".demo-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
        // 스타일 토글
        document.querySelectorAll(".demo-btn").forEach(b => {
            b.classList.remove("bg-[#123458]", "text-white");
            b.classList.add("bg-white", "text-gray-800", "border");
        });
        btn.classList.add("bg-[#123458]", "text-white");
        btn.classList.remove("bg-white", "text-gray-800");

        // 문자열 → boolean 변환
        demoFilter = btn.dataset.demo === 'true';
        fetchCalendarData(current.getFullYear(), current.getMonth() + 1);
    });
});

// 한국어 지원 여부 필터
const koToggle = document.getElementById('koToggle');
koToggle.addEventListener('change', () => {
    koreanSupportFilter = !!koToggle.checked;
    fetchCalendarData(current.getFullYear(), current.getMonth() + 1);
});

async function fetchCalendarData(year, month) {
    const formattedMonth = `${year}-${String(month).padStart(2, '0')}`;

    const url = new URL('/api/calendar', window.location.origin);
    url.searchParams.set("yearMonth", formattedMonth);

    if (selectedGenre !== "전체") {
        url.searchParams.set("tags", selectedGenre);
    }

    if (demoFilter !== false) {
        url.searchParams.set("demo", demoFilter);
    }

    if (koreanSupportFilter !== false) {
        url.searchParams.set("korean", koreanSupportFilter);
    }

    const res = await fetch(url);
    const data = await res.json();

    events = data;
    renderCalendar(current);
    updateMonthButtons();
}

// 월별 이동 제한: 기준값 설정
const minDate = new Date(current.getFullYear(), current.getMonth() - 1, 1); // 저번달 1일
const maxDate = new Date(current.getFullYear(), current.getMonth() + 1, 1); // 다음달 1일

// 월별 이동 제한 함수
function updateMonthButtons() {
    const prevBtn = document.getElementById('prevMonth');
    const nextBtn = document.getElementById('nextMonth');

    const prevDate = new Date(current.getFullYear(), current.getMonth() - 1, 1);
    const nextDate = new Date(current.getFullYear(), current.getMonth() + 1, 1);

    prevBtn.disabled = prevDate < minDate;
    nextBtn.disabled = nextDate > maxDate;

    prevBtn.classList.toggle("opacity-50", prevBtn.disabled);
    nextBtn.classList.toggle("opacity-50", nextBtn.disabled);
}

document.getElementById('prevMonth').onclick = () => {
    current.setMonth(current.getMonth() - 1);
    fetchCalendarData(current.getFullYear(), current.getMonth() + 1);
};

document.getElementById('nextMonth').onclick = () => {
    current.setMonth(current.getMonth() + 1);
    fetchCalendarData(current.getFullYear(), current.getMonth() + 1);
};

modal.onclick = e => {
    if (e.target === modal) modal.style.display = 'none';
};

function pad(n) {
    return n < 10 ? '0' + n : n;
}

function renderCalendar(date) {
    calendarEl.innerHTML = '';

    const year = date.getFullYear();
    const month = date.getMonth();
    titleEl.textContent = `${year}년 ${month + 1}월 신작 캘린더`;

    const firstDay = new Date(year, month, 1).getDay();
    const daysInMonth = new Date(year, month + 1, 0).getDate();
    const today = new Date();
    const todayStr = `${today.getFullYear()}-${pad(today.getMonth() + 1)}-${pad(today.getDate())}`;

    const prevDays = firstDay;
    const totalCells = Math.ceil((prevDays + daysInMonth) / 7) * 7;

    for (let i = 0; i < totalCells; i++) {
        const cell = document.createElement('div');
        cell.className = 'calendar-cell';

        if (i >= prevDays && i < prevDays + daysInMonth) {
            const day = i - prevDays + 1;
            const dateStr = `${year}-${pad(month + 1)}-${pad(day)}`;

            if (dateStr === todayStr) cell.classList.add('today');

            const dayEl = document.createElement('div');
            dayEl.className = 'date-number';
            dayEl.textContent = `${day}일`;

            if (i % 7 === 0) dayEl.style.color = '#dc2626';
            if (i % 7 === 6) dayEl.style.color = '#d97706';

            cell.appendChild(dayEl);

            if (events[dateStr]) {
                const isMulti = events[dateStr].length > 1;
                const displayEvents = events[dateStr].slice(0, 2);

                displayEvents.forEach(e => {
                    const box = document.createElement('div');
                    box.className = 'event-box';
                    box.onclick = () => {
                        modal.style.display = 'flex';
                        modalDate.textContent = `${month + 1}월 ${day}일`;
                        modalItems.innerHTML = events[dateStr].map(ev => `
                                  <div class='flex items-center justify-between mb-2 gap-2'>
                                      <div class='flex gap-2 items-start flex-grow truncate'>
                                          <div class='w-1 h-4 bg-[#6366f1] rounded'></div>
                                          <span class='truncate block text-sm' title='${ev.name}'>${ev.name}</span>
                                      </div>
                                      <a href='${ev.gameUrl}' target='_blank' class='flex-grow-0 text-sm text-white bg-[#123458] px-2 py-1 rounded no-white-space'>바로가기</a>
                                  </div>
                                `).join('');
                    };

                    const line = document.createElement('div');
                    line.className = 'event-line';
                    const text = document.createElement('div');
                    text.classList.add('event-text', isMulti ? 'multi' : 'one');
                    text.textContent = e.name;

                    box.appendChild(line);
                    box.appendChild(text);
                    cell.appendChild(box);
                });

                if (events[dateStr].length > 2) {
                    const more = document.createElement('div');
                    more.className = 'text-xs text-gray-500 mt-1 truncate';
                    more.textContent = `+${events[dateStr].length - 2}개`;
                    more.style.cursor = 'pointer';
                    more.onclick = () => {
                        modal.style.display = 'flex';
                        modalDate.textContent = `${month + 1}월 ${day}일`;
                        modalItems.innerHTML = events[dateStr].map(ev => `
                                  <div class='flex items-center justify-between mb-2'>
                                      <div class='flex gap-2 items-start flex-grow truncate'>
                                          <div class='w-1 h-4 bg-[#6366f1] rounded'></div>
                                          <span class='truncate block text-sm' title='${ev.name}'>${ev.name}</span>
                                      </div>
                                      <a href='${ev.gameUrl}' target='_blank' class='text-sm text-white bg-[#123458] px-2 py-1 rounded no-white-space'>바로가기</a>
                                  </div>
                                `).join('');
                    };
                    cell.appendChild(more);
                }
            }
        }
        calendarEl.appendChild(cell);
    }
}

fetchCalendarData(current.getFullYear(), current.getMonth() + 1);