package com.example.backend.service;

import com.example.backend.entity.Comment;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.backend.entity.vo.comment.CommentVO;
import com.example.backend.common.model.PageResult;

import java.util.List;

/**
 * @author
 * @description 针对表【comment】的数据库操作Service
 */
public interface ICommentService extends IService<Comment> {
    /**
     * 分页查询评价
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param userId 用户ID
     * @return 分页结果
     */
    PageResult<List<CommentVO>> queryPage(Integer pageNum, Integer pageSize, Integer userId);

    /**
     * 根据用户ID或骑手ID分页查询评价
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param userId 用户ID
     * @param riderId 骑手ID
     * @return 分页结果
     */
    PageResult<List<CommentVO>> queryByUserOrRider(Integer pageNum, Integer pageSize, Integer userId, Integer riderId);

    /**
     * 新增评价
     * @param comment 评价信息
     * @return 评价ID
     */
    Integer add(Comment comment);

    /**
     * 批量新增评价
     * @param comments 评价列表
     * @return 是否成功
     */
    Boolean batchAdd(List<Comment> comments);

    /**
     * 删除评价
     * @param id 评价ID
     * @return 是否成功
     */
    Boolean del(Integer id);

    /**
     * 编辑评价
     * @param id 评价ID
     * @param comment 评价信息
     * @return 是否成功
     */
    Boolean edit(Integer id, Comment comment);

    /**
     * 获取所有评价
     * @return 评价列表
     */
    List<Comment> getAll();

    /**
     * 获取评价详情
     * @param id 评价ID
     * @return 评价信息
     */
    Comment getByIdDetail(Integer id);

    /**
     * 批量删除评价
     * @param ids 评价ID列表
     * @return 是否成功
     */
    Boolean batchDel(List<Integer> ids);
} 