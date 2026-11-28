package io.github.chipppppppppp.lime.hooks;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;

import io.github.chipppppppppp.lime.HookEnv;
import io.github.chipppppppppp.lime.R;

public class KeepUnreadLSpatch implements IHook {
    static boolean keepUnread = false;

    @Override
    public void hook(HookEnv env) throws Throwable {
        if (true) return; // disabled: na3.e$d target gone in 26.x
        if (!env.options.KeepUnreadLSpatch.checked) return;

        env.hookAllConstructors(
                env.findClass("jp.naver.line.android.common.view.listview.PopupListView"),
                chain -> {
                        Object result = chain.proceed();
                        ViewGroup viewGroup = (ViewGroup) chain.getThisObject();
                        Context context = viewGroup.getContext();

                        Context moduleContext = env.moduleContext();
                        String textKeepUnread = moduleContext.getResources().getString(R.string.switch_keep_unread);

                        RelativeLayout container = new RelativeLayout(context);
                        RelativeLayout.LayoutParams containerParams = new RelativeLayout.LayoutParams(
                                RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                        container.setLayoutParams(containerParams);

                        GradientDrawable background = new GradientDrawable();
                        background.setShape(GradientDrawable.RECTANGLE);
                        background.setColor(Color.parseColor("#06C755"));
                        background.setCornerRadii(new float[]{100, 100, 80, 30, 100, 100, 80, 30});

                        container.setBackground(background);

                        TextView label = new TextView(context);
                        label.setText(textKeepUnread);
                        label.setTextSize(18);
                        label.setTextColor(Color.WHITE);
                        label.setId(View.generateViewId());
                        RelativeLayout.LayoutParams labelParams = new RelativeLayout.LayoutParams(
                                RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                        labelParams.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
                        labelParams.setMargins(40, 0, 0, 0);
                        container.addView(label, labelParams);

                        Switch switchView = new Switch(context);
                        RelativeLayout.LayoutParams switchParams = new RelativeLayout.LayoutParams(
                                RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
                        switchParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                        switchParams.setMargins(0, 0, 40, 0);
                        switchView.setChecked(false);
                        switchView.setOnCheckedChangeListener((buttonView, isChecked) -> {
                            keepUnread = isChecked;
                        });

                        container.addView(switchView, switchParams);

                        ((ListView) viewGroup.getChildAt(0)).addFooterView(container);
                        return result;
                }
        );

        // MARK_AS_READ_HOOK (na3.e$d#run) removed in 26.x; hook disabled.
    }
}