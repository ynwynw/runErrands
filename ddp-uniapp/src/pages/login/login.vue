<script setup lang="ts">
import { ref } from 'vue'
import { loginAPI } from '@/services/api'
import config from '@/config'
import logo from '../../static/images/logo.png'
import { useUserStore } from '@/stores/modules/user'

interface ApiResponse {
  code: number
  data?: any
  msg?: string
  description?: string
}

const userStore = useUserStore()

const formData = ref({
  username: 'caiya',
  password: 'caiya123',
})

const loading = ref(false)

// 跳转到注册页面
const goToRegister = () => {
  uni.navigateTo({
    url: '/pages/register/register',
  })
}

const handleLogin = async () => {
  if (!formData.value.username || !formData.value.password) {
    uni.showToast({
      title: '请输入用户名和密码',
      icon: 'none',
    })
    return
  }

  loading.value = true
  try {
    const res = (await loginAPI(formData.value)) as ApiResponse
    if (res.code === 200) {
      userStore.setUserInfo(res.data)
      uni.showToast({
        title: '登录成功',
        icon: 'success',
      })
      // 跳转到首页
      uni.reLaunch({ url: '/pages/index/index' })
    } else {
      const msg = res.description || res.msg || '操作失败，请重试'
      uni.showToast({
        title: msg,
        icon: 'error',
        duration: 2000,
      })
    }
    loading.value = false
  } catch (error) {
    uni.showToast({
      title: '登录失败',
      icon: 'error',
    })
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <view class="login">
    <view class="login-container">
      <view class="logo-section">
        <image class="logo" :src="logo" mode="aspectFit" />
        <text class="system-name">{{ config.systemName }}</text>
      </view>

      <view class="form-section">
        <view class="input-group">
          <input type="text" v-model="formData.username" placeholder="请输入用户名" class="input" />
        </view>

        <view class="input-group">
          <input password v-model="formData.password" placeholder="请输入密码" class="input" />
        </view>

        <button class="login-btn" :loading="loading" @click="handleLogin">登录</button>

        <view class="register-link">
          <text @click="goToRegister">还没有账号？点击注册</text>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss">
.login {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;

  .login-container {
    width: 100%;
    max-width: 400px;
    padding: 30px 20px;
    background-color: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  }

  .logo-section {
    text-align: center;
    margin-bottom: 40px;

    .logo {
      width: 80px;
      height: 80px;
      margin-bottom: 16px;
    }

    .system-name {
      font-size: 24px;
      color: $uni-text-color;
      font-weight: bold;
    }
  }

  .form-section {
    .input-group {
      margin-bottom: 20px;
    }

    .input {
      width: 100%;
      height: 44px;
      border: 1px solid $uni-border-color;
      border-radius: $uni-border-radius-base;
      padding: 0 15px;
      font-size: $uni-font-size-base;

      &:focus {
        border-color: $uni-color-primary;
      }
    }

    .login-btn {
      width: 100%;
      height: 44px;
      background-color: $uni-color-primary;
      color: #fff;
      border: none;
      border-radius: $uni-border-radius-base;
      font-size: $uni-font-size-lg;
      margin-top: 30px;

      &:active {
        opacity: 0.8;
      }
    }

    .register-link {
      text-align: center;
      margin-top: 20px;

      text {
        color: $uni-color-primary;
        font-size: $uni-font-size-base;

        &:active {
          opacity: 0.8;
        }
      }
    }
  }
}
</style>
