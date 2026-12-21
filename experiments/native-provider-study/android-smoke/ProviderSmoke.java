package cz.banger.providerstudy;

import android.app.Activity;
import android.app.Instrumentation;
import android.os.Bundle;

/** The strict CI probe still requires a genuine 16 KiB runtime. */
public final class ProviderSmoke extends Instrumentation {
    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        start();
    }

    @Override public void onStart() {
        Bundle result = SyntheticProviderProbe.run(getTargetContext(), false);
        finish("PASS".equals(result.getString("result")) ? Activity.RESULT_OK : Activity.RESULT_CANCELED, result);
    }
}
