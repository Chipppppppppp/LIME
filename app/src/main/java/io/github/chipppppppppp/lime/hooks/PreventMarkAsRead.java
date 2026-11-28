package io.github.chipppppppppp.lime.hooks;

import io.github.chipppppppppp.lime.HookEnv;

public class PreventMarkAsRead implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.options.preventMarkAsRead.checked) return;

        env.hookAllMethods(
                env.findClass(Constants.REQUEST_HOOK.className),
                Constants.REQUEST_HOOK.methodName,
                chain -> {
                    Object[] args = chain.getArgs().toArray();
                    if (args[0].toString().equals("sendChatChecked")) {
                        args[0] = "noop";
                    }
                    return chain.proceed(args);
                }
        );
    }
}
