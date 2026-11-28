package io.github.chipppppppppp.lime.hooks;

import io.github.chipppppppppp.lime.HookEnv;

public class BlockTracking implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        // Disabled: blocking the send side leaves the paired receive call
        // with no source and crashes the app ("receiveSource is not set").
    }
}
