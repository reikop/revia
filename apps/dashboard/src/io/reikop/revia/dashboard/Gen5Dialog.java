// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.View;
import android.util.TypedValue;
import io.reikop.revia.i18n.UiText;
import io.reikop.revia.vehicle.Telemetry;
import io.reikop.revia.vehicle.VehicleDash;
import java.util.ArrayList;
import java.util.Locale;

/** Optional display inputs. Kept separate from recording, upload and dashboard enablement. */
final class Gen5Dialog implements DialogInterface.OnDismissListener {
    private static final String[] SPEED = {"", "ems", "tcu", "km/h", "mph", "off"};
    private final AnalysisScreen screen;
    private final SharedPreferences prefs;
    private final Button speed, profile;
    private final TextView live;
    private final AlertDialog dialog;
    private AlertDialog picker;
    private Gen5Profile current;
    private Gen5Details details;

    Gen5Dialog(AnalysisScreen screen) {
        this.screen = screen;
        prefs = screen.getSharedPreferences(AnalysisService.PREFS, 0);
        LinearLayout body = new LinearLayout(screen);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(18, 6, 18, 4);
        TextView info = new TextView(screen);
        info.setText(t("정차 후 속도 단위나 내비 사양을 선택하세요.") + "\n" + t("시험값은 순정 계기와 비교하세요."));
        info.setGravity(Gravity.CENTER);
        info.setTextSize(TypedValue.COMPLEX_UNIT_PX, 18);
        body.addView(info);
        speed = button(body, false);
        profile = button(body, true);
        live = new TextView(screen);
        live.setGravity(Gravity.CENTER);
        live.setTextSize(TypedValue.COMPLEX_UNIT_PX, 19);
        body.addView(live);
        dialog = new AlertDialog.Builder(screen).setTitle(t("차량 신호 시험"))
            .setView(body).setNeutralButton(t("신호 상세"), null).setNegativeButton(t("닫기"), null).create();
        dialog.setOnDismissListener(this);
    }

    private static String t(String s) { return UiText.t(s); }

    private Button button(LinearLayout body, final boolean vehicle) {
        Button b = new Button(screen);
        b.setTextSize(TypedValue.COMPLEX_UNIT_PX, 18);
        b.setAllCaps(false);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pick(vehicle); }
        });
        body.addView(b, new LinearLayout.LayoutParams(-1, -2));
        return b;
    }

    private String label(boolean vehicle, int i) {
        if (vehicle) {
            if (i == 0) return t("사용 안 함");
            Gen5Profile p = Gen5Profiles.ALL[i-1];
            return t(p.model) + " · " + p.variant;
        }
        String key = SPEED[i];
        if ("off".equals(key)) return t("사용 안 함");
        if ("km/h".equals(key) || "mph".equals(key)) return t("순정 속도") + " · " + key;
        if (key.isEmpty() && current == null) return t("C7 사양에 따름");
        String source = key.isEmpty() ? t("계기판 속도") + " · CLU11"
            : "ems".equals(key) ? t("엔진 제어기") + " · EMS11 · km/h" : t("변속기 제어기") + " · TCU12 · km/h";
        return source + (available(i) ? "" : " (" + t("해당 사양에 없음") + ")");
    }

    private boolean available(int i) {
        String key = SPEED[i];
        if ("off".equals(key) || "km/h".equals(key) || "mph".equals(key)) return true;
        return current == null ? key.isEmpty() : current.speedAddress(key) != 0;
    }

    private String key(boolean vehicle) {
        return vehicle ? VehicleDataClient.profileKey() : VehicleDataClient.speedKey();
    }

    private String value(boolean vehicle, int i) {
        return vehicle ? i == 0 ? "" : Gen5Profiles.ALL[i-1].id : SPEED[i];
    }

    private int selected(boolean vehicle) {
        String v = prefs.getString(key(vehicle), "");
        int n = vehicle ? Gen5Profiles.ALL.length + 1 : SPEED.length;
        for (int i = 0; i < n; i++) if (value(vehicle, i).equals(v)) return i;
        return vehicle ? 0 : SPEED.length - 1;
    }

    private void pick(final boolean vehicle) {
        final ArrayList<String> values = new ArrayList<String>();
        ArrayList<String> labels = new ArrayList<String>();
        int n = vehicle ? Gen5Profiles.ALL.length + 1 : SPEED.length;
        for (int i = 0; i < n; i++) {
            if (!vehicle && !available(i)) continue;
            values.add(value(vehicle, i));
            labels.add(label(vehicle, i));
        }
        int checked = values.indexOf(value(vehicle, selected(vehicle)));
        picker = new AlertDialog.Builder(screen)
            .setTitle(t(vehicle ? "차종과 내비 사양" : "속도 입력"))
            .setSingleChoiceItems(labels.toArray(new String[labels.size()]), checked, null)
            .setNegativeButton(t("취소"), null)
            .setPositiveButton(t("적용"), new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int which) {
                    int i = ((AlertDialog)d).getListView().getCheckedItemPosition();
                    if (i < 0) return;
                    prefs.edit().putString(key(vehicle), values.get(i)).apply();
                    refresh();
                }
            }).show();
    }

    void show() {
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (current == null) return;
                details = new Gen5Details(screen, current, current.speedAddress(SPEED[selected(false)]));
                draw();
            }
        });
        refresh();
    }

    private void refresh() {
        int choice = selected(true);
        current = choice == 0 ? null : Gen5Profiles.ALL[choice-1];
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setEnabled(current != null);
        speed.setText(t("속도 입력") + "   " + label(false, selected(false)));
        profile.setText("C7   " + label(true, choice));
        VehicleDataClient.shared(screen).trialScreen(true);
        draw();
    }

    private static String metric(Telemetry data, int signal, long now) {
        Telemetry.Sample v = data.sample(signal, now);
        return v.valid ? String.format(Locale.US, "%.1f", Telemetry.displayValue(signal, v.value)) : "—";
    }

    void draw() {
        if (!dialog.isShowing()) return;
        Telemetry data = VehicleDash.webTelemetry();
        long now = SystemClock.elapsedRealtime();
        int tenths = data.gen5Odometer(now), code = data.gen5Switch(now);
        if (details != null && !details.draw(data, now)) details = null;
        String state = current != null ? "C7 · " + t(data.gen5Receiving(now) ? "신호 수신 중" : "수신 대기") + "\n" : "";
        live.setText(state + metric(data, 7, now) + " km/h    " + metric(data, 0, now) + " rpm    "
            + (tenths < 0 ? "—" : tenths/10 + "." + tenths%10) + " km\n"
            + metric(data, Telemetry.STEERING, now) + "°    " + metric(data, 10, now) + " bar    "
            + t("시동 스위치 코드") + " " + (code < 0 ? "—" : String.valueOf(code)));
    }

    void close() {
        if (picker != null) picker.dismiss();
        if (details != null) details.close();
        dialog.dismiss();
    }

    public void onDismiss(DialogInterface d) {
        VehicleDataClient.shared(screen).trialScreen(false);
    }
}
