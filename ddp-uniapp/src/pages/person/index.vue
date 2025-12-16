<script lang="ts" setup>
import { ref } from 'vue'
import { useUserStore } from '@/stores'
import { getImageUrl } from '@/utils/system'
import { editUserInfoAPI } from '@/services/api'
import Config from '@/config/index'

const userStore = useUserStore()
const user = ref({ ...userStore.user }) // 创建副本避免直接修改store
const submitting = ref(false)

// 性别选项
const genderOptions = [
  { text: '男', value: 0 },
  { text: '女', value: 1 },
  { text: '保密', value: 2 },
]

// 提交修改
const saveUserInfo = async () => {
  if (!user.value.nickName?.trim()) {
    uni.showToast({
      title: '请输入昵称',
      icon: 'none',
    })
    return
  }

  if (user.value.age && (user.value.age < 1 || user.value.age > 120)) {
    uni.showToast({
      title: '请输入有效年龄(1-120)',
      icon: 'none',
    })
    return
  }

  submitting.value = true
  try {
    const res = await editUserInfoAPI(user.value)
    if (res.code === 200) {
      uni.showToast({
        title: '修改成功',
        icon: 'success',
      })
      // 更新store中的用户信息
      userStore.setUserInfo(user.value)
    }
  } catch (error) {
    uni.showToast({
      title: '修改失败',
      icon: 'error',
    })
  } finally {
    submitting.value = false
  }
}

// 选择头像
const chooseImage = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: function (res) {
      const tempFilePaths = res.tempFilePaths
      uploadAvatar(tempFilePaths[0])
    },
  })
}

// 上传头像
const uploadAvatar = async (filePath: string) => {
  uni.uploadFile({
    url: `${Config.baseUrl}/file/upload`,
    filePath,
    name: 'file',
    success: async function (res) {
      const data = JSON.parse(res.data)
      if (data.code === 200) {
        user.value.avatar = data.data
        await saveUserInfo()
      }
    },
  })
}
</script>

<template>
  <view class="profile-edit-container">
    <!-- 表单内容 -->
    <scroll-view class="content" scroll-y>
      <view class="form-section">
        <!-- 头像上传 -->
        <view class="avatar-section">
          <view class="avatar-upload" @click="chooseImage">
            <image
              v-if="user.avatar"
              :src="getImageUrl(user.avatar)"
              mode="aspectFill"
              class="avatar-image"
            />
            <view v-else class="avatar-placeholder">
              <uni-icons type="person-filled" size="48" color="rgba(255,255,255,0.5)" />
            </view>
            <view class="avatar-mask">
              <uni-icons type="camera-filled" size="24" color="#fff" />
            </view>
          </view>
          <!-- 账号信息 -->
          <view class="username">{{ user.username }}</view>
        </view>

        <!-- 昵称 -->
        <view class="form-group">
          <input
            class="form-input"
            v-model="user.nickName"
            placeholder="请输入昵称"
            placeholder-style="color: rgba(255,255,255,0.5)"
            :maxlength="20"
          />
        </view>

        <!-- 年龄 -->
        <view class="form-group">
          <input
            class="form-input"
            v-model="user.age"
            placeholder="请输入年龄"
            placeholder-style="color: rgba(255,255,255,0.5)"
            type="number"
          />
        </view>

        <!-- 性别 -->
        <view class="form-group">
          <picker
            class="form-picker"
            mode="selector"
            :range="genderOptions"
            range-key="text"
            @change="(e: any) => (user.gender = genderOptions[e.detail.value].value)"
          >
            <view class="picker-view">
              <text v-if="user.gender !== undefined">
                {{ genderOptions.find((g) => g.value === user.gender)?.text || '请选择性别' }}
              </text>
              <text v-else class="placeholder">请选择性别</text>
              <uni-icons type="arrow-down" size="16" color="rgba(255,255,255,0.7)" />
            </view>
          </picker>
        </view>

        <!-- 个人介绍 -->
        <view class="form-group">
          <textarea
            class="form-textarea"
            v-model="user.profile"
            placeholder="请输入个人介绍..."
            placeholder-style="color: rgba(255,255,255,0.5)"
            :maxlength="200"
            auto-height
          />
        </view>
      </view>
    </scroll-view>

    <!-- 底部提交按钮 -->
    <view class="footer">
      <button class="submit-btn" :disabled="submitting" @tap="saveUserInfo">
        {{ submitting ? '保存中...' : '保存修改' }}
      </button>
    </view>
  </view>
</template>

<style lang="scss">
page {
  background: linear-gradient($uni-color-primary 0%, lighten($uni-color-primary, 15%) 100%);
  height: 100%;
}

.profile-edit-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  box-sizing: border-box;
}

.content {
  flex: 1;
  padding: 30rpx;
  box-sizing: border-box;
  width: 100%;
}

.form-section {
  background-color: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(2px);
  border-radius: 16rpx;
  padding: 30rpx;
  box-sizing: border-box;
  width: 100%;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 40rpx;

  .username {
    margin-top: 20rpx;
    font-size: 32rpx;
    color: $uni-text-color-inverse;
    text-align: center;
  }
}

.avatar-upload {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.1);
  position: relative;
  overflow: hidden;
  border: 4rpx solid rgba(255, 255, 255, 0.3);

  .avatar-image {
    width: 100%;
    height: 100%;
  }

  .avatar-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .avatar-mask {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 40rpx;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: center;
    justify-content: center;
  }
}

.form-group {
  margin-bottom: 40rpx;
  width: 100%;
  box-sizing: border-box;

  &:last-child {
    margin-bottom: 0;
  }
}

.form-input {
  background-color: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12rpx;
  padding: 24rpx;
  color: $uni-text-color-inverse;
  font-size: 32rpx;
  width: 100%;
  height: auto;
  min-height: 100rpx;
  box-sizing: border-box;
  line-height: 1.5;
}

.form-picker {
  background-color: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12rpx;
  padding: 24rpx;
  color: $uni-text-color-inverse;
  font-size: 32rpx;
  width: 100%;
  box-sizing: border-box;

  .picker-view {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .placeholder {
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.form-textarea {
  background-color: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12rpx;
  padding: 24rpx;
  color: $uni-text-color-inverse;
  font-size: 28rpx;
  width: 100%;
  min-height: 200rpx;
  box-sizing: border-box;
}

.footer {
  padding: 20rpx 30rpx;
  background-color: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(2px);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.submit-btn {
  background: $uni-color-primary;
  border: none;
  color: $uni-text-color-inverse;
  font-size: 16px;
  padding: 16rpx 0;
  border-radius: 12rpx;
  width: 100%;
  transition: all 0.3s;

  &:active {
    background: darken($uni-color-primary, 10%);
  }

  &[disabled] {
    opacity: 0.6;
    background: rgba(255, 255, 255, 0.1);
  }
}
</style>
