<script lang="ts" setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '@/stores/modules/user'
import { submitCertificationAPI, getCertificationByUserIdAPI } from '@/services/api'
import { getImageUrl } from '@/utils/system'
import Config from '@/config/index'

interface ApiResponse {
  code: number
  data?: any
  msg?: string
}

interface CertificationForm {
  userId: number | undefined
  name: string
  phone: string
  cardNo: string
  card1: string
  card2: string
  address: string
  avatar: string
  status?: string
  reason?: string
}

interface CertificationResponse extends ApiResponse {
  data?: CertificationForm
}

const userStore = useUserStore()
const formData = ref<CertificationForm>({
  userId: userStore.user?.id,
  name: '',
  phone: '',
  cardNo: '',
  card1: '',
  card2: '',
  address: '',
  avatar: '',
})

// 是否已认证为骑手
const isCertifiedRider = computed(() => userStore.isRider)

const submitting = ref(false)
const uploading = ref(false)
const isEdit = ref(false)
const loading = ref(true)

// 获取认证信息
const getCertification = async () => {
  if (!userStore.user?.id) return

  try {
    const res = (await getCertificationByUserIdAPI(userStore.user.id)) as CertificationResponse
    if (res.code === 200 && res.data) {
      formData.value = res.data
      isEdit.value = true
    }
  } catch (error) {
    uni.showToast({
      title: '获取认证信息失败',
      icon: 'error',
    })
  } finally {
    loading.value = false
  }
}

// 获取状态文本和颜色
const getStatusInfo = (status: string) => {
  const statusMap: Record<string, { text: string; color: string }> = {
    PENDING: { text: '审核中', color: '#ff9966' },
    APPROVED: { text: '已通过', color: '#95c088' },
    REJECTED: { text: '已驳回', color: '#ff4d4f' },
  }
  return statusMap[status] || { text: '未认证', color: '#999' }
}

onMounted(() => {
  getCertification()
})

// 选择身份证照片
const chooseIdCard = (type: 'front' | 'back') => {
  if (uploading.value) {
    uni.showToast({
      title: '正在上传中...',
      icon: 'none',
    })
    return
  }

  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: function (res) {
      const tempFilePaths = res.tempFilePaths
      uploadImage(tempFilePaths[0], type)
    },
    fail: function () {
      uni.showToast({
        title: '取消选择',
        icon: 'none',
      })
    },
  })
}

// 上传图片
const uploadImage = (filePath: string, type: 'front' | 'back') => {
  uploading.value = true
  uni.showLoading({
    title: '上传中...',
  })

  uni.uploadFile({
    url: `${Config.baseUrl}/file/upload`,
    filePath,
    name: 'file',
    success: function (res) {
      try {
        const data = JSON.parse(res.data)
        if (data.code === 200) {
          if (type === 'front') {
            formData.value.card1 = data.data
          } else {
            formData.value.card2 = data.data
          }
          uni.showToast({
            title: '上传成功',
            icon: 'success',
          })
        } else {
          uni.showToast({
            title: '上传失败',
            icon: 'error',
          })
        }
      } catch (e) {
        uni.showToast({
          title: '上传失败',
          icon: 'error',
        })
      }
    },
    fail: function () {
      uni.showToast({
        title: '上传失败',
        icon: 'error',
      })
    },
    complete: function () {
      uploading.value = false
      uni.hideLoading()
    },
  })
}

// 选择头像
const chooseAvatar = () => {
  if (uploading.value) {
    uni.showToast({
      title: '正在上传中...',
      icon: 'none',
    })
    return
  }

  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: function (res) {
      const tempFilePaths = res.tempFilePaths
      uploadAvatar(tempFilePaths[0])
    },
    fail: function () {
      uni.showToast({
        title: '取消选择',
        icon: 'none',
      })
    },
  })
}

