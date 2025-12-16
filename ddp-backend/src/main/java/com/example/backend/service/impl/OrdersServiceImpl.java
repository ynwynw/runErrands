package com.example.backend.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.backend.common.constants.LoginConstant;
import com.example.backend.common.enums.CodeEnum;
import com.example.backend.common.enums.OrdersEnum;
import com.example.backend.common.model.PageResult;
import com.example.backend.entity.Address;
import com.example.backend.entity.Orders;
import com.example.backend.entity.Records;
import com.example.backend.entity.User;
import com.example.backend.entity.vo.order.OrderVO;
import com.example.backend.exception.BusinessException;
import com.example.backend.mapper.AddressMapper;
import com.example.backend.mapper.OrdersMapper;
import com.example.backend.mapper.RecordsMapper;
import com.example.backend.mapper.UserMapper;
import com.example.backend.service.IOrdersService;
import com.example.backend.utils.OrderNoGenerator;
import com.example.backend.utils.UserUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author
 * @description 针对表【orders】的数据库操作Service实现
 */
@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements IOrdersService {

    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private AddressMapper addressMapper;

    @Resource
    private RecordsMapper recordsMapper;

    @Override
    public PageResult<List<OrderVO>> page(Integer pageNum, Integer pageSize, String name, String orderNo) {
        QueryWrapper<Orders> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("name", name);
        queryWrapper.like("order_no", orderNo);
        queryWrapper.orderByDesc("id");
        Page<Orders> ordersPage = ordersMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);

        PageResult<List<OrderVO>> pageResult = new PageResult<>();
        pageResult.setCurrent(pageNum);
        pageResult.setTotal(ordersPage.getTotal());
        List<OrderVO> list = ordersPage.getRecords().stream().map(orders -> {
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders, orderVO);
            
            // 查询发起人昵称
            if (orders.getUserId() != null) {
                User user = userMapper.selectById(orders.getUserId());
                if (user != null) {
                    orderVO.setUserNickName(user.getNickName());
                    // 发起人头像
                    orderVO.setUserAvatar(user.getAvatar());
                }
            }
            
            // 查询接单人昵称
            if (orders.getAcceptId() != null) {
                User acceptUser = userMapper.selectById(orders.getAcceptId());
                if (acceptUser != null) {
                    orderVO.setAcceptNickName(acceptUser.getNickName());
                    // 接单人头像
                    orderVO.setAcceptAvatar(acceptUser.getAvatar());
                }
            }
            
            return orderVO;
        }).collect(Collectors.toList());
        pageResult.setRecords(list);
        return pageResult;
    }

    @Override
    public PageResult<List<OrderVO>> getPendingOrders(Integer pageNum, Integer pageSize, String name) {
        QueryWrapper<Orders> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", OrdersEnum.NO_ACCEPT.getValue());
        if (StringUtils.isNotBlank(name)) {
            queryWrapper.like("name", name);
        }
        queryWrapper.orderByDesc("id");
        
        Page<Orders> ordersPage = ordersMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);
        
        PageResult<List<OrderVO>> pageResult = new PageResult<>();
        pageResult.setCurrent(pageNum);
        pageResult.setTotal(ordersPage.getTotal());
        List<OrderVO> list = ordersPage.getRecords().stream().map(orders -> {
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders, orderVO);
            
            // 查询发起人昵称
            if (orders.getUserId() != null) {
                User user = userMapper.selectById(orders.getUserId());
                if (user != null) {
                    orderVO.setUserNickName(user.getNickName());
                    // 发起人头像
                    orderVO.setUserAvatar(user.getAvatar());
                }
            }
            return orderVO;
        }).collect(Collectors.toList());
        pageResult.setRecords(list);
        return pageResult;
    }

    @Override
    public Integer add(Orders orders) {
        // 获取下单金额
        Double price = orders.getPrice();
        if (price == null || price <= 0) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "下单金额必须大于0");
        }
        // 获取当前登录用户信息
        // 从session中获取用户id
        Integer userId = (Integer) StpUtil.getSession().get(LoginConstant.USER_ID);
        // 根据id查询用户信息
        User userInfo = userMapper.selectById(userId);
        if (userInfo == null) {
            throw new BusinessException(CodeEnum.NOT_LOGIN, "用户未登录");
        }
        // 获取下单用户账号余额
        Double account = userInfo.getAccount();
        if (account == null || account < price) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "余额不足, 请充值");
        }
        // 扣减用户余额
        userInfo.setAccount(account - price);
        userMapper.updateById(userInfo);
        // 设置下单用户ID
        orders.setUserId(userInfo.getId());
        // 生成订单编号
        orders.setOrderNo(OrderNoGenerator.generateOrderNo());
        // 设置订单状态为待接单
        orders.setStatus(OrdersEnum.NO_ACCEPT.getValue());
        ordersMapper.insert(orders);

        // 新增收支明细
        Records records = new Records();
        records.setUserId(userInfo.getId());
        records.setType("支出");
        records.setMoney(orders.getPrice());
        records.setContent("下单");
        recordsMapper.insert(records);
        return orders.getId();
    }

    @Override
    public Boolean del(Integer id) {
        if (id == null || id <= 0) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR);
        }
        return removeById(id);
    }

    @Override
    public Boolean edit(Integer id, Orders orders) {
        Orders findData = ordersMapper.selectById(id);
        if (findData == null) {
            throw new BusinessException(CodeEnum.SYSTEM_ERROR);
        }
        // 保持原有订单编号不变
        String originalOrderNo = findData.getOrderNo();
        BeanUtils.copyProperties(orders, findData);
        findData.setOrderNo(originalOrderNo);
        return updateById(findData);
    }

    @Override
    public Boolean batchDel(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR);
        }
        return removeByIds(ids);
    }

    @Override
    public OrderVO getOrderVOById(Integer id) {
        // 获取订单基本信息
        Orders orders = ordersMapper.selectById(id);
        if (orders == null) {
            return null;
        }

        // 转换为VO
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(orders, orderVO);

        // 获取发起人信息
        User user = userMapper.selectById(orders.getUserId());
        if (user != null) {
            orderVO.setUserNickName(user.getNickName());
            orderVO.setUserAvatar(user.getAvatar());
        }

        // 获取接单人信息
        if (orders.getAcceptId() != null) {
            User acceptUser = userMapper.selectById(orders.getAcceptId());
            if (acceptUser != null) {
                orderVO.setAcceptNickName(acceptUser.getNickName());
                orderVO.setAcceptAvatar(acceptUser.getAvatar());
            }
        }

        // 获取取货地址信息
        if (orders.getAddressId()!= null) {
            Address address = addressMapper.selectById(orders.getAddressId());
            if (address!= null) {
                orderVO.setAddress(address);
            }
        }
        // 获取收货地址信息
        if (orders.getTargetId()!= null) {
            Address targetAddress = addressMapper.selectById(orders.getTargetId());
            if (targetAddress!= null) {
                orderVO.setTragetAddress(targetAddress);
            }
        }

        return orderVO;
    }

    @Override
    public Boolean accept(Integer orderId, Integer userId) {
        // 获取订单信息
        Orders orders = ordersMapper.selectById(orderId);
        if (orders == null) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "订单不存在");
        }
        // 检查订单状态
        if (!OrdersEnum.NO_ACCEPT.getValue().equals(orders.getStatus())) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "只允许接单未接单的订单");
        }
        // 检查接单用户是否存在
        User acceptUser = userMapper.selectById(userId);
        if (acceptUser == null) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "接单用户不存在");
        }
        // 判断用户是否为骑手
        if (!UserUtils.isRider(acceptUser)) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "接单用户不是骑手");
        }
        // 更新订单状态为待送达
        orders.setStatus(OrdersEnum.NO_ARRIVE.getValue());
        // 填充接单时间
        orders.setAcceptTime(new Date());
        orders.setAcceptId(userId);
        return updateById(orders);
    }

    @Override
    public PageResult<List<OrderVO>> getPendingOrdersWithSort(Integer pageNum, Integer pageSize,
            String name, String timeSort, String priceSort) {
        QueryWrapper<Orders> queryWrapper = new QueryWrapper<>();
        // 设置待接单状态条件
        queryWrapper.eq("status", OrdersEnum.NO_ACCEPT.getValue());
        
        // 设置物品名称模糊查询
        if (StringUtils.isNotBlank(name)) {
            queryWrapper.like("name", name);
        }
        
        // 设置排序条件
        // 如果同时设置了时间和价格排序，优先使用时间排序
        if (StringUtils.isNotBlank(timeSort)) {
            queryWrapper.orderBy(true, "desc".equalsIgnoreCase(timeSort), "create_time");
        } else if (StringUtils.isNotBlank(priceSort)) {
            queryWrapper.orderBy(true, "desc".equalsIgnoreCase(priceSort), "price");
        } else {
            // 默认按创建时间降序
            queryWrapper.orderByDesc("create_time");
        }
        
        // 执行分页查询
        Page<Orders> ordersPage = ordersMapper.selectPage(new Page<>(pageNum, pageSize), queryWrapper);
        
        // 构建返回结果
        PageResult<List<OrderVO>> pageResult = new PageResult<>();
        pageResult.setCurrent(pageNum);
        pageResult.setTotal(ordersPage.getTotal());
        
        // 转换为VO对象
        List<OrderVO> list = ordersPage.getRecords().stream().map(orders -> {
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(orders, orderVO);
            
            // 查询发起人信息
            if (orders.getUserId() != null) {
                User user = userMapper.selectById(orders.getUserId());
                if (user != null) {
                    orderVO.setUserNickName(user.getNickName());
                    orderVO.setUserAvatar(user.getAvatar());
                }
            }
            return orderVO;
        }).collect(Collectors.toList());
        
        pageResult.setRecords(list);
        return pageResult;
    }

    @Override
    public PageResult<List<OrderVO>> getOrdersByUser(Integer pageNum, Integer pageSize, Integer userId, Integer acceptId) {
        if (userId == null && acceptId == null) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "至少需要提供一个用户ID或接单用户ID");
        }
        // 构建查询条件
        QueryWrapper<Orders> queryWrapper = new QueryWrapper<>();
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        if (acceptId != null) {
            queryWrapper.eq("accept_id", acceptId);
        }
        // 按创建时间倒序排序
        queryWrapper.orderByDesc("create_time");

        // 分页查询
        Page<Orders> page = new Page<>(pageNum, pageSize);
        Page<Orders> ordersPage = ordersMapper.selectPage(page, queryWrapper);

        // 转换为OrderVO
        List<OrderVO> orderVOList = ordersPage.getRecords().stream().map(order -> {
            OrderVO orderVO = new OrderVO();
            // 复制基本属性
            org.springframework.beans.BeanUtils.copyProperties(order, orderVO);

            // 获取发起人信息
            User user = userMapper.selectById(order.getUserId());
            if (user != null) {
                orderVO.setUserNickName(user.getNickName());
                orderVO.setUserAvatar(user.getAvatar());
            }

            // 获取接单人信息
            if (order.getAcceptId() != null) {
                User acceptUser = userMapper.selectById(order.getAcceptId());
                if (acceptUser != null) {
                    orderVO.setAcceptNickName(acceptUser.getNickName());
                    orderVO.setAcceptAvatar(acceptUser.getAvatar());
                }
            }

            return orderVO;
        }).collect(Collectors.toList());

        // 构建分页结果
        PageResult<List<OrderVO>> pageResult = new PageResult<>();
        pageResult.setRecords(orderVOList);
        pageResult.setTotal(ordersPage.getTotal());
        pageResult.setCurrent(ordersPage.getCurrent());

        return pageResult;
    }

    @Override
    @Transactional
    public Boolean confirmDeliveryAndPay(Integer orderId) {
        // 1. 验证订单是否存在
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "订单不存在");
        }

        // 2. 验证订单状态是否为收货
        if (!OrdersEnum.NO_RECEIVE.getValue().equals(order.getStatus())) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "订单状态不正确");
        }

        // 3. 获取骑手信息
        Integer acceptId = order.getAcceptId();
        if (acceptId == null) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "订单未被接单");
        }
        User rider = userMapper.selectById(acceptId);
        if (rider == null) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "骑手不存在");
        }

        // 4. 更新骑手余额
        Double orderPrice = order.getPrice();
        Double currentBalance = rider.getAccount();
        rider.setAccount(currentBalance + orderPrice);
        userMapper.updateById(rider);

        // 5. 新增骑手收支明细
        Records records = new Records();
        records.setUserId(acceptId);
        records.setMoney(order.getPrice());
        records.setType("收入");
        records.setContent("接单");
        // 新增收支明细
        recordsMapper.insert(records);

        // 6. 更新订单状态为待评价
        order.setStatus(OrdersEnum.NO_COMMENT.getValue());
        return updateById(order);
    }
} 