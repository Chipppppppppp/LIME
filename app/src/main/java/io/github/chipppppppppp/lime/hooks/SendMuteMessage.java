package io.github.chipppppppppp.lime.hooks;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

import java.lang.reflect.Method;

import io.github.chipppppppppp.lime.HookEnv;

public class SendMuteMessage implements IHook {
    private static boolean isHandlingHook = false;
    private static int normalMessageId = 0;
    private static int silentMessageId = 0;

    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.options.sendMuteMessage.checked) return;

        env.hookAllMethods(env.findClass(Constants.MUTE_MESSAGE_HOOK.className),
                Constants.MUTE_MESSAGE_HOOK.methodName,
                chain -> {
                    // Find the mute-type enum argument regardless of its position
                    Object[] args = chain.getArgs().toArray();
                    for (int i = 0; i < args.length; i++) {
                        Object arg = args[i];
                        if (arg == null) continue;
                        String name = arg.toString();
                        if (!name.equals("NONE") && !name.equals("TO_BE_SENT_SILENTLY")) continue;
                        final Method valueOf;
                        try {
                            valueOf = arg.getClass().getMethod("valueOf", String.class);
                        } catch (NoSuchMethodException e) {
                            continue;
                        }
                        args[i] = valueOf.invoke(null, name.equals("NONE") ? "TO_BE_SENT_SILENTLY" : "NONE");
                        break;
                    }
                    return chain.proceed(args);
                }
        );

        env.hookMethod(Resources.class,
                "getString",
                new Class<?>[]{int.class},
                chain -> {
                    Object result = chain.proceed();
                    if (isHandlingHook) {
                        return result;
                    }

                    int resourceId = (int) chain.getArg(0);
                    Resources resources = (Resources) chain.getThisObject();

                    try {
                        isHandlingHook = true;

                        // Swap the "normal message" / "silent message" labels of the send menu
                        if (normalMessageId == 0 || silentMessageId == 0) {
                            normalMessageId = resources.getIdentifier("chathistory_send_normal_message", "string", Constants.PACKAGE_NAME);
                            silentMessageId = resources.getIdentifier("chathistory_send_silent_message", "string", Constants.PACKAGE_NAME);
                        }
                        if (normalMessageId == 0 || silentMessageId == 0) return result;

                        if (resourceId == normalMessageId) {
                            @SuppressLint("ResourceType") String replacement = resources.getString(silentMessageId);
                            return replacement;
                        } else if (resourceId == silentMessageId) {
                            @SuppressLint("ResourceType") String replacement = resources.getString(normalMessageId);
                            return replacement;
                        }
                    } finally {
                        isHandlingHook = false;
                    }
                    return result;
                }
        );


        env.hookAllMethods(ListView.class,
                "dispatchDraw",
                chain -> {
                    Object result = chain.proceed();
                    ListView listView = (ListView) chain.getThisObject();
                    if (listView.getTag() != null) return result;
                    Context context = listView.getContext();
                    if (!(context instanceof ContextWrapper) || !((ContextWrapper) context).getBaseContext().getClass().getName().equals("jp.naver.line.android.activity.chathistory.ChatHistoryActivity"))
                        return result;
                    if (listView.getChildCount() == 2) {
                        ViewGroup viewGroup0 = (ViewGroup) listView.getChildAt(0);
                        ViewGroup viewGroup1 = (ViewGroup) listView.getChildAt(1);
                        TextView textView0 = (TextView) viewGroup0.getChildAt(0);
                        TextView textView1 = (TextView) viewGroup1.getChildAt(0);
                        CharSequence text = textView0.getText();
                        textView0.setText(textView1.getText());
                        textView1.setText(text);
                        viewGroup0.removeAllViews();
                        viewGroup1.removeAllViews();
                        viewGroup0.addView(textView1);
                        viewGroup1.addView(textView0);
                        listView.setTag(true);
                    }
                    return result;
                }
        );
    }
}
