<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores'
import { addressGetByUserIdAPI, addressAddAPI, addressEditAPI, addressDelAPI } from '@/services/api'
import { onShow } from '@dcloudio/uni-app'

const userStore = useUserStore()
const addressList = ref([])
const showAddPopup = ref(false)
const showEditPopup = ref(false)
const currentAddress = ref({})
const addPopup = ref(null)
const editPopup = ref(null)

// 新增地址表单数据
const formData = ref({
  address: '',
  detail: '',
  userName: '',
  phone: '',
  userId: '',
})

// 获取地址列表
const getAddressList = async () => {
  if (!userStore.isLogin) {
    uni.showToast({
      title: '请先登录',
      icon: 'error',
    })
    uni.navigateTo({
      url: '/pages/login/login',
    })
    return
  }

  const userId = userStore.user.id
  const res = await addressGetByUserIdAPI(userId)
  console.log('res', res)

  if (res.code == 200) {
    addressList.value = res.data
    console.log('addressList', addressList.value)
  } else {
    uni.showToast({
      title: '获取地址失败',
      icon: 'error',
    })
  }
}

// 打开新增弹窗
const openAddPopup = () => {
  addPopup.value?.open('bottom')
}

// 关闭新增弹窗
const closeAddPopup = () => {
  addPopup.value?.close()
}

// 打开编辑弹窗
const openEditPopup = (address) => {
  currentAddress.value = { ...address }
  editPopup.value?.open('bottom')
}

// 关闭编辑弹窗
const closeEditPopup = () => {
  editPopup.value?.close()
}

// 添加地址
const addAddress = async () => {
  if (!formData.value.address.trim()) {
    uni.showToast({
      title: '请输入地址',
      icon: 'error',
    })
    return
  }

  if (!formData.value.userName.trim()) {
    uni.showToast({
      title: '请输入联系人',
      icon: 'error',
    })
    return
  }

  if (!formData.value.phone.trim()) {
    uni.showToast({
      title: '请输入联系电话',
      icon: 'error',
    })
    return
  }

  uni.showLoading({ title: '添加中...' })
  try {
    const res = await addressAddAPI({
      ...formData.value,
      userId: userStore.user.id,
    })

    if (res.code === 200) {
      uni.showToast({
        title: '添加成功',
        icon: 'success',
      })
      closeAddPopup()
      // 重置表单
      formData.value = {
        address: '',
        detail: '',
        userName: '',
        phone: '',
        userId: '',
      }
      getAddressList()
    } else {
      uni.showToast({
        title: '添加失败',
        icon: 'error',
      })
    }
  } catch (error) {
    uni.showToast({
      title: '添加失败',
      icon: 'error',
    })
  } finally {
    uni.hideLoading()
  }
}

// 编辑地址
const editAddress = async () => {
  if (!currentAddress.value) return

  if (!currentAddress.value.address.trim()) {
    uni.showToast({
      title: '请输入地址',
      icon: 'error',
    })
    return
  }

  if (!currentAddress.value.userName.trim()) {
    uni.showToast({
      title: '请输入联系人',
      icon: 'error',
    })
    return
  }

  if (!currentAddress.value.phone.trim()) {
    uni.showToast({
      title: '请输入联系电话',
      icon: 'error',
    })
    return
  }

  uni.showLoading({ title: '保存中...' })
  try {
    const res = await addressEditAPI(currentAddress.value.id, currentAddress.value)

    if (res.code === 200) {
      uni.showToast({
        title: '保存成功',
        icon: 'success',
      })
      closeEditPopup()
      getAddressList()
    } else {
      uni.showToast({
        title: '保存失败',
        icon: 'error',
      })
    }
  } catch (error) {
    uni.showToast({
      title: '保存失败',
      icon: 'error',
    })
  } finally {
    uni.hideLoading()
  }
}

