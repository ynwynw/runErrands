# Create a new file for user orders
<template>
  <view class="user-orders">
    <!-- 订单列表 -->
    <scroll-view scroll-y class="order-scroll" @scrolltolower="onReachBottom">
      <view class="order-content">
        <view
          class="order-item"
          v-for="order in orderList"
          :key="order.id"
          @click="goToOrderDetail(order.id)"
        >
          <view class="order-main">
            <image
              v-if="order.img"
              :src="getImageUrl(order.img)"
              class="order-image"
              mode="aspectFill"
            />
            <view class="order-content">
              <view class="order-header">
                <text class="order-name">{{ order.name }}</text>
                <view class="tag-group">
                  <text class="order-type-tag">{{ order.type }}</text>
                  <text
                    class="order-status-tag"
                    :style="{
                      backgroundColor: getStatusStyle(order.status).bgColor,
                      color: getStatusStyle(order.status).color,
                    }"
                    >{{ order.status }}</text
                  >
                </view>
              </view>
              <view class="order-desc">{{ order.description }}</view>
              <view class="order-info">
                <text class="order-price">￥{{ order.price }}</text>
              </view>
            </view>
          </view>
          <view class="order-footer">
            <view class="user-info">
              <image :src="getImageUrl(order.acceptAvatar)" class="user-avatar" mode="aspectFill" />
              <text class="user-name">{{ order.acceptNickName || '暂无骑手接单' }}</text>
            </view>
            <view class="order-actions">
              <text class="order-time">{{ formatDate(order.createTime) }}</text>
              <!-- 根据订单状态显示不同的操作按钮 -->
              <view class="action-buttons">
                <!-- 待接单状态可以取消订单 -->
                <button
                  v-if="order.status === '待接单'"
                  class="action-btn cancel-btn"
                  @click.stop="cancelOrder(order)"
                >
                  取消订单
                </button>
                <!-- 待收货状态可以确认收货 -->
                <button
                  v-if="order.status === '待收货'"
                  class="action-btn confirm-btn"
                  @click.stop="confirmReceive(order)"
                >
                  确认收货
                </button>
                <!-- 待评价状态可以去评价 -->
                <button
                  v-if="order.status === '待评价'"
                  class="action-btn comment-btn"
                  @click.stop="goToComment(order)"
                >
                  去评价
                </button>
                <!-- 已完成或已取消状态可以删除订单 -->
                <button
                  v-if="['已完成', '已取消'].includes(order.status)"
                  class="action-btn delete-btn"
                  @click.stop="deleteOrder(order)"
                >
                  删除订单
                </button>
              </view>
            </view>
          </view>
        </view>

        <!-- 加载状态 -->
        <view class="loading-more" v-if="loading">
          <text>加载中...</text>
        </view>
        <view class="no-more" v-if="finished && orderList.length > 0">
          <text>没有更多了</text>
        </view>
        <view class="empty" v-if="!loading && orderList.length === 0">
          <text>暂无订单</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUserOrdersAPI, editOrderAPI, deleteOrderAPI, confirmDeliveryAPI } from '@/services/api'
import { getImageUrl } from '@/utils/system'
import { useUserStore } from '@/stores/modules/user'
import { onShow } from '@dcloudio/uni-app'

// 类型定义
interface Order {
  id: number
  name: string
  description: string
  img: string
  type: string
  price: number
  status: string
  createTime: string
  acceptNickName: string
  acceptAvatar: string
}

interface ApiResponse<T = any> {
  code: number
  data?: T
  msg?: string
}

interface PageResult<T> {
  records: T[]
  total: number
  current: number
}

// 分页相关
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const orderList = ref<Order[]>([])
const loading = ref(false)
const finished = ref(false)

// 获取订单列表
const getOrderList = async (isRefresh = false) => {
  if (isRefresh) {
    pageNum.value = 1
    orderList.value = []
    finished.value = false
  }

  if (finished.value) return

  loading.value = true
  try {
    const userStore = useUserStore()
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      userId: userStore.user.id,
    }
    const res = (await getUserOrdersAPI(params)) as ApiResponse<PageResult<Order>>

    if (res.code === 200 && res.data) {
      const { records, total: totalCount } = res.data
      orderList.value.push(...records)
      total.value = totalCount
      finished.value = orderList.value.length >= total.value
      if (!finished.value) {
        pageNum.value++
      }
    }
  } catch (error) {
    uni.showToast({
      title: '获取订单列表失败',
      icon: 'error',
    })
  } finally {
    loading.value = false
    uni.stopPullDownRefresh()
  }
}

