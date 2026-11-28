package io.github.chipppppppppp.lime.hooks;

import io.github.chipppppppppp.lime.HookEnv;

public class Console {
    private final HookEnv env;

    public Console(HookEnv env) {
        this.env = env;
    }

    public void log(Object arg) {
        env.log(String.valueOf(arg));
    }
}
