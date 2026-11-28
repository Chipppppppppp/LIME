package io.github.chipppppppppp.lime.hooks;

import android.util.Base64;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

import io.github.chipppppppppp.lime.HookEnv;

public class ModifyResponse implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        env.hookAllMethods(
                env.findClass(Constants.RESPONSE_HOOK.className),
                Constants.RESPONSE_HOOK.methodName,
                chain -> {
                        Object result = chain.proceed();
                        final String script = new String(Base64.decode(env.prefs.getString("encoded_js_modify_response", ""), Base64.NO_WRAP));
                        Context ctx = Context.enter();
                        ctx.setOptimizationLevel(-1);
                        try {
                            Scriptable scope = ctx.initStandardObjects();
                            Object jsData = Context.javaToJS(new Communication(Communication.Type.RESPONSE, chain.getArg(0).toString(), chain.getArg(1)), scope);
                            ScriptableObject.putProperty(scope, "data", jsData);
                            ScriptableObject.putProperty(scope, "console", Context.javaToJS(new Console(env), scope));

                            String utilityScript =
                                    "function getMember(obj, key) {" +
                                            "    return obj.getClass().getField(key).get(obj);" +
                                            "}" +
                                            "function setMember(obj, key, value) {" +
                                            "    return obj.getClass().getField(key).set(obj, value);" +
                                            "}";
                            ctx.evaluateString(scope, utilityScript, "UtilityScript", 1, null);

                            ctx.evaluateString(scope, script, "Script", 1, null);
                        } catch (Exception e) {
                            env.log(String.valueOf(e));
                        } finally {
                            Context.exit();
                        }
                        return result;
                }
        );
    }
}
