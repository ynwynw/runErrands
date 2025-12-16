package com.example.backend.service;

import com.example.backend.entity.Address;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.backend.entity.vo.address.AddressVO;
import com.example.backend.common.model.PageResult;

import java.util.List;

/**
 * @author
 * @description 针对表【address】的数据库操作Service
 */
public interface IAddressService extends IService<Address> {
    /**
     * 分页查询地址
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param address 地址
     * @param userName 联系人
     * @return 分页结果
     */
    PageResult<List<AddressVO>> queryPage(Integer pageNum, Integer pageSize, String address, String userName);

    /**
     * 新增地址
     * @param address 地址信息
     * @return 地址ID
     */
    Integer add(Address address);

    /**
     * 批量新增地址
     * @param addresses 地址列表
     * @return 是否成功
     */
    Boolean batchAdd(List<Address> addresses);

    /**
     * 删除地址
     * @param id 地址ID
     * @return 是否成功
     */
    Boolean del(Integer id);

    /**
     * 编辑地址
     * @param id 地址ID
     * @param address 地址信息
     * @return 是否成功
     */
    Boolean edit(Integer id, Address address);

    /**
     * 获取所有地址
     * @return 地址列表
     */
    List<Address> getAll();

    /**
     * 获取地址详情
     * @param id 地址ID
     * @return 地址信息
     */
    Address getByIdDetail(Integer id);

    /**
     * 批量删除地址
     * @param ids 地址ID列表
     * @return 是否成功
     */
    Boolean batchDel(List<Integer> ids);

    /**
     * 根据用户ID获取地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    List<Address> getByUserId(Integer userId);
} 