package cz.banger.providerstudy;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** User-started, offline synthetic diagnostic only. No persistent user data. */
public final class ManualProbeActivity extends Activity {
    private Button start;
    private TextView result;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);
        TextView heading = new TextView(this);
        heading.setText("BANGER FIT – diagnostika ARM64");
        heading.setTextSize(24);
        layout.addView(heading);
        TextView detail = new TextView(this);
        detail.setText("Test vytváří pouze dočasnou zkušební databázi. Nepoužívá osobní údaje ani internet.");
        detail.setTextSize(16);
        layout.addView(detail);
        start = new Button(this);
        start.setText("Spustit test");
        layout.addView(start);
        result = new TextView(this);
        result.setTextSize(17);
        result.setGravity(Gravity.START);
        result.setTextIsSelectable(true);
        result.setText("Připraveno");
        layout.addView(result);
        scroll.addView(layout);
        setContentView(scroll);
        start.setOnClickListener(v -> execute());
    }

    private void execute() {
        start.setEnabled(false);
        result.setText("Probíhá test…");
        new Thread(() -> {
            Bundle report = SyntheticProviderProbe.run(getApplicationContext(), true);
            StringBuilder output = new StringBuilder("Výsledek: ");
            output.append(report.getString("result", "FAIL"));
            for (String key : new String[]{"abi", "page_size", "cipher_version", "provider", "provider_version", "stage", "error_class"}) {
                if (report.containsKey(key)) output.append('\n').append(key).append(": ").append(report.get(key));
            }
            output.append("\n\nPouze test šifrování; režim kompatibility systému nebyl ověřen.");
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    result.setText(output.toString());
                    start.setEnabled(true);
                }
            });
        }, "synthetic-probe").start();
    }
}
