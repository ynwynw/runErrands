<template>
  <view class="add-comment">
    <view class="comment-form">
      <view class="form-item">
        <text class="label">评分</text>
        <uni-rate
          :modelValue="formData.star"
          :size="30"
          :touchable="true"
          @update:modelValue="handleRateChange"
        />
      </view>

      <view class="form-item">
        <text class="label">评价内容</text>
        <textarea
          v-model="formData.content"
          class="content-textarea"
          placeholder="请输入评价内容"
          :maxlength="200"
        />
        <text class="word-count">{{ formData.content.length }}/200</text>
      </view>

      <button
        class="submit-btn"
        @click="handleSubmit"
        :disabled="formData.star === 0 || !formData.content.trim()"
      >
        提交评价
      </button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { addCommentAPI } from '@/services/api'
import { useUserStore } from '@/stores/modules/user'
import { onLoad } from '@dcloudio/uni-app'

interface ApiResponse<T = any> {
  code: number
  data?: T
  msg?: string
}

// 表单数据
const formData = ref({
  star: 0,
  content: '',
  userId: 0,
  orderId: 0,
})

// 获取路由参数
const orderId = ref(0)

// 评分变化
const handleRateChange = (value: number) => {
  console.log('评分变化:', value)
  formData.value.star = Number(value) // 确保是数字类型
}

// 提交评价
const handleSubmit = async () => {
  // 表单验证
  if (formData.value.star === 0) {
    uni.showToast({
      title: '请选择评分',
      icon: 'none',
    })
    return
  }

  if (!formData.value.content.trim()) {
    uni.showToast({
      title: '请输入评价内容',
      icon: 'none',
    })
    return
  }

  try {
    console.log('提交的数据:', formData.value)
    const res = (await addCommentAPI(formData.value)) as ApiResponse<number>
    if (res.code === 200) {
      uni.showToast({
        title: '评价成功',
        icon: 'success',
      })
      // 返回上一页
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    }
  } catch (error) {
    console.error('评价失败:', error)
    uni.showToast({
      title: '评价失败',
      icon: 'error',
    })
  }
}

onLoad((options: any) => {
  if (!options.orderId) {
    uni.showToast({
      title: '订单ID不存在',
      icon: 'none',
    })
    uni.navigateBack()
    return
  }
  orderId.value = Number(options.orderId)
  formData.value.orderId = orderId.value
  // 设置用户ID
  const userStore = useUserStore()
  formData.value.userId = userStore.user.id
})
</script>

<style lang="scss">
.add-comment {
  min-height: 100vh;
  background-color: $uni-bg-color-grey;
  padding: 20rpx;

  .comment-form {
    background-color: #fff;
    border-radius: $uni-border-radius-lg;
    padding: 30rpx;

    .form-item {
      margin-bottom: 30rpx;

      .label {
        font-size: 28rpx;
        color: $uni-text-color;
        margin-bottom: 20rpx;
        display: block;
      }

      .content-textarea {
        width: 100%;
        height: 200rpx;
        padding: 20rpx;
        box-sizing: border-box;
        border: 2rpx solid $uni-border-color;
        border-radius: $uni-border-radius-base;
        font-size: 28rpx;
        line-height: 1.5;
      }

      .word-count {
        font-size: 24rpx;
        color: $uni-text-color-grey;
        text-align: right;
        margin-top: 10rpx;
        display: block;
      }
    }

    .submit-btn {
      width: 100%;
      height: 80rpx;
      line-height: 80rpx;
      background-color: $uni-color-primary;
      color: #fff;
      border-radius: 40rpx;
      font-size: 28rpx;
      margin-top: 40rpx;

      &:active {
        opacity: 0.8;
      }

      &[disabled] {
        opacity: 0.5;
        background-color: #969799;
      }
    }
  }
}
</style>
