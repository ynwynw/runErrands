package com.example.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.backend.common.enums.OrdersEnum;
import com.example.backend.entity.Certification;
import com.example.backend.entity.Orders;
import com.example.backend.entity.User;
import com.example.backend.entity.vo.statistics.BasicDataVO;
import com.example.backend.entity.vo.statistics.ChartDataVO;
import com.example.backend.mapper.CertificationMapper;
import com.example.backend.mapper.OrdersMapper;
import com.example.backend.mapper.UserMapper;
import com.example.backend.service.IStatisticsService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 数据统计服务实现类
 * @Version 1.0
 */
@Service
public class StatisticsServiceImpl implements IStatisticsService {
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private OrdersMapper ordersMapper;
    
    @Resource
    private CertificationMapper certificationMapper;
    
    @Override
    public BasicDataVO getBasicData() {
        BasicDataVO basicData = new BasicDataVO();
        
        // 用户总数
        Long userCount = userMapper.selectCount(null);
        basicData.setUserCount(userCount);
        
        // 骑手总数（通过认证表统计已通过认证的骑手）
        QueryWrapper<Certification> certWrapper = new QueryWrapper<>();
        certWrapper.eq("status", "已通过");
        Long riderCount = certificationMapper.selectCount(certWrapper);
        basicData.setRiderCount(riderCount);
        
        // 订单总数
        Long orderCount = ordersMapper.selectCount(null);
        basicData.setOrderCount(orderCount);
        
        // 成交额总计（已完成订单的小费总和）
        QueryWrapper<Orders> completedOrderWrapper = new QueryWrapper<>();
        completedOrderWrapper.eq("status", OrdersEnum.DONE.getValue());
        List<Orders> completedOrders = ordersMapper.selectList(completedOrderWrapper);
        Double totalRevenue = completedOrders.stream()
                .mapToDouble(order -> order.getPrice() != null ? order.getPrice() : 0.0)
                .sum();
        basicData.setTotalRevenue(totalRevenue);
        
        // 今日数据统计
        Date today = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(today);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startOfDay = calendar.getTime();
        
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        Date startOfNextDay = calendar.getTime();
        
        // 今日新增用户
        QueryWrapper<User> todayUserWrapper = new QueryWrapper<>();
        todayUserWrapper.ge("create_time", startOfDay)
                       .lt("create_time", startOfNextDay);
        Long todayUserCount = userMapper.selectCount(todayUserWrapper);
        basicData.setTodayUserCount(todayUserCount);
        
        // 今日新增订单
        QueryWrapper<Orders> todayOrderWrapper = new QueryWrapper<>();
        todayOrderWrapper.ge("create_time", startOfDay)
                        .lt("create_time", startOfNextDay);
        Long todayOrderCount = ordersMapper.selectCount(todayOrderWrapper);
        basicData.setTodayOrderCount(todayOrderCount);
        
        // 今日成交额
        QueryWrapper<Orders> todayCompletedWrapper = new QueryWrapper<>();
        todayCompletedWrapper.eq("status", OrdersEnum.DONE.getValue())
                           .ge("create_time", startOfDay)
                           .lt("create_time", startOfNextDay);
        List<Orders> todayCompletedOrders = ordersMapper.selectList(todayCompletedWrapper);
        Double todayRevenue = todayCompletedOrders.stream()
                .mapToDouble(order -> order.getPrice() != null ? order.getPrice() : 0.0)
                .sum();
        basicData.setTodayRevenue(todayRevenue);
        
        // 待接单数量
        QueryWrapper<Orders> pendingWrapper = new QueryWrapper<>();
        pendingWrapper.eq("status", OrdersEnum.NO_ACCEPT.getValue());
        Long pendingOrderCount = ordersMapper.selectCount(pendingWrapper);
        basicData.setPendingOrderCount(pendingOrderCount);
        
        return basicData;
    }
    
