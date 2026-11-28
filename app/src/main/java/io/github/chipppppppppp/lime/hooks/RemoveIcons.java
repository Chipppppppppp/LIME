package io.github.chipppppppppp.lime.hooks;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

import io.github.chipppppppppp.lime.HookEnv;

public class RemoveIcons implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        env.hookMethod(
                env.findClass("jp.naver.line.android.activity.main.MainActivity"),
                "onResume",
                new Class<?>[0],
                chain -> {
                    Activity activity = (Activity) chain.getThisObject();

                    if (env.options.removeVoom.checked) {
                        int timelineResId = activity.getResources().getIdentifier("bnb_timeline", "id", activity.getPackageName());
                        activity.findViewById(timelineResId).setVisibility(View.GONE);
                        if (env.options.distributeEvenly.checked) {
                            int timelineSpacerResId = activity.getResources().getIdentifier("bnb_timeline_spacer", "id", activity.getPackageName());
                            activity.findViewById(timelineSpacerResId).setVisibility(View.GONE);
                        }
                    }

                    if (env.options.removeWallet.checked) {
                        int walletResId = activity.getResources().getIdentifier("bnb_wallet", "id", activity.getPackageName());
                        activity.findViewById(walletResId).setVisibility(View.GONE);
                        if (env.options.distributeEvenly.checked) {
                            int walletSpacerResId = activity.getResources().getIdentifier("bnb_wallet_spacer", "id", activity.getPackageName());
                            activity.findViewById(walletSpacerResId).setVisibility(View.GONE);
                        }
                    }

                    if (env.options.removeCommerce.checked) {
                        int commerceResId = activity.getResources().getIdentifier("bnb_commerce_tw", "id", activity.getPackageName());
                        if (commerceResId != 0) {
                            View commerceView = activity.findViewById(commerceResId);
                            if (commerceView != null) commerceView.setVisibility(View.GONE);
                            if (env.options.distributeEvenly.checked) {
                                int commerceSpacerResId = activity.getResources().getIdentifier("bnb_commerce_tw_spacer", "id", activity.getPackageName());
                                if (commerceSpacerResId != 0) {
                                    View spacer = activity.findViewById(commerceSpacerResId);
                                    if (spacer != null) spacer.setVisibility(View.GONE);
                                }
                            }
                        }
                    }

                    if (env.options.removeNewsOrCall.checked) {
                        int newsResId = activity.getResources().getIdentifier("bnb_news", "id", activity.getPackageName());
                        activity.findViewById(newsResId).setVisibility(View.GONE);
                        int callResId = activity.getResources().getIdentifier("bnb_call", "id", activity.getPackageName());
                        activity.findViewById(callResId).setVisibility(View.GONE);
                        if (env.options.distributeEvenly.checked) {
                            int newsSpacerResId = activity.getResources().getIdentifier("bnb_news_spacer", "id", activity.getPackageName());
                            activity.findViewById(newsSpacerResId).setVisibility(View.GONE);
                            int callSpacerResId = activity.getResources().getIdentifier("bnb_call_spacer", "id", activity.getPackageName());
                            activity.findViewById(callSpacerResId).setVisibility(View.GONE);
                        }
                    }

                    if (env.options.extendClickableArea.checked) {
                        int mainTabContainerResId = activity.getResources().getIdentifier("main_tab_container", "id", activity.getPackageName());
                        ViewGroup mainTabContainer = (ViewGroup) activity.findViewById(mainTabContainerResId);
                        for (int i = 2; i < mainTabContainer.getChildCount(); i += 2) {
                            ViewGroup icon = (ViewGroup) mainTabContainer.getChildAt(i);
                            ViewGroup.LayoutParams layoutParams = icon.getLayoutParams();
                            layoutParams.width = 0;
                            icon.setLayoutParams(layoutParams);

                            View clickableArea = icon.getChildAt(icon.getChildCount() - 1);
                            layoutParams = clickableArea.getLayoutParams();
                            layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT;
                            clickableArea.setLayoutParams(layoutParams);
                        }
                    }
                    return chain.proceed();
                }
        );
    }
}