// 删除地址
const deleteAddress = async (id) => {
  uni.showModal({
    title: '提示',
    content: '确定要删除该地址吗？',
    success: async (res) => {
      if (res.confirm) {
        uni.showLoading({ title: '删除中...' })
        try {
          const res = await addressDelAPI(id)
          if (res.code === 200) {
            uni.showToast({
              title: '删除成功',
              icon: 'success',
            })
            getAddressList()
          } else {
            uni.showToast({
              title: '删除失败',
              icon: 'error',
            })
          }
        } catch (error) {
          uni.showToast({
            title: '删除失败',
            icon: 'error',
          })
        } finally {
          uni.hideLoading()
        }
      }
    },
  })
}

onShow(() => {
  getAddressList()
})
</script>

<template>
  <view class="address-list">
    <!-- 地址列表 -->
    <scroll-view scroll-y class="list-container">
      <view v-if="addressList.length > 0" class="list-content">
        <view v-for="item in addressList" :key="item?.id" class="address-item">
          <view class="address-info">
            <view class="user-info">
              <text class="name">{{ item?.userName }}</text>
              <text class="phone">{{ item?.phone }}</text>
            </view>
            <view class="location">
              <text class="address-text">{{ item?.address }}</text>
              <text class="detail-text" v-if="item?.detail">{{ item?.detail }}</text>
            </view>
          </view>
          <view class="address-actions">
            <button class="action-btn edit" @click="openEditPopup(item)">编辑</button>
            <button class="action-btn delete" @click="deleteAddress(item.id)">删除</button>
          </view>
        </view>
      </view>
      <view v-else class="empty-tip">
        <text>暂无地址，请添加新地址</text>
      </view>
    </scroll-view>

    <!-- 底部添加按钮 -->
    <view class="add-btn-container">
      <button class="add-btn" type="primary" @click="openAddPopup">新增地址</button>
    </view>

    <!-- 新增地址弹窗 -->
    <uni-popup
      ref="addPopup"
      type="bottom"
      @change="
        (e) => {
          if (!e.show) closeAddPopup()
        }
      "
    >
      <view class="popup-content">
        <view class="popup-header">
          <text class="title">新增地址</text>
          <text class="close" @click="closeAddPopup">×</text>
        </view>
        <scroll-view scroll-y class="popup-body">
          <view class="form-item">
            <input
              class="input"
              v-model="formData.userName"
              placeholder="请输入联系人姓名"
              type="text"
            />
          </view>
          <view class="form-item">
            <input
              class="input"
              v-model="formData.phone"
              placeholder="请输入联系电话"
              type="text"
              maxlength="11"
            />
          </view>
          <view class="form-item">
            <input class="input" v-model="formData.address" placeholder="请输入地址" type="text" />
          </view>
          <view class="form-item">
            <textarea
              class="textarea"
              v-model="formData.detail"
              placeholder="请输入详细地址（如门牌号等）"
              :maxlength="200"
            />
          </view>
        </scroll-view>
        <view class="popup-footer">
          <button class="submit-btn" type="primary" @click="addAddress">确认添加</button>
        </view>
      </view>
    </uni-popup>

    <!-- 编辑地址弹窗 -->
    <uni-popup
      ref="editPopup"
      type="bottom"
      @change="
        (e) => {
          if (!e.show) closeEditPopup()
        }
      "
    >
      <view class="popup-content">
        <view class="popup-header">
          <text class="title">编辑地址</text>
          <text class="close" @click="closeEditPopup">×</text>
        </view>
        <scroll-view scroll-y class="popup-body">
          <view class="form-item">
            <input
              class="input"
              v-model="currentAddress.userName"
              placeholder="请输入联系人姓名"
              type="text"
            />
          </view>
          <view class="form-item">
            <input
              class="input"
              v-model="currentAddress.phone"
              placeholder="请输入联系电话"
              type="text"
              maxlength="11"
            />
          </view>
          <view class="form-item">
            <input
              class="input"
              v-model="currentAddress.address"
              placeholder="请输入地址"
              type="text"
            />
          </view>
          <view class="form-item">
            <textarea
              class="textarea"
              v-model="currentAddress.detail"
              placeholder="请输入详细地址（如门牌号等）"
              :maxlength="200"
            />
          </view>
        </scroll-view>
        <view class="popup-footer">
          <button class="submit-btn" type="primary" @click="editAddress">保存修改</button>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<style lang="scss">
