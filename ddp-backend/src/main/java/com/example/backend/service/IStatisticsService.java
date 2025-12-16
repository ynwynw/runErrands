package com.example.backend.service;

import com.example.backend.entity.vo.statistics.BasicDataVO;
import com.example.backend.entity.vo.statistics.ChartDataVO;

/**
 * @Description 数据统计服务接口
 * @Version 1.0
 */
public interface IStatisticsService {
    
    /**
     * 获取基础数据统计
     * @return 基础数据统计信息
     */
    BasicDataVO getBasicData();
    
    /**
     * 获取近一周成交订单金额统计（折线图）
     * @return 图表数据
     */
    ChartDataVO getWeeklyRevenue();
    
    /**
     * 获取热门跑腿服务统计（柱状图）
     * @return 图表数据
     */
    ChartDataVO getPopularServices();
    
    /**
     * 获取订单状态分布统计（饼图）
     * @return 图表数据
     */
    ChartDataVO getOrderStatusDistribution();
    
    /**
     * 获取近12个月订单数量统计（柱状图）
     * @return 图表数据
     */
    ChartDataVO getMonthlyOrders();
}