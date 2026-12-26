package cz.recker.nakupniseznamy;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(LockPlugin.class);
        registerPlugin(DrivePlugin.class);
        super.onCreate(savedInstanceState);
    }
}
