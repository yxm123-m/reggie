package com.itheima.reggie.dto;

import com.itheima.reggie.entity.Dish;
import com.itheima.reggie.entity.DishFlavor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜品 DTO：菜品 + 口味列表
 */
@Data
public class DishDto extends Dish {

    private List<DishFlavor> flavors = new ArrayList<>();

    /** 分类名称（列表展示用） */
    private String categoryName;

    /** 份数（套餐编辑时使用） */
    private Integer copies;
}
