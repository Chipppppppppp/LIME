package io.github.chipppppppppp.lime.hooks;

import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;

import io.github.chipppppppppp.lime.HookEnv;

public class RemoveAds implements IHook {

    static void hookAdFacade(HookEnv env) {
        try {
            Class<?> impl = env.findClass("k03.b");
            env.hookAllMethods(impl, "a", chain -> null);
            env.hookAllMethods(impl, "b", chain -> null);
        } catch (Throwable ignored) {
            // Ad facade not present in this LINE build; other hooks stay intact.
        }
    }

    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.options.removeAds.checked) return;
        hookAdFacade(env);

        env.hookMethod(
                env.findClass("com.linecorp.line.admolin.smartch.v2.view.SmartChannelViewLayout"),
                "dispatchDraw",
                new Class<?>[]{Canvas.class},
                chain -> {
                    ((View) ((View) chain.getThisObject()).getParent()).setVisibility(View.GONE);
                    return chain.proceed();
                }
        );

        env.hookMethod(
                env.findClass("com.linecorp.line.ladsdk.ui.common.view.lifecycle.LadAdView"),
                "onAttachedToWindow",
                new Class<?>[0],
                chain -> {
                    View view = (View) ((View) chain.getThisObject()).getParent().getParent();
                    ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
                    layoutParams.height = 0;
                    view.setLayoutParams(layoutParams);
                    view.setVisibility(View.GONE);
                    return chain.proceed();
                }
        );

        env.hookMethod(
                ViewGroup.class,
                "addView",
                new Class<?>[]{View.class, ViewGroup.LayoutParams.class},
                chain -> {
                    Object result = chain.proceed();
                    View view = (View) chain.getArg(0);
                    String className = view.getClass().getName();
                    if (className.contains("Ad")) {
                        view.setVisibility(View.GONE);
                    }
                    return result;
                }
        );

        env.hookMethod(
                env.findClass(Constants.WEBVIEW_CLIENT_HOOK.className),
                Constants.WEBVIEW_CLIENT_HOOK.methodName,
                new Class<?>[]{WebView.class, String.class},
                chain -> {
                    Object result = chain.proceed();
                    WebView webView = (WebView) chain.getArg(0);
                    webView.evaluateJavascript("(() => {\n" +
                            "    const observer = new MutationObserver(mutations => {\n" +
                            "        mutations.forEach(mutation => {\n" +
                            "            mutation.addedNodes.forEach(node => {\n" +
                            "                if (!node.querySelectorAll) return;\n" +
                            "                node.querySelectorAll('.ad_wrap, .lc__ad_root, .lc__ad_element').forEach(ad => ad.remove());\n" +
                            "            });\n" +
                            "        });\n" +
                            "    });\n" +
                            "    const config = {\n" +
                            "        childList: true,\n" +
                            "        subtree: true\n" +
                            "    };\n" +
                            "    observer.observe(document.body, config);\n" +
                            "})();", null);
                    return result;
                }
        );
    }
}
