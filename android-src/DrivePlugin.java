package cz.recker.nakupniseznamy;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.android.gms.auth.api.identity.AuthorizationRequest;
import com.google.android.gms.auth.api.identity.AuthorizationResult;
import com.google.android.gms.auth.api.identity.Identity;
import com.google.android.gms.common.api.Scope;
import java.util.Collections;

/** Access to the app's own hidden folder on the user's Google Drive. */
@CapacitorPlugin(name = "Drive")
public class DrivePlugin extends Plugin {

    private ActivityResultLauncher<IntentSenderRequest> launcher;
    private PluginCall waiting;

    @Override
    public void load() {
        launcher = getActivity().registerForActivityResult(new ActivityResultContracts.StartIntentSenderForResult(), activityResult -> {
            PluginCall call = waiting;
            waiting = null;
            if (call == null) return;
            try {
                answer(call, Identity.getAuthorizationClient(getActivity()).getAuthorizationResultFromIntent(activityResult.getData()));
            } catch (Exception e) {
                call.reject(e.getMessage());
            }
        });
    }

    /** Returns an access token; asks the user only when "interactive" is true. */
    @PluginMethod
    public void token(PluginCall call) {
        boolean interactive = Boolean.TRUE.equals(call.getBoolean("interactive", false));
        AuthorizationRequest request = AuthorizationRequest.builder()
            .setRequestedScopes(Collections.singletonList(new Scope("https://www.googleapis.com/auth/drive.appdata")))
            .build();
        Identity.getAuthorizationClient(getActivity())
            .authorize(request)
            .addOnSuccessListener(result -> {
                if (!result.hasResolution()) {
                    answer(call, result);
                } else if (interactive) {
                    waiting = call;
                    launcher.launch(new IntentSenderRequest.Builder(result.getPendingIntent().getIntentSender()).build());
                } else {
                    call.reject("sign-in needed");
                }
            })
            .addOnFailureListener(e -> call.reject(e.getMessage()));
    }

    private void answer(PluginCall call, AuthorizationResult result) {
        if (result.getAccessToken() == null) call.reject("no token");
        else call.resolve(new JSObject().put("token", result.getAccessToken()));
    }
}
