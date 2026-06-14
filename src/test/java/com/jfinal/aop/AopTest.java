package com.jfinal.aop;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * 针对 Aop 与 AopFactory 的依赖注入功能进行单元测试。
 *
 * 说明：测试用的目标类均不含拦截器（@Before），因此 com.jfinal.proxy.ProxyFactory
 * 的 needProxy() 为 false，会直接返回原始类的实例，无需运行期 javac 以及
 * javassist / cglib（这些为 provided 依赖，不在测试 classpath 中）。
 */
public class AopTest {

	// ---------- 测试用目标类 ----------

	public static class Dep {
	}

	public static class MidService {
		@Inject
		Dep dep;
	}

	public static class TopService {
		@Inject
		MidService mid;
	}

	public interface IFoo {
	}

	public static class FooImpl implements IFoo {
	}

	public interface IBar {
	}

	public static class BarImpl implements IBar {
	}

	public static class UsesBar {
		// 指定注入的实现类
		@Inject(BarImpl.class)
		IBar bar;
	}

	// ---------- Aop 门面：创建对象 + 注入 ----------

	@Test
	public void get_createsInstanceAndInjectsField() {
		MidService mid = Aop.get(MidService.class);
		assertNotNull(mid, "Aop.get 应当创建对象");
		assertNotNull(mid.dep, "@Inject 字段应当被注入");
	}

	@Test
	public void get_nestedInjection() {
		TopService top = Aop.get(TopService.class);
		assertNotNull(top);
		assertNotNull(top.mid, "一级依赖应被注入");
		assertNotNull(top.mid.dep, "嵌套依赖应被注入");
	}

	@Test
	public void get_singletonByDefault() {
		TopService t1 = Aop.get(TopService.class);
		TopService t2 = Aop.get(TopService.class);
		assertSame(t1, t2, "默认应为单例");

		MidService mid = Aop.get(MidService.class);
		assertSame(t1.mid, mid, "被注入的依赖应与单独获取的单例一致");
	}

	@Test
	public void get_injectSpecifiedImplementation() {
		UsesBar usesBar = Aop.get(UsesBar.class);
		assertNotNull(usesBar.bar);
		assertTrue(usesBar.bar instanceof BarImpl, "@Inject(BarImpl.class) 应注入指定实现");
	}

	@Test
	public void inject_existingObject() {
		MidService mid = new MidService();
		assertNull(mid.dep, "注入前字段应为 null");
		MidService ret = Aop.inject(mid);
		assertSame(mid, ret, "inject 应返回传入对象本身");
		assertNotNull(mid.dep, "inject 后字段应被注入");
	}

	// ---------- AopFactory：使用独立实例，避免污染全局静态工厂 ----------

	@Test
	public void factory_singletonByDefault() {
		AopFactory factory = new AopFactory();
		assertTrue(factory.isSingleton(), "默认应为单例模式");
		Dep a = factory.get(Dep.class);
		Dep b = factory.get(Dep.class);
		assertSame(a, b);
	}

	@Test
	public void factory_prototypeReturnsDifferentInstances() {
		AopFactory factory = new AopFactory().setSingleton(false);
		assertTrue(!factory.isSingleton());
		Dep a = factory.get(Dep.class);
		Dep b = factory.get(Dep.class);
		assertNotSame(a, b, "非单例模式应返回不同实例");
	}

	@Test
	public void factory_addMappingInterfaceToImpl() {
		AopFactory factory = new AopFactory();
		factory.addMapping(IFoo.class, FooImpl.class);

		assertSame(FooImpl.class, factory.getMappingClass(IFoo.class));
		IFoo foo = factory.get(IFoo.class);
		assertTrue(foo instanceof FooImpl, "接口应被注入其映射的实现类");
	}

	@Test
	public void factory_getMappingClassDefault() {
		AopFactory factory = new AopFactory();
		assertSame(Dep.class, factory.getMappingClass(Dep.class), "无映射时应返回原类型");
	}

	@Test
	public void factory_addSingletonObjectAndGet() {
		AopFactory factory = new AopFactory();
		Dep dep = new Dep();
		factory.addSingletonObject(dep);
		assertSame(dep, factory.get(Dep.class), "应返回登记的单例对象");
	}

	@Test
	public void factory_addSingletonObjectValidation() {
		AopFactory factory = new AopFactory();
		// 类型为 null
		assertThrows(IllegalArgumentException.class, () -> factory.addSingletonObject(null, new Dep()));
		// 单例对象为 null
		assertThrows(IllegalArgumentException.class, () -> factory.addSingletonObject(Dep.class, null));
		// 单例对象本身是 Class
		assertThrows(IllegalArgumentException.class, () -> factory.addSingletonObject(Object.class, String.class));
		// 类型不兼容
		assertThrows(IllegalArgumentException.class, () -> factory.addSingletonObject(String.class, new Dep()));
	}

	@Test
	public void factory_addSingletonObjectDuplicateThrows() {
		AopFactory factory = new AopFactory();
		factory.addSingletonObject(new Dep());
		assertThrows(RuntimeException.class, () -> factory.addSingletonObject(new Dep()),
				"重复登记同类型单例应抛异常");
	}

	@Test
	public void factory_getByName() {
		AopFactory factory = new AopFactory();
		factory.addMapping("foo", FooImpl.class);
		Object foo = factory.get("foo");
		assertTrue(foo instanceof FooImpl, "应支持按名称获取对象");
	}

	@Test
	public void factory_getByUnknownNameThrows() {
		AopFactory factory = new AopFactory();
		assertThrows(IllegalArgumentException.class, () -> factory.get("not-exists"));
	}

	@Test
	public void factory_injectSuperClassToggle() {
		AopFactory factory = new AopFactory();
		assertTrue(!factory.isInjectSuperClass(), "默认不对超类注入");
		factory.setInjectSuperClass(true);
		assertTrue(factory.isInjectSuperClass());
	}
}
