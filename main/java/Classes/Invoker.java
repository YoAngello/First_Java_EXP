package Classes;

import annotation.Repeat;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class Invoker {
    public void invokeAnnotatedMethods(Object target) {
        Class<?> clazz = target.getClass();
        Method[] methods = clazz.getDeclaredMethods();

        for (Method method : methods) {
            int modifiers = method.getModifiers();
            boolean isProtectedOrPrivate = Modifier.isProtected(modifiers) || Modifier.isPrivate(modifiers);

            if (isProtectedOrPrivate && method.isAnnotationPresent(Repeat.class)) {
                method.setAccessible(true);

                Repeat repeat = method.getAnnotation(Repeat.class);
                int times = repeat.times();

                Object[] args = createArguments(method.getParameterTypes());

                for (int i = 0; i < times; i++) {
                    try {
                        method.invoke(target, args);
                    } catch (IllegalAccessException | InvocationTargetException e) {
                        System.err.println("Ошибка при вызове метода " + method.getName() + ": " + e.getMessage());
                    }
                }
            }
        }
    }

    private Object[] createArguments(Class<?>[] parameterTypes) {
        Object[] args = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> type = parameterTypes[i];
            if (type == String.class) {
                args[i] = "Тестовая строка";
            } else if (type == int.class || type == Integer.class) {
                args[i] = 42;
            } else if (type == double.class || type == Double.class) {
                args[i] = 3.14;
            } else if (type == boolean.class || type == Boolean.class) {
                args[i] = true;
            } else {
                args[i] = null;
            }
        }
        return args;
    }
}
