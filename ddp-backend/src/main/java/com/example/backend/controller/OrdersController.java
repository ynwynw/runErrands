package com.example.backend.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.common.model.PageResult;
import com.example.backend.common.result.BaseResponse;
import com.example.backend.common.result.Result;
import com.example.backend.entity.Orders;
import com.example.backend.entity.User;
import com.example.backend.entity.vo.order.OrderVO;
import com.example.backend.service.IOrdersService;
import com.example.backend.common.enums.OrdersEnum;
import com.example.backend.mapper.OrdersMapper;
import com.example.backend.mapper.UserMapper;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author
 * @description 订单控制层
 */
@RequestMapping("/orders")
@RestController
public class OrdersController {
    @Resource
    private IOrdersService ordersService;

    @SaIgnore
    @ApiOperation(value = "分页条件查询订单接口")
    @GetMapping("/page")
    public BaseResponse<PageResult<List<OrderVO>>> page(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String orderNo) {
        PageResult<List<OrderVO>> pageResult = ordersService.page(pageNum, pageSize, name, orderNo);
        return Result.success(pageResult);
    }

    @SaIgnore
    @ApiOperation(value = "分页获取待接单订单")
    @GetMapping("/pending")
    public BaseResponse<PageResult<List<OrderVO>>> getPendingOrders(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") String name) {
        PageResult<List<OrderVO>> pageResult = ordersService.getPendingOrders(pageNum, pageSize, name);
        return Result.success(pageResult);
    }

    @SaIgnore
    @ApiOperation(value = "分页获取待接单订单(带排序)")
    @GetMapping("/pending/sort")
    public BaseResponse<PageResult<List<OrderVO>>> getPendingOrdersWithSort(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "desc") String timeSort,  // desc: 降序, asc: 升序
            @RequestParam(defaultValue = "") String priceSort) {   // desc: 降序, asc: 升序
        PageResult<List<OrderVO>> pageResult = ordersService.getPendingOrdersWithSort(
                pageNum, pageSize, name, timeSort, priceSort);
        return Result.success(pageResult);
    }

    @ApiOperation("新增订单")
    @PostMapping("/add")
    public BaseResponse<Integer> add(@RequestBody Orders orders) {
        Integer res = ordersService.add(orders);
        return Result.success(res);
    }

    @ApiOperation("删除订单")
    @DeleteMapping("/{id}")
    public BaseResponse<Boolean> del(@PathVariable Integer id) {
        Boolean res = ordersService.del(id);
        return Result.success(res);
    }

    @ApiOperation("编辑订单")
    @PostMapping("/edit")
    public BaseResponse<Boolean> edit(@RequestParam Integer id, @RequestBody Orders orders) {
        Boolean res = ordersService.edit(id, orders);
        return Result.success(res);
    }

    @ApiOperation("批量删除")
    @PostMapping("/batchDel")
    public BaseResponse<Boolean> batchDel(@RequestBody List<Integer> ids) {
        Boolean res = ordersService.batchDel(ids);
        return Result.success(res);
    }

    @SaIgnore
    @ApiOperation(value = "根据ID获取订单详情")
    @GetMapping("/{id}")
    public BaseResponse<OrderVO> getById(@PathVariable Integer id) {
        OrderVO orderVO = ordersService.getOrderVOById(id);
        return Result.success(orderVO);
    }

    @ApiOperation("骑手接单")
    @GetMapping("/accept")
    public BaseResponse<Boolean> accept(@RequestParam Integer orderId, @RequestParam Integer userId) {
        Boolean res = ordersService.accept(orderId, userId);
        return Result.success(res);
    }

    @SaCheckLogin
    @ApiOperation(value = "根据用户ID或接单人ID分页查询订单")
    @GetMapping("/user")
    public BaseResponse<PageResult<List<OrderVO>>> getOrdersByUser(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Integer acceptId) {
        PageResult<List<OrderVO>> pageResult = ordersService.getOrdersByUser(pageNum, pageSize, userId, acceptId);
        return Result.success(pageResult);
    }

    @ApiOperation("确认送达并支付骑手")
    @GetMapping("/confirmDelivery/{id}")
    public BaseResponse<Boolean> confirmDelivery(@PathVariable Integer id) {
        Boolean res = ordersService.confirmDeliveryAndPay(id);
        return Result.success(res);
    }
} 