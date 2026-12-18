package com.sky.service.impl;

import com.sky.dto.DataOverViewQueryDTO;
import com.sky.mapper.ReportMapper;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import io.swagger.models.auth.In;
import org.apache.commons.collections4.list.GrowthList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;

    /**
     * 营业额统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public TurnoverReportVO turnover(LocalDate begin, LocalDate end) {
        List<Map<String, Object>> map = reportMapper.getStatistic(begin, end);

        // 建立 存在的日期：结果对象 索引
        Map<String, Map<String, Object>> stringMapList = new HashMap<>();
        for (Map<String, Object> m : map) {
            String date = String.valueOf(m.get("order_date"));
            stringMapList.put(date, m);
        }

        List<Object> dateList = new ArrayList<>();
        List<Object> turnoverList = new ArrayList<>();

        // 遍历范围内每一天，如果有结果的话存入相应结果，否则存入0.0
        for (LocalDate date = begin; !date.isAfter(end); date = date.plusDays(1)) {
            String key = date.toString();
            dateList.add(key);

            Map<String, Object> objectMap = stringMapList.get(key);
            Object amount = objectMap == null ? null : objectMap.get("amount");

            turnoverList.add(amount == null ? 0.0 : amount);
        }

        return TurnoverReportVO.builder()
                .dateList(ListToString(dateList))
                .turnoverList(ListToString(turnoverList))
                .build();
    }

    /**
     * 用户统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO userStatistic(LocalDate begin, LocalDate end) {
        List<Map<String, Object>> mapList = reportMapper.userStatistic(begin, end);

        Map<String, Map<String, Object>> stringMapMap = new HashMap<>();
        for (Map<String, Object> m : mapList) {
            String date = m.get("create_date").toString();
            stringMapMap.put(date, m);
        }

        List<String> dateList = new ArrayList<>();
        List<Long> newUserList = new ArrayList<>();
        List<Long> totalUserList = new ArrayList<>();

        Long ttl = 0L;

        for (LocalDate date = begin; !date.isAfter(end); date = date.plusDays(1)) {
            String key = date.toString();
            dateList.add(key);
            Map<String, Object> stringObjectMap = stringMapMap.get(key);
            Object val = stringObjectMap == null ? null : stringObjectMap.get("user_count");

            Long newUser = val == null ? 0L : (Long) val;
            ttl += newUser;

            newUserList.add(newUser);
            totalUserList.add(ttl);
        }

        return UserReportVO.builder()
                .dateList(ListToString(dateList))
                .newUserList(ListToString(newUserList))
                .totalUserList(ListToString(totalUserList))
                .build();
    }

    /**
     * 订单统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public OrderReportVO orderStatistics(LocalDate begin, LocalDate end) {
        List<Map<String, Object>> map = reportMapper.orderStatistic(begin, end);

        Map<String, Map<String, Object>> mapMap = new HashMap<>();
        for (Map<String, Object> m : map) {
            String key = m.get("order_date").toString();
            mapMap.put(key, m);
        }

        List<String> dateList = new ArrayList<>();
        List<Long> orderCountList = new ArrayList<>();
        List<Long> validOrderCountList = new ArrayList<>();
        Long totalOrderCount = 0L;
        Long validOrderCount = 0L;

        for (LocalDate date = begin; !date.isAfter(end); date = date.plusDays(1)) {
            String key = date.toString();
            dateList.add(key);

            Map<String, Object> objectMap = mapMap.get(key);
            Long completeOrder = objectMap == null ? 0L : (Long) objectMap.get("complete_order");
            Long other_order = objectMap == null ? 0L : (Long) objectMap.get("other_order");
            orderCountList.add(completeOrder + other_order);
            validOrderCountList.add(completeOrder);
            totalOrderCount = totalOrderCount + completeOrder + other_order;
            validOrderCount += completeOrder;
        }

        Double orderCompletionRate = 0.0;
        if (totalOrderCount != 0) {
            orderCompletionRate = validOrderCount * 1.0 / totalOrderCount;
        }

        return OrderReportVO.builder()
                .dateList(ListToString(dateList))
                .orderCountList(ListToString(orderCountList))
                .validOrderCountList(ListToString(validOrderCountList))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    /**
     * 获取销量top10
     * @param begin
     * @param end
     * @return
     */
    @Override
    public SalesTop10ReportVO getTop10(LocalDate begin, LocalDate end) {
        List<Map<String, Object>> mapList = reportMapper.getTop10(begin, end);

        List<Object> nameList = mapList.stream().map(n -> n.get("name")).collect(Collectors.toList());
        List<Object> numberList = mapList.stream().map(t -> t.get("total")).collect(Collectors.toList());

        return SalesTop10ReportVO.builder()
                .nameList(ListToString(nameList))
                .numberList(ListToString(numberList))
                .build();
    }

    /**
     * 将集合转为符合EChart要求的String
     * 每个元素以逗号分隔
     * @param list
     * @return
     */
    private String ListToString(List<?> list) {
        Integer size = list.size();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < size; i++) {
            sb.append(String.valueOf(list.get(i)));
            if (i < size - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
    }
}