    @Override
    public ChartDataVO getWeeklyRevenue() {
        ChartDataVO chartData = new ChartDataVO();
        chartData.setTitle("近一周成交订单金额统计");
        chartData.setType("line");
        chartData.setUnit("元");
        
        List<String> labels = new ArrayList<>();
        List<Object> data = new ArrayList<>();
        
        // 获取近7天的数据
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            calendar.setTime(new Date());
            calendar.add(Calendar.DAY_OF_MONTH, -i);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            Date startOfDay = calendar.getTime();
            
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            Date startOfNextDay = calendar.getTime();
            
            // 查询当天已完成订单的金额
            QueryWrapper<Orders> dayWrapper = new QueryWrapper<>();
            dayWrapper.eq("status", OrdersEnum.DONE.getValue())
                     .ge("create_time", startOfDay)
                     .lt("create_time", startOfNextDay);
            List<Orders> dayOrders = ordersMapper.selectList(dayWrapper);
            
            Double dayRevenue = dayOrders.stream()
                    .mapToDouble(order -> order.getPrice() != null ? order.getPrice() : 0.0)
                    .sum();
            
            labels.add(sdf.format(startOfDay));
            data.add(dayRevenue);
        }
        
        chartData.setLabels(labels);
        chartData.setData(data);
        
        return chartData;
    }
    
    @Override
    public ChartDataVO getPopularServices() {
        ChartDataVO chartData = new ChartDataVO();
        chartData.setTitle("热门跑腿服务统计");
        chartData.setType("bar");
        chartData.setUnit("单");
        
        // 统计各类型订单数量
        List<Orders> allOrders = ordersMapper.selectList(null);
        Map<String, Long> typeCountMap = allOrders.stream()
                .filter(order -> order.getType() != null && !order.getType().isEmpty())
                .collect(Collectors.groupingBy(Orders::getType, Collectors.counting()));
        
        // 按数量排序，取前10个
        List<Map.Entry<String, Long>> sortedEntries = typeCountMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toList());
        
        List<String> labels = new ArrayList<>();
        List<Object> data = new ArrayList<>();
        
        for (Map.Entry<String, Long> entry : sortedEntries) {
            labels.add(entry.getKey());
            data.add(entry.getValue());
        }
        
        chartData.setLabels(labels);
        chartData.setData(data);
        
        return chartData;
    }
    
    @Override
    public ChartDataVO getOrderStatusDistribution() {
        ChartDataVO chartData = new ChartDataVO();
        chartData.setTitle("订单状态分布统计");
        chartData.setType("pie");
        chartData.setUnit("单");
        
        // 统计各状态订单数量
        List<Orders> allOrders = ordersMapper.selectList(null);
        Map<String, Long> statusCountMap = allOrders.stream()
                .filter(order -> order.getStatus() != null && !order.getStatus().isEmpty())
                .collect(Collectors.groupingBy(Orders::getStatus, Collectors.counting()));
        
        List<String> labels = new ArrayList<>();
        List<Object> data = new ArrayList<>();
        
        for (Map.Entry<String, Long> entry : statusCountMap.entrySet()) {
            labels.add(entry.getKey());
            data.add(entry.getValue());
        }
        
        chartData.setLabels(labels);
        chartData.setData(data);
        
        return chartData;
    }
    
    @Override
    public ChartDataVO getMonthlyOrders() {
        ChartDataVO chartData = new ChartDataVO();
        chartData.setTitle("近12个月订单数量统计");
        chartData.setType("bar");
        chartData.setUnit("单");
        
        List<String> labels = new ArrayList<>();
        List<Object> data = new ArrayList<>();
        
        // 获取近12个月的数据
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
        
        for (int i = 11; i >= 0; i--) {
            calendar.setTime(new Date());
            calendar.add(Calendar.MONTH, -i);
            calendar.set(Calendar.DAY_OF_MONTH, 1);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            Date startOfMonth = calendar.getTime();
            
            calendar.add(Calendar.MONTH, 1);
            Date startOfNextMonth = calendar.getTime();
            
            // 查询当月订单数量
            QueryWrapper<Orders> monthWrapper = new QueryWrapper<>();
            monthWrapper.ge("create_time", startOfMonth)
                       .lt("create_time", startOfNextMonth);
            Long monthOrderCount = ordersMapper.selectCount(monthWrapper);
            
            labels.add(sdf.format(startOfMonth));
            data.add(monthOrderCount);
        }
        
        chartData.setLabels(labels);
        chartData.setData(data);
        
        return chartData;
    }
}