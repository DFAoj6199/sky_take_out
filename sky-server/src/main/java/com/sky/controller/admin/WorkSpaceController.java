package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Slf4j
@RestController
@RequestMapping("/admin/workspace")
public class WorkSpaceController {

    @Autowired
    private WorkSpaceService workSpaceService;

    /**
     * 查询今日运营数据
     * @return
     */
    @GetMapping("/businessData")
    public Result businessDate() {
        log.info("查询今日运营数据");
        LocalDate now = LocalDate.now();
        BusinessDataVO businessDataVO = workSpaceService.businessData(now, now);
        return Result.success(businessDataVO);
    }

    /**
     * 订单管理
     * @return
     */
    @GetMapping("/overviewOrders")
    public Result overviewOrders() {
        log.info("订单管理数据");
        OrderOverViewVO orderOverViewVO = workSpaceService.orderOverview();
        return Result.success(orderOverViewVO);
    }

    /**
     * 菜品总览
     * @return
     */
    @GetMapping("/overviewDishes")
    public Result overviewDishes() {
        log.info("菜品总览");
        DishOverViewVO dish = workSpaceService.dishesOverview();
        return Result.success(dish);
    }

    /**
     * 套餐总览
     * @return
     */
    @GetMapping("/overviewSetmeals")
    public Result overviewSetmeals() {
        log.info("套餐总览");
        SetmealOverViewVO setmealOverViewVO = workSpaceService.setmealsOverview();
        return Result.success(setmealOverViewVO);
    }

}
