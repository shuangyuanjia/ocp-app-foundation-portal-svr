package com.sgcc.nxrt.pms.ocp.foundation.common;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 公共模型的纯单元测试：不启动 Spring、不连数据库，保证骨架可回归。
 */
class CommonModelTest {

    @Test
    void pageQueryUsesDefaultsWhenEmpty() {
        PageQuery query = new PageQuery();
        assertEquals(1, query.getPageNum());
        assertEquals(10, query.getPageSize());
        assertEquals(0L, query.offset());
    }

    @Test
    void pageQueryCapsPageSize() {
        PageQuery query = new PageQuery();
        query.setPageNum(3);
        query.setPageSize(10000);
        assertEquals(200, query.getPageSize());
        assertEquals(400L, query.offset());
    }

    @Test
    void pageResultCalculatesPages() {
        PageResult<String> result = PageResult.of(25, Arrays.asList("a", "b"), 2, 10);
        assertEquals(25, result.getTotal());
        assertEquals(2, result.getRecords().size());
        assertEquals(3, result.getPages());
    }

    @Test
    void successCarriesData() {
        Result<String> result = Result.success("ok");
        assertEquals(200, result.getCode());
        assertEquals("ok", result.getData());
    }

    @Test
    void businessErrorCarriesStableCode() {
        Result<?> result = Result.businessError(409, "PORTAL_CONFLICT", "冲突");
        assertEquals(409, result.getCode());
        Object data = result.getData();
        assertTrue(data instanceof Map);
        assertEquals("PORTAL_CONFLICT", ((Map<?, ?>) data).get("errorCode"));
    }

    @Test
    void plainErrorHasNoData() {
        Result<Void> result = Result.error(400, "参数错误");
        assertEquals(400, result.getCode());
        assertNull(result.getData());
    }
}
