package com.jfinal.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import com.jfinal.aop.Interceptor;
import com.jfinal.aop.InterceptorManager;
import com.jfinal.aop.Invocation;
import com.jfinal.core.Controller;

/**
 * Tests for {@link Routes} and {@link Routes.Route}.
 */
class RoutesTest {

    public static class TestController extends Controller {
        public void index() {}
        public void list() {}
    }

    public static class AnotherController extends Controller {
        public void index() {}
    }

    public static class TestInterceptor implements Interceptor {
        public void intercept(Invocation inv) { inv.invoke(); }
    }

    // --- Route inner class tests ---

    @Test
    @DisplayName("Route normalizes controller path - adds leading slash")
    void testRoutePathNormalization() {
        Routes.Route route = new Routes.Route("blog", TestController.class, "blog");
        assertEquals("/blog", route.getControllerPath());
    }

    @Test
    @DisplayName("Route preserves path with leading slash")
    void testRoutePathAlreadyHasSlash() {
        Routes.Route route = new Routes.Route("/blog", TestController.class, "/blog");
        assertEquals("/blog", route.getControllerPath());
    }

    @Test
    @DisplayName("Route viewPath gets leading and trailing slashes")
    void testViewPathDefault() {
        Routes.Route route = new Routes.Route("/blog", TestController.class, "blog");
        // viewPath should be normalized to "/blog/"
        // getFinalViewPath with null baseViewPath returns viewPath
        String fvp = route.getFinalViewPath(null);
        assertEquals("/blog/", fvp);
    }

    @Test
    @DisplayName("Route viewPath with trailing slash")
    void testViewPathWithTrailingSlash() {
        Routes.Route route = new Routes.Route("/blog", TestController.class, "blog/");
        String fvp = route.getFinalViewPath(null);
        assertEquals("/blog/", fvp);
    }

    @Test
    @DisplayName("Route blank controllerPath throws")
    void testBlankControllerPathThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Routes.Route("", TestController.class, "blog"));
    }

    @Test
    @DisplayName("Route null controllerClass throws")
    void testNullControllerClassThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new Routes.Route("/blog", null, "blog"));
    }

    @Test
    @DisplayName("Route getControllerClass returns correct class")
    void testGetControllerClass() {
        Routes.Route route = new Routes.Route("/blog", TestController.class, "blog");
        assertEquals(TestController.class, route.getControllerClass());
    }

    @Test
    @DisplayName("Route getFinalViewPath with baseViewPath")
    void testGetFinalViewPathWithBase() {
        Routes.Route route = new Routes.Route("/blog", TestController.class, "blog");
        String fvp = route.getFinalViewPath("/views");
        assertEquals("/views/blog/", fvp);
    }

    @Test
    @DisplayName("Route getFinalViewPath without baseViewPath")
    void testGetFinalViewPathWithoutBase() {
        Routes.Route route = new Routes.Route("/blog", TestController.class, "blog");
        String fvp = route.getFinalViewPath(null);
        assertEquals("/blog/", fvp);
    }

    @Test
    @DisplayName("Route deprecated getControllerKey returns same as getControllerPath")
    void testRouteDeprecatedGetControllerKey() {
        Routes.Route route = new Routes.Route("/blog", TestController.class, "blog");
        assertEquals(route.getControllerPath(), route.getControllerKey());
    }

    // --- Routes abstract class tests via concrete subclass ---

    private Routes createRoutes() {
        return new Routes() {
            @Override
            public void config() {
                // test implementation
            }
        };
    }

    @Test
    @DisplayName("setBaseViewPath normalizes path")
    void testSetBaseViewPath() {
        Routes routes = createRoutes();
        routes.setBaseViewPath("views");
        assertEquals("/views", routes.getBaseViewPath());
    }

    @Test
    @DisplayName("setBaseViewPath with leading slash")
    void testSetBaseViewPathWithSlash() {
        Routes routes = createRoutes();
        routes.setBaseViewPath("/views");
        assertEquals("/views", routes.getBaseViewPath());
    }

    @Test
    @DisplayName("setBaseViewPath removes trailing slash")
    void testSetBaseViewPathTrailingSlash() {
        Routes routes = createRoutes();
        routes.setBaseViewPath("/views/");
        assertEquals("/views", routes.getBaseViewPath());
    }

    @Test
    @DisplayName("setBaseViewPath blank throws")
    void testSetBaseViewPathBlankThrows() {
        Routes routes = createRoutes();
        assertThrows(IllegalArgumentException.class, () -> routes.setBaseViewPath(""));
    }

    @Test
    @DisplayName("add route adds to list")
    void testAddRoute() {
        Routes routes = createRoutes();
        routes.add("/blog", TestController.class);
        assertEquals(1, routes.getRouteItemList().size());
    }

    @Test
    @DisplayName("add route with viewPath")
    void testAddRouteWithViewPath() {
        Routes routes = createRoutes();
        routes.add("/blog", TestController.class, "/custom");
        assertEquals(1, routes.getRouteItemList().size());
        assertEquals(TestController.class, routes.getRouteItemList().get(0).getControllerClass());
    }

    @Test
    @DisplayName("add multiple routes")
    void testAddMultipleRoutes() {
        Routes routes = createRoutes();
        routes.add("/blog", TestController.class);
        routes.add("/another", AnotherController.class);
        assertEquals(2, routes.getRouteItemList().size());
    }

    @Test
    @DisplayName("getInterceptors returns NULL_INTERS when empty")
    void testGetInterceptorsEmpty() {
        Routes routes = createRoutes();
        Interceptor[] inters = routes.getInterceptors();
        assertSame(InterceptorManager.NULL_INTERS, inters);
    }

    @Test
    @DisplayName("addInterceptor adds interceptor")
    void testAddInterceptor() {
        Routes routes = createRoutes();
        routes.addInterceptor(new TestInterceptor());
        Interceptor[] inters = routes.getInterceptors();
        assertEquals(1, inters.length);
    }

    @Test
    @DisplayName("mappingSuperClass default is false")
    void testMappingSuperClassDefault() {
        Routes routes = createRoutes();
        assertFalse(routes.getMappingSuperClass());
    }

    @Test
    @DisplayName("setMappingSuperClass")
    void testSetMappingSuperClass() {
        Routes routes = createRoutes();
        routes.setMappingSuperClass(true);
        assertTrue(routes.getMappingSuperClass());
    }
}
