package com.sky.mapper;

import com.sky.dto.DataOverViewQueryDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface ReportMapper {
    @Select("select DATE(order_time) order_date, SUM(amount) amount from orders where pay_status = 1 and DATE(order_time) between #{begin} and #{end} group by DATE(order_time) order by DATE(order_time)")
    List<Map<String, Object>> getStatistic(LocalDate begin, LocalDate end);

    @Select("select DATE(create_time) create_date, count(user.id) user_count from user where DATE(create_time) between #{begin} and #{end} group by DATE(create_time)")
    List<Map<String, Object>> userStatistic(LocalDate begin, LocalDate end);

    @Select("select DATE(order_time) order_date,count(IF(status = 5, 1, NULL)) complete_order,count(IF(status = 5, NULL, 1)) other_order from orders where DATE(order_time) between #{begin} and #{end} group by DATE(order_time);\n")
    List<Map<String, Object>> orderStatistic(LocalDate begin, LocalDate end);

    @Select("select od.name, sum(od.number) total from order_detail od join orders o on od.order_id = o.id where o.status = 5 and DATE(o.order_time) between #{begin} and #{end} group by name order by total desc limit 0, 10")
    List<Map<String, Object>> getTop10(LocalDate begin, LocalDate end);
}
