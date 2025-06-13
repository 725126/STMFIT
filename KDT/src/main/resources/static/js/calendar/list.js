// 신작 캘린더 페이지 JS
const calendarEl = document.getElementById('calendar');
const titleEl = document.getElementById('calendarTitle');
const modal = document.getElementById('modal');
const modalDate = document.getElementById('modal-date');
const modalItems = document.getElementById('modal-items');

let current = new Date();

const events = {
    '2025-06-03': [
        { title: '던전 앤 드래곤즈: 디파이언트 출시', link: 'https://store.steampowered.com/app/234567/DnD_Defiant/' }
    ],
    '2025-06-05': [
        { title: '메트로: 리버레이션 출시', link: 'https://store.steampowered.com/app/345678/Metro_Liberation/' },
        { title: '드래곤볼 Z 카카로트 DLC', link: 'https://store.steampowered.com/app/456789/DBZ_Kakarot_DLC/' },
        { title: '플래닛 코스터2 출시', link: 'https://store.steampowered.com/app/567890/Planet_Coaster_2/' }
    ],
    '2025-06-08': [
        { title: '인디게임 JAM 수상작 릴리즈', link: 'https://store.steampowered.com/app/678901/Indie_Jam_Winner/' }
    ],
    '2025-06-12': [
        { title: '스타듀밸리 2 발매', link: 'https://store.steampowered.com/app/413150/Stardew_Valley/' },
        { title: '디아블로4 확장팩', link: 'https://store.steampowered.com/' }
    ],
    '2025-06-14': [
        { title: '엘든링 확장팩: 그림자 땅', link: 'https://store.steampowered.com/app/234123/Elden_Ring_Shadow/' },
        { title: '테라리아 2 얼리액세스', link: 'https://store.steampowered.com/app/321321/Terraria_2/' }
    ],
    '2025-06-19': [
        { title: '발더스 게이트4 발매', link: 'https://store.steampowered.com/app/1086940/Baldurs_Gate_3/' }
    ],
    '2025-06-23': [
        { title: '에이펙스 시즌 22 시작', link: 'https://store.steampowered.com/app/1172470/Apex_Legends/' },
        { title: '에이전트 오브 엠파이어즈 런칭', link: 'https://store.steampowered.com/app/909999/Agents_Of_Empires/' }
    ],
    '2025-06-29': [
        { title: '라스트 오브 어스 파트2 PC 발매', link: 'https://store.steampowered.com/app/123123/Last_of_Us_2/' }
    ]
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

            if (dateStr === todayStr) {
                cell.classList.add('today');
            }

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
                        modalDate.textContent = `${month}월 ${day}일 ${['일', '월', '화', '수', '목', '금', '토'][i % 7]}요일`;
                        modalItems.innerHTML = events[dateStr].map(ev => `
      <div class='flex items-center justify-between mb-2 gap-2'>
  <div class='flex gap-2 items-start flex-grow truncate'>
    <div class='w-1 h-4 bg-[#6366f1] rounded'></div>
    <span class='truncate block text-sm' title='${ev.title}'>${ev.title}</span>
  </div>
  <a href='${ev.link}' target='_blank' class='flex-grow-0 text-sm text-white bg-[#123458] px-2 py-1 rounded whitespace-nowrap'>바로가기</a>
      </div>
    `).join('');
                    };

                    const line = document.createElement('div');
                    line.className = 'event-line';

                    const text = document.createElement('div');
                    text.classList.add('event-text', isMulti ? 'multi' : 'one');
                    text.textContent = e.title;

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
                        modalDate.textContent = `${day} ${['일', '월', '화', '수', '목', '금', '토'][i % 7]}요일`;
                        modalItems.innerHTML = events[dateStr].map(ev => `
      <div class='flex items-center justify-between mb-2'>
        <div class='flex gap-2 items-start flex-grow truncate'>
          <div class='w-1 h-4 bg-[#6366f1] rounded'></div>
          <span class='truncate block text-sm' title='${ev.title}'>${ev.title}</span>
        </div>
        <a href='${ev.link}' target='_blank' class='text-sm text-white bg-[#123458] px-2 py-1 rounded'>바로가기</a>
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

document.getElementById('prevMonth').onclick = () => {
    current.setMonth(current.getMonth() - 1);
    renderCalendar(current);
};
document.getElementById('nextMonth').onclick = () => {
    current.setMonth(current.getMonth() + 1);
    renderCalendar(current);
};

modal.onclick = e => {
    if (e.target === modal) modal.style.display = 'none';
};

renderCalendar(current);