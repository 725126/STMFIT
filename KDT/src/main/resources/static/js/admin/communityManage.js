let searchTimeout = null;

function onSearch(query) {
    clearTimeout(searchTimeout);

    const initialList = document.getElementById("initialCommunityList");
    const searchList = document.getElementById("searchResultList"); // 검색 결과 컨테이너
    const spinner = document.getElementById("loadingSpinner");

    // 로딩 스피너 표시
    spinner.classList.remove("hidden");

    searchTimeout = setTimeout(() => {
        if (!query.trim()) {
            // 검색어 없으면
            searchList.innerHTML = ""; // 검색 결과 초기화
            searchList.style.display = "none";
            initialList.style.display = "block"; // 초기 리스트 다시 보여줌

            spinner.classList.add("hidden");
            return;
        }

        // 검색어 있을 때 ajax 요청
        fetch(`/api/communityManage/findCommunity?query=${encodeURIComponent(query)}`)
            .then(res => res.json())
            .then(data => {
                initialList.style.display = "none"; // 초기 리스트 숨김
                searchList.style.display = "block"; // 검색 결과 보여줌

                searchList.innerHTML = ""; // 초기화

                data.forEach(c => {
                    const item = document.createElement("div");
                    item.className = "bg-white rounded-2xl border border-gray-200 px-4 py-3 flex flex-col gap-3";
                    item.innerHTML = `
            <div class="flex justify-between items-center">
              <a href="/community/list/${c.appid}" class="text-sm font-semibold text-gray-900 truncate max-w-[70%] flex items-center gap-1">
                <span class="ml-1 truncate">${c.name} - </span>
                <span class="ml-1 truncate">${c.gameName}</span>
              </a>
              <span class="text-[11px] text-gray-400 whitespace-nowrap">${formatDate(c.regDate)}</span>
            </div>
            <div class="flex justify-between items-center">
              <span class="inline-flex items-center gap-1 text-xs px-2 py-1 rounded-full bg-red-100 text-red-600 font-medium">
                <i data-lucide="alert-circle" class="w-4 h-4"></i> 미처리
              </span>
            </div>`;
                    searchList.appendChild(item);
                });

                // lucide 아이콘 다시 렌더링
                lucide.createIcons();
            })
            .catch(err => console.error(err))
            .finally(() => {
                spinner.classList.add("hidden");
            });
    }, 300);
}

function formatDate(dateStr) {
    const date = new Date(dateStr);
    const yyyy = date.getFullYear();
    const mm = String(date.getMonth() + 1).padStart(2, "0");
    const dd = String(date.getDate()).padStart(2, "0");
    return `${yyyy}.${mm}.${dd}`;
}
