# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Build the public comparison from exact model assignments and reviewed release paths."""
import csv
from pathlib import Path

if __package__:
    from . import gen5_profiles as profiles
else:
    import gen5_profiles as profiles

BASE = Path(__file__).resolve().parents[1] / "docs/compatibility/signals"

# Exact assignments only. A family, product hint or similar foreign model is insufficient.
DOMESTIC = {
    "PDAS.S5AMN.KR": "i30-pd",
    "PDAS.S5AMC.KR": "i30-pd",
    "VFAS.S5AMN.D5KR": "i40-vf-2017",
    "VFAS.S5AMC.D5KR": "i40-vf-2017",
    "VFAS.S5AMN.D4KR": "i40-vf-2017-saloon",
    "VFAS.S5AMC.D4KR": "i40-vf-2017-saloon",
    "VFBS.S5AMC.D5KR": "i40-vf-2018 i40-vf-2018-saloon",
    "TQAS.S5AMN.D5KR": "starex-tq-2018 starex-tq-2018-2d starex-tq-2018-sd-wg",
    "TQBS.S5AMC.KR": "starex-tq-2020",
    "IGAS.S5AMN.KR": "grandeur-ig-standard",
    "IGBS.S5AMN.KR": "grandeur-ig19-standard",
    "IGAS.S5AMC.KR": "grandeur-ig-bluelink",
    "IGBS.S5AMC.KR": "grandeur-ig19-bluelink",
    "NCAS.S5AMN.KR": "maxcruz-nc-2018",
    "NCAS.S5AMC.KR": "maxcruz-nc-2018-bluelink",
    "QXAS.S5AMC.KR": "venue-qx-bluelink",
    "JSAS.S5AMC.KR": "veloster-js-2018",
    "JSNAS.S5AMC.KR": "veloster-js-n-std veloster-js-n-da",
    "TMAS.S5AMC.KR": "santafe-tm-2018",
    "LFAS.S5AMN.KR": "sonata-lf-new-rise",
    "LFAS.S5AMC.KR": "sonata-lf-new-rise-bluelink",
    "LFAH.S5AMN.KR": "sonata-lf-hybrid-hev",
    "LFAH.S5AMC.KR": "sonata-lf-hybrid-hev-bluelink",
    "LFAP.S5AMC.KR": "sonata-lf-hybrid-phev",
    "ADAS.S5AMN.KR": "avante-ad-2017",
    "ADAS.S5AMC.KR": "avante-ad-2017-bluelink",
    "ADBS.S5AMC.KR": "avante-adpe-2019",
    "AEAE.S5AMC.KR": "ioniq-ae-ev",
    "AEAH.S5AMC.KR": "ioniq-ae-hev",
    "AEAP.S5AMC.KR": "ioniq-ae-phev",
    "RBAS.S5AMN.D4AKR": "accent-rb-rb",
    "RBAS.S5AMN.D4KR": "accent-rb-rb4i",
    "RBAS.S5AMN.D5AKR": "accent-rb-rb5a",
    "RBAS.S5AMN.D5KR": "accent-rb-rb5i",
    "OSAS.S5AMN.KR": "kona-os-standard",
    "OSBS.S5AMN.KR": "kona-os19-standard",
    "OSAS.S5AMC.KR": "kona-os-bluelink",
    "OSBS.S5AMC.KR": "kona-os19-bluelink",
    "OSCS.S5AMC.KR": "kona-osse",
    "OSAE.S5AMC.KR": "kona-osev-std kona-osev-da",
    "TLAS.S5AMC.KR": "tucson-tl-2018",
    "YGCS.S5ALN.KR": "k7-standard-2019",
    "JABS.S5ALN.KR": "morning-ja-2019-standard",
    "JACS.S5ALC.KR": "morning-ja-2019-uvo",
}
# Supplementary records do not become GPS models or installation targets.
ECONOMY = {
    "YGBS.S5ALN.KR": ("기아 K7", "Kia K7", "2017", "k7-economy-2017"),
    "JAAS.S5ALN.KR": ("기아 모닝", "Kia Morning", "2017", "morning-ja-2017-economy"),
}
EXPORTS = {
    "carnival-yp-pe-na": "Sedona YP PE · US/CA",
    "carnival-yp-pe-mes": "Sedona YP PE · ME 2018–20",
    "sorento-um-2019-na": "Sorento UM · US/CA 2019",
    "sorento-um-2020-na": "Sorento UM · US/CA 2020",
    "sorento-um-2017-mes": "Sorento UM · ME 2017",
    "sorento-um-2018-mes": "Sorento UM · ME 2018–20",
    "k3-bd-2019-us": "Forte BD 4D · US 2019–21",
    "k3-bd-4d-me": "Forte BD 4D · ME 2018–20",
    "k3-bd-5d-me": "Forte BD 5D · ME 2018–20",
    "k5-jf-2018-us": "Optima JF · US 2018",
    "k5-jf-2019-us": "Optima JF · US 2019–20",
    "k5-jf-2018-hev-us": "Optima JF HEV · US 2018",
    "k5-jf-2019-hev-us": "Optima JF HEV · US 2019–20",
    "k5-jf-2017-me": "Optima JF · ME 2017",
    "k5-jf-2018-me": "Optima JF · ME 2018",
    "k5-jf-2018-hev-me": "Optima JF HEV · ME 2018",
    "sportage-ql-2018-us": "Sportage QL · US 2018",
    "sportage-ql-2019-us": "Sportage QL · US 2019–20",
    "sportage-ql-2021-us": "Sportage QL · US 2021–22",
    "sportage-ql-2017-me": "Sportage QL · ME 2017",
    "sportage-ql-2018-me": "Sportage QL · ME 2018–21",
}

