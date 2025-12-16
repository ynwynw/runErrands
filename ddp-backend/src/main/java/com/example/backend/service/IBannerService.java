package com.example.backend.service;

import com.example.backend.entity.Banner;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.backend.common.model.PageResult;

import java.util.List;

/**
 * @Description Banner服务接口
 */
public interface IBannerService extends IService<Banner> {
    
    /**
     * 新增轮播图
     */
    Integer add(Banner banner);
    
    /**
     * 批量新增轮播图
     */
    Boolean batchAdd(List<Banner> banners);
    
    /**
     * 删除轮播图
     */
    Boolean del(Integer id);
    
    /**
     * 编辑轮播图
     */
    Boolean edit(Integer id, Banner banner);
    
    /**
     * 分页查询轮播图
     */
    PageResult<List<Banner>> queryPage(Integer pageNum, Integer pageSize, String title);
    
    /**
     * 获取所有轮播图
     */
    List<Banner> getAll();
    
    /**
     * 根据ID获取轮播图详情
     */
    Banner getByIdDetail(Integer id);
    
    /**
     * 批量删除轮播图
     */
    Boolean batchDel(List<Integer> ids);
} 