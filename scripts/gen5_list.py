# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Generate the offline model selector and reference table independently from signal/OTA eligibility."""
import json
import re
from pathlib import Path
from typing import NamedTuple

ROOT = Path(__file__).resolve().parents[1]
BRANDS = {'hyundai': ('현대', 'Hyundai', 'M'), 'kia': ('기아', 'Kia', 'L')}
TYPES = {
    'standard': ('models', '표준형', 'Standard'),
    'economy': ('economy', '경제형', 'Economy'),
    'premium': ('premium', '고급형', 'Premium'),
}
# Exact head units with the reviewed STDGEN5 Settings package. D-Audio Plus is separate.
SHARED_SETTINGS = {'JSNAS.S5AMC.KR', 'ADBS.S5AMC.KR', 'OSBS.S5AMC.KR'}
# The LG download is shared. Do not infer the installed options or vehicle signals.
UM_STANDARD = {'UMAS.S5ALN.KR'}
UM_UVO = {'UMAS.S5ALC.KR', 'UMBS.S5ALC.KR', 'UMCS.S5ALC.KR'}
LG_SHARED = {
    'BDAS.S5ALN.KR', 'DECH.S5ALN.KR', 'TAMAS.S5ALN.KR', 'TAMBS.S5ALN.KR',
    'JABS.S5ALN.KR', 'YBBS.S5ALN.KR', 'QLCS.S5ALN.KR',
    'BDAS.S5ALC.KR', 'BDBS.S5ALC.KR', 'JFCH.S5ALC.KR', 'JFDS.S5ALC.KR',
    'DEAE.S5ALC.KR', 'DEAP.S5ALC.KR', 'DEBE.S5ALC.KR', 'DECH.S5ALC.KR',
    'JACS.S5ALC.KR', 'HMAS.S5ALC.KR', 'HMBS.S5ALC.KR', 'YBCS.S5ALC.KR',
    'QLCS.S5ALC.KR', 'QLDS.S5ALC.KR', 'QLES.S5ALC.KR', 'QLFS.S5ALC.KR',
    'YPCS.S5ALC.KR', 'YPDS.S5ALC.KR',
}
MENU_LABELS = {
    'stdgen5': 'STDGEN5 한정 / STDGEN5 only',
    'sorento': '딜러 키패드만 확인 / Dealer keypad only',
    'lg': '공통 배포본 · 진입 미확인 / Shared package, entry unconfirmed',
    'stinger': '외부 진입 보고 · 절차 비공개 / Entry reported, steps private',
    'premium': '설정 화면만 확인 / Settings screen only',
    'unconfirmed': '미확인 / Unconfirmed',
}


class Installation(NamedTuple):
    """Bilingual catalogue labels. They never grant installation or update eligibility."""
    maker: tuple[str, str]
    method: tuple[str, str]

    def html(self):
        return (f'<span class="unit-install" data-maker="{self.maker[1].lower()}">'
                f'<b data-en="{self.maker[1]}">{self.maker[0]}</b> '
                f'<span data-en="{self.method[1]}">{self.method[0]}</span></span>')


MOBIS = Installation(('모비스', 'Mobis'), ('PC·휴대폰 설치기', 'PC or phone installer'))
LG = Installation(('LG', 'LG'), ('SD카드(시험)', 'SD card (test)'))
P5 = Installation(('미확인', 'Unknown'), ('설치 미지원', 'Unsupported'))
UNCONFIRMED = Installation(('미확인', 'Unknown'), ('설치 미확인', 'Unconfirmed'))


def model_installation(model, lg_models):
    """Use the full Korean catalogue ID, since one vehicle can have both suppliers."""
    parts = model.split('.')
    if len(parts) != 3 or not parts[2].endswith('KR'):
        return UNCONFIRMED
    series = parts[1]
    if series in ('S5AMN', 'S5AMC'):
        return MOBIS
    if series in ('S5ALN', 'S5ALC'):
        return LG if model in lg_models else Installation(LG.maker, UNCONFIRMED.method)
    if series == 'P5BLC':
        return P5
    return UNCONFIRMED


def menu_section(model):
    if model in SHARED_SETTINGS:
        return 'stdgen5'
    if model in UM_STANDARD or model in UM_UVO:
        return 'sorento'
    if model in LG_SHARED:
        return 'lg'
    if model == 'CKCS.S5ALC.KR':
        return 'stinger'
    if model in {'FEAF.P5BLC.KR', 'FECF.P5BLC.KR', 'RJAS.P5BLC.KR', 'RJBS.P5BLC.KR', 'RJCS.P5BLC.KR'}:
        return 'premium'
    return 'unconfirmed'


