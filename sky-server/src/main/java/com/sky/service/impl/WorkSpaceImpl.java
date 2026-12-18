package com.sky.service.impl;

import com.sky.mapper.WorkSpaceMapper;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

@Service
public class WorkSpaceImpl implements WorkSpaceService {

    @Autowired
    private WorkSpaceMapper workSpaceMapper;

    /**
     * 查询今日运营数据
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public BusinessDataVO businessData() {
        LocalDate now = LocalDate.now();
        Integer newUsers = workSpaceMapper.getNewUsers(now);

        Map<String, Object> valid = workSpaceMapper.getTurnOver(now);

        Double turnover = (Double) valid.get("turnover");

        Long validOrderCount = (Long) valid.get("valid_order");
        Integer totalOrderCount = workSpaceMapper.getTotalOrder(now);

        Double orderCompleteRate = 0D;
        if (totalOrderCount != 0) {
            orderCompleteRate = validOrderCount * 1.0 / totalOrderCount;
        }

        Double unitPrice = 0D;
        if (validOrderCount != 0) {
            unitPrice = turnover / validOrderCount * 1.0;
        }

        return BusinessDataVO.builder()
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompleteRate)
                .unitPrice(unitPrice)
                .newUsers(newUsers)
                .build();
    }
}
