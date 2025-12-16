package com.example.backend.controller;

import com.example.backend.common.model.PageResult;
import com.example.backend.common.result.BaseResponse;
import com.example.backend.common.result.Result;
import com.example.backend.entity.Records;
import com.example.backend.entity.vo.records.RecordsVO;
import com.example.backend.service.IRecordsService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author
 * @description 收支明细控制层
 */
@RestController
@RequestMapping("/records")
public class RecordsController {

    @Resource
    private IRecordsService recordsService;

    @ApiOperation(value = "分页条件查询收支明细接口")
    @GetMapping("/page")
    public BaseResponse<PageResult<List<RecordsVO>>> page(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String createTime) {
        PageResult<List<RecordsVO>> res = recordsService.queryPage(pageNum, pageSize, userId, createTime);
        return Result.success(res);
    }

    @ApiOperation("新增收支明细")
    @PostMapping("/add")
    public BaseResponse<Integer> add(@RequestBody Records records) {
        Integer res = recordsService.add(records);
        return Result.success(res);
    }

    @ApiOperation("批量新增收支明细")
    @PostMapping("/batchAdd")
    public BaseResponse<Boolean> batchAdd(@RequestBody List<Records> records) {
        Boolean res = recordsService.batchAdd(records);
        return Result.success(res);
    }

    @ApiOperation("删除收支明细")
    @GetMapping("/del")
    public BaseResponse<Boolean> del(@RequestParam Integer id) {
        Boolean res = recordsService.del(id);
        return Result.success(res);
    }

    @ApiOperation("编辑收支明细")
    @PostMapping("/edit")
    public BaseResponse<Boolean> edit(@RequestParam Integer id, @RequestBody Records records) {
        Boolean res = recordsService.edit(id, records);
        return Result.success(res);
    }

    @ApiOperation("获取所有收支明细")
    @GetMapping("/list")
    public BaseResponse<List<Records>> all() {
        List<Records> res = recordsService.getAll();
        return Result.success(res);
    }

    @ApiOperation("获取收支明细详情")
    @GetMapping("/getById")
    public BaseResponse<Records> getById(@RequestParam Integer id) {
        Records res = recordsService.getByIdDetail(id);
        return Result.success(res);
    }

    @ApiOperation("批量删除")
    @PostMapping("/batchDel")
    public BaseResponse<Boolean> batchDel(@RequestBody List<Integer> ids) {
        Boolean res = recordsService.batchDel(ids);
        return Result.success(res);
    }
} 