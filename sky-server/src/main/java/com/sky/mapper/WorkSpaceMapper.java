package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.Map;

@Mapper
public interface WorkSpaceMapper {
    @Select("select count(user.id) from user where date(create_time) = #{now}")
    Integer getNewUsers(LocalDate now);

    @Select("select cast(ifnull(sum(amount),0) as double ) turnover, ifnull(count(id),0) valid_order from orders where status = 5 and DATE(order_time) = #{now};")
    Map<String, Object> getTurnOver(LocalDate now);

    @Select("select count(id) from orders where DATE(order_time) = #{now} ")
    Integer getTotalOrder(LocalDate now);
}
