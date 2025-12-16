package com.example.backend.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.example.backend.common.model.PageResult;
import com.example.backend.common.result.BaseResponse;
import com.example.backend.common.result.Result;
import com.example.backend.entity.Banner;
import com.example.backend.service.IBannerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Description 轮播图控制层
 */
@Api(tags = "轮播图接口")
@RestController
@RequestMapping("/banner")
public class BannerController {

    @Resource
    private IBannerService bannerService;

    @ApiOperation("新增轮播图")
    @PostMapping("/add")
    public BaseResponse<Integer> add(@RequestBody Banner banner) {
        Integer res = bannerService.add(banner);
        return Result.success(res);
    }

    @ApiOperation("批量新增轮播图")
    @PostMapping("/batchAdd")
    public BaseResponse<Boolean> batchAdd(@RequestBody List<Banner> banners) {
        Boolean res = bannerService.batchAdd(banners);
        return Result.success(res);
    }

    @ApiOperation("删除轮播图")
    @DeleteMapping("/{id}")
    public BaseResponse<Boolean> del(@PathVariable Integer id) {
        Boolean res = bannerService.del(id);
        return Result.success(res);
    }

    @ApiOperation("编辑轮播图")
    @PostMapping("/edit")
    public BaseResponse<Boolean> edit(@RequestParam Integer id, @RequestBody Banner banner) {
        Boolean res = bannerService.edit(id, banner);
        return Result.success(res);
    }

    @ApiOperation("分页查询轮播图")
    @GetMapping("/page")
    public BaseResponse<PageResult<List<Banner>>> page(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) String title) {
        PageResult<List<Banner>> res = bannerService.queryPage(pageNum, pageSize, title);
        return Result.success(res);
    }

    @SaIgnore
    @ApiOperation("获取所有轮播图")
    @GetMapping("/list")
    public BaseResponse<List<Banner>> all() {
        List<Banner> res = bannerService.getAll();
        return Result.success(res);
    }

    @ApiOperation("获取轮播图详情")
    @GetMapping("/getById")
    public BaseResponse<Banner> getById(@RequestParam Integer id) {
        Banner res = bannerService.getByIdDetail(id);
        return Result.success(res);
    }

    @ApiOperation("批量删除轮播图")
    @PostMapping("/batchDel")
    public BaseResponse<Boolean> batchDel(@RequestBody List<Integer> ids) {
        Boolean res = bannerService.batchDel(ids);
        return Result.success(res);
    }
} 