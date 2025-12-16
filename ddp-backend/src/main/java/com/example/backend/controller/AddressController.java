package com.example.backend.controller;

import com.example.backend.common.model.PageResult;
import com.example.backend.common.result.BaseResponse;
import com.example.backend.common.result.Result;
import com.example.backend.entity.Address;
import com.example.backend.entity.vo.address.AddressVO;
import com.example.backend.service.IAddressService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author
 * @description 地址控制层
 */
@RestController
@RequestMapping("/address")
public class AddressController {

    @Resource
    private IAddressService addressService;

    @ApiOperation(value = "分页条件查询地址接口")
    @GetMapping("/page")
    public BaseResponse<PageResult<List<AddressVO>>> page(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(defaultValue = "") String address,
            @RequestParam(defaultValue = "") String userName) {
        PageResult<List<AddressVO>> res = addressService.queryPage(pageNum, pageSize, address, userName);
        return Result.success(res);
    }

    @ApiOperation("新增地址")
    @PostMapping("/add")
    public BaseResponse<Integer> add(@RequestBody Address address) {
        Integer res = addressService.add(address);
        return Result.success(res);
    }

    @ApiOperation("批量新增地址")
    @PostMapping("/batchAdd")
    public BaseResponse<Boolean> batchAdd(@RequestBody List<Address> addresses) {
        Boolean res = addressService.batchAdd(addresses);
        return Result.success(res);
    }

    @ApiOperation("删除地址")
    @GetMapping("/del")
    public BaseResponse<Boolean> del(@RequestParam Integer id) {
        Boolean res = addressService.del(id);
        return Result.success(res);
    }

    @ApiOperation("编辑地址")
    @PostMapping("/edit")
    public BaseResponse<Boolean> edit(@RequestParam Integer id, @RequestBody Address address) {
        Boolean res = addressService.edit(id, address);
        return Result.success(res);
    }

    @ApiOperation("获取所有地址")
    @GetMapping("/list")
    public BaseResponse<List<Address>> all() {
        List<Address> res = addressService.getAll();
        return Result.success(res);
    }

    @ApiOperation("获取地址详情")
    @GetMapping("/getById")
    public BaseResponse<Address> getById(@RequestParam Integer id) {
        Address res = addressService.getByIdDetail(id);
        return Result.success(res);
    }

    @ApiOperation("批量删除")
    @PostMapping("/batchDel")
    public BaseResponse<Boolean> batchDel(@RequestBody List<Integer> ids) {
        Boolean res = addressService.batchDel(ids);
        return Result.success(res);
    }

    @ApiOperation("")
    @GetMapping("/getByUserId")
    public BaseResponse<List<Address>> getByUserId(@RequestParam Integer userId) {
        List<Address> res = addressService.getByUserId(userId);
        return Result.success(res);
    }
} 