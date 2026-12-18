package com.sky.service.impl;

import com.sky.dto.DataOverViewQueryDTO;
import com.sky.mapper.ReportMapper;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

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
                .dateList(dateList.toString())
                .turnoverList(turnoverList.toString())
                .build();
    }
}
