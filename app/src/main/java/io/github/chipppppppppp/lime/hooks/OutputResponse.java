package io.github.chipppppppppp.lime.hooks;

import io.github.chipppppppppp.lime.HookEnv;

public class OutputResponse implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.options.outputCommunication.checked) return;

        env.hookAllMethods(
                env.findClass(Constants.RESPONSE_HOOK.className),
                Constants.RESPONSE_HOOK.methodName,
                chain -> {
                    Object result = chain.proceed();
                    env.log(new Communication(Communication.Type.RESPONSE, chain.getArg(0).toString(), chain.getArg(1)).toString());
                    return result;
                }
        );
    }
}
