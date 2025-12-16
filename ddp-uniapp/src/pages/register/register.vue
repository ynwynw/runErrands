<script setup lang="ts">
import { ref } from 'vue'
import { registerAPI } from '@/services/api'
import config from '@/config'
import logo from '../../static/images/logo.png'

interface ApiResponse {
  code: number
  msg?: string
  data?: any
}

const formData = ref({
  username: '',
  password: '',
})

const loading = ref(false)

const handleRegister = async () => {
  if (!formData.value.username || !formData.value.password) {
    uni.showToast({
      title: '请输入用户名和密码',
      icon: 'none',
    })
    return
  }

  loading.value = true
  try {
    const res = (await registerAPI(formData.value)) as ApiResponse
    if (res.code === 200) {
      uni.showToast({
        title: '注册成功',
        icon: 'success',
      })
      // 注册成功后跳转到登录页
      setTimeout(() => {
        uni.redirectTo({ url: '/pages/login/login' })
      }, 1500)
    } else {
      uni.showToast({
        title: res.description || '注册失败',
        icon: 'error',
      })
    }
  } catch (error) {
    uni.showToast({
      title: '注册失败',
      icon: 'error',
    })
  } finally {
    loading.value = false
  }
}

const goToLogin = () => {
  uni.navigateTo({ url: '/pages/login/login' })
}
</script>

<template>
  <view class="register">
    <view class="register-container">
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

        <button class="register-btn" :loading="loading" @click="handleRegister">注册</button>

        <view class="login-link">
          已有账号？
          <text class="link" @click="goToLogin"> 去登录 </text>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss">
.register {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;

  .register-container {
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

    .register-btn {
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

    .login-link {
      text-align: center;
      margin-top: 20px;
      font-size: $uni-font-size-base;
      color: $uni-text-color;

      .link {
        color: $uni-color-primary;
        margin-left: 4px;
      }
    }
  }
}
</style>
