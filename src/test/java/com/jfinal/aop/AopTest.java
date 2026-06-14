package com.jfinal.aop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Aop} static facade.
 */
class AopTest {

    public static class TestService {
        public String getValue() { return "test"; }
    }

    public static class DepService {
        public String dep() { return "dep"; }
    }

    public static class HostService {
        @Inject
        DepService depService;
    }

    @BeforeEach
    void setup() {
        Aop.aopFactory = new AopFactory();
    }

    @AfterEach
    void cleanup() {
        Aop.aopFactory = new AopFactory();
    }

    @Test
    @DisplayName("Aop.get returns instance")
    void testGet() {
        TestService service = Aop.get(TestService.class);
        assertNotNull(service);
        assertEquals("test", service.getValue());
    }

    @Test
    @DisplayName("Aop.inject populates @Inject fields")
    void testInject() {
        HostService host = new HostService();
        assertNull(host.depService);
        Aop.inject(host);
        assertNotNull(host.depService);
    }

    @Test
    @DisplayName("Aop.get by name after addMapping")
    void testGetByName() {
        AopManager.me().addMapping("testSvc", TestService.class);
        TestService service = Aop.get("testSvc");
        assertNotNull(service);
    }
}
