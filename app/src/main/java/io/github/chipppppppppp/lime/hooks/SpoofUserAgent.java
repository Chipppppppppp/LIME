package io.github.chipppppppppp.lime.hooks;

import android.content.Context;

import io.github.chipppppppppp.lime.HookEnv;

public class SpoofUserAgent implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.hostPreferences().getBoolean("android_secondary", false)) return;

        env.hookMethod(env.findClass(Constants.USER_AGENT_HOOK.className),
                Constants.USER_AGENT_HOOK.methodName,
                new Class<?>[]{Context.class},
                chain -> "ANDROID\t32767.2147483647.2147483647"
        );
    }
}