# The only candidate-derived fields eligible for display are the exact inputs
# of the reviewed parser. No other CAN matches are counted, even on the same car.
TRIALS = {k for _, _, keys in profiles.GROUPS for k in keys.split()}
SPEED = {0x4F1: 'cluster_speed', 0x316: 'engine_speed', 0x112: 'tcu_speed'}
# Validation bits are consumed by the parser rather than displayed as gauges.
CHECKS = {'battery_invalid': 'bat_invalid', 'battery_error': 'bat_error', 'speed_unit': 'speed_unit'}
APP = {'공용': 'app', 'LG 전용': 'app', '에코': 'app', '원시값': 'raw', '미연동': 'off', '판정용': 'check'}


def signal_map(car):
    result = {}
    for row in car['rows']:
        if row['kind'] == 'CAN 후보':
            continue
        key = row['key']
        state = APP[row['use']]
        if key not in result or state == 'app':
            result[key] = state
    if car['id'] in TRIALS:
        available = set(profiles.layout(car)[1].values())
        for address, (_, fields) in profiles.SIGNALS.items():
            for key, *_ in fields:
                state = 'app'
                if key == 'speed':
                    key = SPEED[address]
                elif key in CHECKS:
                    key, state = CHECKS[key], 'check'
                elif key in ('odo', 'ign_sw'):
                    key, state = ('odo' if key == 'odo' else 'ignition'), 'test'
                result[key] = state if address in available else 'no'
        result['speed'] = 'app' if available.intersection(SPEED) else 'no'
    if car['id'] == 'k7-standard-2019':
        # The two fields are explicitly absent from this LG layout (koecn.md).
        result.update(active_eco='no', cluster_power='no')
    return result


def comparison(records):
    cars = {car['id']: car for car in profiles.read_data()[0]}
    data = {}

    def add(model, keys, **labels):
        ids = keys.split()
        values = signal_map(cars[ids[0]])
        if any(signal_map(cars[k]) != values for k in ids[1:]):
            raise ValueError('Split the variants of ' + model)
        if model == 'JSNAS.S5AMC.KR':
            # JSN uses its own services. Its data layouts are not selectable C7 trials.
            ids.append('veloster-n-jsn')
            values.update(signal_map(cars['veloster-n-jsn']))
        data[model] = dict(labels, refs=ids, values=values)

    if not set(DOMESTIC) <= {r[2] for r in records}:
        raise ValueError('Signal assignment without an exact domestic model')
    for model, keys in DOMESTIC.items():
        add(model, keys)
    for model, (ko, en, year, key) in ECONOMY.items():
        add(model, key, ko=ko, en=en, variant=year, region='economy')
    for key, variant in EXPORTS.items():
        car = cars[key]
        add(key, key, ko=car['name'], en='Kia '+variant.split(' · ')[0], variant=variant, region='export')
    with (BASE/'gen5-kr.csv').open(encoding='utf-8-sig', newline='') as f:
        catalog = {r['unit'] for r in csv.DictReader(f)}
    if not (set(DOMESTIC) | set(ECONOMY)) <= catalog:
        raise ValueError('Check domestic catalog assignments')
    return data


