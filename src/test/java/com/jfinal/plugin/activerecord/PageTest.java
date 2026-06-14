package com.jfinal.plugin.activerecord;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for {@link Page}.
 */
class PageTest {

    @Test
    @DisplayName("constructor with all parameters")
    void testConstructorWithArgs() {
        List<String> list = Arrays.asList("a", "b", "c");
        Page<String> page = new Page<>(list, 1, 10, 5, 50);

        assertEquals(list, page.getList());
        assertEquals(1, page.getPageNumber());
        assertEquals(10, page.getPageSize());
        assertEquals(5, page.getTotalPage());
        assertEquals(50, page.getTotalRow());
    }

    @Test
    @DisplayName("default constructor creates empty page")
    void testDefaultConstructor() {
        Page<String> page = new Page<>();
        assertNull(page.getList());
        assertEquals(0, page.getPageNumber());
        assertEquals(0, page.getPageSize());
        assertEquals(0, page.getTotalPage());
        assertEquals(0, page.getTotalRow());
    }

    @Test
    @DisplayName("setters and getters work correctly")
    void testSettersAndGetters() {
        Page<Integer> page = new Page<>();
        List<Integer> list = Arrays.asList(1, 2, 3);

        page.setList(list);
        page.setPageNumber(3);
        page.setPageSize(20);
        page.setTotalPage(10);
        page.setTotalRow(200);

        assertEquals(list, page.getList());
        assertEquals(3, page.getPageNumber());
        assertEquals(20, page.getPageSize());
        assertEquals(10, page.getTotalPage());
        assertEquals(200, page.getTotalRow());
    }

    @Test
    @DisplayName("isFirstPage returns true for page 1")
    void testIsFirstPage() {
        Page<String> page = new Page<>(null, 1, 10, 5, 50);
        assertTrue(page.isFirstPage());
    }

    @Test
    @DisplayName("isFirstPage returns false for page 2")
    void testIsNotFirstPage() {
        Page<String> page = new Page<>(null, 2, 10, 5, 50);
        assertFalse(page.isFirstPage());
    }

    @Test
    @DisplayName("isLastPage returns true when pageNumber equals totalPage")
    void testIsLastPage() {
        Page<String> page = new Page<>(null, 5, 10, 5, 50);
        assertTrue(page.isLastPage());
    }

    @Test
    @DisplayName("isLastPage returns false when pageNumber < totalPage")
    void testIsNotLastPage() {
        Page<String> page = new Page<>(null, 3, 10, 5, 50);
        assertFalse(page.isLastPage());
    }

    @Test
    @DisplayName("isLastPage returns true when pageNumber > totalPage")
    void testIsLastPageWhenExceeds() {
        Page<String> page = new Page<>(null, 6, 10, 5, 50);
        assertTrue(page.isLastPage());
    }

    @Test
    @DisplayName("toString contains pagination info")
    void testToString() {
        Page<String> page = new Page<>(null, 1, 10, 5, 50);
        String str = page.toString();
        assertNotNull(str);
        assertTrue(str.contains("pageNumber"));
        assertTrue(str.contains("pageSize"));
        assertTrue(str.contains("totalPage"));
        assertTrue(str.contains("totalRow"));
    }

    @Test
    @DisplayName("generic type Page<String> works")
    void testGenericString() {
        List<String> list = Arrays.asList("hello", "world");
        Page<String> page = new Page<>(list, 1, 10, 1, 2);
        assertEquals(2, page.getList().size());
        assertEquals("hello", page.getList().get(0));
    }

    @Test
    @DisplayName("generic type Page<Integer> works")
    void testGenericInteger() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        Page<Integer> page = new Page<>(list, 1, 3, 1, 3);
        assertEquals(3, page.getList().size());
        assertEquals(1, (int) page.getList().get(0));
    }
}
