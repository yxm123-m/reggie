package com.itheima.reggie.common;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ResultTest {

    @Test
    void factoriesUseContractCodes() {
        assertEquals(200, Result.success("data").getCode());
        assertEquals(4001, Result.error("error").getCode());
        assertEquals(400, Result.empty("empty").getCode());
    }

    @Test
    void successSupportsCustomMessage() {
        Result<String> result = Result.success("查询成功", "data");

        assertEquals("查询成功", result.getMsg());
        assertEquals("data", result.getData());
    }

    @Test
    void resultCodesMapToHttpStatus() {
        MockHttpServletResponse response = new MockHttpServletResponse();

        Result.success("data").applyTo(response);
        assertEquals(200, response.getStatus());

        Result.error("error").applyTo(response);
        assertEquals(4001, response.getStatus());

        Result.empty("empty").applyTo(response);
        assertEquals(400, response.getStatus());
    }

    @Test
    void failedResultsDoNotExposeData() {
        assertNull(Result.error("error").getData());
        assertNull(Result.empty("empty").getData());
    }
}
