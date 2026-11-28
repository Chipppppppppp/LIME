package io.github.chipppppppppp.lime.hooks;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;

import io.github.chipppppppppp.lime.HookEnv;


public class NaviColor implements IHook {

    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.options.NaviColor.checked) return;
        env.hookAllMethods(Activity.class, "onCreate", chain -> {
            Activity activity = (Activity) chain.getThisObject();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                Window window = activity.getWindow();
                window.setNavigationBarColor(Color.BLACK);
            }
            Object result = chain.proceed();
            Class<?>[] parameterTypes = chain.getExecutable().getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0] == Bundle.class) {
                Window window = activity.getWindow();

                window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.setStatusBarColor(Color.BLACK);
            }
            return result;
        });
    }
}
        /*

        env.hookMethod(View.class, "onAttachedToWindow", new Class<?>[0], chain -> {
            View view = (View) chain.getThisObject();

            int viewId = view.getId();
            String resourceName = getResourceName(view.getContext(), viewId);
            env.log("View ID: " + viewId + ", Resource Name: " + resourceName);

            return chain.proceed();
        });
    }
    private int getIdByName(Context context, String resourceName) {
        return context.getResources().getIdentifier(resourceName, "id", context.getPackageName());
    }

    private String getResourceName(Context context, int resourceId) {
        return context.getResources().getResourceEntryName(resourceId);
    }
}
        env.hookMethod(env.findClass("android.view.View"), "onAttachedToWindow", new Class<?>[0], chain -> {
            View view = (View) chain.getThisObject();

            try {

                String resourceName = view.getResources().getResourceEntryName(view.getId());


                Drawable background = view.getBackground();
                if (background instanceof ColorDrawable) {
                    int bgColor = ((ColorDrawable) background).getColor();
                    String hexColor = String.format("#%06X", (0xFFFFFF & bgColor)); // 色を16進数形式に変換


                    if (hexColor.equals("#111111") || hexColor.equals("#1F1F1F")) {
                        ((ColorDrawable) background).setColor(Color.parseColor("#000000"));
                        env.log("Changed Background Color of View Resource Name: " + resourceName + " from " + hexColor + " to #000000");
                    } else {
                        env.log("View Resource Name: " + resourceName + " Background Color: " + hexColor);
                    }
                }

                if (view instanceof TextView) {
                    int textColor = ((TextView) view).getCurrentTextColor();
                    String hexTextColor = String.format("#%06X", (0xFFFFFF & textColor)); // 色を16進数形式に変換


                    if (hexTextColor.equals("#111111")) {
                        ((TextView) view).setTextColor(Color.parseColor("#000000"));
                        env.log("Changed Text Color of View Resource Name: " + resourceName + " from " + hexTextColor + " to #000000");
                    } else {
                        env.log("View Resource Name: " + resourceName + " Text Color: " + hexTextColor);
                    }
                }

                if (view instanceof Button) {
                    Drawable buttonBackground = view.getBackground();
                    if (buttonBackground instanceof ColorDrawable) {
                        int buttonBgColor = ((ColorDrawable) buttonBackground).getColor();
                        String hexButtonColor = String.format("#%06X", (0xFFFFFF & buttonBgColor)); // 色を16進数形式に変換


                        if (hexButtonColor.equals("#111111") || hexButtonColor.equals("#1F1F1F")) {
                            ((ColorDrawable) buttonBackground).setColor(Color.parseColor("#000000"));
                            env.log("Changed Button Background Color of Resource Name: " + resourceName + " from " + hexButtonColor + " to #000000");
                        } else {
                            env.log("Button Resource Name: " + resourceName + " Background Color: " + hexButtonColor);
                        }
                    }
                }

                return chain.proceed();
            } catch (Resources.NotFoundException e) {

                env.log("View ID: " + view.getId() + " - Resource name not found.");
                return chain.proceed();
            }
        });
*/
