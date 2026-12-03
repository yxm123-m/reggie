package com.itheima.reggie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/**
 * 菜品口味实体类
 */
@Data
public class DishFlavor implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 菜品 id */
    private Long dishId;

    /** 口味名称 */
    private String name;

    /** 口味数据，如 ["不辣","微辣"] */
    private String value;
}