// 上传头像
const uploadAvatar = (filePath: string) => {
  uploading.value = true
  uni.showLoading({
    title: '上传中...',
  })

  uni.uploadFile({
    url: `${Config.baseUrl}/file/upload`,
    filePath,
    name: 'file',
    success: function (res) {
      try {
        const data = JSON.parse(res.data)
        if (data.code === 200) {
          formData.value.avatar = data.data
          uni.showToast({
            title: '上传成功',
            icon: 'success',
          })
        } else {
          uni.showToast({
            title: '上传失败',
            icon: 'error',
          })
        }
      } catch (e) {
        uni.showToast({
          title: '上传失败',
          icon: 'error',
        })
      }
    },
    fail: function () {
      uni.showToast({
        title: '上传失败',
        icon: 'error',
      })
    },
    complete: function () {
      uploading.value = false
      uni.hideLoading()
    },
  })
}

// 提交认证
const handleSubmit = async () => {
  if (isEdit.value) {
    uni.showToast({
      title: '已提交认证，请勿重复提交',
      icon: 'none',
    })
    return
  }

  // 表单验证
  if (!formData.value.name?.trim()) {
    uni.showToast({ title: '请输入姓名', icon: 'none' })
    return
  }
  if (!formData.value.phone?.trim()) {
    uni.showToast({ title: '请输入手机号', icon: 'none' })
    return
  }
  if (!formData.value.cardNo?.trim()) {
    uni.showToast({ title: '请输入身份证号', icon: 'none' })
    return
  }
  if (!formData.value.avatar) {
    uni.showToast({ title: '请上传本人照片', icon: 'none' })
    return
  }
  if (!formData.value.card1) {
    uni.showToast({ title: '请上传身份证正面照', icon: 'none' })
    return
  }
  if (!formData.value.card2) {
    uni.showToast({ title: '请上传身份证背面照', icon: 'none' })
    return
  }
  if (!formData.value.address?.trim()) {
    uni.showToast({ title: '请输入地址', icon: 'none' })
    return
  }

  submitting.value = true
  uni.showLoading({
    title: '提交中...',
  })

  try {
    const res = (await submitCertificationAPI(formData.value)) as ApiResponse
    if (res.code === 200) {
      uni.showToast({
        title: '提交成功',
        icon: 'success',
      })
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    } else {
      uni.showToast({
        title: res.msg || '提交失败',
        icon: 'error',
      })
    }
  } catch (error) {
    uni.showToast({
      title: '提交失败',
      icon: 'error',
    })
  } finally {
    submitting.value = false
    uni.hideLoading()
  }
}
</script>

