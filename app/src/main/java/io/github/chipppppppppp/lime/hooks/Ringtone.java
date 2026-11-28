package io.github.chipppppppppp.lime.hooks;

import android.content.Context;
import android.media.RingtoneManager;
import android.net.Uri;

import io.github.chipppppppppp.lime.HookEnv;

public class Ringtone implements IHook {
    private android.media.Ringtone ringtone = null;
    private boolean isPlaying = false;

    @Override
    public void hook(HookEnv env) throws Throwable {

        if (!env.options.callTone.checked) return;

        env.hookAllMethods(env.findClass(Constants.RESPONSE_HOOK.className),
                Constants.RESPONSE_HOOK.methodName,
                chain -> {
                    Object result = chain.proceed();
                    String paramValue = chain.getArg(1).toString();

                    if (paramValue.contains("type:NOTIFIED_RECEIVED_CALL,") && !isPlaying) {
                        Context context = env.currentApplication().getApplicationContext();
                        if (context != null) {
                            Uri ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
                            ringtone = RingtoneManager.getRingtone(context, ringtoneUri);
                            ringtone.play();
                            isPlaying = true;
                        }

                        if (paramValue.contains("RESULT=REJECTED,") ||
                                paramValue.contains("RESULT=REJECTED,")) {
                            if (ringtone != null && ringtone.isPlaying()) {
                                ringtone.stop();
                                isPlaying = false;
                            }
                        }
                    }
                    return result;
                });

        Class<?> voIPBaseFragmentClass = env.findClass("com.linecorp.voip2.common.base.VoIPBaseFragment");
        env.hookAllMethods(voIPBaseFragmentClass, "onCreate", chain -> {
            if (ringtone != null && ringtone.isPlaying()) {
                ringtone.stop();
                isPlaying = false;
            }
            return chain.proceed();
        });
    }
}
