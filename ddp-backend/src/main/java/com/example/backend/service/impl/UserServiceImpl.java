package com.example.backend.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.backend.common.constants.LoginConstant;
import com.example.backend.common.enums.CodeEnum;
import com.example.backend.common.enums.GenderEnum;
import com.example.backend.entity.Orders;
import com.example.backend.exception.BusinessException;
import com.example.backend.mapper.UserMapper;
import com.example.backend.entity.User;
import com.example.backend.entity.request.system.LoginRequest;
import com.example.backend.entity.request.system.RegisterRequest;
import com.example.backend.entity.request.user.AddUserRequest;
import com.example.backend.entity.request.user.UpdatePassRequest;
import com.example.backend.entity.vo.user.UserLoginVO;
import com.example.backend.entity.vo.user.RiderRankingVO;
import com.example.backend.service.IUserService;
import com.example.backend.mapper.OrdersMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author Administrator
 * @description 针对表【sys_user】的数据库操作Service实现
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
        implements IUserService {

    static final String DEFAULT_PASSWORD = "123";

    @Resource
    private UserMapper userMapper;

    @Resource
    private OrdersMapper ordersMapper;

    /**
     * 用户注册
     *
     * @param request 请求体
     * @return 受影响行数
     */
    @Override
    public Integer register(RegisterRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();
        // 账号不能重名
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        User user = userMapper.selectOne(queryWrapper);
        if (ObjectUtil.isNotNull(user))
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "账号重复");
        // 由sa-token提供的加密工具实现密码加密
        request.setPassword(BCrypt.hashpw(password, BCrypt.gensalt(12)));
        // 数据库操作
        User saveUser = new User();
        BeanUtils.copyProperties(request, saveUser);
        // 设置默认角色
        saveUser.setRoleFlag(LoginConstant.DEFAULT_ROLE);
        // 账号默认设置为昵称
        saveUser.setNickName(username);
        // 设置默认头像
        saveUser.setAvatar(LoginConstant.DEFAULT_AVATAR);
        return userMapper.insert(saveUser);
    }

    /**
     * 用户登录
     *
     * @param request 请求体
     * @return token
     */
    @Override
    public UserLoginVO login(LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();
        // 根据账号查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        User user = userMapper.selectOne(queryWrapper);
        // 判断用户是否存在
        if (ObjectUtil.isNull(user))
            throw new BusinessException(CodeEnum.NULL_ERROR, "账号或密码错误");
        // 判断密码是否正确
        if (!BCrypt.checkpw(password, user.getPassword()))
            throw new BusinessException(CodeEnum.NULL_ERROR, "账号或密码错误");
        // 登录成功，返回token
        StpUtil.login(user.getId());
        // 获取token
        String token = StpUtil.getTokenValue();
        // 将用户信息存储到session中
        StpUtil.getSession().set(LoginConstant.USER_ID, user.getId());
        StpUtil.getSession().set(LoginConstant.USER_KEY, user);
        // 脱敏用户信息
        UserLoginVO userLoginVO = new UserLoginVO();
        BeanUtils.copyProperties(user, userLoginVO);
        userLoginVO.setToken(token);
        return userLoginVO;
    }

    /**
     * 获取当前登录用户的信息
     *
     * @return 脱敏后用户的信息
     */
    @Override
    public UserLoginVO getCurrentUserInfo() {
        // 从session中获取用户id
        Integer userId = (Integer) StpUtil.getSession().get(LoginConstant.USER_ID);
        // 根据id查询用户信息
        User user = userMapper.selectById(userId);
        // 用户信息脱敏
        UserLoginVO userLoginVO = new UserLoginVO();
        BeanUtils.copyProperties(user, userLoginVO);
        return userLoginVO;
    }

    /**
     * 新增用户
     *
     * @param userRequest 请求参数
     * @return 用户id
     */
    @Override
    public Boolean add(AddUserRequest userRequest) {
        // 校验参数
        String username = userRequest.getUsername();
        // 账号长度限制
        if (username.length() < 4 || username.length() > 32)
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "账号长度超出限制");
        // 账号不能重名
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        User user = userMapper.selectOne(queryWrapper);
        if (ObjectUtil.isNotNull(user))
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "账号重复");

        // 性别不能随便设置
        GenderEnum gender = GenderEnum.getGender(userRequest.getGender());
        if (gender == null)
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "性别参数错误");

        // 由sa-token提供的加密工具实现密码加密
        userRequest.setPassword(BCrypt.hashpw(DEFAULT_PASSWORD, BCrypt.gensalt(12)));

        // 数据库操作
        User saveUser = new User();
        BeanUtils.copyProperties(userRequest, saveUser);
        return this.save(saveUser);
    }

    /**
     * 编辑用户信息
     *
     * @param userRequest 请求参数
     * @return 成功结果
     */
    @Override
    public Boolean edit(AddUserRequest userRequest) {
        // 校验参数
        String username = userRequest.getUsername();

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        User user = userMapper.selectOne(queryWrapper);

        // 性别不能随便设置
        GenderEnum gender = GenderEnum.getGender(userRequest.getGender());
        if (gender == null)
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "性别参数错误");

        // 数据库操作
        BeanUtils.copyProperties(userRequest, user);
        return this.updateById(user);
    }

    @Override
    public Boolean updatePass(UpdatePassRequest request) {
        // 新密码
        String password = request.getPassword();
        // 旧密码
        String oldPass = request.getOldPass();
        // 用户id
        Integer userId = request.getUserId();
        // 根据id查询用户信息
        User user = userMapper.selectById(userId);
        // 校验旧密码是否正确
        if (!BCrypt.checkpw(oldPass, user.getPassword()))
            throw new BusinessException(CodeEnum.NULL_ERROR, "旧密码错误");
        // 判断 新旧密码 是否一致
        if (BCrypt.checkpw(password, user.getPassword()))
            throw new BusinessException(CodeEnum.NULL_ERROR, "与原密码相同");
        // 密码长度限制
        if (password.length() < 6 || password.length() > 32)
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "密码长度超出限制");
        // 由sa-token提供的加密工具实现密码加密
        String bcryptPass = BCrypt.hashpw(password, BCrypt.gensalt(12));
        // 数据库操作
        user.setPassword(bcryptPass);
        return this.updateById(user);
    }

    @Override
    public UserLoginVO backendLogin(LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();
        // 根据账号查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        User user = userMapper.selectOne(queryWrapper);
        // 判断用户是否存在
        if (ObjectUtil.isNull(user))
            throw new BusinessException(CodeEnum.NULL_ERROR, "账号或密码错误");
        // 判断密码是否正确
        if (!BCrypt.checkpw(password, user.getPassword()))
            throw new BusinessException(CodeEnum.NULL_ERROR, "账号或密码错误");
        // 校验是否为管理员
        int index = LoginConstant.backRoles.indexOf(user.getRoleFlag());
        if (index == -1)
            throw new BusinessException(CodeEnum.AUTH_ERROR, "账号无权限");
        // 登录成功，返回token
        StpUtil.login(user.getId());
        // 获取token
        String token = StpUtil.getTokenValue();
        // 将用户信息存储到session中
        StpUtil.getSession().set(LoginConstant.USER_ID, user.getId());
        // 脱敏用户信息
        UserLoginVO userLoginVO = new UserLoginVO();
        BeanUtils.copyProperties(user, userLoginVO);
        // 保存token
        userLoginVO.setToken(token);
        return userLoginVO;
    }

    @Override
    public Boolean batchDel(List<Integer> ids) {
        if (ids.isEmpty()) {
            throw new BusinessException(CodeEnum.PARAMS_ERROR, "参数错误");
        }
        return this.removeByIds(ids);
    }

    @Override
    public List<RiderRankingVO> getRiderRanking(Integer limit) {
        // 查询所有骑手（角色为rider的用户）
        QueryWrapper<User> userWrapper = new QueryWrapper<>();
        userWrapper.eq("role_flag", "rider");
        List<User> riders = userMapper.selectList(userWrapper);
        
        // 统计每个骑手的完成订单数量并排序
        List<RiderRankingVO> rankingList = riders.stream().map(rider -> {
            // 查询该骑手完成的订单数量（状态为已完成）
            QueryWrapper<Orders> orderWrapper = new QueryWrapper<>();
            orderWrapper.eq("accept_id", rider.getId())
                       .eq("status", "已完成"); // 3表示已完成状态
            Long orderCount = ordersMapper.selectCount(orderWrapper);
            
            // 构建排行榜VO
            RiderRankingVO rankingVO = new RiderRankingVO();
            BeanUtils.copyProperties(rider, rankingVO);
            rankingVO.setOrderCount(orderCount);
            
            return rankingVO;
        }).sorted((a, b) -> Long.compare(b.getOrderCount(), a.getOrderCount())) // 按订单数量降序排序
          .limit(limit) // 限制返回数量
          .collect(Collectors.toList());
        
        // 设置排名
        AtomicInteger rank = new AtomicInteger(1);
        rankingList.forEach(vo -> vo.setRanking(rank.getAndIncrement()));
        
        return rankingList;
    }
}




