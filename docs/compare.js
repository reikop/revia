// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
'use strict';
(() => {
  const get = id => document.getElementById(id);
  const lang = document.documentElement.lang === 'en' ? 1 : 0;
  const t = (ko, en) => lang ? en : ko;
  const {groups, labels, overview, models} = JSON.parse(get('signal-data').textContent);
  const ui = get('compare-ui'), table = get('signal-table'), frame = table.parentElement;
  const input = get('gen5-search'), region = get('gen5-region'), category = get('gen5-group');
  const makerFilter = get('gen5-maker');
  const brands = Array.from(get('gen5-brands').children), reviewed = get('gen5-reviewed');
  const compare = get('show-selection'), clear = get('clear-selection'), chosen = get('chosen-models');
  const signalSearch = get('signal-search');
  const known = get('known-only'), diff = get('diff-only'), back = get('back-models');
  const fold = s => s.toLowerCase().replace(/[.\s_·-]/g, '');
  const selected = new Set();
  let brand = '', sort = '', descending = false, details = null, lastFocus, scroll;
  const states = {
    app:  ['✓', t('앱 연동','Linked')],
    test: ['◐', t('시험','Test only')],
    raw:  ['◇', t('원시값','Raw code')],
    check:['•', t('판정용','Internal')],
    off:  ['○', t('미연동','Not linked')],
    no:   ['×', t('경로 없음','Absent')],
    unknown: ['?', t('미확인','Unknown')]
  };
  const rank = Object.keys(states);
  function el(tag, text, style) {
    const node = document.createElement(tag);
    if (text) node.textContent = text;
    if (style) node.className = style;
    return node;
  }
  function button(label, action, style) {
    const node = el('button', label, style);
    node.type = 'button';
    node.addEventListener('click', action);
    return node;
  }
  function status(state, full) {
    const [symbol, label] = states[state];
    const badge = el('span', symbol, 'signal-mark ' + state);
    badge.setAttribute('aria-hidden', 'true');
    const result = el('span', '', 'signal-status');
    result.append(badge, el('span', label, full ? '' : 'visually-hidden'));
    result.title = label;
    return result;
  }
  for (const code of rank) get('signal-legend').lastElementChild.before(status(code, true));
  function model(id, ko, en, variant, region, record, menu, installation) {
    const name = t(ko, en);
    const info = region === 'export' ? variant : id;
    const type = region === 'export' ? t('해외','Export') :
      region === 'economy' ? t('경제형','Economy') :
      region === 'premium' ? t('고급형','Premium') : t('표준형','Standard');
    const year = region === 'export' ? '' : record?.variant || '';
    const option = record?.uvo === true ? 'UVO' : record?.uvo === false ? t('일반형','Non-UVO') : '';
    const optionTerm = record?.uvo === false ? '일반형' : option;
    const powertrain = variant.toLowerCase().match(/phev|hev|ev/)?.[0];
    // Keep variants such as JF_PE visible when a base code like JF is also a model code.
    const variants = variant.split(' / ').flatMap(code => {
      const parts = code.split('_');
      return parts.map((_, i) => fold(parts.slice(0, i + 1).join('')));
    });
    // Export records have signals but no confirmed head unit or installation route.
    const maker = installation?.dataset.maker || 'unknown';
    const alias = maker === 'mobis' ? '모비스' : maker === 'lg' ? '엘지' : '미확인';
    return {id, name, info, type, region, menu, brand:en.split(' ')[0], variant, maker, installation,
      year, option, powertrain, variants, terms:[ko,en,info,variant,type,year,optionTerm,maker,alias].map(fold),
      values:record?.values};
  }
  const items = Array.from(get('gen5-list').children, row => {
    const title = row.querySelector('span'), meta = row.querySelector('small').dataset;
    const variant = meta.codes;
    const suffix = variant === 'JSN' ? ' N' : '';
    const id = row.querySelector('code').textContent;
    const item = model(id, (title.dataset.ko || title.textContent) + suffix, title.dataset.en + suffix,
      variant, row.dataset.region, models[id], row.dataset.menu, row.querySelector('.unit-install'));
    if (meta.product) item.terms.push(fold(meta.product));
    return item;
  });
  for (const [id, data] of Object.entries(models)) {
    if (data.region === 'export') items.push(model(id, data.ko, data.en, data.variant, data.region, data));
  }
  const columns = [overview, ...groups.map(group => group[2])];
  category.add(new Option(t('주요 신호','Key signals'), '0'));
  groups.forEach((g,i) => category.add(new Option(g[lang], String(i+1))));
  if (lang) signalSearch.placeholder = 'Find a signal';
  if (lang) input.placeholder = 'Avante, ADAS.S5AMN.KR';
  function nameBlock(item) {
    const name = el('span', item.name, 'model-title');
    name.append(el('small', item.region === 'export' ? item.type : [item.type, item.option, item.variant, item.year].filter(Boolean).join(' · ')));
    const route = item.installation ? item.installation.cloneNode(true) :
      el('span', t('제조사·설치 미확인','Maker and install unconfirmed'), 'unit-install');
    return [name, el('code', item.info), route];
  }
  function stateOf(item,key) {
    return item.values?.[key] || 'unknown';
  }
  function markCell(item, key, full) {
    const state = stateOf(item, key);
    const cell = el('td');
    cell.title = labels[key][lang] + ' · ' + states[state][1];
    cell.append(status(state, full));
    return cell;
  }
  function syncSelection() {
    compare.disabled = !selected.size;
    compare.textContent = t('선택 비교','Compare') + ' (' + selected.size + ')';
    clear.hidden = chosen.hidden = !selected.size;
    chosen.replaceChildren();
    for (const item of selected) {
      const remove = button(item.info + '  ×', () => {
        selected.delete(item);
        item.check.checked = false;
        item.check.closest('tr').classList.remove('picked');
        syncSelection();
        (chosen.firstElementChild || input).focus();
      });
      remove.setAttribute('aria-label', item.info + t(' 선택 해제',' Remove'));
      chosen.append(remove);
    }
  }
  function modelRow(item, keys) {
    const row = el('tr');
    row.dataset.model = item.id;
    row.classList.toggle('picked', selected.has(item));
    const cell = el('th'), wrapper = el('div', '', 'model-cell');
    cell.scope = 'row';
    const check = item.check = el('input');
    check.type = 'checkbox';
    check.checked = selected.has(item);
    check.setAttribute('aria-label', item.name + ' ' + item.info + t(' 비교',' Compare'));
    check.addEventListener('change', () => {
      if (check.checked) selected.add(item);
      else selected.delete(item);
      row.classList.toggle('picked', check.checked);
      syncSelection();
    });
    const open = button('', e => show([item], e.currentTarget), 'open-model');
    open.append(...nameBlock(item));
    wrapper.append(check,open);
    cell.append(wrapper);
    row.append(cell);
    if (item.values) {
      for (const key of keys) row.append(markCell(item, key, false));
    } else {
      const missing = el('td', t('이 사양의 분석 자료 없음','No record for this variant'), 'no-record');
      missing.colSpan = keys.length;
      row.append(missing);
    }
    return row;
  }
  function results() {
    const raw = input.value.trim().replace(/_kr$/i, '').replace('소렌토', '쏘렌토')
      .replace(/non[ _-]?uvo/ig, '일반형').replace('전기차', 'EV');
    const query = fold(raw), words = raw.split(/\s+/).map(fold);
    const scope = region.value;
    const pool = items.filter(x => (scope === 'all' || (scope === 'kr' ? x.region !== 'export' : x.region === scope))
      && (!brand || brand === x.brand) && (!makerFilter.value || makerFilter.value === x.maker)
      && (!reviewed.checked || x.values));
    const exact = query && pool.some(x => x.variants.includes(query));
    // EV is also a substring of HEV and PHEV. Match separate powertrain words exactly.
    const drive = words.find(word => ['ev','hev','phev'].includes(word));
    const rows = pool.filter(x => exact ? x.variants.includes(query) :
      (!drive || x.powertrain === drive) &&
      (x.terms.some(term => term.includes(query)) || words.every(word => x.terms.some(term => term.includes(word)))));
    // Keep documented matches visible when a family includes many unreviewed variants.
    if (query && !sort) rows.sort((a,b) => Number(!!b.values) - Number(!!a.values));
    if (sort) {
      const score = x => x.values ? rank.indexOf(stateOf(x,sort)) : rank.length;
      rows.sort((a,b) => descending ? score(b)-score(a) : score(a)-score(b));
    }
    return rows;
  }
  function resetTable(caption) {
    table.replaceChildren(el('caption', caption, 'visually-hidden'));
    frame.scrollTo(0,0);
    return table.createTHead().insertRow();
  }
  function empty(msg) {
    get('gen5-empty').textContent = msg;
    get('gen5-empty').hidden = !msg;
    table.hidden = !!msg;
  }
  function list() {
    const rows = results(), keys = columns[category.selectedIndex];
    get('gen5-count').textContent = t(rows.length+'개 사양', rows.length+(rows.length===1?' variant':' variants'));
    get('matrix-tip').textContent = t('항목 이름을 누르면 연동 상태순으로 정렬됩니다.','Select a column heading to sort by status.');
    const header = resetTable(t('내비 모델별 신호 비교','Signals by navigation model'));
    const title = el('th', t('차종 / 내비 모델명','Vehicle / navigation model'));
    title.append(el('small', t('내비 제조사 · 첫 설치 방법','Unit maker · first install'), 'install-heading'));
    title.scope = 'col';
    header.append(title);
    for (const key of keys) {
      const th = el('th');
      th.scope = 'col';
      th.setAttribute('aria-sort',key===sort ? (descending?'descending':'ascending') : 'none');
      const heading = button(labels[key][lang], () => {
        const left = frame.scrollLeft;
        if (sort !== key) { sort = key; descending = false; }
        else if (!descending) descending = true;
        else sort = '';
        list();
        frame.scrollLeft = left;
        get('sort-'+key).focus({preventScroll:true});
      });
      heading.id = 'sort-'+key;
      th.append(heading);
      header.append(th);
    }
    const body = table.createTBody();
    for (const item of rows) body.append(modelRow(item, keys));
    empty(rows.length ? '' : t('일치하는 사양이 없습니다. 검색어나 지역·제조사 조건을 확인하세요.','No matches. Check the search, region and brand filters.'));
  }
  function detail() {
    const header = resetTable(t('선택한 사양의 전체 신호','All signals for selected variants'));
    const first = el('th',t('신호 항목','Signal'));
    first.scope = 'col';
    header.append(first);
    for (const item of details) {
      const th = el('th');
      th.scope = 'col';
      th.append(...nameBlock(item));
      if (item.menu) {
        const label = {
          stdgen5: t('엔지니어링 모드 · STDGEN5 한정','Engineering mode · STDGEN5 only'),
          sorento: t('딜러 키패드와 USB 디버깅','Dealer keypad and USB debugging'),
          lg: t('LG 공통 배포본 · 진입 미확인','Shared LG package · Entry unconfirmed'),
          stinger: t('실차 진입 보고 · 절차 비공개','Entry reported · Steps private'),
          premium: t('고급형 설정 화면 확인','Premium settings screen')
        }[item.menu] || t('엔지니어링 모드 · 진입 미확인','Engineering mode · Entry unconfirmed');
        const link = el('a', label + ' ↗');
        link.href = 'https://github.com/reikop/revia/blob/main/docs/ENGINEERING.md#' + item.menu;
        link.setAttribute('aria-label', item.info + ' · ' + label);
        th.append(link);
      }
      if (!item.values) th.append(el('small', t('자료 없음','No record')));
      header.append(th);
    }
    const query = fold(signalSearch.value);
    let count = 0;
    for (const group of groups) {
      const fields = group[2].filter(key => {
        if (query && ![key,...labels[key]].some(value => fold(value).includes(query))) return false;
        const s = details.map(x => stateOf(x,key));
        if (diff.checked && new Set(s).size === 1) return false;
        return !known.checked || s.some(v => v !== 'no' && v !== 'unknown');
      });
      if (!fields.length) continue;
      const body = table.createTBody(), band = body.insertRow();
      const heading = el('th',group[lang],'signal-section');
      heading.scope = 'rowgroup';
      band.append(heading);
      band.insertCell().colSpan = details.length;
      for (const key of fields) {
        const row = body.insertRow(), label = el('th',labels[key][lang]);
        label.scope = 'row';
        row.append(label);
        for (const item of details) row.append(markCell(item,key,true));
        count++;
      }
    }
    get('detail-heading').textContent = t(count+'개 항목','Signals · '+count);
    get('matrix-tip').textContent = t('시험과 원시값은 일반 계기판 표시와 구분합니다.','Test readings and raw codes are separate from normal gauges.');
    empty(count ? '' : t('조건에 맞는 항목이 없습니다. 보기 조건을 해제해 보세요.','No matching signals. Clear the filters to see all.'));
  }
  function mode(showDetails) {
    get('model-filters').hidden = showDetails;
    get('detail-filters').hidden = !showDetails;
    table.classList.toggle('details',showDetails);
    get('compare-link').hidden = !showDetails;
    const next = new URL(get('language').href);
    if (showDetails) {
      const ids = details.map(item => item.id).join(',');
      next.searchParams.set('compare', ids);
      const url = new URL(location.href);
      url.searchParams.set('compare', ids);
      url.hash = 'support';
      get('compare-link').href = url;
    } else next.searchParams.delete('compare');
    get('language').href = next;
  }
  function show(models, trigger) {
    lastFocus = trigger.id === 'show-selection' ? compare : models[0];
    scroll = [frame.scrollLeft,frame.scrollTop];
    details = models;
    mode(true);
    signalSearch.value = '';
    known.checked = diff.checked = false;
    diff.parentElement.hidden = models.length < 2;
    detail();
    back.focus({preventScroll:true});
    ui.scrollIntoView({block:'nearest'});
  }
  back.addEventListener('click', () => {
    mode(false);
    details = null;
    list();
    frame.scrollTo(...scroll);
    const focus = lastFocus === compare ? compare : lastFocus.check.nextElementSibling;
    focus.focus({preventScroll:true});
    ui.scrollIntoView({block:'nearest'});
  });
  clear.addEventListener('click', () => {
    selected.clear();
    syncSelection();
    list();
    input.focus();
  });
  compare.addEventListener('click', () => show([...selected],compare));
  signalSearch.addEventListener('input',detail);
  known.addEventListener('change',detail);
  diff.addEventListener('change',detail);
  brands.forEach(btn => btn.addEventListener('click', () => {
    brand = btn.dataset.brand;
    brands.forEach(b => b.setAttribute('aria-pressed', b === btn));
    list();
  }));
  input.addEventListener('input',list);
  reviewed.addEventListener('change',list);
  makerFilter.addEventListener('change',list);
  region.addEventListener('change',list);
  category.addEventListener('change', () => {sort = ''; list();});
  syncSelection();
  list();
  get('gen5-list').hidden = true;
  ui.hidden = false;
  // Accept only catalog IDs, also when opening a comparison from a shared URL.
  const ids = new URLSearchParams(location.search).get('compare')?.split(',') || [];
  for (const id of ids) {
    const item = items.find(value => value.id === id);
    if (item) selected.add(item);
  }
  if (selected.size) {
    if ([...selected].some(item => item.region === 'export')) region.value = 'all';
    syncSelection();
    show([...selected], compare);
  }
})();
