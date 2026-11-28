package io.github.chipppppppppp.lime.hooks;

import android.app.Application;
import android.app.Notification;

import io.github.chipppppppppp.lime.HookEnv;

public class RemoveReplyMute implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.options.removeReplyMute.checked) return;

        env.hookMethod(
                Notification.Builder.class,
                "addAction",
                new Class<?>[]{Notification.Action.class},
                chain -> {
                    Application app = env.currentApplication();
                    Notification.Action a = (Notification.Action) chain.getArg(0);
                    String muteChatString = app.getString(app.getResources().getIdentifier("notification_button_mute", "string", app.getPackageName()));
                    if (muteChatString.equals(a.title)) {
                        return chain.getThisObject();
                    }
                    return chain.proceed();
                }
        );
    }
}
