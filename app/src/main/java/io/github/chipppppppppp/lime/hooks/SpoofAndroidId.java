package io.github.chipppppppppp.lime.hooks;

import android.content.ContentResolver;
import android.provider.Settings;

import io.github.chipppppppppp.lime.HookEnv;

public class SpoofAndroidId implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.hostPreferences().getBoolean("spoof_android_id", false)) return;

        env.hookMethod(Settings.Secure.class,
                "getString",
                new Class<?>[]{ContentResolver.class, String.class},
                chain -> {
                    if (chain.getArg(1).toString().equals(Settings.Secure.ANDROID_ID)) {
                        return "0000000000000000";
                    }
                    return chain.proceed();
                }
        );
    }
}
