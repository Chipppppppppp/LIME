package io.github.chipppppppppp.lime.hooks;

import io.github.chipppppppppp.lime.HookEnv;

public class OutputRequest implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.options.outputCommunication.checked) return;

        env.hookAllMethods(
                env.findClass(Constants.REQUEST_HOOK.className),
                Constants.REQUEST_HOOK.methodName,
                chain -> {
                    env.log(new Communication(Communication.Type.REQUEST, chain.getArg(0).toString(), chain.getArg(1)).toString());
                    return chain.proceed();
                }
        );
    }
}
