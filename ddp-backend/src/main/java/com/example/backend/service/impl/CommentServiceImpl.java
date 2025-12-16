package com.example.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.backend.common.enums.CodeEnum;
import com.example.backend.common.enums.OrdersEnum;
import com.example.backend.common.model.PageResult;
import com.example.backend.entity.Comment;
import com.example.backend.entity.Orders;
import com.example.backend.entity.User;
import com.example.backend.entity.vo.comment.CommentVO;
import com.example.backend.exception.BusinessException;
import com.example.backend.mapper.CommentMapper;
import com.example.backend.mapper.OrdersMapper;
import com.example.backend.mapper.UserMapper;
import com.example.backend.service.ICommentService;
import com.example.backend.utils.UserUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author
 * @description 针对表【comment】的数据库操作Service实现
 */
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

    @Resource
    private CommentMapper commentMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private OrdersMapper ordersMapper;

    @Override
    public PageResult<List<CommentVO>> queryPage(Integer pageNum, Integer pageSize, Integer userId) {
        QueryWrapper<Comment> queryWrapper = new QueryWrapper<>();
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        queryWrapper.orderByDesc("id");
        Page<Comment> commentPage = commentMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);

        PageResult<List<CommentVO>> pageResult = new PageResult<>();
        pageResult.setCurrent(pageNum);
        pageResult.setTotal(commentPage.getTotal());

        List<CommentVO> list = getCommentVOS(commentPage.getRecords());
        pageResult.setRecords(list);
        return pageResult;
    }

    /**
     * 获取评论VO列表
     * @param comments 评论列表
     * @return 评论VO列表
     */
    @NotNull
    private List<CommentVO> getCommentVOS(List<Comment> comments) {
        List<CommentVO> list = comments.stream().map(comment -> {
            CommentVO commentVO = new CommentVO();
            BeanUtils.copyProperties(comment, commentVO);

            // 查询用户昵称
            if (comment.getUserId() != null) {
                User user = userMapper.selectById(comment.getUserId());
                if (user != null) {
                    commentVO.setNickName(user.getNickName());
                }
            }

            // 查询订单信息
            if (comment.getOrderId()!= null) {
                Orders orders = ordersMapper.selectById(comment.getOrderId());
                // 根据订单信息查询骑手信息
                if (orders!= null && orders.getAcceptId()!= null) {
                    commentVO.setOrdersNo(orders.getOrderNo());
                    User rider = userMapper.selectById(orders.getAcceptId());
                    if (rider!= null) {
                        commentVO.setRiderNickName(rider.getNickName());
                    }
                }
            }

            return commentVO;
        }).collect(Collectors.toList());
        return list;
    }

    @Override
    public Integer add(Comment comment) {
        // 获取关联的订单信息
        Orders orders = ordersMapper.selectById(comment.getOrderId());
        // 修改订单状态为：已完成
        orders.setStatus(OrdersEnum.DONE.getValue());
        ordersMapper.updateById(orders);
        // 设置评论的骑手ID
        comment.setRiderId(orders.getAcceptId());
        // 获取当前登录用户信息
        commentMapper.insert(comment);
        return comment.getId();
    }

    @Override
    public Boolean batchAdd(List<Comment> comments) {
        try {
            // 获取当前登录用户信息
            User userInfo = UserUtils.getUserInfo();
            if (userInfo != null) {
                comments.forEach(comment -> {
                    if (comment.getOrderId() == null) {
                        throw new BusinessException(CodeEnum.PARAMS_ERROR, "订单ID不能为空");
                    }
                    if (comment.getUserId() == null) {
                        comment.setUserId(userInfo.getId());
                    }
                    add(comment);
                });
            }
        } catch (Exception e) {
            throw new BusinessException(CodeEnum.SYSTEM_ERROR, "批量新增评价失败");
        }
        return true;
    }

    @Override
    public Boolean del(Integer id) {
        if (id == null || id <= 0) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR);
        }
        return removeById(id);
    }

    @Override
    public Boolean edit(Integer id, Comment comment) {
        Comment findData = commentMapper.selectById(id);
        if (findData == null) {
            throw new BusinessException(CodeEnum.SYSTEM_ERROR);
        }
        BeanUtils.copyProperties(comment, findData);
        return updateById(findData);
    }

    @Override
    public List<Comment> getAll() {
        return list();
    }

    @Override
    public Comment getByIdDetail(Integer id) {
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
    public PageResult<List<CommentVO>> queryByUserOrRider(Integer pageNum, Integer pageSize, Integer userId, Integer riderId) {
        QueryWrapper<Comment> queryWrapper = new QueryWrapper<>();
        if (userId!= null && riderId!= null) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "用户ID和骑手ID不能同时为空");
        }
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        if (riderId != null) {
            queryWrapper.eq("rider_id", riderId);
        }
        // ID降序排序
        queryWrapper.orderByDesc("id");
        
        Page<Comment> commentPage = commentMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);

        PageResult<List<CommentVO>> pageResult = new PageResult<>();
        pageResult.setCurrent(pageNum);
        pageResult.setTotal(commentPage.getTotal());

        List<CommentVO> list = getCommentVOS(commentPage.getRecords());
        pageResult.setRecords(list);
        return pageResult;
    }
} 