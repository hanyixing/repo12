package com.jfinal.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import com.jfinal.config.Routes;

/**
 * Tests for {@link ActionMapping}.
 */
class ActionMappingTest {

    public static class TestController extends Controller {
        public void index() {}
        public void list() {}
        public void show() {}
    }

    public static class AdminController extends Controller {
        public void index() {}
        public void dashboard() {}

        @NotAction
        public void hidden() {}
    }

    /**
     * Test subclass that exposes the protected buildActionMapping method.
     */
    static class TestActionMapping extends ActionMapping {
        public TestActionMapping(Routes routes) {
            super(routes);
        }

        public void build() {
            buildActionMapping();
        }
    }

    private Routes createTestRoutes() {
        return new Routes() {
            @Override
            public void config() {
                add("/test", TestController.class);
                add("/admin", AdminController.class);
            }
        };
    }

    @Test
    @DisplayName("index method maps to controller path")
    void testIndexMethodMapsToControllerPath() {
        Routes routes = createTestRoutes();
        routes.config();
        TestActionMapping mapping = new TestActionMapping(routes);
        mapping.build();

        Action action = mapping.getAction("/test", new String[1]);
        assertNotNull(action);
        assertEquals("index", action.getMethodName());
        assertEquals("/test", action.getActionKey());
    }

    @Test
    @DisplayName("non-index method maps to controllerPath/methodName")
    void testNonIndexMethodMapsToPathSlashMethod() {
        Routes routes = createTestRoutes();
        routes.config();
        TestActionMapping mapping = new TestActionMapping(routes);
        mapping.build();

        Action action = mapping.getAction("/test/list", new String[1]);
        assertNotNull(action);
        assertEquals("list", action.getMethodName());
        assertEquals("/test/list", action.getActionKey());
    }

    @Test
    @DisplayName("getAction exact match")
    void testGetActionExactMatch() {
        Routes routes = createTestRoutes();
        routes.config();
        TestActionMapping mapping = new TestActionMapping(routes);
        mapping.build();

        Action action = mapping.getAction("/admin", new String[1]);
        assertNotNull(action);
        assertEquals("index", action.getMethodName());
    }

    @Test
    @DisplayName("getAction with url parameter")
    void testGetActionWithPara() {
        Routes routes = createTestRoutes();
        routes.config();
        TestActionMapping mapping = new TestActionMapping(routes);
        mapping.build();

        String[] urlPara = new String[1];
        Action action = mapping.getAction("/test/123", urlPara);
        assertNotNull(action);
        assertEquals("123", urlPara[0]);
    }

    @Test
    @DisplayName("getAction not found returns null")
    void testGetActionNotFound() {
        Routes routes = createTestRoutes();
        routes.config();
        TestActionMapping mapping = new TestActionMapping(routes);
        mapping.build();

        Action action = mapping.getAction("/nonexistent", new String[1]);
        assertNull(action);
    }

    @Test
    @DisplayName("getAllActionKeys returns sorted list")
    void testGetAllActionKeys() {
        Routes routes = createTestRoutes();
        routes.config();
        TestActionMapping mapping = new TestActionMapping(routes);
        mapping.build();

        List<String> keys = mapping.getAllActionKeys();
        assertNotNull(keys);
        assertTrue(keys.size() >= 5);  // test: index, list, show; admin: index, dashboard

        // Verify sorted
        for (int i = 1; i < keys.size(); i++) {
            assertTrue(keys.get(i - 1).compareTo(keys.get(i)) <= 0);
        }
    }

    @Test
    @DisplayName("@NotAction annotated method is excluded from direct mapping")
    void testNotActionAnnotation() {
        Routes routes = createTestRoutes();
        routes.config();
        TestActionMapping mapping = new TestActionMapping(routes);
        mapping.build();

        // /admin/hidden should NOT be a direct action key
        List<String> keys = mapping.getAllActionKeys();
        assertFalse(keys.contains("/admin/hidden"), "@NotAction method should not have a direct action key");

        // When accessing /admin/hidden, it resolves to /admin index with urlPara="hidden"
        String[] urlPara = new String[1];
        Action action = mapping.getAction("/admin/hidden", urlPara);
        assertNotNull(action); // resolves to /admin index
        assertEquals("index", action.getMethodName());
        assertEquals("hidden", urlPara[0]); // "hidden" becomes url parameter
    }

    @Test
    @DisplayName("admin dashboard action is mapped")
    void testAdminDashboardAction() {
        Routes routes = createTestRoutes();
        routes.config();
        TestActionMapping mapping = new TestActionMapping(routes);
        mapping.build();

        Action action = mapping.getAction("/admin/dashboard", new String[1]);
        assertNotNull(action);
        assertEquals("dashboard", action.getMethodName());
    }
}
