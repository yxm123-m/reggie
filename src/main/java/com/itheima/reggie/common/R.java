package com.itheima.reggie.common;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 通用返回结果类，服务端响应的数据最终都会封装成此对象
 *
 * @param <T> 响应数据的类型
 */
@Data
public class R<T> {

    /** 响应编码：1 成功，0 和其他数字失败 */
    private Integer code;

    /** 响应信息 */
    private String msg;

    /** 响应数据 */
    private T data;

    /** 动态数据 */
    private Map<String, Object> map = new HashMap<>();

    public static <T> R<T> success(T object) {
        R<T> r = new R<>();
        r.code = 1;
        r.data = object;
        r.msg = "操作成功";
        return r;
    }

    public static <T> R<T> error(String msg) {
        R<T> r = new R<>();
        r.code = 0;
        r.msg = msg;
        return r;
    }

    public R<T> add(String key, Object value) {
        this.map.put(key, value);
        return this;
    }
}
