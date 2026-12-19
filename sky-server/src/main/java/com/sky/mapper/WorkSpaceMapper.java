package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.Map;

@Mapper
public interface WorkSpaceMapper {
    @Select("select count(user.id) from user where date(create_time) between #{begin} and #{end}")
    Integer getNewUsers(LocalDate begin, LocalDate end);

    @Select("select cast(ifnull(sum(amount),0) as double ) turnover, ifnull(count(id),0) valid_order from orders where status = 5 and DATE(order_time) between #{begin} and #{end};")
    Map<String, Object> getTurnOver(LocalDate begin, LocalDate end);

    @Select("select count(id) from orders where DATE(order_time) between #{begin} and #{end} ")
    Long getTotalOrder(LocalDate begin, LocalDate end);

    @Select("select count(id) from orders where status = #{status} and DATE(order_time) = #{now};")
    Long getByStatus(Integer status, LocalDate now);

    @Select("select count(if(status = 0,null,1)) sold, count(if(status = 0,0,null)) discontinued from dish")
    Map<String, Long> getDishOverview();

    @Select("select count(if(status = 0,null,1)) sold, count(if(status = 0,0,null)) discontinued from setmeal")
    Map<String, Long> getSetmealOverview();
}
