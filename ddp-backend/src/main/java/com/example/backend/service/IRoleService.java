package com.example.backend.service;

import com.example.backend.entity.Role;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.backend.common.model.PageResult;

import java.util.List;

/**
 * <p>
 * 角色表 服务类
 * </p>
 *
 * @author
 * @since 2025-04-02
 */
public interface IRoleService extends IService<Role> {
    /**
     * 新增
     *
     * @param request
     * @return
     */
    Integer add(Role request);

    /**
     * 批量新增
     *
     * @param request
     * @return
     */
    Boolean batchAdd(List<Role> request);

    /**
     * 删除
     *
     * @param id
     * @return
     */
    Boolean del(Integer id);

    /**
     * 编辑
     *
     * @param id      id
     * @param request 请求参数
     * @return
     */
    Boolean edit(Integer id, Role request);

    /**
     * 分页条件查询
     *
     * @return
     */
    PageResult<List<Role>> queryPage(Integer pageNum, Integer pageSize, String roleName, String roleFlag);

    /**
     * 查询全部
     *
     * @return
     */
    List<Role> getAll();

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    Role getByIdDetail(Integer id);

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    Boolean batchDel(List<Integer> ids);
}