# Each signal has one row in the detailed comparison. The overview is a shortcut.
OVERVIEW = 'speed rpm odo ignition selector battery_v ambient brake_pressure'.split()
SIGNALS = """
# 주행 / Driving
speed 차량 속도 / Speed
rpm 엔진 RPM / Engine RPM
odo 누적 거리 / Odometer
ignition 시동 신호 / Ignition
selector 변속 레버 / Selector
gear 변속 단수 / Gear
drive_mode 주행 모드 / Drive mode
mode_on 주행 모드 표시 조건 / Drive mode flag
ambient 외기 온도 / Outside temp.
# 속도 입력 / Speed inputs
cluster_speed 계기판 속도 / Cluster speed
engine_speed 엔진 제어기 속도 / Engine ECU speed
tcu_speed 변속기 속도 / TCU speed
speed_unit 속도 단위 코드 / Speed unit code
wheel_fl 좌전륜 속도 / Front left wheel
wheel_fr 우전륜 속도 / Front right wheel
wheel_rl 좌후륜 속도 / Rear left wheel
wheel_rr 우후륜 속도 / Rear right wheel
# 조향·제동 / Steering & brakes
steer 조향각 / Steering angle
steer_rate 조향 속도 / Steering rate
lat_g 횡가속 / Lateral accel.
long_g 종가속 / Longitudinal accel.
yaw_rate 요레이트 / Yaw rate
brake_pressure 브레이크 압력 / Brake pressure
parking_brake 주차 브레이크 / Parking brake
auto_hold 오토 홀드 / Auto hold
# 엔진 / Engine
pedal 가속 페달 / Accelerator
throttle 스로틀 개도 / Throttle
oil 오일 온도 / Oil temp.
coolant 냉각수 온도 / Coolant temp.
intake 흡기 온도 / Intake temp.
idle 공회전 목표 / Target idle
load 엔진 부하 / Engine load
engine_state 엔진 상태 코드 / Engine state
# 연료·효율 / Fuel & economy
afc 평균 연비 / Average economy
ifc 순간 연비 / Instant economy
dte 주행 가능 거리 / Range
dte_warning 주행거리 경고 / Range warning
fuel_rate 연료 유량 / Fuel flow
low_fuel 연료 부족 / Low fuel
active_eco 액티브 ECO / Active ECO
trip_unit 트립 단위 / Trip unit
# 엔진 제어 / Engine control
rail 연료 레일 압력 / Fuel rail pressure
map 흡기 절대압 / Manifold pressure
spark 점화 시기 / Spark timing
trim_short 단기 연료 보정 / Short fuel trim
trim_long 장기 연료 보정 / Long fuel trim
ems_fuel 연료 소비 코드 / Fuel use code
# 전원·배터리 / Power & battery
battery_v 배터리 전압 / Battery voltage
soc 배터리 충전율 / Battery SOC
acc ACC 전원 / ACC power
cluster_power 계기판 전원 / Cluster power
power_code 전원 상태 / Power code
bat_state 배터리 센서 / Battery sensor
bat_error 센서 응답 오류 / Sensor error
bat_invalid 센서 무효 / Invalid sensor
# 타이어 / Tyres
tpms_fl 좌전륜 공기압 / Front left pressure
tpms_fr 우전륜 공기압 / Front right pressure
tpms_rl 좌후륜 공기압 / Rear left pressure
tpms_rr 우후륜 공기압 / Rear right pressure
tyre_fl 좌전륜 온도 / Front left temp.
tyre_fr 우전륜 온도 / Front right temp.
tyre_rl 좌후륜 온도 / Rear left temp.
tyre_rr 우후륜 온도 / Rear right temp.
tpms_warn TPMS 경고 / TPMS warning
# 경고·자세 제어 / Alerts & stability
abs ABS 작동 / ABS active
abs_warn ABS 경고 / ABS warning
acu_dtc ACU 진단 코드 / ACU fault code
tcs 구동력 제어 / TCS active
tcs_off TCS 해제 표시 / TCS off
mil 엔진 경고등 / Check engine
esc 자세 제어 / Stability control
# 도어·조명 / Doors & lights
door 도어 종합 / Door status
driver_door 운전석 문 / Driver door
door_input 문 열림 조건 / Door input
unlock_event 잠금 해제 표시 / Unlock event
unlock_input 잠금 해제 입력 / Unlock input
illumination 조명 / Illumination
tail 미등 / Tail lights
day 주야간 / Day or night
dimmer 계기판 밝기 / Cluster brightness
# 주차·변속 / Parking & shifting
park P 위치 / Park
reverse 후진 / Reverse
rear_camera 후방 화면 / Rear camera
pos_p 보조 P 신호 / P indicator
pos_r 보조 R 신호 / R indicator
pos_n 보조 N 신호 / N indicator
pos_d 보조 D 신호 / D indicator
# 냉난방 / Climate
ac 에어컨 / A/C
heat 난방 / Heating
auto 자동 공조 / Auto climate
dual 좌우 독립 / Dual zone
sync 동기화 / Sync
recirc 내기 순환 / Recirculation
driver_only 운전석 전용 / Driver only
auto_ps 동승석 자동 / Passenger auto
auto_rear 후석 자동 / Rear auto
# 온도·좌석 / Temperature & seats
set_fl 운전석 설정 온도 / Driver set temp.
set_fr 동승석 설정 온도 / Passenger set temp.
set_rl 후석 좌측 설정 온도 / Left rear set temp.
set_rr 후석 우측 설정 온도 / Right rear set temp.
seat_heat_fl 운전석 열선 / Driver heating
seat_heat_fr 동승석 열선 / Passenger heating
seat_vent_fl 운전석 통풍 / Driver ventilation
seat_vent_fr 동승석 통풍 / Passenger ventilation
# 송풍·풍향 / Fans & airflow
fan_main 주 송풍 / Main fan
fan_sub 보조 송풍 / Auxiliary fan
fan_rear 후석 송풍 / Rear fan
air_fl 운전석 풍향 / Driver airflow
air_fr 동승석 풍향 / Passenger airflow
air_rl 후석 좌측 풍향 / Left rear airflow
air_rr 후석 우측 풍향 / Right rear airflow
climate_unit 공조 단위 / Climate unit
# 공기질·유리 / Air quality & glass
def_front 앞유리 성에 제거 / Front defrost
def_rear 뒷유리 열선 / Rear defrost
defog 자동 김서림 제거 / Auto defog
smart_vent 스마트 환기 / Smart vent
air_level 공기질 단계 / Air quality
aqs 공기질 센서 / Air quality sensor
co2 CO₂ 감지 / CO₂ detection
co2_warning CO₂ 경고 / CO₂ alert
ion 이온 클린 / Ion cleaner
# 센서·입력 / Sensors & inputs
sensor_1 온도 센서 1 / Temp. sensor 1
sensor_2 온도 센서 2 / Temp. sensor 2
light_sensor 조도 센서 유무 / Light sensor fitted
pwm 조명 PWM / Light PWM
rheo_duty 조명 펄스 보정 / Light pulse correction
pulse_ch3 채널 3 펄스 / Channel 3 pulse
# 기타 기록 / Other records
hscan_count 신호 레코드 수 / Signal count
body_813d_b14 차체 상태 B14 / Body state B14
body_813d_b15 차체 상태 B15 / Body state B15
body_c40c_b2 차체 메시지 B2 / Body message B2
"""


def payload(records):
    data = comparison(records)
    groups, labels = [], {}
    for line in SIGNALS.strip().splitlines():
        key, text = line.split(' ', 1)
        ko, en = text.split(' / ')
        if key == '#':
            groups.append([ko, en, []])
        else:
            if key in labels:
                raise ValueError('Duplicate field '+key)
            groups[-1][2].append(key)
            labels[key] = [ko, en]
    known = {key for model in data.values() for key in model['values']}
    if known != labels.keys() or not set(OVERVIEW) <= known:
        raise ValueError('Review public labels '+str(known.symmetric_difference(labels)))
    return dict(groups=groups, labels=labels, overview=OVERVIEW, models=data)
