package io.github.chipppppppppp.lime.hooks;

import android.app.Activity;
import android.os.Bundle;

import java.util.Arrays;
import java.util.Map;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import io.github.chipppppppppp.lime.LimeOptions;

/**
 * Lets LINE Pay keep working while root / an unlocked bootloader is present: LINE Pay asks the
 * V-Key (VGuard) engine for a device security status, gets the "device is not secure" bit back
 * (status 0x01000020 instead of 0x01000000) and either shows VGuardDetectionActivity or blocks the
 * pay flow. The verdict is produced inside the V-Key engine, in a process of its own (VosService),
 * and the RASP also inspects its own native library, so neither the Java-side flags nor Magisk alone
 * change it. This hook therefore works on the LINE Pay wrapper around the engine instead:
 * it rewrites the returned status back to the "secure" value and drops the detection screen.
 *
 * Every class it looks for is obfuscated by the LINE Pay build, so each one is resolved on its own
 * and a missing one only logs. See LineAPK/linepay-vkey-study.md sections 10-12 for the anchors.
 */
public class BypassVGuard implements IHook {
    // Bit 0x20 is the "not secure" bit of the int returned by the V-Key engine; bit 0x01000000
    // (VKeyStatus.SAFE) is what a rooted-but-otherwise-pristine device would report.
    private static final int NOT_SECURE_BIT = 0x20;

    private static final String STATUS_GETTER_CLASS = "com.vkey.android.c06.a";
    private static final String STATUS_GETTER_METHOD = "getSecurityStatus";

    @Override
    public void hook(LimeOptions limeOptions, XC_LoadPackage.LoadPackageParam loadPackageParam) throws Throwable {
        if (!limeOptions.bypassVGuard.checked) return;

        hookDetectionActivity(loadPackageParam);
        hookSecurityStatus(loadPackageParam);
        hookVerdictLog(loadPackageParam);
    }

    // Strategy B (cheapest, no guessing): the "device is not secure" screen is a dedicated activity,
    // so letting it finish before it draws removes the symptom without touching the verdict.
    private void hookDetectionActivity(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        try {
            Class<?> activityClass = loadPackageParam.classLoader
                    .loadClass(Constants.VGUARD_DETECTION_ACTIVITY);
            XposedHelpers.findAndHookMethod(activityClass, "onCreate", Bundle.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            ((Activity) param.thisObject).finish();
                        }
                    });
            log("hooked " + Constants.VGUARD_DETECTION_ACTIVITY + "#onCreate");
        } catch (Throwable t) {
            log("VGuardDetectionActivity not found: " + t);
        }
    }

    // Strategy C (the actual verdict): every call that asks the engine for the status has the
    // "not secure" bit cleared. Only the int statuses are rewritten -- the engine also exposes an
    // enum (SAFE / UNDETERMINED / UNSAFE) whose return type is not known statically, so it is left
    // alone and only logged, which is what the log is there for.
    private void hookSecurityStatus(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        try {
            Class<?> statusClass = loadPackageParam.classLoader.loadClass(STATUS_GETTER_CLASS);
            XposedBridge.hookAllMethods(statusClass, STATUS_GETTER_METHOD, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Object result = param.getResult();
                    if (result instanceof Integer) {
                        int status = (Integer) result;
                        if ((status & NOT_SECURE_BIT) != 0)
                            param.setResult(status & ~NOT_SECURE_BIT);
                        log("status " + Integer.toHexString(status) + " -> "
                                + Integer.toHexString((Integer) param.getResult()));
                    } else {
                        log(STATUS_GETTER_METHOD + " returned " + describe(result));
                    }
                }
            });
            log("hooked " + STATUS_GETTER_CLASS + "#" + STATUS_GETTER_METHOD);
        } catch (Throwable t) {
            log(STATUS_GETTER_CLASS + "#" + STATUS_GETTER_METHOD + " not found: " + t);
        }
    }

    // Strategy A (observation): LINE Pay turns the V-Key verdict into a
    // "[THREAT]-<enum> [THREAT_CODE]-<code> [PACKAGE_NAME]-<packages>" message plus a
    // "[THREAT_BLOCK_RESULT]-<result>" line before it decides to block or only warn. The method
    // carrying it is obfuscated, so the text is picked up from the String arguments of every method
    // declared by the detection screen itself; that keeps the anchor alive across LINE updates and
    // names the detection code that caused the block.
    private void hookVerdictLog(XC_LoadPackage.LoadPackageParam loadPackageParam) {
        try {
            Class<?> activityClass = loadPackageParam.classLoader
                    .loadClass(Constants.VGUARD_DETECTION_ACTIVITY);
            XposedBridge.hookAllMethods(activityClass, activityClass.getDeclaredMethods(),
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            for (Object arg : param.args)
                                if (arg instanceof String
                                        && ((String) arg).contains("[THREAT"))
                                    log((String) arg);
                        }
                    });
        } catch (Throwable ignored) {
        }
    }

    private static String describe(Object value) {
        if (value == null) return "null";
        StringBuilder result = new StringBuilder(value.getClass().getName());
        if (value instanceof Map) result.append(value);
        else if (value.getClass().isArray()) result.append(Arrays.deepToString((Object[]) value));
        else result.append(value);
        return result.toString();
    }

    private static void log(String message) {
        XposedBridge.log("LIME/BypassVGuard: " + message);
    }
}

