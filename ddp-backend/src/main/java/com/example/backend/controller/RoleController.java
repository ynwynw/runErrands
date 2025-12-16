package com.example.backend.controller;

import com.example.backend.common.model.PageResult;
import com.example.backend.common.result.BaseResponse;
import com.example.backend.common.result.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

import com.example.backend.service.IRoleService;
import com.example.backend.entity.Role;

import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 角色表控制层
 * @Version 1.0
 */
@RestController
@RequestMapping("/role")
public class RoleController {

    @Resource
    private IRoleService roleService;

    @PostMapping("/add")
    public BaseResponse<Integer> add(@RequestBody Role request) {
        Integer res = roleService.add(request);
        return Result.success(res);
    }

    @PostMapping("/batchAdd")
    public BaseResponse<Boolean> batchAdd(@RequestBody List<Role> request) {
        Boolean res = roleService.batchAdd(request);
        return Result.success(res);
    }

    @GetMapping("/del")
    public BaseResponse<Boolean> del(@RequestParam Integer id) {
        Boolean res = roleService.del(id);
        return Result.success(res);
    }

    @PostMapping("/edit")
    private BaseResponse<Boolean> edit(@RequestParam Integer id, @RequestBody Role request) {
        Boolean res = roleService.edit(id, request);
        return Result.success(res);
    }

    @GetMapping("/page")
    public BaseResponse<PageResult<List<Role>>> page(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) String roleFlag
    ) {
        PageResult<List<Role>> res = roleService.queryPage(pageNum, pageSize, roleName, roleFlag);
        return Result.success(res);
    }

    @GetMapping("/list")
    public BaseResponse<List<Role>> all() {
        List<Role> res = roleService.getAll();
        return Result.success(res);
    }

    @GetMapping("/getById")
    public BaseResponse<Role> getById(@RequestParam Integer id) {
        Role res = roleService.getByIdDetail(id);
        return Result.success(res);
    }

    @ApiOperation("批量删除")
    @PostMapping("/batchDel")
    public BaseResponse<Boolean> batchDel(@RequestBody List<Integer> ids) {
        Boolean res = roleService.batchDel(ids);
        return Result.success(res);
    }
}

