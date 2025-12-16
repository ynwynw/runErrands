package com.example.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.backend.common.enums.CodeEnum;
import com.example.backend.common.model.PageResult;
import com.example.backend.entity.Records;
import com.example.backend.entity.User;
import com.example.backend.entity.vo.records.RecordsVO;
import com.example.backend.exception.BusinessException;
import com.example.backend.mapper.RecordsMapper;
import com.example.backend.mapper.UserMapper;
import com.example.backend.service.IRecordsService;
import com.example.backend.utils.UserUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author
 * @description 针对表【records】的数据库操作Service实现
 */
@Service
public class RecordsServiceImpl extends ServiceImpl<RecordsMapper, Records> implements IRecordsService {

    @Resource
    private RecordsMapper recordsMapper;

    @Resource
    private UserMapper userMapper;

    @Override
    public PageResult<List<RecordsVO>> queryPage(Integer pageNum, Integer pageSize, Integer userId, String createTime) {
        QueryWrapper<Records> queryWrapper = new QueryWrapper<>();
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        if (createTime != null && !createTime.isEmpty()) {
            queryWrapper.like("create_time", createTime);
        }
        queryWrapper.orderByDesc("id");
        Page<Records> recordsPage = recordsMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);

        PageResult<List<RecordsVO>> pageResult = new PageResult<>();
        pageResult.setCurrent(pageNum);
        pageResult.setTotal(recordsPage.getTotal());
        List<RecordsVO> list = recordsPage.getRecords().stream().map(record -> {
            RecordsVO recordsVO = new RecordsVO();
            BeanUtils.copyProperties(record, recordsVO);
            
            // 查询用户昵称
            if (record.getUserId() != null) {
                User user = userMapper.selectById(record.getUserId());
                if (user != null) {
                    recordsVO.setNickName(user.getNickName());
                }
            }
            
            return recordsVO;
        }).collect(Collectors.toList());
        pageResult.setRecords(list);
        return pageResult;
    }

    @Override
    public Integer add(Records records) {
        // 获取当前登录用户信息
        User userInfo = UserUtils.getUserInfo();
        if (userInfo != null) {
            records.setUserId(userInfo.getId());
        }
        recordsMapper.insert(records);
        return records.getId();
    }

    @Override
    public Boolean batchAdd(List<Records> recordsList) {
        // 获取当前登录用户信息
        User userInfo = UserUtils.getUserInfo();
        if (userInfo != null) {
            recordsList.forEach(records -> records.setUserId(userInfo.getId()));
        }
        return saveBatch(recordsList);
    }

    @Override
    public Boolean del(Integer id) {
        if (id == null || id <= 0) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR);
        }
        return removeById(id);
    }

    @Override
    public Boolean edit(Integer id, Records records) {
        Records findData = recordsMapper.selectById(id);
        if (findData == null) {
            throw new BusinessException(CodeEnum.SYSTEM_ERROR);
        }
        BeanUtils.copyProperties(records, findData);
        return updateById(findData);
    }

    @Override
    public List<Records> getAll() {
        return list();
    }

    @Override
    public Records getByIdDetail(Integer id) {
        return getById(id);
    }

    @Override
    public Boolean batchDel(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR);
        }
        return removeByIds(ids);
    }
} 