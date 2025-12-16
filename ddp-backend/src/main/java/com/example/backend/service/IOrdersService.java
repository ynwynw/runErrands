package com.example.backend.service;

import com.example.backend.entity.Orders;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.backend.entity.vo.order.OrderVO;
import com.example.backend.common.model.PageResult;

import java.util.List;

/**
 * @author
 * @description 针对表【orders】的数据库操作Service
 */
public interface IOrdersService extends IService<Orders> {
    /**
     * 分页查询订单
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param name 物品名称
     * @param orderNo 订单编号
     * @return 分页结果
     */
    PageResult<List<OrderVO>> page(Integer pageNum, Integer pageSize, String name, String orderNo);

    /**
     * 分页查询待接单订单
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param name 物品名称
     * @return 分页结果
     */
    PageResult<List<OrderVO>> getPendingOrders(Integer pageNum, Integer pageSize, String name);

    /**
     * 分页查询待接单订单(带排序)
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param name 物品名称
     * @param timeSort 时间排序方式(desc/asc)
     * @param priceSort 价格排序方式(desc/asc)
     * @return 分页结果
     */
    PageResult<List<OrderVO>> getPendingOrdersWithSort(Integer pageNum, Integer pageSize, 
            String name, String timeSort, String priceSort);

    /**
     * 新增订单
     * @param orders 订单信息
     * @return 订单ID
     */
    Integer add(Orders orders);

    /**
     * 删除订单
     * @param id 订单ID
     * @return 是否成功
     */
    Boolean del(Integer id);

    /**
     * 编辑订单
     * @param id 订单ID
     * @param orders 订单信息
     * @return 是否成功
     */
    Boolean edit(Integer id, Orders orders);

    /**
     * 批量删除订单
     * @param ids 订单ID列表
     * @return 是否成功
     * */
    Boolean batchDel(List<Integer> ids);

    /**
     * 根据ID获取订单详情
     * @param id 订单ID
     * @return 订单详情VO
     */
    OrderVO getOrderVOById(Integer id);

    /**
     * 骑手接单
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 是否成功
     */
    Boolean accept(Integer orderId, Integer userId);

    /**
     * 根据用户ID或接单人ID分页查询订单
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param userId 用户ID
     * @param acceptId 接单人ID
     * @return 分页结果
     */
    PageResult<List<OrderVO>> getOrdersByUser(Integer pageNum, Integer pageSize, Integer userId, Integer acceptId);

    /**
     * 确认送达并支付骑手
     * @param orderId 订单ID
     * @return 是否成功
     */
    Boolean confirmDeliveryAndPay(Integer orderId);
}