/* =========================================================
   掌心账本 · prototype interactions
   ========================================================= */
(() => {
  const $  = (sel, root = document) => root.querySelector(sel);
  const $$ = (sel, root = document) => [...root.querySelectorAll(sel)];

  /* ---------- tiny brand glyphs (drawn, not copied logos) ---------- */
  const GLYPHS = {
    spark:   '<path d="M12 3.2v17.6M3.2 12h17.6M5.8 5.8l12.4 12.4M18.2 5.8L5.8 18.2" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round"/>',
    x:       '<path d="M4.8 4.8l14.4 14.4M19.2 4.8L4.8 19.2" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round"/>',
    play:    '<path d="M9.2 6.4l8.6 5.6-8.6 5.6z" fill="currentColor" stroke="none"/>',
    sparkle: '<path d="M12 2.6c.55 4.7 3.7 7.85 8.4 8.4-4.7.55-7.85 3.7-8.4 8.4-.55-4.7-3.7-7.85-8.4-8.4 4.7-.55 7.85-3.7 8.4-8.4z" fill="currentColor" stroke="none"/>',
    note:    '<path d="M6.2 9.4c3.8-1.1 7.9-.6 11.2 1.4M6.8 12.9c3-.9 6.4-.4 9 1.1M7.4 16.2c2.3-.7 4.8-.4 6.8.8" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round"/>',
    cloud:   '<path d="M7.4 18.6h8.8a4.3 4.3 0 0 0 .4-8.6 6 6 0 0 0-11.5 1.6 3.7 3.7 0 0 0 2.3 7z" fill="currentColor" stroke="none"/>',
    flame:   '<path d="M12.7 2.9c.2 2.9-2 4.5-3.2 6.2-1.6 2.3-1.3 5.3.7 7 2.1 1.8 5.3 1.4 6.9-.7 1.8-2.5.6-5-.5-6.9-.7-1.2-1.2-2.4-1-3.8-1.2.5-2.2 1.4-2.9 2.5z" fill="currentColor" stroke="none"/>',
    code:    '<path d="M9 7.5l-4.5 4.5L9 16.5M15 7.5l4.5 4.5L15 16.5" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>',
    u:       '<path d="M7.2 5v8.4a4.8 4.8 0 0 0 9.6 0V5" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round"/>',
    telecom: '<path d="M17.3 6.6a7.2 7.2 0 1 0 0 10.8" fill="none" stroke="currentColor" stroke-width="2.3" stroke-linecap="round"/><circle cx="17.4" cy="12" r="1.1" fill="currentColor"/>'
  };

  const glyph = (name) =>
    `<svg viewBox="0 0 24 24" aria-hidden="true">${GLYPHS[name] || ''}</svg>`;

  /* ---------- mock data ---------- */
  const SUBS = [
    { id:'claude',  name:'Claude Max 5x',  date:'12月10日 周四', amount:'834',  dec:'31', orig:'$124.99', icon:'spark',   brand:'#E8613C', bg:'#f7e8d6' },
    { id:'x',       name:'X Premium',      date:'12月14日 周一', amount:'35',   dec:'00', orig:'$4.99',   icon:'x',       brand:'#141414', bg:'#e6ebf1' },
    { id:'yt',      name:'YouTube 家庭',   date:'12月6日 周日',  amount:'88',   dec:'00', orig:'$12.99',  icon:'play',    brand:'#EF3B2F', bg:'#f4e1dd' },
    { id:'gemini',  name:'Gemini Advanced',date:'12月23日 周三', amount:'145',  dec:'00', orig:'$19.99',  icon:'sparkle', brand:'#4B6BFB', bg:'#e5e8f5' },
    { id:'spotify', name:'Spotify 家庭',   date:'12月28日 周一', amount:'58',   dec:'00', orig:'$9.99',   icon:'note',    brand:'#17B45B', bg:'#e0efe4' },
    { id:'cf',      name:'Cloudflare Pro', date:'12月25日 周五', amount:'145',  dec:'00', orig:'$20.00',  icon:'cloud',   brand:'#F48120', bg:'#f6ebdc' }
  ];

  const deck = $('#deck');
  let active = 0;
  let cards = [];

  SUBS.forEach((s, i) => {
    const el = document.createElement('article');
    el.className = 'deck-card';
    el.style.setProperty('--bg', s.bg);
    el.innerHTML = `
      <div class="dc-top">
        <div class="dc-icon" style="background:${s.brand}">${glyph(s.icon)}</div>
        <h3>${s.name}</h3>
        <p>${s.date}</p>
      </div>
      <span class="notch notch--l"></span>
      <span class="notch notch--r"></span>
      <div class="dc-perf"></div>
      <div class="dc-bottom">
        <div class="dc-amt">¥${s.amount}<span class="dec">.${s.dec}</span></div>
        <div class="dc-orig">${s.orig}</div>
      </div>`;
    el.addEventListener('click', () => {
      if (active === i) return;
      active = i;
      layoutDeck();
    });
    deck.appendChild(el);
    cards.push(el);
  });

  const FAN = [
    { x:0,    y:0,   r:0,    s:1,    z:40 },
    { x:66,   y:-5,  r:6.5,  s:.965, z:30 },
    { x:111,  y:-17, r:12.5, s:.93,  z:20 },
    { x:144,  y:-31, r:18.5, s:.90,  z:10 }
  ];

  function layoutDeck() {
    const n = cards.length;
    cards.forEach(el => {
      let d = cards.indexOf(el) - active;
      if (d > n / 2) d -= n;
      if (d < -n / 2) d += n;
      const far = Math.min(Math.abs(d), 3);
      const c = FAN[far];
      const sign = d === 0 ? 1 : Math.sign(d);
      el.style.transform =
        `translate(${c.x * sign}px, ${c.y}px) rotate(${c.r * sign}deg) scale(${c.s})`;
      el.style.zIndex = c.z;
      el.classList.toggle('is-front', d === 0);
    });
  }
  layoutDeck();

  /* ---------- ruler ticks ---------- */
  const ticks = $('#ticks');
  for (let i = 0; i < 41; i++) ticks.appendChild(document.createElement('i'));

  /* ---------- calendar grid ---------- */
  const CAL_ICONS = {
    1:  ['telecom', '#2C6FD1'],
    4:  ['x',       '#141414'],
    6:  ['play',    '#EF3B2F'],
    10: ['spark',   '#E8613C'],
    20: ['u',       '#2F5BD0'],
    23: ['sparkle', '#4B6BFB'],
    24: ['flame',   '#F26B21'],
    25: ['cloud',   '#F48120'],
    26: ['cloud',   '#2F8BE6'],
    28: ['note',    '#17B45B'],
    29: ['code',    '#141414']
  };

  const daysEl = $('#days');
  const cells = [{ day:null }];
  for (let d = 1; d <= 31; d++) cells.push({ day:d });
  while (cells.length % 7 !== 0) cells.push({ day:null });

  cells.forEach(({ day }) => {
    const cell = document.createElement('div');
    if (day === null) {
      cell.className = 'day day--empty';
    } else {
      cell.className = 'day';
      const app = CAL_ICONS[day];
      if (app) {
        cell.classList.add('day--icon');
        cell.innerHTML =
          `<span class="chip" style="--brand:${app[1]}">${glyph(app[0])}</span>`;
      } else {
        cell.textContent = day;
      }
      if (day === 4) cell.classList.add('day--today');
      if (day === 1) {
        cell.classList.add('day--sticker');
        cell.innerHTML =
          `<span class="sticker"><span class="chip" style="--brand:#2C6FD1">${glyph('telecom')}</span></span>`;
      }
    }
    daysEl.appendChild(cell);
  });

  /* ---------- screen switching ---------- */
  const phone = $('#phone');
  const screens = $$('.screen');
  const tabs = $$('.tab');

  function showScreen(name) {
    if (name !== 'overview' && name !== 'calendar') {
      toast(name === 'report' ? '报告页：路线图第 2 阶段' : '钱包页：路线图第 2 阶段');
      return;
    }
    phone.dataset.screen = name;
    screens.forEach(s => { s.hidden = s.dataset.screen !== name; });
    tabs.forEach(t => t.classList.toggle('is-active', t.dataset.target === name));
  }

  tabs.forEach(t => t.addEventListener('click', () => showScreen(t.dataset.target)));

  /* ---------- toast ---------- */
  const toastEl = $('#toast');
  let toastTimer;
  function toast(msg) {
    toastEl.textContent = msg;
    toastEl.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastEl.classList.remove('show'), 2200);
  }

  /* ---------- add sheet ---------- */
  const modal = $('#modal');
  const closeModal = () => {
    modal.classList.remove('open');
    setTimeout(() => { modal.hidden = true; }, 300);
  };
  const openModal = () => {
    modal.hidden = false;
    requestAnimationFrame(() => requestAnimationFrame(() => modal.classList.add('open')));
  };

  $('#addBtn').addEventListener('click', openModal);
  $('#modalClose').addEventListener('click', closeModal);
  modal.addEventListener('click', e => { if (e.target === modal) closeModal(); });
  document.addEventListener('keydown', e => {
    if (e.key === 'Escape' && !modal.hidden) closeModal();
  });
  $('#saveBtn').addEventListener('click', () => {
    closeModal();
    setTimeout(() => toast('已保存「ChatGPT Plus」· 原型演示'), 240);
  });
  $$('.seg button').forEach(b => b.addEventListener('click', () => {
    $$('.seg button').forEach(x => x.classList.remove('is-on'));
    b.classList.add('is-on');
  }));
  $$('.orb')[0].addEventListener('click', () => toast('订阅管理：下一屏再展开'));
  $('.search-btn').addEventListener('click', () => toast('搜索：原型里先留个入口'));

  /* ---------- screenshot mode: ?shot=overview|calendar ---------- */
  const q = new URLSearchParams(location.search);
  if (q.has('shot')) {
    document.documentElement.classList.add('shot');
    showScreen(q.get('shot') === 'calendar' ? 'calendar' : 'overview');
  }
})();
