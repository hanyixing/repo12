package com.jfinal.aop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link AopFactory}.
 */
class AopFactoryTest {

    private AopFactory factory;

    // Test helper classes - must be public static for Proxy to work
    public static class SimpleService {
        public String hello() { return "hello"; }
    }

    public static class ServiceB {
        public String value() { return "B"; }
    }

    public static class ServiceA {
        @Inject
        ServiceB serviceB;
    }

    @Singleton(false)
    public static class PrototypeService {
        public String id = java.util.UUID.randomUUID().toString();
    }

    public static class CircularA {
        @Inject CircularB b;
    }

    public static class CircularB {
        @Inject CircularA a;
    }

    public static class ExtendedService extends SimpleService {
        public String extended() { return "extended"; }
    }

    @BeforeEach
    void setup() {
        factory = new AopFactory();
    }

    @AfterEach
    void cleanup() {
        // Reset Aop.aopFactory to default
        Aop.aopFactory = new AopFactory();
    }

    @Test
    @DisplayName("get returns non-null instance")
    void testGetSimpleClass() {
        SimpleService service = factory.get(SimpleService.class);
        assertNotNull(service);
    }

    @Test
    @DisplayName("get singleton returns same instance")
    void testGetSingletonReturnsSameInstance() {
        SimpleService s1 = factory.get(SimpleService.class);
        SimpleService s2 = factory.get(SimpleService.class);
        assertSame(s1, s2);
    }

    @Test
    @DisplayName("get with @Singleton(false) returns different instances")
    void testGetPrototypeReturnsDifferentInstance() {
        PrototypeService p1 = factory.get(PrototypeService.class);
        PrototypeService p2 = factory.get(PrototypeService.class);
        assertNotSame(p1, p2);
    }

    @Test
    @DisplayName("setSingleton(false) changes default behavior")
    void testSetSingletonFalse() {
        factory.setSingleton(false);
        SimpleService s1 = factory.get(SimpleService.class);
        SimpleService s2 = factory.get(SimpleService.class);
        assertNotSame(s1, s2);
    }

    @Test
    @DisplayName("isSingleton reflects setter")
    void testIsSingleton() {
        assertTrue(factory.isSingleton());
        factory.setSingleton(false);
        assertFalse(factory.isSingleton());
    }

    @Test
    @DisplayName("inject populates @Inject fields")
    void testInjectField() {
        ServiceA serviceA = factory.get(ServiceA.class);
        assertNotNull(serviceA.serviceB);
    }

    @Test
    @DisplayName("inject on existing object")
    void testInjectExistingObject() {
        ServiceA serviceA = new ServiceA();
        assertNull(serviceA.serviceB);
        factory.inject(serviceA);
        assertNotNull(serviceA.serviceB);
    }

    @Test
    @DisplayName("addMapping class to class")
    void testAddMapping() {
        factory.addMapping(SimpleService.class, ExtendedService.class);
        SimpleService service = factory.get(SimpleService.class);
        assertTrue(service instanceof ExtendedService);
    }

    @Test
    @DisplayName("addMapping duplicate throws RuntimeException")
    void testAddMappingDuplicateThrows() {
        factory.addMapping(SimpleService.class, ExtendedService.class);
        assertThrows(RuntimeException.class,
                () -> factory.addMapping(SimpleService.class, ExtendedService.class));
    }

    @Test
    @DisplayName("addMapping null params throws")
    void testAddMappingNullThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.addMapping((Class<SimpleService>) null, SimpleService.class));
        assertThrows(IllegalArgumentException.class,
                () -> factory.addMapping(SimpleService.class, (Class<? extends SimpleService>) null));
    }

    @Test
    @DisplayName("addMapping by name")
    void testAddMappingByName() {
        factory.addMapping("myService", SimpleService.class);
        SimpleService service = factory.get("myService");
        assertNotNull(service);
    }

    @Test
    @DisplayName("get by name not found throws")
    void testGetByNameNotFoundThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.get("nonexistent"));
    }

    @Test
    @DisplayName("addSingletonObject stores and retrieves instance")
    void testAddSingletonObject() {
        SimpleService instance = new SimpleService();
        factory.addSingletonObject(SimpleService.class, instance);
        SimpleService retrieved = factory.get(SimpleService.class);
        assertSame(instance, retrieved);
    }

    @Test
    @DisplayName("addSingletonObject already exists throws")
    void testAddSingletonObjectAlreadyExistsThrows() {
        SimpleService instance1 = new SimpleService();
        SimpleService instance2 = new SimpleService();
        factory.addSingletonObject(SimpleService.class, instance1);
        assertThrows(RuntimeException.class,
                () -> factory.addSingletonObject(SimpleService.class, instance2));
    }

    @Test
    @DisplayName("addSingletonObject null type throws")
    void testAddSingletonObjectNullTypeThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.addSingletonObject(null, new SimpleService()));
    }

    @Test
    @DisplayName("addSingletonObject null object throws")
    void testAddSingletonObjectNullObjectThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.addSingletonObject(SimpleService.class, null));
    }

    @Test
    @DisplayName("addSingletonObject Class type throws")
    void testAddSingletonObjectClassTypeThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.addSingletonObject(SimpleService.class, SimpleService.class));
    }

    @Test
    @DisplayName("getUsefulClass returns same class for normal class")
    void testGetUsefulClass() {
        assertEquals(SimpleService.class, factory.getUsefulClass(SimpleService.class));
    }

    @Test
    @DisplayName("setInjectSuperClass reflects in getter")
    void testSetInjectSuperClass() {
        assertFalse(factory.isInjectSuperClass());
        factory.setInjectSuperClass(true);
        assertTrue(factory.isInjectSuperClass());
    }

    @Test
    @DisplayName("getMappingClass without mapping returns input class")
    void testGetMappingClassNoMapping() {
        assertEquals(SimpleService.class, factory.getMappingClass(SimpleService.class));
    }

    @Test
    @DisplayName("getMappingClass with mapping returns mapped class")
    void testGetMappingClassWithMapping() {
        factory.addMapping(SimpleService.class, ExtendedService.class);
        assertEquals(ExtendedService.class, factory.getMappingClass(SimpleService.class));
    }

    @Test
    @DisplayName("circular injection does not infinite loop")
    void testCircularInjection() {
        CircularA a = factory.get(CircularA.class);
        assertNotNull(a);
        assertNotNull(a.b);
    }

    @Test
    @DisplayName("addSingletonObject without type uses class")
    void testAddSingletonObjectWithoutType() {
        SimpleService instance = new SimpleService();
        factory.addSingletonObject(instance);
        SimpleService retrieved = factory.get(SimpleService.class);
        assertSame(instance, retrieved);
    }

    @Test
    @DisplayName("addMapping name duplicate throws")
    void testAddMappingNameDuplicateThrows() {
        factory.addMapping("svc", SimpleService.class);
        assertThrows(RuntimeException.class,
                () -> factory.addMapping("svc", SimpleService.class));
    }

    @Test
    @DisplayName("addMapping name null throws")
    void testAddMappingNameNullThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.addMapping((String) null, SimpleService.class));
    }
}