.address-list {
  min-height: 100vh;
  background-color: $uni-bg-color-grey;
  padding-bottom: calc(120rpx + env(safe-area-inset-bottom));

  .list-container {
    height: calc(100vh - 120rpx - env(safe-area-inset-bottom));
  }

  .list-content {
    padding: 20rpx;
  }

  .address-item {
    background-color: #fff;
    border-radius: $uni-border-radius-lg;
    padding: 30rpx;
    margin-bottom: 20rpx;
    box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);

    .address-info {
      margin-bottom: 20rpx;

      .user-info {
        display: flex;
        align-items: center;
        margin-bottom: 16rpx;

        .name {
          font-size: 32rpx;
          color: $uni-text-color;
          font-weight: bold;
          margin-right: 20rpx;
        }

        .phone {
          font-size: 28rpx;
          color: $uni-text-color-grey;
        }
      }

      .location {
        .address-text {
          font-size: 28rpx;
          color: $uni-text-color;
          line-height: 1.5;
          margin-bottom: 8rpx;
          display: block;
        }

        .detail-text {
          font-size: 26rpx;
          color: $uni-text-color-grey;
          line-height: 1.5;
        }
      }
    }

    .address-actions {
      display: flex;
      justify-content: flex-end;
      gap: 20rpx;

      .action-btn {
        margin: 0;
        padding: 0 30rpx;
        height: 60rpx;
        line-height: 60rpx;
        font-size: 24rpx;
        border-radius: 30rpx;

        &.edit {
          background-color: $uni-color-primary;
          color: #fff;
        }

        &.delete {
          background-color: #fff;
          color: $uni-color-error;
          border: 2rpx solid $uni-color-error;
        }
      }
    }
  }

  .empty-tip {
    text-align: center;
    padding: 60rpx 0;
    color: $uni-text-color-grey;
    font-size: 28rpx;
  }

  .add-btn-container {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    padding: 20rpx;
    background-color: #fff;
    box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
    padding-bottom: calc(20rpx + env(safe-area-inset-bottom));

    .add-btn {
      width: 100%;
      height: 80rpx;
      line-height: 80rpx;
      font-size: 32rpx;
      border-radius: 40rpx;
      background-color: $uni-color-primary;

      &::after {
        border: none;
      }
    }
  }

  .popup-content {
    background-color: #fff;
    border-radius: 24rpx 24rpx 0 0;
    padding-bottom: env(safe-area-inset-bottom);

    .popup-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 30rpx;
      border-bottom: 2rpx solid $uni-bg-color-grey;

      .title {
        font-size: 32rpx;
        font-weight: bold;
        color: $uni-text-color;
      }

      .close {
        font-size: 40rpx;
        color: $uni-text-color-grey;
        padding: 0 20rpx;
      }
    }

    .popup-body {
      padding: 30rpx;
      max-height: 60vh;

      .form-item {
        margin-bottom: 30rpx;

        &:last-child {
          margin-bottom: 0;
        }

        .input {
          width: 100%;
          height: 80rpx;
          background-color: $uni-bg-color-grey;
          border-radius: $uni-border-radius-base;
          padding: 0 20rpx;
          font-size: 28rpx;
        }

        .textarea {
          width: 100%;
          height: 160rpx;
          background-color: $uni-bg-color-grey;
          border-radius: $uni-border-radius-base;
          padding: 20rpx;
          font-size: 28rpx;
        }
      }
    }

    .popup-footer {
      padding: 30rpx;
      border-top: 2rpx solid $uni-bg-color-grey;

      .submit-btn {
        width: 100%;
        height: 80rpx;
        line-height: 80rpx;
        font-size: 32rpx;
        border-radius: 40rpx;
        background-color: $uni-color-primary;
        margin: 0;

        &::after {
          border: none;
        }
      }
    }
  }
}

// 修复弹窗内容溢出
::v-deep .uni-popup .uni-popup__wrapper {
  max-height: 90vh !important;
}
</style>
