package valorless.havenbags.utils;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Convenience wrappers around common Java reflection operations.
 */
public class Reflect {
    /**
     * Resolves a declared method and marks it accessible.
     *
     * @param clazz declaring class
     * @param name method name
     * @param parameterTypes method parameter types
     * @return accessible method, or {@code null} if missing
     */
    public static Method getMethod(Class<?> clazz, String name, Class<?>... parameterTypes) {
        try {
            Method method = clazz.getDeclaredMethod(name, parameterTypes);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Invokes a reflected method.
     *
     * @param method method to invoke
     * @param instance target instance (or {@code null} for static)
     * @param args invocation arguments
     */
    public static void invokeMethod(Method method, Object instance, Object... args) {
        try {
            method.invoke(instance, args);
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    /**
     * Sets a declared field value via reflection.
     *
     * @param instance target instance
     * @param fieldName field name
     * @param value value to set
     */
    public static void setFieldValue(Object instance, String fieldName, Object value) {
        try {
            Field field = instance.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(instance, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * Reads a declared field value via reflection.
     *
     * @param instance target instance
     * @param fieldName field name
     * @return field value, or {@code null} if unavailable
     */
    public static Object getFieldValue(Object instance, String fieldName) {
        try {
            Field field = instance.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(instance);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
        return null;
    }
}