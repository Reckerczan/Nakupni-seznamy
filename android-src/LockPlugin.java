package cz.recker.nakupniseznamy;

import android.app.KeyguardManager;
import android.content.Context;
import android.os.Build;
import androidx.biometric.BiometricManager.Authenticators;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Unlocking with a fingerprint, or with the phone's PIN, pattern or password. */
@CapacitorPlugin(name = "Lock")
public class LockPlugin extends Plugin {

    @PluginMethod
    public void available(PluginCall call) {
        KeyguardManager km = (KeyguardManager) getContext().getSystemService(Context.KEYGUARD_SERVICE);
        call.resolve(new JSObject().put("available", km != null && km.isDeviceSecure()));
    }

    /** Hides the app's content in the list of recent apps while the lock is on (Android 13+). */
    @PluginMethod
    public void hidePreview(PluginCall call) {
        boolean hide = Boolean.TRUE.equals(call.getBoolean("hide", false));
        getActivity().runOnUiThread(() -> {
            if (Build.VERSION.SDK_INT >= 33) getActivity().setRecentsScreenshotEnabled(!hide);
            call.resolve();
        });
    }

    @PluginMethod
    public void authenticate(PluginCall call) {
        getActivity().runOnUiThread(() -> {
            try {
                BiometricPrompt prompt = new BiometricPrompt(
                    getActivity(),
                    ContextCompat.getMainExecutor(getContext()),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            call.resolve(new JSObject().put("ok", true));
                        }

                        @Override
                        public void onAuthenticationError(int code, CharSequence message) {
                            call.resolve(new JSObject().put("ok", false));
                        }
                    }
                );
                prompt.authenticate(
                    new BiometricPrompt.PromptInfo.Builder()
                        .setTitle("Nákupní seznamy")
                        .setSubtitle(call.getString("reason", "Odemkněte aplikaci"))
                        .setAllowedAuthenticators(Authenticators.BIOMETRIC_WEAK | Authenticators.DEVICE_CREDENTIAL)
                        .build()
                );
            } catch (Exception e) {
                call.reject(e.getMessage());
            }
        });
    }
}
