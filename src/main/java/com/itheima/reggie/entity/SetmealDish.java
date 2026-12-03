package com.itheima.reggie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 套餐菜品关系实体类
 */
@Data
public class SetmealDish implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 套餐 id */
    private Long setmealId;

    /** 菜品 id */
    private Long dishId;

    /** 菜品名称（冗余） */
    private String name;

    /** 菜品单价 */
    private BigDecimal price;

    /** 份数 */
    private Integer copies;
}
