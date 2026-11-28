package io.github.chipppppppppp.lime.hooks;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Map;

import io.github.chipppppppppp.lime.HookEnv;

public class PreventUnsendMessage implements IHook {
    @Override
    public void hook(HookEnv env) throws Throwable {
        if (!env.options.preventUnsendMessage.checked) return;

        env.hookAllMethods(
                env.findClass(Constants.RESPONSE_HOOK.className),
                Constants.RESPONSE_HOOK.methodName,
                chain -> {
                    Object result = chain.proceed();
                    Object[] args = chain.getArgs().toArray();
                    if (args[0].toString().equals("sync")) {
                        Object wrapper = args[1].getClass().getDeclaredField("a").get(args[1]);
                        Field operationResponseField = wrapper.getClass().getSuperclass().getDeclaredField("value_");
                        operationResponseField.setAccessible(true);
                        Object operationResponse = operationResponseField.get(wrapper);
                        ArrayList<?> operations = (ArrayList<?>) operationResponse.getClass().getDeclaredField("a").get(operationResponse);
                        for (Object operation : operations) {
                            Field typeField = operation.getClass().getDeclaredField("c");
                            Object type = typeField.get(operation);
                            if (type.toString().equals("NOTIFIED_DESTROY_MESSAGE")) {
                                typeField.set(operation, type.getClass().getMethod("valueOf", String.class).invoke(null, "DUMMY"));
                            } else if (type.toString().equals("RECEIVE_MESSAGE")) {
                                Object message = operation.getClass().getDeclaredField("j").get(operation);
                                Map<String, String> contentMetadata = (Map<String, String>) message.getClass().getDeclaredField("k").get(message);
                                contentMetadata.remove("UNSENT");
                            }
                        }
                    }
                    return result;
                }
        );
    }
}
