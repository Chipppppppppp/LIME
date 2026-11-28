package io.github.chipppppppppp.lime.hooks;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;

import androidx.browser.customtabs.CustomTabsIntent;

import io.github.chipppppppppp.lime.HookEnv;

public class RedirectWebView implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.options.redirectWebView.checked) return;

        env.hookMethod(
                env.findClass(Constants.IN_APP_BROWSER_ACTIVITY),
                "onResume",
                new Class<?>[0],
                chain -> {
                    Activity activity = (Activity) chain.getThisObject();
                    View rootView = activity.getWindow().getDecorView().getRootView();
                    WebView webView = findWebView(rootView);

                    if (webView != null) {
                        String currentUrl = webView.getUrl();

                        if (currentUrl != null && (
                                currentUrl.startsWith("https://account-center.lylink.yahoo.co.jp") ||
                                        currentUrl.startsWith("https://access.line.me") ||
                                        currentUrl.startsWith("https://id.lylink.yahoo.co.jp/federation/ly/normal/callback/first") ||
                                        currentUrl.startsWith("https://liff.line.me") ||
                                        currentUrl.startsWith("https://lin.ee") ||
                                        currentUrl.startsWith("https://line.me/R/") ||
                                        currentUrl.startsWith("line://")
                        )
                        ) {
                            return chain.proceed();
                        }

                        webView.setVisibility(View.GONE);
                        webView.stopLoading();

                        Uri uri = Uri.parse(currentUrl);

                        if (env.options.openInBrowser.checked) {
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(uri);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            activity.startActivity(intent);
                        } else {
                            CustomTabsIntent tabsIntent = new CustomTabsIntent.Builder()
                                    .setShowTitle(true)
                                    .build();
                            tabsIntent.launchUrl(activity, uri);
                        }

                        activity.finish();
                    }
                    return chain.proceed();
                }
        );
    }

    private WebView findWebView(View view) {
        if (view instanceof WebView) {
            return (WebView) view;
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                WebView result = findWebView(group.getChildAt(i));
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
