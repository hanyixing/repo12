package com.jfinal.aop;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link InterceptorManager}.
 */
class InterceptorManagerTest {

    public static class TestInterceptorA implements Interceptor {
        public void intercept(Invocation inv) { inv.invoke(); }
    }

    public static class TestInterceptorB implements Interceptor {
        public void intercept(Invocation inv) { inv.invoke(); }
    }

    @Test
    @DisplayName("NULL_INTERS is empty array")
    void testNullIntersConstant() {
        assertNotNull(InterceptorManager.NULL_INTERS);
        assertEquals(0, InterceptorManager.NULL_INTERS.length);
    }

    @Test
    @DisplayName("me() returns singleton")
    void testMeReturnsSingleton() {
        InterceptorManager m1 = InterceptorManager.me();
        InterceptorManager m2 = InterceptorManager.me();
        assertNotNull(m1);
        assertSame(m1, m2);
    }

    @Test
    @DisplayName("createInterceptor with null Before returns NULL_INTERS")
    void testCreateInterceptorNullAnnotation() {
        Interceptor[] result = InterceptorManager.me().createInterceptor((Before) null);
        assertSame(InterceptorManager.NULL_INTERS, result);
    }

    @Test
    @DisplayName("createInterceptor with empty classes returns NULL_INTERS")
    void testCreateInterceptorEmptyClasses() {
        @SuppressWarnings("unchecked")
        Class<? extends Interceptor>[] empty = new Class[0];
        Interceptor[] result = InterceptorManager.me().createInterceptor(empty);
        assertSame(InterceptorManager.NULL_INTERS, result);
    }

    @Test
    @DisplayName("createInterceptor with null classes returns NULL_INTERS")
    void testCreateInterceptorNullClasses() {
        Interceptor[] result = InterceptorManager.me().createInterceptor((Class<? extends Interceptor>[]) null);
        assertSame(InterceptorManager.NULL_INTERS, result);
    }

    @Test
    @DisplayName("createInterceptor creates interceptor instances")
    void testCreateInterceptorWithClasses() {
        @SuppressWarnings("unchecked")
        Class<? extends Interceptor>[] classes = new Class[]{TestInterceptorA.class};
        Interceptor[] result = InterceptorManager.me().createInterceptor(classes);

        assertEquals(1, result.length);
        assertNotNull(result[0]);
        assertTrue(result[0] instanceof TestInterceptorA);
    }

    @Test
    @DisplayName("createInterceptor caches singleton instances")
    void testCreateInterceptorSingleton() {
        @SuppressWarnings("unchecked")
        Class<? extends Interceptor>[] classes = new Class[]{TestInterceptorB.class};
        Interceptor[] result1 = InterceptorManager.me().createInterceptor(classes);
        Interceptor[] result2 = InterceptorManager.me().createInterceptor(classes);

        assertSame(result1[0], result2[0]);
    }

    @Test
    @DisplayName("addGlobalActionInterceptor null throws")
    void testAddGlobalActionInterceptorNullThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> InterceptorManager.me().addGlobalActionInterceptor((Interceptor[]) null));
    }

    @Test
    @DisplayName("addGlobalActionInterceptor empty throws")
    void testAddGlobalActionInterceptorEmptyThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> InterceptorManager.me().addGlobalActionInterceptor(new Interceptor[0]));
    }

    @Test
    @DisplayName("addGlobalServiceInterceptor null interceptor throws")
    void testAddGlobalServiceInterceptorNullThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> InterceptorManager.me().addGlobalServiceInterceptor(new Interceptor[]{null}));
    }
}
