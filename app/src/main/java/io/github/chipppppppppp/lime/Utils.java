package io.github.chipppppppppp.lime;

import android.content.Context;
import android.content.res.AssetManager;

import java.lang.reflect.Method;

import io.github.chipppppppppp.lime.hooks.Constants;

public class Utils {
    public static int dpToPx(int dp, Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }

    public static CharSequence str(Context context, int id, String fallback) {
        try {
            return context.getResources().getText(id);
        } catch (Throwable t) {
            return fallback;
        }
    }

    public static void addModuleAssetPath(Context context) throws Throwable {
        String path = resolveModulePath(context);
        if (path == null) return;
        Method mAddAddAssertPath = AssetManager.class.getDeclaredMethod("addAssetPath", String.class);
        mAddAddAssertPath.setAccessible(true);
        mAddAddAssertPath.invoke(context.getResources().getAssets(), path);
    }

    private static String resolveModulePath(Context context) {
        try {
            String live = context.getPackageManager()
                    .getApplicationInfo(Constants.MODULE_NAME, 0)
                    .sourceDir;
            if (live != null && new java.io.File(live).exists()) return live;
        } catch (Throwable ignored) {
        }
        return null;
    }
}