<template>
  <view class="certification-container">
    <!-- 已认证骑手展示 -->
    <template v-if="isCertifiedRider">
      <view class="success-section">
        <view class="success-icon">
          <uni-icons type="checkmarkempty" size="64" color="#95c088"></uni-icons>
        </view>
        <text class="success-title">恭喜您！</text>
        <text class="success-desc">您已成为认证骑手</text>
        <text class="success-tip">可以在接单赚钱啦</text>
      </view>
    </template>

    <template v-else-if="loading">
      <view class="loading">
        <uni-icons type="refresh" size="24" color="#999"></uni-icons>
        <text class="loading-text">加载中...</text>
      </view>
    </template>

    <template v-else>
      <!-- 认证状态 -->
      <view v-if="isEdit" class="status-section">
        <view class="status-card">
          <view class="status-header">
            <text class="status-title">认证状态</text>
            <text
              class="status-value"
              :style="{ color: getStatusInfo(formData.status || '').color }"
            >
              {{ getStatusInfo(formData.status || '').text }}
            </text>
          </view>
          <view v-if="formData.status === 'REJECTED'" class="reject-reason">
            <text class="reason-label">驳回原因：</text>
            <text class="reason-text">{{ formData.reason || '无' }}</text>
          </view>
        </view>
      </view>

      <view class="form-section">
        <!-- 姓名 -->
        <view class="form-item">
          <text class="label">姓名</text>
          <input
            class="input"
            v-model="formData.name"
            placeholder="请输入真实姓名"
            placeholder-class="placeholder"
            :disabled="isEdit"
          />
        </view>

        <!-- 本人照片 -->
        <view class="form-item">
          <text class="label">本人照片</text>
          <view class="avatar-upload">
            <view class="upload-box" @click="!isEdit && chooseAvatar()">
              <image
                v-if="formData.avatar"
                :src="getImageUrl(formData.avatar)"
                mode="aspectFit"
                class="preview"
              />
              <view v-else class="upload-placeholder">
                <uni-icons type="camera-filled" size="24" color="#999"></uni-icons>
                <text class="upload-text">上传本人照片</text>
              </view>
              <view v-if="uploading" class="upload-mask">
                <text class="upload-status">上传中...</text>
              </view>
            </view>
          </view>
        </view>

        <!-- 手机号 -->
        <view class="form-item">
          <text class="label">手机号</text>
          <input
            class="input"
            v-model="formData.phone"
            type="number"
            :maxlength="11"
            placeholder="请输入手机号"
            placeholder-class="placeholder"
            :disabled="isEdit"
          />
        </view>

        <!-- 身份证号 -->
        <view class="form-item">
          <text class="label">身份证号</text>
          <input
            class="input"
            v-model="formData.cardNo"
            type="idcard"
            placeholder="请输入身份证号"
            placeholder-class="placeholder"
            :disabled="isEdit"
          />
        </view>

        <!-- 身份证照片 -->
        <view class="form-item">
          <text class="label">身份证照片</text>
          <view class="id-card-upload">
            <!-- 正面 -->
            <view class="upload-box" @click="!isEdit && chooseIdCard('front')">
              <image
                v-if="formData.card1"
                :src="getImageUrl(formData.card1)"
                mode="aspectFit"
                class="preview"
              />
              <view v-else class="upload-placeholder">
                <uni-icons type="camera-filled" size="24" color="#999"></uni-icons>
                <text class="upload-text">身份证正面照</text>
              </view>
              <view v-if="uploading" class="upload-mask">
                <text class="upload-status">上传中...</text>
              </view>
            </view>
            <!-- 背面 -->
            <view class="upload-box" @click="!isEdit && chooseIdCard('back')">
              <image
                v-if="formData.card2"
                :src="getImageUrl(formData.card2)"
                mode="aspectFit"
                class="preview"
              />
              <view v-else class="upload-placeholder">
                <uni-icons type="camera-filled" size="24" color="#999"></uni-icons>
                <text class="upload-text">身份证背面照</text>
              </view>
              <view v-if="uploading" class="upload-mask">
                <text class="upload-status">上传中...</text>
              </view>
            </view>
          </view>
        </view>

        <!-- 地址 -->
        <view class="form-item">
          <text class="label">地址</text>
          <textarea
            class="textarea"
            v-model="formData.address"
            placeholder="请输入详细地址"
            placeholder-class="placeholder"
            :maxlength="200"
            auto-height
            :disabled="isEdit"
          />
        </view>
      </view>

      <!-- 提交按钮 -->
      <view class="footer" v-if="!isEdit">
        <button class="submit-btn" :disabled="submitting || uploading" @tap="handleSubmit">
          {{ submitting ? '提交中...' : '提交认证' }}
        </button>
      </view>
    </template>
  </view>
</template>

<style lang="scss">
.certification-container {
  min-height: 100vh;
  background-color: $uni-bg-color-grey;
  padding-bottom: 120rpx;
}

.form-section {
  background-color: $uni-bg-color;
  margin-top: 20rpx;
  padding: 0 30rpx;
}

.form-item {
  padding: 30rpx 0;
  border-bottom: 1px solid $uni-border-color;

  &:last-child {
    border-bottom: none;
  }

  .label {
    display: block;
    font-size: 28rpx;
    color: $uni-text-color;
    margin-bottom: 20rpx;
  }

  .input {
    width: 100%;
    height: 80rpx;
    font-size: 28rpx;
    color: $uni-text-color;
  }

  .textarea {
    width: 100%;
    font-size: 28rpx;
    color: $uni-text-color;
    min-height: 160rpx;
  }

  .placeholder {
    color: $uni-text-color-placeholder;
  }
}

