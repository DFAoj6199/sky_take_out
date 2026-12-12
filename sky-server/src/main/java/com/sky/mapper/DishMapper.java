package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     * @param categoryId
     * @return
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    @AutoFill(type = OperationType.INSERT)
    void addDish(Dish dish);

    List<DishVO> page(DishPageQueryDTO dishPageQueryDTO);

    @Select("select * from dish where id = #{id}")
    Dish getById(Long id);

    /**
     * 根据食物id删除记录以及关联的口味
     * @param ids
     */
    void delete(List<Long> ids);

    @AutoFill(type = OperationType.UPDATE)
    void update(Dish dish);

    @Select("select * from dish where category_id = #{id}")
    List<Dish> getByCategoryId(Long categoryId);

    @Select("select d.* from setmeal_dish sd join dish d on sd.dish_id = d.id where sd.setmeal_id = #{id}")
    List<Dish> getBySetMealId(Long id);
}
