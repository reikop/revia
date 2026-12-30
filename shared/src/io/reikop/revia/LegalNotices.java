// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.widget.TextView;
import io.reikop.revia.i18n.UiText;
import java.io.IOException;
import java.io.InputStreamReader;

/** Both vehicle apps use the embedded texts. Only read a document when opened. */
public final class LegalNotices {
    private LegalNotices() {}

    public static void show(final Activity activity) {
        final String[] files;
        try {
            files = activity.getAssets().list("licenses");
        } catch (IOException error) {
            unavailable(activity);
            return;
        }
        if (files == null || files.length == 0) {
            unavailable(activity);
            return;
        }
        // Holo truncates a standard dialog title after two lines on the 800×480 display.
        TextView header = new TextView(activity);
        header.setTextSize(15);
        header.setPadding(16, 12, 16, 10);
        header.setText("REVIA © 2026 reikop\nhttps://github.com/reikop/revia\n"
                + UiText.t("개인 사용 무료 · 판매·유료 설치·재배포 금지"));
        new AlertDialog.Builder(activity)
            .setCustomTitle(header)
            .setItems(files, new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    open(activity, files[which]);
                }
            })
            .setNegativeButton(UiText.t("닫기"), null).show();
    }

    private static void open(Activity activity, String file) {
        try {
            InputStreamReader reader = new InputStreamReader(activity.getAssets().open("licenses/" + file), "UTF-8");
            StringBuilder text = new StringBuilder();
            try {
                char[] buffer = new char[2048];
                int count;
                while ((count = reader.read(buffer)) != -1) text.append(buffer, 0, count);
            } finally {
                reader.close();
            }
            new AlertDialog.Builder(activity).setTitle(file).setMessage(text.toString())
                .setPositiveButton(UiText.t("닫기"), null).show();
        } catch (IOException error) {
            unavailable(activity);
        }
    }

    private static void unavailable(Activity activity) {
        new AlertDialog.Builder(activity).setTitle(UiText.t("라이선스"))
            .setMessage(UiText.t("고지문을 열 수 없습니다.") + "\nhttps://github.com/reikop/revia")
            .setPositiveButton(UiText.t("닫기"), null).show();
    }
}
