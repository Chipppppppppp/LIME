package io.github.chipppppppppp.lime.hooks;

import android.view.View;
import android.view.ViewGroup;

import io.github.chipppppppppp.lime.HookEnv;
import io.github.chipppppppppp.lime.Utils;

public class RemoveIconLabels implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.options.removeIconLabels.checked) return;

        env.hookAllConstructors(
                env.findClass("jp.naver.line.android.activity.main.bottomnavigationbar.BottomNavigationBarTextView"),
                chain -> {
                    Object result = chain.proceed();
                    ((View) chain.getThisObject()).setVisibility(View.GONE);
                    return result;
                }
        );

        try {
            Class<?> buttonClass = env.findClass("jp.naver.line.android.activity.main.bottomnavigationbar.BottomNavigationBarButton");
            env.hookAllConstructors(
                    buttonClass,
                    chain -> {
                        Object result = chain.proceed();
                        View view = (View) chain.getThisObject();
                        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
                        if (layoutParams == null) {
                            layoutParams = new ViewGroup.LayoutParams(
                                    Utils.dpToPx(80, view.getContext()),
                                    Utils.dpToPx(106, view.getContext()));
                        }
                        layoutParams.height = Utils.dpToPx(106, view.getContext());
                        layoutParams.width = Utils.dpToPx(80, view.getContext());
                        view.setLayoutParams(layoutParams);
                        view.setTranslationY(Utils.dpToPx(21, view.getContext()));
                        return result;
                    }
            );
        } catch (Throwable ignored) {
        }
    }
}
