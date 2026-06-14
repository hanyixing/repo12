package com.jfinal.aop;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import com.jfinal.proxy.Callback;

/**
 * Tests for {@link Invocation}.
 */
class InvocationTest {

    public static class TestTarget {
        public String greet(String name) {
            return "Hello, " + name;
        }

        public int add(int a, int b) {
            return a + b;
        }
    }

    private Method getMethod(String name, Class<?>... paramTypes) throws Exception {
        return TestTarget.class.getMethod(name, paramTypes);
    }

    @Test
    @DisplayName("invoke with no interceptors calls callback")
    void testInvokeNoInterceptors() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);
        Interceptor[] inters = InterceptorManager.NULL_INTERS;

        List<String> callLog = new ArrayList<>();
        Callback callback = (args) -> {
            callLog.add("callback");
            return "result";
        };

        Invocation inv = new Invocation(target, method, inters, callback, new Object[]{"World"});
        inv.invoke();

        assertEquals(1, callLog.size());
        assertEquals("callback", callLog.get(0));
        assertEquals("result", inv.getReturnValue());
    }

    @Test
    @DisplayName("invoke with one interceptor")
    void testInvokeWithOneInterceptor() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        List<String> callLog = new ArrayList<>();
        Interceptor interceptor = (inv) -> {
            callLog.add("before");
            inv.invoke();
            callLog.add("after");
        };

        Callback callback = (args) -> {
            callLog.add("callback");
            return "done";
        };

        Invocation inv = new Invocation(target, method, new Interceptor[]{interceptor}, callback, new Object[]{"World"});
        inv.invoke();

        assertEquals(3, callLog.size());
        assertEquals("before", callLog.get(0));
        assertEquals("callback", callLog.get(1));
        assertEquals("after", callLog.get(2));
    }

    @Test
    @DisplayName("invoke with multiple interceptors in order")
    void testInvokeWithMultipleInterceptors() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        List<String> callLog = new ArrayList<>();
        Interceptor inter1 = (inv) -> {
            callLog.add("inter1-before");
            inv.invoke();
            callLog.add("inter1-after");
        };
        Interceptor inter2 = (inv) -> {
            callLog.add("inter2-before");
            inv.invoke();
            callLog.add("inter2-after");
        };

        Callback callback = (args) -> {
            callLog.add("callback");
            return null;
        };

        Invocation inv = new Invocation(target, method, new Interceptor[]{inter1, inter2}, callback, new Object[]{"World"});
        inv.invoke();

        assertEquals(5, callLog.size());
        assertEquals("inter1-before", callLog.get(0));
        assertEquals("inter2-before", callLog.get(1));
        assertEquals("callback", callLog.get(2));
        assertEquals("inter2-after", callLog.get(3));
        assertEquals("inter1-after", callLog.get(4));
    }

    @Test
    @DisplayName("interceptor can modify argument")
    void testInterceptorModifiesArg() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        Interceptor interceptor = (inv) -> {
            inv.setArg(0, "Modified");
            inv.invoke();
        };

        Callback callback = (args) -> args[0];

        Invocation inv = new Invocation(target, method, new Interceptor[]{interceptor}, callback, new Object[]{"Original"});
        inv.invoke();

        assertEquals("Modified", inv.getReturnValue());
    }

    @Test
    @DisplayName("interceptor can set return value")
    void testInterceptorSetsReturnValue() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        Interceptor interceptor = (inv) -> {
            inv.setReturnValue("overridden");
            // Not calling inv.invoke() - short circuit
        };

        Callback callback = (args) -> "original";

        Invocation inv = new Invocation(target, method, new Interceptor[]{interceptor}, callback, new Object[]{"World"});
        inv.invoke();

        assertEquals("overridden", inv.getReturnValue());
    }

    @Test
    @DisplayName("getTarget returns target object")
    void testGetTarget() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        Invocation inv = new Invocation(target, method, InterceptorManager.NULL_INTERS, (args) -> null, new Object[]{});
        assertSame(target, inv.getTarget());
    }

    @Test
    @DisplayName("getMethod returns correct method")
    void testGetMethod() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        Invocation inv = new Invocation(target, method, InterceptorManager.NULL_INTERS, (args) -> null, new Object[]{});
        assertEquals(method, inv.getMethod());
    }

    @Test
    @DisplayName("getMethodName returns method name")
    void testGetMethodName() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        Invocation inv = new Invocation(target, method, InterceptorManager.NULL_INTERS, (args) -> null, new Object[]{});
        assertEquals("greet", inv.getMethodName());
    }

    @Test
    @DisplayName("getArgs returns args array")
    void testGetArgs() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        Object[] args = new Object[]{"World"};
        Invocation inv = new Invocation(target, method, InterceptorManager.NULL_INTERS, (a) -> null, args);
        assertSame(args, inv.getArgs());
    }

    @Test
    @DisplayName("getArg by index returns correct arg")
    void testGetArgByIndex() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("add", int.class, int.class);

        Invocation inv = new Invocation(target, method, InterceptorManager.NULL_INTERS, (a) -> null, new Object[]{3, 5});
        assertEquals(3, inv.getArg(0));
        assertEquals(5, inv.getArg(1));
    }

    @Test
    @DisplayName("getArg out of bounds throws")
    void testGetArgOutOfBounds() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        Invocation inv = new Invocation(target, method, InterceptorManager.NULL_INTERS, (a) -> null, new Object[]{"x"});
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> inv.getArg(5));
    }

    @Test
    @DisplayName("isActionInvocation returns false for method-based invocation")
    void testIsActionInvocation() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        Invocation inv = new Invocation(target, method, InterceptorManager.NULL_INTERS, (a) -> null, new Object[]{});
        assertFalse(inv.isActionInvocation());
    }

    @Test
    @DisplayName("interceptor short-circuit skips callback")
    void testInterceptorShortCircuit() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        List<String> callLog = new ArrayList<>();
        Interceptor interceptor = (inv) -> {
            callLog.add("interceptor");
            // Not calling inv.invoke()
        };

        Callback callback = (args) -> {
            callLog.add("callback");
            return "result";
        };

        Invocation inv = new Invocation(target, method, new Interceptor[]{interceptor}, callback, new Object[]{"World"});
        inv.invoke();

        assertEquals(1, callLog.size());
        assertEquals("interceptor", callLog.get(0));
        assertNull(inv.getReturnValue());
    }

    @Test
    @DisplayName("callback exception propagates as RuntimeException")
    void testCallbackExceptionPropagates() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        Callback callback = (args) -> {
            throw new RuntimeException("test error");
        };

        Invocation inv = new Invocation(target, method, InterceptorManager.NULL_INTERS, callback, new Object[]{"World"});
        RuntimeException ex = assertThrows(RuntimeException.class, inv::invoke);
        assertEquals("test error", ex.getMessage());
    }

    @Test
    @DisplayName("setArg out of bounds throws")
    void testSetArgOutOfBounds() throws Exception {
        TestTarget target = new TestTarget();
        Method method = getMethod("greet", String.class);

        Invocation inv = new Invocation(target, method, InterceptorManager.NULL_INTERS, (a) -> null, new Object[]{"x"});
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> inv.setArg(5, "y"));
    }
}
