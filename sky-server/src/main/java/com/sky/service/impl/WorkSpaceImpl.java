package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.WorkSpaceMapper;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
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
    public BusinessDataVO businessData(LocalDate begin, LocalDate end) {

        Integer newUsers = workSpaceMapper.getNewUsers(begin, end);

        Map<String, Object> valid = workSpaceMapper.getTurnOver(begin, end);

        Double turnover = (Double) valid.get("turnover");

        Long validOrderCount = (Long) valid.get("valid_order");
        Long totalOrderCount = workSpaceMapper.getTotalOrder(begin, end);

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

    /**
     * 查询订单管理数据
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public OrderOverViewVO orderOverview() {
        LocalDate now = LocalDate.now();

        // 获取全部订单
        Long allOrders = workSpaceMapper.getTotalOrder(now, now);

        // 已取消订单
        Long cancelOrders = workSpaceMapper.getByStatus(Orders.CANCELLED, now);

        // 已完成订单
        Long completeOrders = workSpaceMapper.getByStatus(Orders.COMPLETED, now);

        // 待派送
        Long deliveredOrders = workSpaceMapper.getByStatus(Orders.CONFIRMED, now);

        // 待接单
        Long waitingOrders = workSpaceMapper.getByStatus(Orders.TO_BE_CONFIRMED, now);

        return OrderOverViewVO.builder()
                .waitingOrders(waitingOrders)
                .deliveredOrders(deliveredOrders)
                .completedOrders(completeOrders)
                .cancelledOrders(cancelOrders)
                .allOrders(allOrders)
                .build();
    }

    /**
     * 菜品总览
     * @return
     */
    @Override
    public DishOverViewVO dishesOverview() {
        Map<String, Long> map = workSpaceMapper.getDishOverview();
        return DishOverViewVO.builder()
                .discontinued(map.get("discontinued"))
                .sold(map.get("sold"))
                .build();
    }

    /**
     * 套餐总览
     * @return
     */
    @Override
    public SetmealOverViewVO setmealsOverview() {
        Map<String, Long> map = workSpaceMapper.getSetmealOverview();
        return SetmealOverViewVO.builder()
                .discontinued(map.get("discontinued"))
                .sold(map.get("sold"))
                .build();
    }
}
