package io.github.chipppppppppp.lime;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.content.pm.ApplicationInfo;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.chipppppppppp.lime.hooks.Constants;
import io.github.libxposed.api.XposedInterface;

public final class HookEnv {
    public final XposedInterface api;
    public final ClassLoader classLoader;
    public final String packageName;
    public final LimeOptions options;
    public final SharedPreferences prefs;
    public final ApplicationInfo appInfo;

    private Context moduleContext;

    public HookEnv(XposedInterface api, ClassLoader classLoader, String packageName,
                   LimeOptions options, SharedPreferences prefs, ApplicationInfo appInfo) {
        this.api = api;
        this.classLoader = classLoader;
        this.packageName = packageName;
        this.options = options;
        this.prefs = prefs;
        this.appInfo = appInfo;
    }

    public Class<?> findClass(String name) throws ClassNotFoundException {
        return Class.forName(name, false, classLoader);
    }

    public Method findMethod(Class<?> clazz, String name, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredMethod(name, parameterTypes);
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException(clazz.getName() + "." + name);
    }

    public void hookMethod(Class<?> clazz, String name, Class<?>[] parameterTypes,
                           XposedInterface.Hooker body) throws Throwable {
        hook(findMethod(clazz, name, parameterTypes), body);
    }

    public void hookAllMethods(Class<?> clazz, String name, XposedInterface.Hooker body)
            throws Throwable {
        for (Method method : allMethods(clazz, name)) {
            hook(method, body);
        }
    }

    public void hookAllConstructors(Class<?> clazz, XposedInterface.Hooker body) throws Throwable {
        for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
            if (Modifier.isAbstract(clazz.getModifiers())) continue;
            hook(constructor, body);
        }
    }

    private List<Method> allMethods(Class<?> clazz, String name) {
        List<Method> result = new ArrayList<>();
        Set<String> signatures = new HashSet<>();
        for (Class<?> c = clazz; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (!method.getName().equals(name)) continue;
                StringBuilder key = new StringBuilder(name).append('(');
                for (Class<?> p : method.getParameterTypes()) key.append(p.getName()).append(',');
                if (signatures.add(key.append(')').toString())) result.add(method);
            }
        }
        return result;
    }

    private void hook(Executable executable, XposedInterface.Hooker body) {
        api.hook(executable).intercept(body);
    }

    public void log(String message) {
        api.log(Log.INFO, "LIME", message);
    }

    public void logError(String message, Throwable throwable) {
        api.log(Log.ERROR, "LIME", message, throwable);
    }

    public static Application hostApplication() throws Throwable {
        Class<?> activityThread = Class.forName("android.app.ActivityThread");
        return (Application) activityThread.getMethod("currentApplication").invoke(null);
    }

    public static Context hostContext(ApplicationInfo appInfo) throws Throwable {
        Application app = hostApplication();
        if (app != null) return app;

        Class<?> threadClass = Class.forName("android.app.ActivityThread");
        Object thread = threadClass.getMethod("currentActivityThread").invoke(null);
        Class<?> compatClass = Class.forName("android.content.res.CompatibilityInfo");
        Object compat = compatClass.getField("DEFAULT_COMPATIBILITY_INFO").get(null);
        Object loadedApk = threadClass
                .getMethod("getPackageInfoNoCheck", ApplicationInfo.class, compatClass)
                .invoke(thread, appInfo, compat);
        Class<?> contextImpl = Class.forName("android.app.ContextImpl");
        Method create = contextImpl.getDeclaredMethod(
                "createAppContext", threadClass, Class.forName("android.app.LoadedApk"));
        create.setAccessible(true);
        return (Context) create.invoke(null, thread, loadedApk);
    }

    public Application currentApplication() throws Throwable {
        return hostApplication();
    }

    public SharedPreferences hostPreferences() throws Throwable {
        return hostContext(appInfo).getSharedPreferences(
                Constants.MODULE_NAME + "-options", Context.MODE_PRIVATE);
    }

    public Context moduleContext() throws Throwable {
        if (moduleContext == null) {
            Context host = currentApplication();
            if (host == null) host = hostContext(appInfo);
            String path = modulePath();
            if (path != null && new java.io.File(path).exists()) {
                Method m = AssetManager.class.getDeclaredMethod("addAssetPath", String.class);
                m.setAccessible(true);
                m.invoke(host.getResources().getAssets(), path);
            }
            moduleContext = host;
        }
        return moduleContext;
    }

    public String modulePath() {
        return api.getModuleApplicationInfo().sourceDir;
    }
}