.id-card-upload {
  display: flex;
  justify-content: space-between;
  gap: 20rpx;

  .upload-box {
    flex: 1;
    height: 360rpx;
    background-color: $uni-bg-color-grey;
    border-radius: 8rpx;
    overflow: hidden;
    position: relative;

    .preview {
      width: 100%;
      height: 100%;
    }

    .upload-placeholder {
      width: 100%;
      height: 100%;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;

      .upload-text {
        font-size: 24rpx;
        color: $uni-text-color-grey;
        margin-top: 16rpx;
      }
    }

    .upload-mask {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background-color: rgba(0, 0, 0, 0.6);
      display: flex;
      align-items: center;
      justify-content: center;

      .upload-status {
        color: #fff;
        font-size: 28rpx;
      }
    }
  }
}

.avatar-upload {
  .upload-box {
    width: 200rpx;
    height: 200rpx;
    background-color: $uni-bg-color-grey;
    border-radius: 8rpx;
    overflow: hidden;
    position: relative;

    .preview {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .upload-placeholder {
      width: 100%;
      height: 100%;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;

      .upload-text {
        font-size: 24rpx;
        color: $uni-text-color-grey;
        margin-top: 16rpx;
      }
    }

    .upload-mask {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background-color: rgba(0, 0, 0, 0.6);
      display: flex;
      align-items: center;
      justify-content: center;

      .upload-status {
        color: #fff;
        font-size: 28rpx;
      }
    }
  }
}

.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: $uni-bg-color;
  padding: 20rpx 30rpx;
  box-shadow: 0 -2rpx 6rpx rgba(0, 0, 0, 0.05);
}

.submit-btn {
  background: $uni-color-primary;
  color: $uni-text-color-inverse;
  font-size: 32rpx;
  height: 80rpx;
  line-height: 80rpx;
  border-radius: 40rpx;
  margin: 0;

  &[disabled] {
    opacity: 0.6;
    background: $uni-color-primary;
  }
}

.loading {
  height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: $uni-bg-color;

  .loading-text {
    font-size: 28rpx;
    color: $uni-text-color-grey;
    margin-top: 20rpx;
  }
}

.status-section {
  padding: 30rpx;

  .status-card {
    background-color: $uni-bg-color;
    border-radius: 12rpx;
    padding: 30rpx;

    .status-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20rpx;

      .status-title {
        font-size: 32rpx;
        color: $uni-text-color;
        font-weight: bold;
      }

      .status-value {
        font-size: 32rpx;
        font-weight: bold;
      }
    }

    .reject-reason {
      background-color: #fff5f5;
      padding: 20rpx;
      border-radius: 8rpx;

      .reason-label {
        font-size: 28rpx;
        color: $uni-text-color;
      }

      .reason-text {
        font-size: 28rpx;
        color: #ff4d4f;
      }
    }
  }
}

.form-item {
  .input[disabled],
  .textarea[disabled] {
    background-color: $uni-bg-color-grey;
    opacity: 0.8;
  }
}

.upload-box {
  &[disabled] {
    opacity: 0.6;
    pointer-events: none;
  }
}

.success-section {
  height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: $uni-bg-color;
  padding: 0 40rpx;
  text-align: center;

  .success-icon {
    margin-bottom: 40rpx;
  }

  .success-title {
    font-size: 48rpx;
    color: #95c088;
    font-weight: bold;
    margin-bottom: 20rpx;
  }

  .success-desc {
    font-size: 32rpx;
    color: $uni-text-color;
    margin-bottom: 16rpx;
  }

  .success-tip {
    font-size: 28rpx;
    color: $uni-text-color-grey;
  }
}
</style>