def catalogue(rows):
    """Keep the factory's type. Some Standard and Economy models share the same series."""
    groups = {kind: [] for kind in TYPES}
    seen = set()
    families = set()
    for row in rows:
        ko, en, letter = BRANDS[row['brand']]
        family = ko + ' ' + row['ko']
        if family in families or not all(re.fullmatch(r'[A-Za-z0-9가-힣 -]+', row[k]) for k in ('ko', 'en')):
            raise ValueError('Invalid vehicle family')
        families.add(family)
        patterns = {'models': r'S5A' + letter + r'[CN][.](D[45]A?)?KR',
                    'economy': r'S5ALN[.]KR', 'premium': r'P5BLC[.]KR'}
        fields = row.keys() - {'brand', 'ko', 'en'}
        if not fields or not fields <= patterns.keys():
            raise ValueError('Invalid model types for ' + family)
        for kind, (field, _, _) in TYPES.items():
            if field not in row:
                continue
            if not row[field]:
                raise ValueError('Missing models for ' + family)
            for model, codes in row[field].items():
                if model in seen or not re.fullmatch(r'[A-Z0-9]+[.]' + patterns[field], model):
                    raise ValueError('Invalid or duplicate model ' + model)
                if not codes or len(codes) != len(set(codes)) or not all(re.fullmatch('[A-Z0-9_]+', c) for c in codes):
                    raise ValueError('Invalid vehicle codes')
                seen.add(model)
                groups[kind].append((family, en + ' ' + row['en'], model, ' / '.join(codes)))
    return groups


def entries(rows):
    """The signal publisher reads Standard models here and assigns Economy records separately."""
    return iter(catalogue(rows)['standard'])


def comparison(groups):
    """The published summary holds item names and availability only. Detailed analysis is kept elsewhere."""
    data = json.loads((ROOT / 'docs/signals.json').read_text(encoding='utf8'))
    keys = [key for _, _, group in data['groups'] for key in group]
    if sorted(keys) != sorted(data['labels']) or not set(data['overview']) <= set(keys):
        raise ValueError('Review signal labels')
    catalog = {r[2]: kind for kind, records in groups.items() for r in records}
    for model, row in data['models'].items():
        if row.get('region', 'standard') != catalog.get(model, 'export'):
            raise ValueError('Unknown or mismatched model ' + model)
        if not set(row['values']) <= set(keys) or not set(row['values'].values()) <= {'app', 'raw', 'off', 'check', 'test', 'no'}:
            raise ValueError('Invalid signal state for ' + model)
    return data


def signal_status(record):
    if not record:
        return '자료 없음 / No record'
    states = record['values'].values()
    if 'app' in states:
        return '앱 연동 / Linked'
    if 'test' in states:
        return '시험 전용 / Test only'
    return '미연동 / Not linked'


def replace_list(text, lines):
    start, end = '<!-- gen5:start -->', '<!-- gen5:end -->'
    if text.count(start) != 1 or text.count(end) != 1 or text.index(start) > text.index(end):
        raise ValueError('Missing or duplicate Gen5 model list')
    return text[:text.index(start)] + '\n'.join([start, *lines, '']) + text[text.index(end):]


def family_table(groups, lang):
    header = ('| 내비 사양 | 모델 수 | 현대 | 기아 |', '| Head unit | Models | Hyundai | Kia |')[lang]
    lines = [header, '| --- | ---: | --- | --- |']
    for kind, records in groups.items():
        names = []
        for brand in BRANDS.values():
            prefix = brand[lang] + ' '
            families = dict.fromkeys(r[lang][len(prefix):] for r in records if r[lang].startswith(prefix))
            names.append(', '.join(families))
        lines.append(f'| {TYPES[kind][lang+1]} | {len(records)} | {names[0]} | {names[1]} |')
    return lines


def lg_table(records, vehicles):
    """Check each LG assignment against a complete model label, independent of runtime decoding."""
    units = {model for _, _, model, _, _ in records if '.S5AL' in model}
    seen = set()
    lines = ['| 차종 / Vehicle | 내비 모델명 / Head unit |', '| --- | --- |']
    for car in vehicles:
        if car['product'] != 'koecn':
            continue
        models = car['models']
        if (not models or not set(models) <= units or len(models) != len(set(models))
                or seen.intersection(models)):
            raise ValueError('Invalid or duplicate LG models for ' + car['ko'])
        seen.update(models)
        labels = ', '.join(f'`{model}`' for model in models)
        lines.append(f"| {car['ko']} / {car['en']} | {labels} |")
    return seen, lines


def display_names(ko, en, codes):
    """Distinguish powertrains in model search without splitting catalogue families."""
    if codes == 'YG_HEV':
        return '기아 올 뉴 K7 하이브리드', 'Kia All New K7 Hybrid'
    if 'HEV' in codes.split('_'):
        return ko + ' 하이브리드', en + ' Hybrid'
    if codes == 'DE_PHEV':
        return ko + ' 플러그인 하이브리드', en + ' Plug-in Hybrid'
    if codes == 'DE_EV':
        return ko + ' EV', en + ' EV'
    return ko, en


