'use strict';
const pages = [
  ["01-overview", "전체 조망", "Overview"],
  ["02-f1", "F1", "F1"],
  ["03-gauges", "게이지", "Gauges"],
  ["04-graphs", "그래프", "Graphs"],
  ["06-taxi", "택시", "Taxi"],
  ["07-records", "기록", "Records"],
  ["08-race", "레이스", "Race"],
  ["09-lambda", "람다", "Lambda"],
  ["10-tacho", "타코", "Tachometer"],
  ["12-night", "나이트", "Night"],
  ["14-hud", "HUD", "HUD"],
  ["15-gcircle", "G 원", "G-circle"],
  ["16-warp", "워프", "Warp"],
  ["17-drag", "드래그", "Drag"],
  ["18-cassette", "카세트", "Cassette"],
  ["19-show", "쇼", "Show"],
  ["20-circuit", "서킷", "Circuit"],
  ["22-retro-6", "레트로", "Retro"],
  ["24-racer", "DF게이지", "DF Gauges"],
  ["25-eco", "ECO", "ECO"],
  ["26-namp", "레트로오디오", "Retro Audio"],
];
const $ = id => document.getElementById(id);
const en = new URLSearchParams(location.search).get('lang') === 'en';
const lang = en ? 'en' : 'ko';
const source = i => 'images/screens/' + lang + '/' + pages[i][0] + '.png';
const label = i => pages[i][en ? 2 : 1];
const number = i => String(i + 1).padStart(2, '0');
if (en) {
  document.documentElement.lang = 'en';
  document.querySelectorAll('#gen5-list span').forEach(el => el.dataset.ko = el.textContent);
  document.title = 'REVIA · Hyundai and Kia factory Gen5 navigation';
  document.querySelectorAll('[data-en]').forEach(el => el.textContent = el.dataset.en);
  document.querySelectorAll('article img').forEach(el => el.src = el.src.replace('/ko/', '/en/').replace('-ko.png', '-en.png'));
  document.querySelector('meta[name="description"]').content = 'Explore 21 REVIA dashboards, Retro Audio and vehicle data collection for Hyundai and Kia factory Gen5 navigation.';
  document.querySelectorAll('.phones img').forEach(img => img.src = img.src.replace('.png', '-en.png'));
  $('language').textContent = '한국어';
  $('language').lang = 'ko';
  $('prev').setAttribute('aria-label','Previous screen');
  $('next').setAttribute('aria-label','Next screen');
}
const examples = [$('example-jsn'), $('example-k5')];
const jsnCaption = $('example-caption').textContent;
function showDetection(index) {
  examples.forEach((button, i) => button.setAttribute('aria-pressed', i === index));
  $('example-screen').src = 'images/gps-' + (index ? '' : 'jsn-') + lang + '.png';
  $('example-screen').alt = examples[index].textContent;
  $('example-caption').textContent = index ?
    (en ? 'Simulated K5 model, LG device and GPS data on an emulator. In-car verification is pending.' :
          '에뮬레이터에 K5 모델명과 LG 기기 정보, 모의 GPS를 입력했습니다. K5 실차 검증은 아직입니다.') : jsnCaption;
}
examples.forEach((button, i) => button.addEventListener('click', () => showDetection(i)));
showDetection(0);
if (en) $('gps-guide').href += '#english';

const gen5Input = $('gen5-search');
const gen5Brands = Array.from($('gen5-brands').children);
const fold = value => value.toLowerCase().replace(/[. _-]/g, '');
const gen5Rows = Array.from($('gen5-list').children, row => {
  const title = row.querySelector('span');
  const brand = title.dataset.en.split(' ')[0];
  const ko = title.dataset.ko || title.textContent;
  const variant = row.querySelector('small').textContent;
  const suffix = variant === 'JSN' ? ' N' : '';
  title.textContent += suffix;
  const code = row.querySelector('code').textContent;
  return {row, brand, variants: variant.split(' / ').map(fold),
    terms: [ko + suffix, title.dataset.en + suffix, code].map(fold)};
});
let brand = '';
function filterGen5() {
  const query = fold(gen5Input.value.trim().replace(/_kr$/i, ''));
  const exactCode = gen5Rows.some(item => item.variants.includes(query));
  let count = 0;
  for (const item of gen5Rows) {
    const matches = exactCode ? item.variants.includes(query) :
      item.terms.some(term => term.includes(query)) || item.variants.some(code => code.includes(query));
    item.row.hidden = Boolean(brand && item.brand !== brand) || !matches;
    if (!item.row.hidden) count++;
  }
  $('gen5-count').textContent = en ? count + (count === 1 ? ' model' : ' models') : '내비 모델 ' + count + '개';
  $('gen5-empty').hidden = count > 0;
  $('gen5-list').scrollTop = 0;
}
gen5Brands.forEach(button => button.addEventListener('click', () => {
  brand = button.dataset.brand;
  gen5Brands.forEach(b => b.setAttribute('aria-pressed', b === button));
  filterGen5();
}));
gen5Input.addEventListener('input', filterGen5);
filterGen5();
const heading = document.querySelector('h1');
const [first,second] = heading.textContent.split('|');
heading.textContent = first;
heading.appendChild(document.createElement('span')).textContent = second;
let current;
const buttons = pages.map((page, i) => {
  const button = document.createElement('button');
  button.className = 'tile';
  const img = new Image(800,480);
  img.loading = 'lazy';
  img.src = source(i);
  img.alt = '';
  const index = document.createElement('i');
  index.textContent = number(i);
  button.append(img,index,label(i));
  button.onclick = () => {
    show(i);
    $('next').focus({preventScroll:true});
    document.querySelector('.viewer').scrollIntoView({block:'center'});
  };
  $('tiles').append(button);
  return button;
});
function show(index) {
  current = (index + pages.length) % pages.length;
  $('hero').src = source(current);
  $('hero').alt = $('name').textContent = label(current);
  $('count').textContent = number(current) + ' / ' + pages.length;
  buttons.forEach((b,i) => b.setAttribute('aria-pressed',i === current));
  $('language').href = '?lang=' + (en ? 'ko' : 'en') + '&view=' + pages[current][0] + location.hash;
}
$('prev').onclick = () => show(current - 1);
$('next').onclick = () => show(current + 1);
document.addEventListener('keydown', e => {
  if (e.altKey || e.ctrlKey || e.metaKey || e.target.closest('input, textarea, #support')) return;
  if (e.key === 'ArrowRight') show(current + 1);
  if (e.key === 'ArrowLeft') show(current - 1);
});
let start;
const display = document.querySelector('.display');
display.addEventListener('touchstart', e => { start = e.touches.length === 1 ? e.touches[0] : null; }, {passive:true});
display.addEventListener('touchcancel', () => { start = null; });
display.addEventListener('touchend', e => {
  if (!start) return;
  const dx = e.changedTouches[0].clientX - start.clientX;
  const dy = e.changedTouches[0].clientY - start.clientY;
  start = null;
  if (Math.abs(dx) > Math.max(45, Math.abs(dy)*1.5)) show(current + (dx < 0 ? 1 : -1));
}, {passive:true});
window.addEventListener('hashchange', () => { $('language').hash = location.hash; });
const chosen = pages.findIndex(p => p[0] === new URLSearchParams(location.search).get('view'));
show(chosen < 0 ? pages.findIndex(p => p[0] === '25-eco') : chosen);
