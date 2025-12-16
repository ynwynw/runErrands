<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getImageUrl } from '@/utils/system'
import Config from '@/config/index'
import { orderAddAPI, addressGetByUserIdAPI } from '@/services/api'
import { useUserStore } from '@/stores'
import { onLoad } from '@dcloudio/uni-app'

interface Address {
  id: number
  address: string
  userId: number
}

interface OrderForm {
  name: string
  description: string
  img: string
  type: string
  weight: number
  price: number
  pickupAddress: string
  addressId: number | null
  targetId: number | null
  remark: string
}

interface ApiResponse<T> {
  code: number
  data: T
  msg?: string
}

// 表单数据
const formData = ref<OrderForm>({
  name: '',
  description: '',
  img: '',
  type: '',
  weight: 1,
  price: 1,
  pickupAddress: '',
  addressId: null,
  targetId: null,
  remark: '',
})

// 地址选择相关
const addressList = ref<Address[]>([])
const showPickupPopup = ref(false)
const showTargetPopup = ref(false)
const pickupPopup = ref(null)
const targetPopup = ref(null)
const userStore = useUserStore()
// 是否登录
const isLogin = userStore.isLogin

// 获取用户地址列表
const getAddressList = async () => {
  if (!isLogin) {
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
  console.log('获取用户地址列表', userId)
  const res = (await addressGetByUserIdAPI(userId)) as unknown as ApiResponse<Address[]>
  if (res.code === 200) {
    addressList.value = res.data
  } else {
    uni.showToast({
      title: '获取地址失败',
      icon: 'error',
    })
  }
}

// 打开取货地址选择弹窗
const openPickupPopup = async () => {
  await getAddressList()
  pickupPopup.value?.open('center')
}

// 关闭取货地址选择弹窗
const closePickupPopup = () => {
  pickupPopup.value?.close()
}

// 打开收货地址选择弹窗
const openTargetPopup = async () => {
  await getAddressList()
  targetPopup.value?.open('center')
}

// 关闭收货地址选择弹窗
const closeTargetPopup = () => {
  targetPopup.value?.close()
}

// 选择取货地址
const selectPickupAddress = (address) => {
  if (address.id === formData.value.targetId) {
    uni.showToast({
      title: '取货地址不能与收货地址相同',
      icon: 'none',
    })
    return
  }
  formData.value.pickupAddress = address.address
  formData.value.addressId = address.id
  closePickupPopup()
}

// 选择收货地址
const selectTargetAddress = (address) => {
  if (address.id === formData.value.addressId) {
    uni.showToast({
      title: '收货地址不能与取货地址相同',
      icon: 'none',
    })
    return
  }
  formData.value.targetId = address.id
  closeTargetPopup()
}

// 跳转到地址管理页面
const goToAddressPage = (addressId) => {
  if (addressId) {
    // 带上地址ID，用于编辑
    uni.navigateTo({
      url: `/pages/address/list?id=${addressId}`,
    })
  } else {
    uni.navigateTo({
      url: '/pages/address/list',
    })
  }
}

// 物品类型选项
const typeOptions = [
  { label: '快递', value: '快递' },
  { label: '餐品', value: '餐品' },
  { label: '零食', value: '零食' },
  { label: '鲜花', value: '鲜花' },
  { label: '其他', value: '其他' },
]

// 类型选择事件处理
const handleTypeChange = (e: { detail: { value: number } }) => {
  formData.value.type = typeOptions[e.detail.value].value
}

// 表单校验规则
const rules = {
  name: [{ required: true, message: '请输入物品名称' }],
  type: [{ required: true, message: '请选择物品类型' }],
  weight: [
    { required: true, message: '请输入物品重量' },
    { type: 'number', min: 0, message: '重量必须大于0' },
  ],
  price: [
    { required: true, message: '请输入小费' },
    { type: 'number', min: 0, message: '小费必须大于0' },
  ],
  pickupAddress: [{ required: true, message: '请输入取货地址' }],
  targetId: [{ required: true, message: '请选择送货地址' }],
}

// 选择图片
const chooseImage = () => {
  uni.chooseImage({
    count: 1, // 默认9
    sizeType: ['compressed'], // 可以指定是原图还是压缩图，默认二者都有
    sourceType: ['album', 'camera'], // 可以指定来源是相册还是相机，默认二者都有
    success: function (res) {
      // 返回选定照片的本地文件路径列表，tempFilePath可以作为img标签的src属性显示图片
      const tempFilePaths = res.tempFilePaths
      // 调用上传方法
      uploadImage(tempFilePaths[0])
    },
  })
}

// 上传图片
const uploadImage = (filePath: string) => {
  uni.uploadFile({
    url: `${Config.baseUrl}/file/upload`,
    filePath,
    name: 'file',
    success: async function (res) {
      const data = JSON.parse(res.data)
      formData.value.img = data.data
    },
  })
}

// 提交表单
const submitForm = async () => {
  // 表单验证
  if (!formData.value.name) {
    uni.showToast({
      title: '请输入物品名称',
      icon: 'error',
    })
    return
  }
  if (!formData.value.type) {
    uni.showToast({
      title: '请选择物品类型',
      icon: 'error',
    })
    return
  }
  if (!formData.value.pickupAddress) {
    uni.showToast({
      title: '请输入取货地址',
      icon: 'error',
    })
    return
  }
  if (!formData.value.targetId) {
    uni.showToast({
      title: '请选择送货地址',
      icon: 'error',
    })
    return
  }

  uni.showLoading({ title: '提交中...' })
  const res = await orderAddAPI(formData.value)
  if (res.code === 200) {
    uni.showToast({
      title: '发布成功',
      icon: 'success',
    })
    // 返回上一页
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } else {
    uni.showToast({
      title: '发布失败',
      icon: 'error',
    })
  }
  uni.hideLoading()

  // uni.request({
  //   url: '/api/orders/add',
  //   method: 'POST',
  //   data: {
  //     ...formData.value,
  //     status: 'NO_ACCEPT', // 新增订单默认为待接单状态
  //   },
  //   success: (res: any) => {
  //     if (res.data.code === 200) {
  //       uni.showToast({
  //         title: '发布成功',
  //         icon: 'success',
  //       })
  //       // 返回上一页
  //       setTimeout(() => {
  //         uni.navigateBack()
  //       }, 1500)
  //     } else {
  //       uni.showToast({
  //         title: '发布失败',
  //         icon: 'error',
  //       })
  //     }
  //   },
  //   fail: () => {
  //     uni.showToast({
  //       title: '发布失败',
  //       icon: 'error',
  //     })
  //   },
  //   complete: () => {
  //     uni.hideLoading()
  //   },
  // })
}

onLoad((options) => {
  const type = options.type
  if (type) {
    formData.value.type = type
  }
  getAddressList()
})
</script>

<template>
  <view class="add-order">
    <view class="form-section">
      <!-- 基本信息 -->
      <view class="section-title">基本信息</view>
      <view class="form-item">
        <text class="label">物品名称</text>
        <input class="input" type="text" v-model="formData.name" placeholder="请输入物品名称" />
      </view>
      <view class="form-item">
        <text class="label">物品类型</text>
        <picker :range="typeOptions" range-key="label" @change="handleTypeChange">
          <view class="picker">
            {{ formData.type || '请选择物品类型' }}
          </view>
        </picker>
      </view>
      <view class="form-item">
        <text class="label">物品重量(kg)</text>
        <input class="input" type="digit" v-model="formData.weight" placeholder="请输入物品重量" />
      </view>
      <view class="form-item">
        <text class="label">小费(元)</text>
        <input class="input" type="digit" v-model="formData.price" placeholder="请输入小费金额" />
      </view>

      <!-- 物品图片 -->
      <view class="section-title">物品图片</view>
      <view class="upload-section" @click="chooseImage">
        <image
          v-if="formData.img"
          :src="getImageUrl(formData.img)"
          class="preview-image"
          mode="aspectFill"
        />
        <view v-else class="upload-box">
          <text class="upload-icon">+</text>
          <text class="upload-text">上传图片</text>
        </view>
      </view>

      <!-- 物品描述 -->
      <view class="section-title">物品描述</view>
      <view class="form-item">
        <textarea
          class="textarea"
          v-model="formData.description"
          placeholder="请描述物品的具体信息"
          :maxlength="200"
        />
      </view>

      <!-- 地址信息 -->
      <view class="section-title">地址信息</view>
      <view class="form-item">
        <text class="label">取货地址</text>
        <view class="address-picker" @click="openPickupPopup">
          <text v-if="formData.pickupAddress">{{ formData.pickupAddress }}</text>
          <text v-else class="placeholder">请选择取货地址</text>
          <text class="arrow">></text>
        </view>
      </view>
      <view class="form-item">
        <text class="label">收货地址</text>
        <view class="address-picker" @click="openTargetPopup">
          <text v-if="addressList.find((a) => a.id === formData.targetId)?.address">
            {{ addressList.find((a) => a.id === formData.targetId)?.address }}
          </text>
          <text v-else class="placeholder">请选择收货地址</text>
          <text class="arrow">></text>
        </view>
      </view>

      <!-- 备注信息 -->
      <view class="section-title">备注信息</view>
      <view class="form-item">
        <textarea
          class="textarea"
          v-model="formData.remark"
          placeholder="请输入备注信息（选填）"
          :maxlength="200"
        />
      </view>
    </view>

    <!-- 提交按钮 -->
    <view class="submit-section">
      <button class="submit-btn" type="primary" @click="submitForm">发布订单</button>
    </view>

    <!-- 取货地址选择弹窗 -->
    <uni-popup
      ref="pickupPopup"
      type="center"
      @change="
        (e) => {
          if (!e.show) closePickupPopup()
        }
      "
    >
      <view class="address-popup">
        <view class="popup-header">
          <text class="title">选择取货地址</text>
          <text class="add-btn" @click="goToAddressPage()">新增</text>
          <text class="close" @click="closePickupPopup">×</text>
        </view>
        <scroll-view scroll-y class="address-list">
          <view v-if="addressList.length > 0">
            <view
              class="address-item"
              v-for="item in addressList"
              :key="item.id"
              @click="selectPickupAddress(item)"
            >
              <view class="address-info">
                <view class="user-info">
                  <text class="name">{{ item.userName }}</text>
                  <text class="phone">{{ item.phone }}</text>
                </view>
                <view class="location">
                  <text class="address-text">{{ item.address }}</text>
                  <text class="detail-text" v-if="item.detail">{{ item.detail }}</text>
                </view>
              </view>
              <view class="address-actions">
                <text class="edit-btn" @click.stop="goToAddressPage(item.id)">编辑</text>
                <text class="select-icon" v-if="item.id === formData.addressId">✓</text>
              </view>
            </view>
          </view>
          <view v-else class="empty-tip">
            <text>暂无地址，请先添加地址</text>
          </view>
        </scroll-view>
      </view>
    </uni-popup>

    <!-- 收货地址选择弹窗 -->
    <uni-popup
      ref="targetPopup"
      type="center"
      @change="
        (e) => {
          if (!e.show) closeTargetPopup()
        }
      "
    >
      <view class="address-popup">
        <view class="popup-header">
          <text class="title">选择收货地址</text>
          <text class="add-btn" @click="goToAddressPage()">新增</text>
          <text class="close" @click="closeTargetPopup">×</text>
        </view>
        <scroll-view scroll-y class="address-list">
          <view v-if="addressList.length > 0">
            <view
              class="address-item"
              v-for="item in addressList"
              :key="item.id"
              @click="selectTargetAddress(item)"
            >
              <view class="address-info">
                <view class="user-info">
                  <text class="name">{{ item.userName }}</text>
                  <text class="phone">{{ item.phone }}</text>
                </view>
                <view class="location">
                  <text class="address-text">{{ item.address }}</text>
                  <text class="detail-text" v-if="item.detail">{{ item.detail }}</text>
                </view>
              </view>
              <view class="address-actions">
                <text class="edit-btn" @click.stop="goToAddressPage(item.id)">编辑</text>
                <text class="select-icon" v-if="item.id === formData.targetId">✓</text>
              </view>
            </view>
          </view>
          <view v-else class="empty-tip">
            <text>暂无地址，请先添加地址</text>
          </view>
        </scroll-view>
      </view>
    </uni-popup>
  </view>
</template>

<style lang="scss">
.add-order {
  min-height: 100vh;
  background-color: $uni-bg-color-grey;
  padding-bottom: 120rpx;

  .form-section {
    margin: 20rpx;
    padding: 30rpx;
    background-color: #fff;
    border-radius: $uni-border-radius-lg;

    .section-title {
      font-size: 32rpx;
      font-weight: bold;
      color: $uni-text-color;
      margin: 20rpx 0;
      padding-left: 20rpx;
      position: relative;

      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 6rpx;
        height: 30rpx;
        background-color: $uni-color-primary;
        border-radius: 3rpx;
      }
    }

    .form-item {
      margin-bottom: 30rpx;

      .label {
        display: block;
        font-size: 28rpx;
        color: $uni-text-color;
        margin-bottom: 16rpx;
      }

      .input {
        width: 100%;
        height: 80rpx;
        background-color: $uni-bg-color-grey;
        border-radius: $uni-border-radius-base;
        padding: 0 20rpx;
        font-size: 28rpx;
      }

      .picker {
        width: 100%;
        height: 80rpx;
        background-color: $uni-bg-color-grey;
        border-radius: $uni-border-radius-base;
        padding: 0 20rpx;
        font-size: 28rpx;
        line-height: 80rpx;
        color: $uni-text-color;
      }

      .textarea {
        width: 100%;
        height: 200rpx;
        background-color: $uni-bg-color-grey;
        border-radius: $uni-border-radius-base;
        padding: 20rpx;
        font-size: 28rpx;
      }

      .address-picker {
        display: flex;
        justify-content: space-between;
        align-items: center;
        width: 100%;
        height: 80rpx;
        background-color: $uni-bg-color-grey;
        border-radius: $uni-border-radius-base;
        padding: 0 20rpx;
        font-size: 28rpx;

        .placeholder {
          color: $uni-text-color-placeholder;
        }

        .arrow {
          color: $uni-text-color-grey;
        }
      }
    }
  }

  .upload-section {
    .preview-image {
      width: 200rpx;
      height: 200rpx;
      border-radius: $uni-border-radius-base;
    }

    .upload-box {
      width: 200rpx;
      height: 200rpx;
      background-color: $uni-bg-color-grey;
      border-radius: $uni-border-radius-base;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;

      .upload-icon {
        font-size: 60rpx;
        color: $uni-text-color-grey;
        margin-bottom: 10rpx;
      }

      .upload-text {
        font-size: 24rpx;
        color: $uni-text-color-grey;
      }
    }
  }

  .submit-section {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    padding: 20rpx;
    background-color: #fff;
    box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);

    .submit-btn {
      width: 100%;
      height: 80rpx;
      line-height: 80rpx;
      background-color: $uni-color-primary;
      color: #fff;
      font-size: 32rpx;
      border-radius: 40rpx;
    }
  }

  .address-popup {
    background-color: #fff;
    border-radius: 24rpx;
    width: 92vw;
    max-width: 800rpx;

    .popup-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 40rpx;
      border-bottom: 2rpx solid $uni-bg-color-grey;

      .title {
        font-size: 36rpx;
        font-weight: bold;
        color: $uni-text-color;
        flex: 1;
        text-align: center;
      }

      .add-btn {
        font-size: 32rpx;
        color: $uni-color-primary;
        padding: 20rpx;
      }

      .close {
        font-size: 48rpx;
        color: $uni-text-color-grey;
        padding: 20rpx;
      }
    }

    .address-list {
      max-height: 70vh;
      padding: 30rpx;

      .address-item {
        background-color: #fff;
        border-radius: $uni-border-radius-lg;
        padding: 30rpx;
        margin-bottom: 30rpx;
        border: 2rpx solid $uni-bg-color-grey;
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);

        &:active {
          background-color: $uni-bg-color-hover;
        }

        .address-info {
          flex: 1;
          margin-right: 30rpx;

          .user-info {
            display: flex;
            align-items: center;
            margin-bottom: 20rpx;

            .name {
              font-size: 32rpx;
              color: $uni-text-color;
              font-weight: bold;
              margin-right: 24rpx;
            }

            .phone {
              font-size: 28rpx;
              color: $uni-text-color-grey;
            }
          }

          .location {
            .address-text {
              font-size: 30rpx;
              color: $uni-text-color;
              line-height: 1.6;
              margin-bottom: 8rpx;
              display: block;
            }

            .detail-text {
              font-size: 26rpx;
              color: $uni-text-color-grey;
              line-height: 1.6;
            }
          }
        }

        .address-actions {
          display: flex;
          flex-direction: column;
          align-items: flex-end;
          gap: 20rpx;
          padding-top: 6rpx;

          .edit-btn {
            font-size: 28rpx;
            color: $uni-color-primary;
            padding: 12rpx 20rpx;
            background-color: rgba($uni-color-primary, 0.1);
            border-radius: 24rpx;
          }

          .select-icon {
            font-size: 40rpx;
            color: $uni-color-primary;
          }
        }
      }

      .empty-tip {
        text-align: center;
        padding: 60rpx 0;
        color: $uni-text-color-grey;
        font-size: 30rpx;
      }
    }
  }
}
</style>
