package io.github.chipppppppppp.lime.hooks;

import android.content.Context;
import android.content.pm.PackageManager;
import android.widget.Toast;

import io.github.chipppppppppp.lime.BuildConfig;
import io.github.chipppppppppp.lime.HookEnv;
import io.github.chipppppppppp.lime.R;
import io.github.chipppppppppp.lime.Utils;

public class CheckHookTargetVersion implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        if (env.options.stopVersionCheck.checked) return;
        env.hookAllMethods(env.findClass("jp.naver.line.android.activity.SplashActivity"),
                "onCreate",
                chain -> {
                    Context context = (Context) chain.getThisObject();
                    PackageManager pm = context.getPackageManager();
                    long versionCode = pm.getPackageInfo(env.packageName, 0).getLongVersionCode();
                    String versionCodeStr = String.valueOf(versionCode);

                    if (!BuildConfig.HOOK_TARGET_VERSION.equals(versionCodeStr)) {
                        Utils.addModuleAssetPath(context);
                        Toast.makeText(context.getApplicationContext(), Utils.str(env.moduleContext(), R.string.incompatible_version, "Incompatible LINE version"), Toast.LENGTH_SHORT).show();
                    }
                    return chain.proceed();
                }
        );
    }
}
