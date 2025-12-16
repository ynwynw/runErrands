<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/modules/user'
import { getImageUrl } from '@/utils/system'
import { getCurrentUserInfoAPI } from '@/services/api'
import type { ApiResponse } from '@/services'
import { onShow } from '@dcloudio/uni-app'

interface UserInfo {
  id: number
  username: string
  nickName: string
  age: number
  gender: number
  avatar: string
  profile: string
  roleFlag: string
  account: number
  token: string
}

const userStore = useUserStore()
const userInfo = ref<UserInfo | null>(userStore.user)

// 获取最新的用户信息
const getUserInfo = async () => {
  try {
    const res = (await getCurrentUserInfoAPI()) as ApiResponse<UserInfo>
    if (res.code == 200) {
      userInfo.value = res.data
      // 获取Token
      const token = useUserStore().token
      userInfo.value.token = token
      console.log('userInfo.value', userInfo.value)
      // 更新store中的用户信息
      userStore.setUserInfo(userInfo.value)
    }
  } catch (error) {
    console.error('获取用户信息失败：', error)
  }
}

// 跳转登录页面
const goToLogin = () => {
  uni.navigateTo({
    url: '/pages/login/login',
  })
}

// 跳转到对应页面
const navigateTo = (url: string) => {
  // 需要登录的页面
  const needLoginPages = ['/pages/address/list', '/pages/my/info']

  if (needLoginPages.includes(url) && !userStore.isLogin) {
    uni.showToast({
      title: '请先登录',
      icon: 'error',
    })
    setTimeout(() => {
      goToLogin()
    }, 1500)
    return
  }

  uni.navigateTo({
    url,
    fail: () => {
      uni.showToast({
        title: '页面跳转失败',
        icon: 'error',
      })
    },
  })
}

// 退出登录
const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确认退出登录？',
    success: (res) => {
      if (res.confirm) {
        userStore.clearUserInfo()
        userInfo.value = null
        uni.showToast({
          title: '已退出登录',
          icon: 'success',
        })
      }
    },
  })
}

interface ServiceItem {
  icon: 'location-filled' | 'medal-filled' | 'star-filled' | 'wallet-filled'
  text: string
  url: string
}

// 用户服务
const userServices: ServiceItem[] = [
  {
    icon: 'location-filled',
    text: '我的地址',
    url: '/pages/address/list',
  },
  {
    icon: 'medal-filled',
    text: '我的订单',
    url: '/pages/orders/user-orders',
  },
  {
    icon: 'star-filled',
    text: '评价中心',
    url: '/pages/comment/list',
  },
  {
    icon: 'wallet-filled',
    text: '我的钱包',
    url: '/pages/wallet/index',
  },
]

// 骑手服务
const riderServices: ServiceItem[] = [
  {
    icon: 'location-filled',
    text: '骑手认证',
    url: '/pages/certification/op-certification',
  },
  {
    icon: 'medal-filled',
    text: '骑手订单',
    url: '/pages/orders/rider-orders',
  },
  {
    icon: 'star-filled',
    text: '骑手评价',
    url: '/pages/comment/rider-comment',
  },
]

interface MenuItem {
  icon: 'person-filled' | 'info-filled'
  text: string
  url: string
}

// 底部菜单
const menuList: MenuItem[] = [
  {
    icon: 'person-filled',
    text: '我的信息',
    url: '/pages/person/index',
  },
  {
    icon: 'info-filled',
    text: '关于我们',
    url: '/pages/about/index',
  },
]

// 页面显示时获取最新用户信息
onShow(() => {
  if (userStore.user) {
    getUserInfo()
  }
})
</script>