// 取消订单
const cancelOrder = async (order: Order) => {
  uni.showModal({
    title: '提示',
    content: '确认取消该订单吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          order.status = '已取消'
          const res = (await editOrderAPI(order.id, order)) as ApiResponse<boolean>

          if (res.code === 200 && res.data) {
            uni.showToast({
              title: '订单已取消',
              icon: 'success',
            })
            // 刷新订单列表
            await getOrderList(true)
          }
        } catch (error) {
          uni.showToast({
            title: '操作失败',
            icon: 'error',
          })
        }
      }
    },
  })
}

// 确认收货
const confirmReceive = async (order: Order) => {
  uni.showModal({
    title: '提示',
    content: '确认已收到货物吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          const res = (await confirmDeliveryAPI(order.id)) as ApiResponse<boolean>

          if (res.code === 200 && res.data) {
            uni.showToast({
              title: '已确认收货',
              icon: 'success',
            })
            // 刷新订单列表
            await getOrderList(true)
          }
        } catch (error) {
          uni.showToast({
            title: '操作失败',
            icon: 'error',
          })
        }
      }
    },
  })
}

// 去评价
const goToComment = (order: Order) => {
  uni.navigateTo({
    url: `/pages/comment/add-comment?orderId=${order.id}`,
  })
}

// 格式化时间
const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hour}:${minute}`
}

// 获取订单状态样式
const getStatusStyle = (status: string) => {
  const styleMap: Record<string, { bgColor: string; color: string }> = {
    已取消: { bgColor: '#fff1f0', color: '#ff4d4f' },
    待接单: { bgColor: '#fff3e6', color: '#ff9966' },
    待送达: { bgColor: '#e6f7ff', color: '#1890ff' },
    待收货: { bgColor: '#e6f7ff', color: '#1890ff' },
    待评价: { bgColor: '#f0f5ff', color: '#597ef7' },
    已完成: { bgColor: '#f6ffed', color: '#52c41a' },
  }
  return styleMap[status] || { bgColor: '#f5f5f5', color: '#999999' }
}

// 跳转到订单详情
const goToOrderDetail = (id: number) => {
  uni.navigateTo({ url: `/pages/orders/detail?id=${id}` })
}

// 删除订单
const deleteOrder = async (order: Order) => {
  uni.showModal({
    title: '提示',
    content: '确认删除该订单吗？删除后不可恢复',
    success: async (res) => {
      if (res.confirm) {
        try {
          const res = (await deleteOrderAPI(order.id)) as ApiResponse<boolean>

          if (res.code === 200 && res.data) {
            uni.showToast({
              title: '删除成功',
              icon: 'success',
            })
            // 刷新订单列表
            await getOrderList(true)
          }
        } catch (error) {
          uni.showToast({
            title: '删除失败',
            icon: 'error',
          })
        }
      }
    },
  })
}

// 页面加载时获取数据
onShow(() => {
  getOrderList(true)
})

// 下拉刷新
const onPullDownRefresh = () => {
  getOrderList(true)
}

// 上拉加载更多
const onReachBottom = () => {
  if (!loading.value && !finished.value) {
    getOrderList()
  }
}
</script>

<style lang="scss">
.user-orders {
  min-height: 100vh;
  background-color: $uni-bg-color-grey;
  padding-bottom: env(safe-area-inset-bottom);

  .order-scroll {
    height: 100vh;
  }

  .order-content {
    padding: 20rpx;

    .order-item {
      background-color: #fff;
      border-radius: $uni-border-radius-lg;
      padding: 20rpx;
      margin-bottom: 20rpx;
      box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);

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

        .order-actions {
          display: flex;
          align-items: center;
          gap: 20rpx;

          .order-time {
            font-size: 24rpx;
            color: $uni-text-color-grey;
          }

          .action-buttons {
            display: flex;
            gap: 12rpx;

            .action-btn {
              font-size: 24rpx;
              padding: 8rpx 20rpx;
              border-radius: 24rpx;
              border: none;
              line-height: 1.5;

              &:active {
                opacity: 0.8;
              }

              &.cancel-btn {
                background-color: #f5f5f5;
                color: #666;
              }

              &.confirm-btn {
                background-color: #409eff;
                color: #fff;
              }

              &.comment-btn {
                background-color: #ff9966;
                color: #fff;
              }

              &.delete-btn {
                background-color: #ff4d4f;
                color: #fff;
              }
            }
          }
        }
      }
    }
  }

  .loading-more,
  .no-more,
  .empty {
    padding: 30rpx 0;
    text-align: center;
    font-size: 26rpx;
    color: $uni-text-color-grey;
  }
}
</style>
