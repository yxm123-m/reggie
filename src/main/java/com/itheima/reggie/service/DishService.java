package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.dto.DishDto;
import com.itheima.reggie.entity.Dish;

import java.util.List;

public interface DishService extends IService<Dish> {

    /** 新增菜品，同时保存口味 */
    void saveWithFlavor(DishDto dishDto);

    /** 根据 id 查询菜品，带口味 */
    DishDto getByIdWithFlavor(Long id);

    /** 修改菜品，同时更新口味 */
    void updateWithFlavor(DishDto dishDto);

    /** 批量删除菜品（起售中的不允许删除） */
    void removeWithFlavor(List<Long> ids);

    /** 条件查询菜品，带口味（用户端使用） */
    List<DishDto> listWithFlavor(Dish dish);
}
