#!/usr/bin/env python3
"""Publish the same vehicle list in both READMEs and the static Pages site."""
import argparse
import json
from html import escape
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
START = '<!-- vehicles:start -->'
END = '<!-- vehicles:end -->'
HEAD = ('차종', '내비 제품명', '지원 상태'), ('Vehicle', 'Head unit', 'Status')
STATUS = {
    'samples_needed': ('데이터 수집 필요', 'Samples needed'),
    'development': ('개발 중', 'In development'),
    'testing': ('실차 검증 중', 'In-car testing'),
    'verified': ('실차 확인', 'Verified in vehicle'),
    'full': ('완벽 호환', 'Fully compatible'),
}


def rows(vehicles):
    seen = set()
    yield list(zip(*HEAD))
    for car in vehicles:
        code = car['product']
        if not re.fullmatch(r'[a-zA-Z0-9_-]+', code):
            raise ValueError(f'Invalid product code: {code}')
        names = (car['ko'], car['en'])
        if any(not n.strip() or any(c in n for c in '|\r\n<>') for n in names):
            raise ValueError(f'Invalid model name for {code}')
        if car['status'] == 'full':
            evidence = car.get('evidence', '')
            if not re.fullmatch(r'[A-Za-z0-9_-]+[.]md', evidence) or not (
                    ROOT / 'docs/compatibility' / evidence).is_file():
                raise ValueError('Full compatibility requires a vehicle test report: ' + code)
        key = code, names[0]
        if key in seen:
            raise ValueError(f'Duplicate vehicle: {key}')
        seen.add(key)
        yield [names, (code, code), STATUS[car['status']]]


def render(table, target):
    verified = sum(row[-1] in (STATUS['verified'], STATUS['full']) for row in table[1:])
    counts = (f'REVIA 실차 확인 완료 · {verified}개 차종', f'REVIA in-car verifications · {verified}')
    lines = [START]
    if target == 'html':
        lines.append(f'<strong data-en="{counts[1]}">{counts[0]}</strong>')
        lines.append('<table class="vehicles">')
        for i, row in enumerate(table):
            tag = 'th' if i == 0 else 'td'
            cells = ''.join(f'<{tag} data-en="{escape(en)}">{escape(ko)}</{tag}>'
                            for ko, en in row)
            lines.append('<tr>' + cells + '</tr>')
        lines.append('</table>')
    else:
        lines.extend([f'**{counts[target]}**', ''])
        for i, row in enumerate(table):
            values = [cell[target] for cell in row]
            if i:
                values[1] = '`' + values[1] + '`'
            lines.append('| ' + ' | '.join(values) + ' |')
            if not i:
                lines.append('| --- | --- | --- |')
    return '\n'.join(lines + [END])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true')
    args = parser.parse_args()
    vehicles = json.loads((ROOT / 'docs/vehicles.json').read_text(encoding='utf-8'))
    table = list(rows(vehicles))
    stale = []
    # JSN already has an implemented signal map. New profiles require vehicle checks.
    enabled = sorted({v['product'] for v in vehicles
                      if v['product'] == 'jsn_kr' or v['status'] in ('verified', 'full')})
    condition = '||'.join(f'"{code}".equals(product)' for code in enabled) or 'false'
    product = ROOT / 'apps/dashboard/src/io/reikop/revia/dashboard/VehicleProduct.java'
    source = product.read_text(encoding='utf-8')
    begin = source.index('        return ', source.index('static boolean dashboardDefault('))
    end = source.index(';', begin)
    generated = source[:begin] + '        return ' + condition + source[end:]
    if generated != source:
        if args.check:
            stale.append(product.name)
        else:
            product.write_text(generated, encoding='utf-8')
    for file, target in [('README.md', 0), ('README_en.md', 1), ('docs/index.html', 'html')]:
        path = ROOT / file
        original = path.read_text(encoding='utf-8')
        if original.count(START) != 1 or original.count(END) != 1:
            raise ValueError('Missing or duplicate vehicle list in ' + file)
        start = original.index(START)
        end = original.index(END, start) + len(END)
        updated = original[:start] + render(table, target) + original[end:]
        if updated != original:
            if args.check:
                stale.append(file)
            else:
                path.write_text(updated, encoding='utf-8')
    if stale:
        raise SystemExit('Run python3 scripts/vehicle_list.py to update ' + ', '.join(stale))


if __name__ == '__main__':
    main()
