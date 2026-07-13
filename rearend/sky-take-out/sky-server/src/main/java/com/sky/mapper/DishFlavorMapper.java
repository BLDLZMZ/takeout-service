package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {


    /**
     * 批量插入口味数据
     * @param flavors
     */
    void insertBatch(List<DishFlavor> flavors);


    /**
     * 根据菜品id删除口味数据
     * @param dish_id
     */
    @Delete("delete from dish_flavor where dish_id=#{id}")
    void deleteByDishid(Long dish_id);


    /**
     * 根据菜品id批量删除关联的口味数据
     * @param dishIds
     */
    void deleteByDishids(List<Long> dishIds);


    /**
     * 根据菜品id查询口味数据
     * @param dishiId
     * @return
     */
    @Select("select * from dish_flavor where dish_id=${dishiId}")
    List<DishFlavor> getByDishId(Long dishiId);
}
