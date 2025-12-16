package com.example.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.common.model.PageResult;
import com.example.backend.common.result.BaseResponse;
import com.example.backend.common.result.Result;
import com.example.backend.entity.Certification;
import com.example.backend.entity.User;
import com.example.backend.entity.vo.certification.CertificationVO;
import com.example.backend.service.ICertificationService;
import com.example.backend.service.IUserService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequestMapping("/certification")
@RestController
public class CertificationController {
    @Resource
    private ICertificationService certificationService;
    
    @Resource
    private IUserService userService;

    @ApiOperation(value = "查询所有骑手认证信息")
    @GetMapping("/list")
    private BaseResponse<List<Certification>> list() {
        List<Certification> list = certificationService.list();
        return Result.success(list);
    }

    @ApiOperation(value = "分页条件查询骑手认证信息")
    @GetMapping("/page")
    private BaseResponse<PageResult<List<CertificationVO>>> page(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String status) {
        PageResult<List<CertificationVO>> pageResult = certificationService.page(pageNum, pageSize, name, status);
        return Result.success(pageResult);
    }

    @ApiOperation("新增骑手认证")
    @PostMapping("/add")
    private BaseResponse<Boolean> add(@RequestBody Certification certification) {
        Boolean res = certificationService.add(certification);
        return Result.success(res);
    }

    @ApiOperation("删除骑手认证")
    @DeleteMapping("/{id}")
    private BaseResponse<Boolean> del(@PathVariable Integer id) {
        boolean res = certificationService.removeById(id);
        return Result.success(res);
    }

    @ApiOperation("审核骑手认证")
    @PostMapping("/audit")
    private BaseResponse<Boolean> audit(@RequestBody Certification certification) {
        Boolean res = certificationService.audit(certification);
        return Result.success(res);
    }

    @ApiOperation("批量删除")
    @PostMapping("/batchDel")
    public BaseResponse<Boolean> batchDel(@RequestBody List<Integer> ids) {
        Boolean res = certificationService.batchDel(ids);
        return Result.success(res);
    }

    @ApiOperation("根据用户ID获取认证信息")
    @GetMapping("/getByUserId")
    private BaseResponse<Certification> getByUserId(@RequestParam Integer userId) {
        QueryWrapper<Certification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        Certification certification = certificationService.getOne(queryWrapper);
        return Result.success(certification);
    }
} 