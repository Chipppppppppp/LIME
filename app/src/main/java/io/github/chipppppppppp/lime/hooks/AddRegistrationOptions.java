package io.github.chipppppppppp.lime.hooks;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import io.github.chipppppppppp.lime.HookEnv;
import io.github.chipppppppppp.lime.R;
import io.github.chipppppppppp.lime.Utils;

public class AddRegistrationOptions implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        env.hookAllMethods(env.findClass(Constants.WELCOME_FRAGMENT),
                "onViewCreated",
                chain -> {
                    Object result = chain.proceed();
                    ViewGroup viewGroup = (ViewGroup) ((ViewGroup) chain.getArg(0)).getChildAt(0);
                    Activity activity = (Activity) viewGroup.getContext();
                    Utils.addModuleAssetPath(activity);

                    SharedPreferences prefs = env.hostPreferences();
                    final String needRefreshText = env.moduleContext().getString(R.string.need_refresh);

                    FrameLayout frameLayout = new FrameLayout(activity);
                    frameLayout.setLayoutParams(new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT));

                    LinearLayout linearLayout = new LinearLayout(activity);
                    FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.WRAP_CONTENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT);
                    layoutParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                    layoutParams.topMargin = Utils.dpToPx(60, activity);
                    linearLayout.setLayoutParams(layoutParams);
                    linearLayout.setOrientation(LinearLayout.VERTICAL);

                    Switch switchSpoofAndroidId = new Switch(activity);
                    switchSpoofAndroidId.setText(env.moduleContext().getText(R.string.switch_spoof_android_id));

                    AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                            .setTitle(env.moduleContext().getText(R.string.options_title));

                    TextView textView = new TextView(activity);
                    textView.setText(env.moduleContext().getText(R.string.spoof_android_id_risk));
                    textView.setPadding(Utils.dpToPx(20, activity), Utils.dpToPx(20, activity), Utils.dpToPx(20, activity), Utils.dpToPx(20, activity));
                    builder.setView(textView);

                    builder.setPositiveButton(env.moduleContext().getText(R.string.positive_button), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            prefs.edit().putBoolean("spoof_android_id", true).commit();
                            Toast.makeText(activity.getApplicationContext(), needRefreshText, Toast.LENGTH_SHORT).show();
                            activity.finish();
                        }
                    });

                    builder.setNegativeButton(env.moduleContext().getText(R.string.negative_button), null);

                    builder.setOnDismissListener(new DialogInterface.OnDismissListener() {
                        @Override
                        public void onDismiss(DialogInterface dialog) {
                            switchSpoofAndroidId.setChecked(false);
                        }
                    });

                    builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
                        @Override
                        public void onCancel(DialogInterface dialog) {
                            switchSpoofAndroidId.setChecked(false);
                        }
                    });

                    AlertDialog dialog = builder.create();

                    switchSpoofAndroidId.setChecked(prefs.getBoolean("spoof_android_id", false));
                    switchSpoofAndroidId.setOnCheckedChangeListener((buttonView, isChecked) -> {
                        if (isChecked) dialog.show();
                        else if (prefs.getBoolean("spoof_android_id", false)) {
                            prefs.edit().putBoolean("spoof_android_id", false).commit();
                            Toast.makeText(activity.getApplicationContext(), needRefreshText, Toast.LENGTH_SHORT).show();
                            activity.finish();
                        }
                    });

                    /*
                    Switch switchAndroidSecondary = new Switch(activity);
                    switchAndroidSecondary.setText(R.string.switch_android_secondary);
                    switchAndroidSecondary.setChecked(prefs.getBoolean("android_secondary", false));
                    switchAndroidSecondary.setOnCheckedChangeListener((buttonView, isChecked) -> {
                        prefs.edit().putBoolean("android_secondary", isChecked).apply();
                        Toast.makeText(activity.getApplicationContext(), needRefreshText, Toast.LENGTH_SHORT).show();
                        activity.finish();
                    });
                    */

                    linearLayout.addView(switchSpoofAndroidId);
                    // linearLayout.addView(switchAndroidSecondary);
                    frameLayout.addView(linearLayout);
                    viewGroup.addView(frameLayout);
                    return result;
                }
        );
    }
}
