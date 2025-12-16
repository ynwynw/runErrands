package com.example.backend.controller;

import com.example.backend.common.model.PageResult;
import com.example.backend.common.result.BaseResponse;
import com.example.backend.common.result.Result;
import com.example.backend.entity.Comment;
import com.example.backend.entity.vo.comment.CommentVO;
import com.example.backend.service.ICommentService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author
 * @description 评价控制层
 */
@RestController
@RequestMapping("/comment")
public class CommentController {

    @Resource
    private ICommentService commentService;

    @ApiOperation(value = "分页条件查询评价接口")
    @GetMapping("/page")
    public BaseResponse<PageResult<List<CommentVO>>> page(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) Integer userId) {
        PageResult<List<CommentVO>> res = commentService.queryPage(pageNum, pageSize, userId);
        return Result.success(res);
    }

    @ApiOperation(value = "根据用户ID或骑手ID分页查询评价")
    @GetMapping("/queryByUserOrRider")
    public BaseResponse<PageResult<List<CommentVO>>> queryByUserOrRider(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Integer riderId) {
        PageResult<List<CommentVO>> res = commentService.queryByUserOrRider(pageNum, pageSize, userId, riderId);
        return Result.success(res);
    }

    @ApiOperation("新增评价")
    @PostMapping("/add")
    public BaseResponse<Integer> add(@RequestBody Comment comment) {
        Integer res = commentService.add(comment);
        return Result.success(res);
    }

    @ApiOperation("批量新增评价")
    @PostMapping("/batchAdd")
    public BaseResponse<Boolean> batchAdd(@RequestBody List<Comment> comments) {
        Boolean res = commentService.batchAdd(comments);
        return Result.success(res);
    }

    @ApiOperation("删除评价")
    @GetMapping("/del")
    public BaseResponse<Boolean> del(@RequestParam Integer id) {
        Boolean res = commentService.del(id);
        return Result.success(res);
    }

    @ApiOperation("编辑评价")
    @PostMapping("/edit")
    public BaseResponse<Boolean> edit(@RequestParam Integer id, @RequestBody Comment comment) {
        Boolean res = commentService.edit(id, comment);
        return Result.success(res);
    }

    @ApiOperation("获取所有评价")
    @GetMapping("/list")
    public BaseResponse<List<Comment>> all() {
        List<Comment> res = commentService.getAll();
        return Result.success(res);
    }

    @ApiOperation("获取评价详情")
    @GetMapping("/getById")
    public BaseResponse<Comment> getById(@RequestParam Integer id) {
        Comment res = commentService.getByIdDetail(id);
        return Result.success(res);
    }

    @ApiOperation("批量删除")
    @PostMapping("/batchDel")
    public BaseResponse<Boolean> batchDel(@RequestBody List<Integer> ids) {
        Boolean res = commentService.batchDel(ids);
        return Result.success(res);
    }
} 