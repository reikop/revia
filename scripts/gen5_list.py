# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Generate the offline model selector and reference table independently from signal/OTA eligibility."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BRANDS = {'hyundai': ('현대', 'Hyundai', 'M'), 'kia': ('기아', 'Kia', 'L')}


def entries(rows):
    seen = set()
    for row in rows:
        ko, en, letter = BRANDS[row['brand']]
        if not row['models'] or not all(re.fullmatch(r'[A-Za-z0-9가-힣 -]+', row[k]) for k in ('ko', 'en')):
            raise ValueError('Invalid vehicle family')
        for model, codes in row['models'].items():
            if not re.fullmatch(r'[A-Z0-9]+[.]S5A' + letter + r'[CN][.](D[45]A?)?KR', model) or model in seen:
                raise ValueError('Invalid or duplicate model ' + model)
            if not codes or len(codes) != len(set(codes)) or not all(re.fullmatch('[A-Z0-9_]+', c) for c in codes):
                raise ValueError('Invalid vehicle codes')
            seen.add(model)
            yield ko+' '+row['ko'], en+' '+row['en'], model, ' / '.join(codes)


def comparison(records):
    """The published summary holds item names and availability only. Detailed analysis is kept elsewhere."""
    data = json.loads((ROOT / 'docs/signals.json').read_text(encoding='utf8'))
    keys = [key for _, _, group in data['groups'] for key in group]
    if sorted(keys) != sorted(data['labels']) or not set(data['overview']) <= set(keys):
        raise ValueError('Review signal labels')
    catalog = {r[2] for r in records}
    for model, row in data['models'].items():
        if 'region' not in row and model not in catalog:
            raise ValueError('Unknown model ' + model)
        if not set(row['values']) <= set(keys) or not set(row['values'].values()) <= {'app', 'raw', 'off', 'check', 'test', 'no'}:
            raise ValueError('Invalid signal state for ' + model)
    return data


def generate(check, stale):
    rows = json.loads((ROOT / 'docs/gen5.json').read_text(encoding='utf8'))
    records = list(entries(rows))
    if not records:
        raise ValueError('Missing vehicles')
    java = '''// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
// Generated from docs/gen5.json. Display labels only, never a decoder or update target.
package io.reikop.revia.common;

final class Models {
    private Models(){}
    static final String[][] ROWS={
''' + ''.join('        {'+', '.join(json.dumps(x,ensure_ascii=False) for x in row)+'},\n' for row in records) + '''    };
    static int find(String model){
        for(int i=0;i<ROWS.length;i++)if(ROWS[i][2].equalsIgnoreCase(model))return i;
        return -1;
    }
}
'''
    md = ['# REVIA GPS · 국내 표준형 5세대 / Korean Standard Gen5', '',
          f'차종군 {len(rows)}개 · 내비 모델명 {len(records)}개. 모델명은 화면 표시용입니다. 설치와 차량 신호는 미검증입니다.',
          'These model labels do not certify installation or live vehicle data. [시험 범위 / Trial scope](GPS.md)', '',
          '[현대 / Hyundai](https://update.hyundai.com/KR/KO/updateNoticeView/software-version) · '
          '[기아 / Kia](https://update.kia.com/KR/KO/updateNoticeView/software-version) · 2026-12-26', '',
          '| 차종 / Vehicle | 내비 모델명 / Model | 차량 코드 / Variant |', '| --- | --- | --- |']
    md += [f'| {ko} / {en} | {m} | {codes} |' for ko,en,m,codes in records]
    # Keep the static lookup usable even without JavaScript. Input characters are restricted by entries().
    page = (ROOT / 'docs/index.html').read_text(encoding='utf8')
    start, end = '<!-- gen5:start -->', '<!-- gen5:end -->'
    if page.count(start) != 1 or page.count(end) != 1 or page.index(start) > page.index(end):
        raise ValueError('Missing or duplicate GPS model list')
    items = [f'<li><span data-en="{en}">{ko}</span> <code>{model}</code> <small>{codes}</small></li>'
             for ko, en, model, codes in records]
    page = page[:page.index(start)] + '\n'.join([start, *items, '']) + page[page.index(end):]
    marker = '<script type="application/json" id="signal-data">'
    if page.count(marker) != 1:
        raise ValueError('Missing or duplicate signal data')
    pos = page.index(marker) + len(marker)
    data = json.dumps(comparison(records), ensure_ascii=False, separators=(',', ':')).replace('<', r'\u003c')
    page = page[:pos] + data + page[page.index('</script>', pos):]
    for rel, content in [('docs/index.html', page), ('shared/src/io/reikop/revia/common/Models.java', java), ('docs/GEN5_MODELS.md', '\n'.join(md)+'\n')]:
        path = ROOT / rel
        if not path.exists() or path.read_text(encoding='utf8') != content:
            if check:
                stale.append(rel)
            else:
                path.write_text(content, encoding='utf8')