def generate(check, stale):
    rows = json.loads((ROOT / 'docs/gen5.json').read_text(encoding='utf8'))
    groups = catalogue(rows)
    records = [(*row, kind) for kind, models in groups.items() for row in models]
    if not records:
        raise ValueError('Missing vehicles')
    signals = comparison(groups)
    vehicles = json.loads((ROOT / 'docs/vehicles.json').read_text(encoding='utf8'))
    lg_models, lg_rows = lg_table(records, vehicles)
    installations = {model: model_installation(model, lg_models) for _, _, model, _, _ in records}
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
    md = ['# REVIA · 국내 5세대 내비 / Korean Gen5 models', '',
          f'차종군 {len(rows)}개 · 내비 모델명 {len(records)}개. 모델 선택은 화면 표시에만 적용됩니다. 설치와 실차 수신은 검증 전입니다.',
          'Model selection affects labels only. Installation and live readings are unverified. [판별 범위 / Identification](GPS.md)', '',
          '같은 차종도 내비 모델명에 따라 제조사와 첫 설치 방법이 다릅니다. 모비스 설치기에는 USB 디버깅 연결이 필요합니다. LG SD카드는 실차 검증 전인 시험용입니다.',
          'Check the full model ID for the supplier and first installation method. Mobis installers require USB debugging. LG SD images are for testing and remain unverified in a vehicle.', '',
          '앱 연동은 하나 이상의 신호를 읽는 경로가 있다는 뜻입니다. 모델별 지원 항목은 [신호 비교표](https://reikop.github.io/revia/#support)에서 확인하세요.',
          'Linked means the app can read at least one signal for this model. [Compare individual signals](https://reikop.github.io/revia/?lang=en#support)', '',
          '[현대 / Hyundai](https://update.hyundai.com/KR/KO/updateNoticeView/software-version) · '
          '[기아 / Kia](https://update.kia.com/KR/KO/updateNoticeView/software-version) · 2026-12-30']
    for kind, models in groups.items():
        _, label, english = TYPES[kind]
        md += ['', f'## {label} / {english} · {len(models)}', '',
               '| 차종 / Vehicle | 내비 모델명 / Model | 차량 코드 / Variant | 신호 / Signals | 내비 제조사 / Maker | 첫 설치 방법 / First install | 엔지니어링 모드 / Engineering mode |',
               '| --- | --- | --- | --- | --- | --- | --- |']
        for ko, en, model, codes in models:
            ko, en = display_names(ko, en, codes)
            status = signal_status(signals['models'].get(model))
            section = menu_section(model)
            menu = MENU_LABELS[section]
            suffix = ' N' if codes == 'JSN' else ''
            maker, method = installations[model]
            supplier = ' / '.join(dict.fromkeys(maker))
            md.append(f'| {ko}{suffix} / {en}{suffix} | {model} | {codes} | {status} | {supplier} | '
                      f'{method[0]} / {method[1]} | [{menu}](ENGINEERING.md#{section}) |')
    # Keep the static lookup usable even without JavaScript. Input characters are restricted by catalogue().
    page = (ROOT / 'docs/index.html').read_text(encoding='utf8')
    items = []
    for ko, en, model, codes, kind in records:
        ko, en = display_names(ko, en, codes)
        _, label, english = TYPES[kind]
        product = ' data-product="koecn"' if model in lg_models else ''
        items.append(f'<li data-region="{kind}" data-menu="{menu_section(model)}">'
                     f'<span data-en="{en}">{ko}</span> <code>{model}</code> '
                     f'<small data-en="{english} · {codes}" data-codes="{codes}"{product}>{label} · {codes}</small> '
                     f'{installations[model].html()}</li>')
    page = replace_list(page, items)
    marker = '<script type="application/json" id="signal-data">'
    if page.count(marker) != 1:
        raise ValueError('Missing or duplicate signal data')
    pos = page.index(marker) + len(marker)
    data = json.dumps(signals, ensure_ascii=False, separators=(',', ':')).replace('<', r'\u003c')
    page = page[:pos] + data + page[page.index('</script>', pos):]
    outputs = {'docs/index.html': page, 'shared/src/io/reikop/revia/common/Models.java': java,
               'docs/GEN5_MODELS.md': '\n'.join(md)+'\n'}
    guide = 'docs/compatibility/koecn.md'
    outputs[guide] = replace_list((ROOT / guide).read_text(encoding='utf8'), lg_rows)
    for lang, rel in enumerate(('README.md', 'README_en.md')):
        outputs[rel] = replace_list((ROOT / rel).read_text(encoding='utf8'), family_table(groups, lang))
    for rel, content in outputs.items():
        path = ROOT / rel
        if not path.exists() or path.read_text(encoding='utf8') != content:
            if check:
                stale.append(rel)
            else:
                path.write_text(content, encoding='utf8')
