<template>
  <view class="order-item" @click="handleClick">
    <view class="order-main">
      <image v-if="order.img" :src="getImageUrl(order.img)" class="order-image" mode="aspectFill" />
      <view class="order-content">
        <view class="order-header">
          <text class="order-name">{{ order.name }}</text>
          <view class="tag-group">
            <text class="order-type-tag">{{ order.type }}</text>
            <text
              class="order-status-tag"
              :style="{ backgroundColor: statusInfo.bgColor, color: statusInfo.color }"
            >
              {{ statusInfo.text }}
            </text>
          </view>
        </view>
        <view class="order-desc">{{ order.description }}</view>
        <view class="order-info">
          <text class="order-price">￥{{ order.price }}</text>
        </view>
        <!-- 操作按钮 - 只在首页且不是自己发布的订单时显示 -->
        <button v-if="showAcceptButton" class="accept-btn" @click.stop="handleAccept">接单</button>
      </view>
    </view>
    <view class="order-footer">
      <view class="user-info">
        <image :src="getImageUrl(order.userAvatar)" class="user-avatar" mode="aspectFill" />
        <text class="user-name">{{ order.userNickName }}</text>
      </view>
      <text class="order-time">{{ formatDate(order.createTime) }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { getImageUrl } from '@/utils/system'
import { useUserStore } from '@/stores/modules/user'

interface Props {
  order: {
    id: number
    name: string
    description: string
    img: string
    type: string
    price: number
    status: string
    createTime: string
    userNickName: string
    userAvatar: string
    userId: number
  }
  scene?: 'home' | 'list' // 使用场景：home-首页，list-列表页
}

const props = withDefaults(defineProps<Props>(), {
  scene: 'list',
})

const emit = defineEmits<{
  (e: 'click', orderId: number): void
  (e: 'accept', orderId: number): void
}>()

const userStore = useUserStore()

// 计算订单状态信息
const statusInfo = computed(() => {
  const statusMap: Record<string, { text: string; color: string; bgColor: string }> = {
    待接单: { text: '待接单', color: '#ff9966', bgColor: '#fff3e6' },
    已接单: { text: '已接单', color: '#95c088', bgColor: '#f6ffed' },
    已完成: { text: '已完成', color: '#999999', bgColor: '#f5f5f5' },
    已取消: { text: '已取消', color: '#ff7875', bgColor: '#fff1f0' },
  }
  return statusMap[props.order.status] || { text: '未知状态', color: '#999999', bgColor: '#f5f5f5' }
})

// 是否显示接单按钮：在首页场景下且不是自己发布的订单且订单状态为待接单时显示
const showAcceptButton = computed(() => {
  return (
    props.scene === 'home' &&
    props.order.status === '待接单' &&
    props.order.userId !== userStore.user?.id
  )
})

// 格式化时间
const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hour}:${minute}`
}

// 处理点击事件
const handleClick = () => {
  emit('click', props.order.id)
}

// 处理接单事件
const handleAccept = () => {
  emit('accept', props.order.id)
}
</script>

<style lang="scss">
.order-item {
  padding: 20rpx;
  margin-bottom: 20rpx;
  background: #fff;
  border-radius: 12rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
  transition: all 0.3s;

  &:active {
    transform: scale(0.98);
    background-color: $uni-bg-color-hover;
  }

  .order-main {
    display: flex;
    align-items: flex-start;
    margin-bottom: 20rpx;
    padding-bottom: 20rpx;
    border-bottom: 2rpx solid $uni-bg-color-grey;

    .order-image {
      width: 160rpx;
      height: 160rpx;
      border-radius: $uni-border-radius-base;
      margin-right: 20rpx;
      background-color: $uni-bg-color-grey;
    }

    .order-content {
      flex: 1;
      overflow: hidden;
      position: relative;
      padding-bottom: 50rpx;

      .order-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16rpx;

        .order-name {
          font-size: 32rpx;
          font-weight: bold;
          color: $uni-text-color;
        }

        .tag-group {
          display: flex;
          gap: 12rpx;

          .order-type-tag {
            font-size: 24rpx;
            padding: 4rpx 12rpx;
            border-radius: 8rpx;
            background-color: #e6f3ff;
            color: #409eff;
          }

          .order-status-tag {
            font-size: 24rpx;
            padding: 4rpx 12rpx;
            border-radius: 8rpx;
          }
        }
      }

      .order-desc {
        font-size: 28rpx;
        color: $uni-text-color-grey;
        line-height: 1.4;
        margin-bottom: 16rpx;
        display: -webkit-box;
        -webkit-box-orient: vertical;
        -webkit-line-clamp: 2;
        overflow: hidden;
      }

      .order-info {
        .order-price {
          font-size: 32rpx;
          color: #ff6b6b;
          font-weight: bold;
        }
      }

      .accept-btn {
        position: absolute;
        bottom: 0;
        right: 0;
        padding: 8rpx 24rpx;
        border: none;
        border-radius: 24rpx;
        background-color: $uni-color-primary;
        color: #fff;
        font-size: 26rpx;
        line-height: 1.5;

        &:active {
          opacity: 0.8;
        }
      }
    }
  }

  .order-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .user-info {
      display: flex;
      align-items: center;

      .user-avatar {
        width: 48rpx;
        height: 48rpx;
        border-radius: 50%;
        margin-right: 12rpx;
        background-color: $uni-bg-color-grey;
      }

      .user-name {
        font-size: 26rpx;
        color: $uni-text-color;
      }
    }

    .order-time {
      font-size: 24rpx;
      color: $uni-text-color-grey;
    }
  }
}
</style>
