// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import android.app.AlertDialog;
import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import io.reikop.revia.i18n.UiText;
import io.reikop.revia.vehicle.Telemetry;
import java.util.Locale;

/** Keep the chosen C7 slot and CAN source beside each live observation. */
final class Gen5Details {
    private static final int IGNITION_CODE = -1;
    private final AlertDialog dialog;
    private final TextView[] readings = new TextView[Telemetry.LABELS.length + 1];
    private final Gen5Profile profile;
    private final LinearLayout rows;

    Gen5Details(Context context, Gen5Profile profile, int speedAddress) {
        this.profile = profile;
        ScrollView scroll = new ScrollView(context);
        rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(16, 0, 16, 0);
        scroll.addView(rows);
        add(speedAddress, 7);
        add(0x316, 0);
        add(0x5b0, Telemetry.ODOMETER);
        add(0x541, IGNITION_CODE);
        add(0x52a, Telemetry.GEAR_SELECTOR);
        add(0x329, 9, Telemetry.THROTTLE_POS);
        add(0x220, 10, 11, 12);
        add(0x2b0, Telemetry.STEERING, Telemetry.STEERING_SPEED);
        add(0x130, Telemetry.YAW);
        add(0x549, Telemetry.BAT_SOC, Telemetry.BAT_VOLTAGE);
        add(0x044, Telemetry.AMBIENT);
        add(0x386, 3, 4, 5, 6);
        dialog = new AlertDialog.Builder(context)
            .setTitle(UiText.t(profile.model) + " · " + UiText.t("신호 상세"))
            .setView(scroll).setNegativeButton(UiText.t("닫기"), null).show();
    }

    private void add(int address, int... signals) {
        int slot = profile.slot(address);
        if (slot < 0) return;
        String source = String.format(Locale.US, "C7 0x%02X   CAN 0x%03X", slot, address);
        for (int signal : signals) {
            LinearLayout row = new LinearLayout(rows.getContext());
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(8, 6, 8, 6);
            if ((rows.getChildCount() & 1) == 0) row.setBackgroundColor(0x16808080);
            LinearLayout title = new LinearLayout(rows.getContext());
            title.setOrientation(LinearLayout.VERTICAL);
            String key = signal == IGNITION_CODE ? "시동 스위치 코드" : signal == 9 ? "가속 페달"
                : signal == Telemetry.ODOMETER ? "누적거리" : Telemetry.LABELS[signal];
            title.addView(text(UiText.t(key), 18));
            TextView caption = text(source, 14);
            caption.setAlpha(0.78f);
            title.addView(caption);
            row.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
            TextView value = text("—", 21);
            value.setGravity(Gravity.RIGHT);
            row.addView(value);
            readings[signal + 1] = value;
            rows.addView(row);
        }
    }

    private TextView text(String s, int size) {
        TextView view = new TextView(rows.getContext());
        view.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
        view.setText(s);
        return view;
    }

    private static String format(Telemetry data, int signal, long now) {
        if (signal == IGNITION_CODE) {
            int code = data.gen5Switch(now);
            return code < 0 ? "—" : Integer.toString(code);
        }
        if (signal == Telemetry.ODOMETER) {
            int tenths = data.gen5Odometer(now);
            return tenths < 0 ? "—" : tenths / 10 + "." + tenths % 10 + " km";
        }
        Telemetry.Sample sample = data.sample(signal, now);
        if (!sample.valid) return "—";
        float value = Telemetry.displayValue(signal, sample.value);
        String label = Telemetry.label(signal, value);
        if (label != null) return label;
        String pattern = signal == 11 || signal == 12 || signal == Telemetry.BAT_VOLTAGE
            || signal == Telemetry.YAW ? "%.2f %s" : "%.1f %s";
        return String.format(Locale.US, pattern, value, Telemetry.UNITS[signal]);
    }

    boolean draw(Telemetry data, long now) {
        if (!dialog.isShowing()) return false;
        for (int i = 0; i < readings.length; i++) {
            if (readings[i] == null) continue;
            String s = format(data, i - 1, now);
            if (!s.contentEquals(readings[i].getText())) readings[i].setText(s);
        }
        return true;
    }

    void close() { dialog.dismiss(); }
}
