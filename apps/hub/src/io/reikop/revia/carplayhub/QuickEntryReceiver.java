// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.carplayhub;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Private receiver restores independent opt-in services after boot/QuickBoot or package replacement. */
public final class QuickEntryReceiver extends BroadcastReceiver {
    public void onReceive(Context context,Intent intent){
        String action=intent==null?null:intent.getAction();
        if(Intent.ACTION_BOOT_COMPLETED.equals(action)||"android.intent.action.MY_PACKAGE_REPLACED".equals(action)
                ||"android.intent.action.QUICKBOOT_POWERON".equals(action)){
            QuickEntryService.restore(context);
            BrightnessService.restore(context);
        }
    }
}
