package io.github.chipppppppppp.lime;

import android.app.Application;
import android.content.SharedPreferences;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import io.github.libxposed.service.XposedService;
import io.github.libxposed.service.XposedServiceHelper;

public class LimeApplication extends Application implements XposedServiceHelper.OnServiceListener {
    private static volatile XposedService service;
    private static final Set<Consumer<XposedService>> listeners = ConcurrentHashMap.newKeySet();

    public static SharedPreferences remotePreferences(String group) {
        XposedService current = service;
        return current == null ? null : current.getRemotePreferences(group);
    }

    public static boolean hasFrameworkService() {
        return service != null;
    }

    public static void addServiceStateListener(Consumer<XposedService> listener) {
        listeners.add(listener);
        listener.accept(service);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        XposedServiceHelper.registerListener(this);
    }

    @Override
    public void onServiceBind(XposedService service) {
        LimeApplication.service = service;
        for (Consumer<XposedService> listener : listeners) listener.accept(service);
    }

    @Override
    public void onServiceDied(XposedService service) {
        LimeApplication.service = null;
        for (Consumer<XposedService> listener : listeners) listener.accept(null);
    }
}
