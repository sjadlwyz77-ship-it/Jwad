package apx.apex;

import android.content.Context;
import android.content.Intent;
import android.os.Build;

public final class Agent {
    public static void boot(Context ctx) {
        Intent i = new Intent(ctx, ApexService.class);
        try {
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i);
            else ctx.startService(i);
        } catch (Exception ignored) {
            ctx.startService(i);
        }
    }
}