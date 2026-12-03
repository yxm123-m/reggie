package com.itheima.reggie.common;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 公共字段自动填充：create_time / update_time / create_user / update_user
 */
@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        // 注册等未登录场景没有 ThreadLocal，用 1（系统/管理员）兜底，避免 create_user 为空
        Long userId = BaseContext.getCurrentId() == null ? 1L : BaseContext.getCurrentId();
        setIfExists(metaObject, "createTime", LocalDateTime.now());
        setIfExists(metaObject, "updateTime", LocalDateTime.now());
        setIfExists(metaObject, "createUser", userId);
        setIfExists(metaObject, "updateUser", userId);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        Long userId = BaseContext.getCurrentId() == null ? 1L : BaseContext.getCurrentId();
        setIfExists(metaObject, "updateTime", LocalDateTime.now());
        setIfExists(metaObject, "updateUser", userId);
    }

    /** 实体没有对应字段（如 address_book 没有 create_user）时跳过，避免空指针 */
    private void setIfExists(MetaObject metaObject, String fieldName, Object value) {
        if (metaObject.hasSetter(fieldName)) {
            metaObject.setValue(fieldName, value);
        }
    }
}
