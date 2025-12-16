<template>
  <view class="withdraw">
    <!-- 提现金额输入 -->
    <view class="amount-section">
      <view class="section-title">提现金额</view>
      <view class="amount-input">
        <text class="currency">¥</text>
        <input
          type="digit"
          v-model="amount"
          class="input"
          placeholder="请输入提现金额"
          @input="handleAmountInput"
        />
      </view>
      <view class="balance-info"> 可提现余额：¥{{ userStore.user?.account || '0.00' }} </view>
    </view>

    <!-- 快捷金额选择 -->
    <view class="quick-amounts">
      <view
        v-for="item in quickAmounts"
        :key="item"
        class="amount-item"
        :class="{ active: Number(amount) === item }"
        @click="selectAmount(item)"
      >
        <text>{{ item }}元</text>
      </view>
    </view>

    <!-- 提现说明 -->
    <view class="notice">
      <view class="notice-title">提现说明</view>
      <view class="notice-item">1. 提现金额不能超过可提现余额</view>
      <view class="notice-item">2. 提现将在1-3个工作日内到账</view>
      <view class="notice-item">3. 如遇到问题请联系客服</view>
    </view>

    <!-- 确认按钮 -->
    <view class="bottom-button">
      <button
        class="confirm-btn"
        :disabled="!isValidAmount"
        :loading="loading"
        @click="handleConfirm"
      >
        确认提现
      </button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useUserStore } from '@/stores/modules/user'
import { addRecordAPI, editUserInfoAPI } from '@/services/api'

interface RecordResponse {
  code: number
  msg?: string
  data: {
    id: number
  }
}

interface UserResponse {
  code: number
  msg?: string
  data: {
    id: number
  }
}

const userStore = useUserStore()

// 提现金额
const amount = ref<string>('')
// 加载状态
const loading = ref(false)

// 快捷金额选项
const quickAmounts = [50, 100, 200, 500, 800, 1000]

// 金额是否有效
const isValidAmount = computed(() => {
  const num = Number(amount.value)
  const balance = userStore.user?.account || 0
  return num > 0 && num <= balance && num <= 10000 // 限制最大提现金额为10000
})

// 处理金额输入
const handleAmountInput = (e: any) => {
  let value = e.detail.value
  // 限制只能输入数字和小数点，且只能有两位小数
  value = value.replace(/[^\d.]/g, '')
  if (value.indexOf('.') > -1) {
    const parts = value.split('.')
    if (parts.length > 2) {
      value = parts[0] + '.' + parts[1]
    }
    if (parts[1]?.length > 2) {
      value = parts[0] + '.' + parts[1].slice(0, 2)
    }
  }
  amount.value = value
}

// 选择快捷金额
const selectAmount = (value: number) => {
  amount.value = String(value)
}

// 确认提现
const handleConfirm = async () => {
  if (!isValidAmount.value) {
    const balance = userStore.user?.account || 0
    if (Number(amount.value) > balance) {
      uni.showToast({
        title: '提现金额不能超过可提现余额',
        icon: 'none',
      })
    } else {
      uni.showToast({
        title: '请输入有效的提现金额',
        icon: 'none',
      })
    }
    return
  }

  loading.value = true
  try {
    // 1. 添加提现记录
    const recordRes = (await addRecordAPI({
      userId: userStore.user?.id,
      money: Number(amount.value),
      content: '提现',
      type: '支出',
    })) as RecordResponse

    if (recordRes.code !== 200) {
      throw new Error(recordRes.msg || '提现失败')
    }

    // 2. 更新用户余额
    const newBalance = (userStore.user?.account || 0) - Number(amount.value)
    const userRes = (await editUserInfoAPI({
      ...userStore.user,
      account: newBalance,
    })) as UserResponse

    if (userRes.code !== 200) {
      throw new Error(userRes.msg || '更新余额失败')
    }

    // 3. 更新本地用户信息
    userStore.setUserInfo({
      ...userStore.user,
      account: newBalance,
    })

    uni.showToast({
      title: '提现成功',
      icon: 'success',
    })

    // 返回上一页
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch (error: any) {
    uni.showToast({
      title: error.message || '提现失败',
      icon: 'error',
    })
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss">
.withdraw {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding: 20rpx;

  .amount-section {
    background-color: #fff;
    border-radius: 20rpx;
    padding: 30rpx;
    margin-bottom: 20rpx;

    .section-title {
      font-size: 28rpx;
      color: #666;
      margin-bottom: 20rpx;
    }

    .amount-input {
      display: flex;
      align-items: center;
      border-bottom: 2rpx solid #eee;
      padding: 20rpx 0;

      .currency {
        font-size: 40rpx;
        color: #333;
        margin-right: 20rpx;
      }

      .input {
        flex: 1;
        font-size: 40rpx;
        color: #333;
      }
    }

    .balance-info {
      margin-top: 20rpx;
      font-size: 26rpx;
      color: #999;
    }
  }

  .quick-amounts {
    background-color: #fff;
    border-radius: 20rpx;
    padding: 30rpx;
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 20rpx;
    margin-bottom: 20rpx;

    .amount-item {
      height: 80rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      border: 2rpx solid #eee;
      border-radius: 10rpx;
      font-size: 28rpx;
      color: #333;

      &.active {
        background-color: rgba($uni-color-primary, 0.1);
        border-color: $uni-color-primary;
        color: $uni-color-primary;
      }

      &:active {
        opacity: 0.8;
      }
    }
  }

  .notice {
    background-color: #fff;
    border-radius: 20rpx;
    padding: 30rpx;

    .notice-title {
      font-size: 28rpx;
      color: #666;
      margin-bottom: 20rpx;
    }

    .notice-item {
      font-size: 26rpx;
      color: #999;
      line-height: 1.8;
    }
  }

  .bottom-button {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    padding: 20rpx;
    background-color: #fff;
    box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
    padding-bottom: calc(20rpx + env(safe-area-inset-bottom));

    .confirm-btn {
      width: 100%;
      height: 80rpx;
      line-height: 80rpx;
      background-color: $uni-color-primary;
      color: #fff;
      font-size: 28rpx;
      border-radius: 40rpx;
      border: none;

      &[disabled] {
        opacity: 0.6;
      }

      &:active {
        opacity: 0.8;
      }
    }
  }
}
</style>
