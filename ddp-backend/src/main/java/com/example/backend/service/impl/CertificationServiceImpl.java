package com.example.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.backend.common.enums.CodeEnum;
import com.example.backend.common.model.PageResult;
import com.example.backend.common.result.Result;
import com.example.backend.entity.Certification;
import com.example.backend.entity.User;
import com.example.backend.entity.vo.certification.CertificationVO;
import com.example.backend.exception.BusinessException;
import com.example.backend.mapper.CertificationMapper;
import com.example.backend.service.ICertificationService;
import com.example.backend.service.IUserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CertificationServiceImpl extends ServiceImpl<CertificationMapper, Certification> implements ICertificationService {

    @Resource
    private IUserService userService;

    @Override
    @Transactional
    public Boolean add(Certification certification) {
        return save(certification);
    }

    @Override
    @Transactional
    public Boolean edit(Certification certification) {
        return updateById(certification);
    }

    @Override
    @Transactional
    public Boolean batchDel(List<Integer> ids) {
        return removeBatchByIds(ids);
    }

    @Override
    public PageResult<List<CertificationVO>> page(Integer pageNum, Integer pageSize, String name, String status) {
        // 构建查询条件
        QueryWrapper<Certification> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(name)) {
            queryWrapper.like("name", name);
        }
        if (StringUtils.hasText(status)) {
            queryWrapper.eq("status", status);
        }
        
        // 分页查询认证信息
        Page<Certification> certPage = page(new Page<>(pageNum, pageSize), queryWrapper);
        List<Certification> records = certPage.getRecords();
        
        // 收集用户ID
        List<Integer> userIds = new ArrayList<>();
        for (Certification cert : records) {
            if (cert.getUserId() != null) {
                userIds.add(cert.getUserId());
            }
        }
        
        // 如果没有关联用户，直接返回
        if (userIds.isEmpty()) {
            PageResult<List<CertificationVO>> pageResult = new PageResult<>();
            pageResult.setCurrent(pageNum);
            pageResult.setTotal(certPage.getTotal());
            pageResult.setRecords(new ArrayList<>());
            return pageResult;
        }
        
        // 批量查询用户信息
        List<User> users = userService.listByIds(userIds);
        Map<Integer, User> userMap = new HashMap<>();
        for (User user : users) {
            userMap.put(user.getId(), user);
        }
        
        // 组装VO对象
        List<CertificationVO> voList = new ArrayList<>();
        for (Certification cert : records) {
            CertificationVO vo = new CertificationVO();
            BeanUtils.copyProperties(cert, vo);
            // 填充用户名
            User user = userMap.get(cert.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
            }
            voList.add(vo);
        }
        
        // 组装分页结果
        PageResult<List<CertificationVO>> pageResult = new PageResult<>();
        pageResult.setCurrent(pageNum);
        pageResult.setTotal(certPage.getTotal());
        pageResult.setRecords(voList);
        
        return pageResult;
    }

    @Override
    public Boolean audit(Certification certification) {
        // 获取认证信息
        Certification existCert = getById(certification.getId());
        if (existCert == null) {
            throw new BusinessException(CodeEnum.NULL_ERROR, "认证信息不存在");
        }

        // 更新认证状态和理由
        existCert.setStatus(certification.getStatus());
        existCert.setReason(certification.getReason());

        // 如果审核通过，更新用户角色为骑手
        if ("已通过".equals(certification.getStatus())) {
            User user = userService.getById(existCert.getUserId());
            if (user != null) {
                user.setRoleFlag("rider");
                userService.updateById(user);
            }
        }

        return updateById(existCert);
    }
} 