<template>
  <view class="my">
    <!-- 用户信息区域 -->
    <view class="user-section" v-if="userStore.isLogin">
      <view class="user-info">
        <image :src="getImageUrl(userInfo?.avatar)" class="avatar" mode="aspectFill" />
        <view class="user-detail">
          <text class="nickname">{{ userInfo?.nickName || '未设置昵称' }}</text>
          <view class="rider-tag" v-if="userStore.isRider">
            <uni-icons type="auth-filled" size="14" color="#fff"></uni-icons>
          </view>
          <text class="balance">余额：¥{{ userInfo?.account || '0.00' }}</text>
        </view>
      </view>
    </view>

    <!-- 未登录状态 -->
    <view class="not-login" v-else>
      <image src="/static/images/default-avatar.png" class="default-avatar" mode="aspectFill" />
      <text class="login-tip">立即登录体验更多功能</text>
      <button class="login-btn" @click="goToLogin">去登录</button>
    </view>

    <!-- 用户服务 -->
    <view class="service-section">
      <view class="section-title">用户服务</view>
      <view class="service-grid">
        <view
          class="service-item"
          v-for="item in userServices"
          :key="item.text"
          @click="navigateTo(item.url)"
        >
          <uni-icons :type="item.icon" size="30" color="#ff9966"></uni-icons>
          <text class="service-text">{{ item.text }}</text>
        </view>
      </view>
    </view>

    <!-- 骑手服务 -->
    <view class="service-section">
      <view class="section-title">骑手服务</view>
      <view class="service-grid">
        <view
          class="service-item"
          v-for="item in riderServices"
          :key="item.text"
          @click="navigateTo(item.url)"
        >
          <uni-icons :type="item.icon" size="30" color="#ff9966"></uni-icons>
          <text class="service-text">{{ item.text }}</text>
        </view>
      </view>
    </view>

    <!-- 菜单列表 -->
    <view class="menu-section">
      <view
        class="menu-item"
        v-for="item in menuList"
        :key="item.text"
        @click="navigateTo(item.url)"
      >
        <view class="menu-content">
          <uni-icons :type="item.icon" size="20" color="#5A5A68"></uni-icons>
          <text class="menu-text">{{ item.text }}</text>
        </view>
        <uni-icons type="right" size="20" color="#5A5A68"></uni-icons>
      </view>

      <!-- 退出登录按钮 -->
      <view class="menu-item logout" v-if="userStore.isLogin" @click="handleLogout">
        <view class="menu-content">
          <uni-icons type="closeempty" size="20" color="#ff4d4f"></uni-icons>
          <text class="menu-text">退出登录</text>
        </view>
        <uni-icons type="right" size="20" color="#5A5A68"></uni-icons>
      </view>
    </view>
  </view>
</template>

<style lang="scss">
.my {
  min-height: 100vh;
  background-color: $uni-bg-color-grey;

  .user-section {
    background: linear-gradient(135deg, $uni-color-primary, lighten($uni-color-primary, 15%));
    padding: 40rpx 30rpx;
    color: #fff;

    .user-info {
      display: flex;
      align-items: center;

      .avatar {
        width: 120rpx;
        height: 120rpx;
        border-radius: 50%;
        border: 4rpx solid rgba(255, 255, 255, 0.3);
      }

      .user-detail {
        margin-left: 20rpx;

        .nickname {
          font-size: 32rpx;
          font-weight: bold;
          margin-bottom: 8rpx;
          display: block;
        }

        .rider-tag {
          display: inline-flex;
          align-items: center;
          background: rgba(255, 255, 255, 0.2);
          border-radius: 30rpx;
          padding: 4rpx 16rpx;
          margin-bottom: 8rpx;

          .rider-text {
            font-size: 22rpx;
            margin-left: 6rpx;
          }
        }

        .balance {
          font-size: 26rpx;
          opacity: 0.9;
        }
      }
    }
  }

  .service-section {
    margin: 20rpx;
    padding: 20rpx;
    background-color: #fff;
    border-radius: 12rpx;

    .section-title {
      font-size: 28rpx;
      color: $uni-text-color;
      font-weight: bold;
      margin-bottom: 20rpx;
      padding-left: 20rpx;
      border-left: 6rpx solid $uni-color-primary;
    }

    .service-grid {
      display: flex;
      flex-wrap: wrap;

      .service-item {
        width: 25%;
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 20rpx 0;

        &:active {
          opacity: 0.7;
        }

        .service-text {
          font-size: 24rpx;
          color: $uni-text-color;
          margin-top: 10rpx;
        }
      }
    }
  }

  .not-login {
    background: linear-gradient(135deg, $uni-color-primary, lighten($uni-color-primary, 15%));
    padding: 60rpx 30rpx;
    display: flex;
    flex-direction: column;
    align-items: center;

    .default-avatar {
      width: 120rpx;
      height: 120rpx;
      border-radius: 50%;
      margin-bottom: 20rpx;
    }

    .login-tip {
      color: #fff;
      font-size: 28rpx;
      margin-bottom: 30rpx;
    }

    .login-btn {
      background: #fff;
      color: $uni-color-primary;
      font-size: 28rpx;
      padding: 12rpx 60rpx;
      border-radius: 30rpx;
      border: none;

      &:active {
        opacity: 0.8;
      }
    }
  }

  .menu-section {
    margin: 20rpx;
    border-radius: 12rpx;
    background-color: #fff;
    overflow: hidden;

    .menu-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 30rpx;
      border-bottom: 2rpx solid $uni-bg-color-grey;

      &:last-child {
        border-bottom: none;
      }

      &:active {
        background-color: $uni-bg-color-hover;
      }

      .menu-content {
        display: flex;
        align-items: center;

        .menu-text {
          font-size: 28rpx;
          color: $uni-text-color;
          margin-left: 20rpx;
        }
      }

      &.logout {
        margin-top: 20rpx;
        border-top: 20rpx solid $uni-bg-color-grey;

        .menu-text {
          color: #ff4d4f;
        }
      }
    }
  }
}
</style>
