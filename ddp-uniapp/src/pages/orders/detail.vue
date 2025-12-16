<script setup>
import { ref, onMounted } from 'vue'
import { getImageUrl } from '@/utils/system'
import { orderGetByIdAPI } from '@/services/api'

const orderId = ref(null)
const orderDetail = ref({})

// 获取订单详情
const getOrderDetail = async () => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const id = currentPage.options?.id

  if (!id) {
    uni.showToast({
      title: '订单ID不存在',
      icon: 'error',
    })
    return
  }

  orderId.value = id
  const res = await orderGetByIdAPI(id)
  if (res.code === 200) {
    orderDetail.value = res.data
  } else {
    uni.showToast({
      title: '获取订单详情失败',
      icon: 'error',
    })
  }
}

// 获取订单状态文本
const getStatusText = (status) => {
  const statusMap = {
    NO_ACCEPT: '待接单',
    ACCEPTED: '已接单',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
  }
  return statusMap[status] || status
}

onMounted(() => {
  getOrderDetail()
})
</script>

<template>
  <view class="order-detail">
    <!-- 订单状态 -->
    <view class="status-section">
      <text class="status-text">{{ getStatusText(orderDetail.status) }}</text>
      <text class="order-no">订单号：{{ orderDetail.orderNo }}</text>
    </view>

    <!-- 物品信息 -->
    <view class="info-card">
      <view class="card-title">物品信息</view>
      <view class="info-content">
        <view class="info-item">
          <text class="label">物品名称</text>
          <text class="value">{{ orderDetail.name }}</text>
        </view>
        <view class="info-item">
          <text class="label">物品类型</text>
          <text class="value">{{ orderDetail.type }}</text>
        </view>
        <view class="info-item">
          <text class="label">物品重量</text>
          <text class="value">{{ orderDetail.weight }}kg</text>
        </view>
        <view class="info-item">
          <text class="label">物品描述</text>
          <text class="value">{{ orderDetail.description || '暂无描述' }}</text>
        </view>
        <view class="info-item" v-if="orderDetail.img">
          <text class="label">物品图片</text>
          <image :src="getImageUrl(orderDetail.img)" mode="aspectFill" class="item-image" />
        </view>
      </view>
    </view>

    <!-- 地址信息 -->
    <view class="info-card">
      <view class="card-title">地址信息</view>
      <view class="info-content">
        <!-- 取货地址 -->
        <view class="address-info" v-if="orderDetail.address">
          <text class="sub-title">取货地址</text>
          <view class="address-detail">
            <view class="address-main">
              <text class="name">{{ orderDetail.address.userName }}</text>
              <text class="phone">{{ orderDetail.address.phone }}</text>
            </view>
            <view class="address-text">
              <view class="address">{{ orderDetail.address.address }}</view>
              <view class="detail">{{ orderDetail.address.detail }}</view>
            </view>
          </view>
        </view>
        <!-- 收货地址 -->
        <view class="address-info" v-if="orderDetail.tragetAddress">
          <text class="sub-title">收货地址</text>
          <view class="address-detail">
            <view class="address-main">
              <text class="name">{{ orderDetail.tragetAddress.userName }}</text>
              <text class="phone">{{ orderDetail.tragetAddress.phone }}</text>
            </view>
            <view class="address-text">
              <view class="address">{{ orderDetail.tragetAddress.address }}</view>
              <view class="detail">{{ orderDetail.tragetAddress.detail }}</view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 订单信息 -->
    <view class="info-card">
      <view class="card-title">订单信息</view>
      <view class="info-content">
        <view class="info-item">
          <text class="label">订单金额</text>
          <text class="value price">¥{{ orderDetail.price }}</text>
        </view>
        <view class="info-item">
          <text class="label">备注信息</text>
          <text class="value">{{ orderDetail.remark || '暂无备注' }}</text>
        </view>
        <view class="info-item">
          <text class="label">下单时间</text>
          <text class="value">{{ orderDetail.createTime }}</text>
        </view>
      </view>
    </view>

    <!-- 用户信息 -->
    <view class="info-card">
      <view class="card-title">用户信息</view>
      <view class="info-content">
        <!-- 发单人信息 -->
        <view class="user-info">
          <text class="sub-title">发单人</text>
          <view class="user-detail">
            <image :src="getImageUrl(orderDetail.userAvatar)" class="avatar" mode="aspectFill" />
            <text class="nickname">{{ orderDetail.userNickName }}</text>
          </view>
        </view>
        <!-- 接单人信息 -->
        <view class="user-info" v-if="orderDetail.acceptId">
          <text class="sub-title">接单人</text>
          <view class="user-detail">
            <image :src="getImageUrl(orderDetail.acceptAvatar)" class="avatar" mode="aspectFill" />
            <text class="nickname">{{ orderDetail.acceptNickName }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss">
.order-detail {
  min-height: 100vh;
  background-color: $uni-bg-color-grey;
  padding: 20rpx;

  .status-section {
    background-color: $uni-color-primary;
    padding: 40rpx 30rpx;
    border-radius: $uni-border-radius-lg;
    margin-bottom: 20rpx;

    .status-text {
      font-size: 40rpx;
      color: #fff;
      font-weight: bold;
      display: block;
      margin-bottom: 10rpx;
    }

    .order-no {
      font-size: 26rpx;
      color: rgba(255, 255, 255, 0.8);
    }
  }

  .info-card {
    background-color: #fff;
    border-radius: $uni-border-radius-lg;
    padding: 30rpx;
    margin-bottom: 20rpx;

    .card-title {
      font-size: 32rpx;
      font-weight: bold;
      color: $uni-text-color;
      margin-bottom: 20rpx;
      padding-left: 20rpx;
      border-left: 6rpx solid $uni-color-primary;
    }

    .info-content {
      .info-item {
        margin-bottom: 20rpx;

        &:last-child {
          margin-bottom: 0;
        }

        .label {
          font-size: 28rpx;
          color: $uni-text-color-grey;
          margin-bottom: 10rpx;
          display: block;
        }

        .value {
          font-size: 30rpx;
          color: $uni-text-color;
          line-height: 1.5;

          &.price {
            color: $uni-color-error;
            font-weight: bold;
          }
        }

        .item-image {
          width: 200rpx;
          height: 200rpx;
          border-radius: $uni-border-radius-base;
        }
      }

      .user-info {
        margin-bottom: 30rpx;

        &:last-child {
          margin-bottom: 0;
        }

        .sub-title {
          font-size: 28rpx;
          color: $uni-text-color-grey;
          margin-bottom: 16rpx;
          display: block;
        }

        .user-detail {
          display: flex;
          align-items: center;

          .avatar {
            width: 80rpx;
            height: 80rpx;
            border-radius: 50%;
            margin-right: 20rpx;
          }

          .nickname {
            font-size: 30rpx;
            color: $uni-text-color;
          }
        }
      }

      .address-info {
        margin-bottom: 30rpx;

        &:last-child {
          margin-bottom: 0;
        }

        .sub-title {
          font-size: 28rpx;
          color: $uni-text-color-grey;
          margin-bottom: 16rpx;
          display: block;
        }

        .address-detail {
          background-color: $uni-bg-color-grey;
          padding: 20rpx;
          border-radius: $uni-border-radius-base;

          .address-main {
            display: flex;
            align-items: center;
            margin-bottom: 16rpx;
            padding-bottom: 16rpx;
            border-bottom: 2rpx solid rgba(0, 0, 0, 0.05);

            .name {
              font-size: 30rpx;
              color: $uni-text-color;
              font-weight: bold;
              margin-right: 20rpx;
            }

            .phone {
              font-size: 28rpx;
              color: $uni-text-color-grey;
            }
          }

          .address-text {
            .address {
              font-size: 28rpx;
              color: $uni-text-color;
              line-height: 1.4;
              margin-bottom: 8rpx;
            }

            .detail {
              font-size: 28rpx;
              color: $uni-text-color;
              line-height: 1.4;
            }
          }
        }
      }
    }
  }
}
</style>
