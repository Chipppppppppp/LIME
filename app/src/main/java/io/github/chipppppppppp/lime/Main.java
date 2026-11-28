package io.github.chipppppppppp.lime;

import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;

import io.github.chipppppppppp.lime.hooks.AddRegistrationOptions;
import io.github.chipppppppppp.lime.hooks.Archived;
import io.github.chipppppppppp.lime.hooks.AutomaticBackup;
import io.github.chipppppppppp.lime.hooks.BlockTracking;
import io.github.chipppppppppp.lime.hooks.CheckHookTargetVersion;
import io.github.chipppppppppp.lime.hooks.Constants;
import io.github.chipppppppppp.lime.hooks.EmbedOptions;
import io.github.chipppppppppp.lime.hooks.IHook;
import io.github.chipppppppppp.lime.hooks.KeepUnread;
import io.github.chipppppppppp.lime.hooks.KeepUnreadLSpatch;
import io.github.chipppppppppp.lime.hooks.ModifyRequest;
import io.github.chipppppppppp.lime.hooks.ModifyResponse;
import io.github.chipppppppppp.lime.hooks.NaviColor;
import io.github.chipppppppppp.lime.hooks.OutputRequest;
import io.github.chipppppppppp.lime.hooks.OutputResponse;
import io.github.chipppppppppp.lime.hooks.PreventMarkAsRead;
import io.github.chipppppppppp.lime.hooks.PreventUnsendMessage;
import io.github.chipppppppppp.lime.hooks.ReadChecker;
import io.github.chipppppppppp.lime.hooks.RedirectWebView;
import io.github.chipppppppppp.lime.hooks.RemoveAds;
import io.github.chipppppppppp.lime.hooks.RemoveFlexibleContents;
import io.github.chipppppppppp.lime.hooks.RemoveIconLabels;
import io.github.chipppppppppp.lime.hooks.RemoveIcons;
import io.github.chipppppppppp.lime.hooks.RemoveReplyMute;
import io.github.chipppppppppp.lime.hooks.Ringtone;
import io.github.chipppppppppp.lime.hooks.SendMuteMessage;
import io.github.chipppppppppp.lime.hooks.SpoofAndroidId;
import io.github.chipppppppppp.lime.hooks.SpoofUserAgent;
import io.github.chipppppppppp.lime.hooks.UnsentCap;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface;

public class Main extends XposedModule {
    static final IHook[] hooks = {
            new OutputResponse(),
            new ModifyRequest(),
            new CheckHookTargetVersion(),
            new SpoofAndroidId(),
            new SpoofUserAgent(),
            new AddRegistrationOptions(),
            new EmbedOptions(),
            new RemoveIcons(),
            new RemoveIconLabels(),
            new RemoveAds(),
            new RemoveFlexibleContents(),
            new RemoveReplyMute(),
            new RedirectWebView(),
            new PreventMarkAsRead(),
            new PreventUnsendMessage(),
            new SendMuteMessage(),
            new KeepUnread(),
            new BlockTracking(),
            new Archived(),
            new Ringtone(),
            new UnsentCap(),
            new KeepUnreadLSpatch(),
            new NaviColor(),
            new AutomaticBackup(),
            new ReadChecker(),
            new ModifyResponse(),
            new OutputRequest()
    };

    @Override
    public void onPackageReady(@NonNull XposedModuleInterface.PackageReadyParam param) {
        if (!Constants.PACKAGE_NAME.equals(param.getPackageName())) return;

        SharedPreferences modulePrefs = getRemotePreferences("options");
        boolean unembed = modulePrefs.getBoolean("unembed_options", false);
        HookEnv env = new HookEnv(this, param.getClassLoader(), param.getPackageName(),
                new LimeOptions(), modulePrefs, param.getApplicationInfo());
        SharedPreferences prefs;
        try {
            prefs = unembed ? modulePrefs : env.hostPreferences();
        } catch (Throwable t) {
            log(Log.ERROR, "LIME", "cannot read host preferences: " + t);
            return;
        }
        LimeOptions options = env.options;
        for (LimeOptions.Option option : options.options) {
            option.checked = prefs.getBoolean(option.name, option.checked);
        }
        env = new HookEnv(this, param.getClassLoader(), param.getPackageName(), options, prefs, param.getApplicationInfo());
        for (IHook hook : hooks) {
            try {
                hook.hook(env);
            } catch (Throwable t) {
                log(Log.ERROR, "LIME", "hook " + hook.getClass().getSimpleName() + " failed: " + t);
            }
        }
    }
}
