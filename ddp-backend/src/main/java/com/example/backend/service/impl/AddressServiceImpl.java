package com.example.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.backend.common.enums.CodeEnum;
import com.example.backend.common.model.PageResult;
import com.example.backend.entity.Address;
import com.example.backend.entity.User;
import com.example.backend.entity.vo.address.AddressVO;
import com.example.backend.exception.BusinessException;
import com.example.backend.mapper.AddressMapper;
import com.example.backend.mapper.UserMapper;
import com.example.backend.service.IAddressService;
import com.example.backend.utils.UserUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author
 * @description 针对表【address】的数据库操作Service实现
 */
@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements IAddressService {

    @Resource
    private AddressMapper addressMapper;

    @Resource
    private UserMapper userMapper;

    @Override
    public PageResult<List<AddressVO>> queryPage(Integer pageNum, Integer pageSize, String address, String userName) {
        QueryWrapper<Address> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("address", address);
        queryWrapper.like("user_name", userName);
        queryWrapper.orderByDesc("id");
        Page<Address> addressPage = addressMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);

        PageResult<List<AddressVO>> pageResult = new PageResult<>();
        pageResult.setCurrent(pageNum);
        pageResult.setTotal(addressPage.getTotal());
        List<AddressVO> list = addressPage.getRecords().stream().map(addr -> {
            AddressVO addressVO = new AddressVO();
            BeanUtils.copyProperties(addr, addressVO);
            
            // 查询用户昵称
            if (addr.getUserId() != null) {
                User user = userMapper.selectById(addr.getUserId());
                if (user != null) {
                    addressVO.setNickName(user.getNickName());
                }
            }
            
            return addressVO;
        }).collect(Collectors.toList());
        pageResult.setRecords(list);
        return pageResult;
    }

    @Override
    public Integer add(Address address) {
        // 获取当前登录用户信息
        User userInfo = UserUtils.getUserInfo();
        if (userInfo != null) {
            address.setUserId(userInfo.getId());
        }
        addressMapper.insert(address);
        return address.getId();
    }

    @Override
    public Boolean batchAdd(List<Address> addresses) {
        // 获取当前登录用户信息
        User userInfo = UserUtils.getUserInfo();
        if (userInfo != null) {
            addresses.forEach(address -> address.setUserId(userInfo.getId()));
        }
        return saveBatch(addresses);
    }

    @Override
    public Boolean del(Integer id) {
        if (id == null || id <= 0) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR);
        }
        return removeById(id);
    }

    @Override
    public Boolean edit(Integer id, Address address) {
        Address findData = addressMapper.selectById(id);
        if (findData == null) {
            throw new BusinessException(CodeEnum.SYSTEM_ERROR);
        }
        BeanUtils.copyProperties(address, findData);
        return updateById(findData);
    }

    @Override
    public List<Address> getAll() {
        return list();
    }

    @Override
    public Address getByIdDetail(Integer id) {
        return getById(id);
    }

    @Override
    public Boolean batchDel(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR);
        }
        return removeByIds(ids);
    }

    @Override
    public List<Address> getByUserId(Integer userId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR);
        }
        QueryWrapper<Address> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("id");
        return addressMapper.selectList(queryWrapper);
    }
} 