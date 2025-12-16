package com.example.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.backend.common.enums.CodeEnum;
import com.example.backend.common.model.PageResult;
import com.example.backend.entity.Banner;
import com.example.backend.exception.BusinessException;
import com.example.backend.mapper.BannerMapper;
import com.example.backend.service.IBannerService;
import org.springframework.stereotype.Service;
import cn.hutool.core.text.CharSequenceUtil;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Description Banner服务实现类
 */
@Service
public class BannerServiceImpl extends ServiceImpl<BannerMapper, Banner> implements IBannerService {
    
    @Resource
    private BannerMapper bannerMapper;

    /**
     * 新增轮播图
     */
    @Override
    public Integer add(Banner banner) {
        bannerMapper.insert(banner);
        return banner.getId();
    }

    /**
     * 批量新增轮播图
     */
    @Override
    public Boolean batchAdd(List<Banner> banners) {
        return saveBatch(banners);
    }

    /**
     * 删除轮播图
     */
    @Override
    public Boolean del(Integer id) {
        if (id == null || id <= 0) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR);
        }
        return removeById(id);
    }

    /**
     * 编辑轮播图
     */
    @Override
    public Boolean edit(Integer id, Banner banner) {
        Banner findData = bannerMapper.selectById(id);
        if (findData == null) {
            throw new BusinessException(CodeEnum.SYSTEM_ERROR);
        }
        banner.setId(id);
        return updateById(banner);
    }

    /**
     * 分页查询轮播图
     */
    @Override
    public PageResult<List<Banner>> queryPage(Integer pageNum, Integer pageSize, String title) {
        QueryWrapper<Banner> queryWrapper = new QueryWrapper<>();
        if (CharSequenceUtil.isNotBlank(title)) {
            queryWrapper.like("title", title);
        }
        // ID 降序
        queryWrapper.orderByDesc("id");
        Page<Banner> page = page(new Page<>(pageNum, pageSize), queryWrapper);
        
        // 返回结果
        PageResult<List<Banner>> pageResult = new PageResult<>();
        pageResult.setTotal(page.getTotal());
        pageResult.setSize(page.getSize());
        pageResult.setCurrent(page.getCurrent());
        pageResult.setRecords(page.getRecords());
        return pageResult;
    }

    /**
     * 获取所有轮播图
     */
    @Override
    public List<Banner> getAll() {
        QueryWrapper<Banner> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("id");
        return list(queryWrapper);
    }

    /**
     * 根据ID获取轮播图详情
     */
    @Override
    public Banner getByIdDetail(Integer id) {
        return getById(id);
    }

    /**
     * 批量删除轮播图
     */
    @Override
    public Boolean batchDel(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR);
        }
        return removeByIds(ids);
    }
} 