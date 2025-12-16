package com.example.backend.service;

import com.example.backend.entity.Records;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.backend.entity.vo.records.RecordsVO;
import com.example.backend.common.model.PageResult;

import java.util.List;

/**
 * @author
 * @description 针对表【records】的数据库操作Service
 */
public interface IRecordsService extends IService<Records> {
    /**
     * 分页查询收支明细
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param userId 用户ID
     * @param createTime 创建时间
     * @return 分页结果
     */
    PageResult<List<RecordsVO>> queryPage(Integer pageNum, Integer pageSize, Integer userId, String createTime);

    /**
     * 新增收支明细
     * @param records 收支明细信息
     * @return 收支明细ID
     */
    Integer add(Records records);

    /**
     * 批量新增收支明细
     * @param recordsList 收支明细列表
     * @return 是否成功
     */
    Boolean batchAdd(List<Records> recordsList);

    /**
     * 删除收支明细
     * @param id 收支明细ID
     * @return 是否成功
     */
    Boolean del(Integer id);

    /**
     * 编辑收支明细
     * @param id 收支明细ID
     * @param records 收支明细信息
     * @return 是否成功
     */
    Boolean edit(Integer id, Records records);

    /**
     * 获取所有收支明细
     * @return 收支明细列表
     */
    List<Records> getAll();

    /**
     * 获取收支明细详情
     * @param id 收支明细ID
     * @return 收支明细信息
     */
    Records getByIdDetail(Integer id);

    /**
     * 批量删除收支明细
     * @param ids 收支明细ID列表
     * @return 是否成功
     */
    Boolean batchDel(List<Integer> ids);
} 