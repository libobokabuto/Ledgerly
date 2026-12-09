/* =========================================================
   简账 · Android 原型交互
   ========================================================= */
(() => {
  const $  = (s, r = document) => r.querySelector(s);
  const $$ = (s, r = document) => [...r.querySelectorAll(s)];

  /* ---------- 日历 ---------- */
  const DAYS = {
    1:  { amt:'325' },
    2:  { amt:'98' },
    3:  { amt:'92' },
    4:  { amt:'76' },
    5:  { amt:'99' },
    6:  { amt:'1.1k' },
    7:  { amt:'86' },
    8:  { amt:'4.4k' },
    9:  { amt:'50' },
    10: { bill:true },
    11: {},
    12: { amt:'32' },
    13: { amt:'18' },
    14: { amt:'64' },
    15: { amt:'120', bill:true },
    16: { amt:'45' },
    17: {},
    18: {},
    19: { amt:'38' },
    20: {},
    21: {},
    22: { amt:'12' },
    23: {},
    24: {},
    25: { bill:true },
    26: {},
    27: {},
    28: {},
    29: {},
    30: {},
    31: {}
  };

  const daysEl = $('#days');
  if (daysEl) {
    const cells = [{ d:null }];
    for (let d = 1; d <= 31; d++) cells.push({ d });
    while (cells.length % 7 !== 0) cells.push({ d:null });

    cells.forEach(({ d }) => {
      const cell = document.createElement('div');
      cell.className = 'day';
      if (d === null) {
        cell.classList.add('day--empty');
      } else {
        const info = DAYS[d] || {};
        cell.innerHTML = `<span>${d}</span>${info.amt ? `<em>${info.amt}</em>` : ''}`;
        if (d === 9) cell.classList.add('day--today');
        if (info.bill) cell.classList.add('day--bill');
      }
      daysEl.appendChild(cell);
    });
  }

  /* ---------- 切屏 ---------- */
  const screens = $$('.screen');
  const navItems = $$('.nav-item');
  let current = 'overview';

  function showScreen(name) {
    if (!['overview', 'calendar', 'report', 'wallet'].includes(name)) return;
    current = name;
    screens.forEach(s => { s.hidden = s.dataset.screen !== name; });
    navItems.forEach(n => n.classList.toggle('is-active', n.dataset.screen === name));
    const activeScreen = screens.find(s => s.dataset.screen === name);
    if (activeScreen) activeScreen.scrollTop = 0;
  }

  $$('button[data-screen]').forEach(el => {
    el.addEventListener('click', () => showScreen(el.dataset.screen));
  });

  /* ---------- toast ---------- */
  const toastEl = $('#toast');
  let toastTimer;
  function toast(msg) {
    toastEl.textContent = msg;
    toastEl.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastEl.classList.remove('show'), 2200);
  }
  $$('[data-toast]').forEach(el => {
    el.addEventListener('click', () => toast(el.dataset.toast));
  });

  /* ---------- 记一笔 ---------- */
  const modal   = $('#modal');
  const amount  = $('#amount');
  const catWrap = $('#catChips');

  function selectIn(group, chip) {
    $$('.chip', group).forEach(c => c.classList.remove('is-on'));
    chip.classList.add('is-on');
  }

  function openSheet({ value = '', cat = '餐饮', instant = false } = {}) {
    modal.hidden = false;
    amount.value = value;
    const chip = $$('.chip', catWrap).find(c => c.textContent.trim() === cat);
    if (chip) selectIn(catWrap, chip);
    if (instant) {
      modal.classList.add('open');
    } else {
      requestAnimationFrame(() => requestAnimationFrame(() => modal.classList.add('open')));
      setTimeout(() => amount.focus({ preventScroll:true }), 300);
    }
  }

  function closeSheet() {
    modal.classList.remove('open');
    setTimeout(() => { modal.hidden = true; }, 300);
  }

  $$('[data-add]').forEach(el => el.addEventListener('click', () => openSheet()));
  const searchBtn = $('#searchBtn');
  if (searchBtn) searchBtn.addEventListener('click', () => toast('搜索：原型里先留个入口'));
  $('#closeSheet').addEventListener('click', closeSheet);
  modal.addEventListener('click', e => {
    if (e.target === modal || e.target.classList.contains('modal-bg')) closeSheet();
  });
  document.addEventListener('keydown', e => {
    if (e.key === 'Escape' && !modal.hidden) closeSheet();
  });

  $$('.quick').forEach(btn => {
    btn.addEventListener('click', () => {
      openSheet({ value: btn.dataset.amount || '', cat: btn.dataset.cat || '餐饮' });
    });
  });

  $$('.chips').forEach(group => {
    $$('.chip', group).forEach(chip => {
      chip.addEventListener('click', () => selectIn(group, chip));
    });
  });

  $('#saveBtn').addEventListener('click', () => {
    const v = parseFloat(amount.value);
    if (!v || v <= 0) { toast('先输入一个金额'); return; }
    const cat = ($('.chip.is-on', catWrap) || {}).textContent || '未分类';
    closeSheet();
    setTimeout(() => toast(`已记一笔 ¥${v.toFixed(2)} · ${cat.trim()}`), 240);
  });

  /* ---------- 截图模式 ---------- */
  const q = new URLSearchParams(location.search);
  if (q.has('shot')) {
    document.documentElement.classList.add('shot');
    if (q.get('shot') === 'record') {
      showScreen('overview');
      openSheet({ value:'15.90', cat:'咖啡', instant:true });
    } else {
      showScreen(q.get('shot'));
    }
  }
})();
