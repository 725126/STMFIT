  function toggleDropdown(btn) {
      const menu = btn.nextElementSibling;
      const isOpen = menu.classList.contains("block");
      document.querySelectorAll('.dropdown-menu').forEach(el => el.classList.add('hidden'));
      if (!isOpen) {
        menu.classList.remove('hidden');
        menu.classList.add('block');
      }
    }

    // 바깥 클릭 시 닫기
    document.addEventListener('click', function (e) {
      if (!e.target.closest('.dropdown-menu') && !e.target.closest('button[onclick="toggleDropdown(this)"]')) {
        document.querySelectorAll('.dropdown-menu').forEach(el => el.classList.add('hidden'));
      }
    });