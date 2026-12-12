package os.wurad.smoke;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class SmokeActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences preferences = getSharedPreferences("smoke", MODE_PRIVATE);
        String version;
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException failure) {
            throw new IllegalStateException(failure);
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.rgb(25, 26, 29));

        TextView title = new TextView(this);
        title.setText("WuradOS Smoke " + version);
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        layout.addView(title);

        TextView counter = new TextView(this);
        counter.setTextColor(Color.WHITE);
        counter.setTextSize(18);
        counter.setText("Сохранённое значение: " + preferences.getInt("count", 0));
        layout.addView(counter);

        Button button = new Button(this);
        button.setText("Увеличить счётчик");
        button.setOnClickListener(view -> {
            int value = preferences.getInt("count", 0) + 1;
            preferences.edit().putInt("count", value).apply();
            counter.setText("Сохранённое значение: " + value);
        });
        layout.addView(button);
        setContentView(layout);
    }
}
