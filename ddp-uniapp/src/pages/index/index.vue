<script setup lang="ts">
import { ref } from 'vue'
import {
  getNoticeListAPI,
  getPendingOrdersAPI,
  getBannerListAPI,
  acceptOrderAPI,
} from '@/services/api'
import { getImageUrl } from '@/utils/system'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/modules/user'
import OrderCard from '@/components/OrderCard.vue'

interface Banner {
  id: number
  url: string
}

interface BannerDisplay {
  id: number
  image: string
}

interface Notice {
  id: number
  title: string
  content: string
  createTime: string
}

interface Order {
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

// 轮播图数据
const bannerList = ref<BannerDisplay[]>([])

// 轮播图配置
const swiperConfig = {
  indicatorDots: true,
  autoplay: true,
  interval: 3000,
  duration: 500,
  circular: true,
}

// 公告列表数据
const noticeList = ref<Notice[]>([])
const loading = ref(false)

// 订单列表数据
const orderList = ref<Order[]>([])
const orderLoading = ref(false)
const orderFinished = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 获取轮播图列表
const getBannerList = async () => {
  try {
    const res = (await getBannerListAPI()) as ApiResponse<Banner[]>
    if (res.code === 200 && res.data) {
      bannerList.value = res.data.map((item: Banner) => ({
        id: item.id,
        image: getImageUrl(item.url),
      }))
    } else {
      uni.showToast({
        title: '获取轮播图失败',
        icon: 'error',
      })
    }
  } catch (error) {
    uni.showToast({
      title: '获取轮播图失败',
      icon: 'error',
    })
  }
}

// 获取公告列表
const getNoticeList = async () => {
  loading.value = true
  try {
    const res = (await getNoticeListAPI()) as ApiResponse<Notice[]>
    if (res.code === 200 && res.data) {
      noticeList.value = res.data
    } else {
      uni.showToast({
        title: '获取公告失败',
        icon: 'error',
      })
    }
  } catch (error) {
    uni.showToast({
      title: '获取公告失败',
      icon: 'error',
    })
  } finally {
    loading.value = false
  }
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

// 跳转到公告详情
const goToNoticeDetail = (id: number) => {
  uni.navigateTo({ url: `/pages/notice/detail?id=${id}` })
}

// 服务分类数据
const serviceCategories = [
  {
    id: 1,
    name: '代拿快递',
    icon: '/static/images/icons/express.png',
    url: '/pages/orders/add-orders',
    type: '快递',
  },
  {
    id: 2,
    name: '待取餐品',
    icon: '/static/images/icons/food.png',
    url: '/pages/orders/add-orders',
    type: '餐品',
  },
  {
    id: 3,
    name: '代买零食',
    icon: '/static/images/icons/snack.png',
    url: '/pages/orders/add-orders',
    type: '零食',
  },
  {
    id: 4,
    name: '代送鲜花',
    icon: '/static/images/icons/flower.png',
    url: '/pages/orders/add-orders',
    type: '鲜花',
  },
]

// 跳转到服务页面
const goToService = (service: any) => {
  uni.navigateTo({
    url: `${service.url}?type=${service.type}`,
  })
}

// 获取订单列表
const getOrderList = async (isRefresh = false) => {
  if (isRefresh) {
    pageNum.value = 1
    orderList.value = []
    orderFinished.value = false
  }

  if (orderFinished.value) return

  orderLoading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    }
    const res = (await getPendingOrdersAPI(params)) as ApiResponse<PageResult<Order>>

    if (res.code === 200 && res.data) {
      const { records, total: totalCount } = res.data
      orderList.value.push(...records)
      total.value = totalCount
      orderFinished.value = orderList.value.length >= total.value
      if (!orderFinished.value) {
        pageNum.value++
      }
    }
  } catch (error) {
    uni.showToast({
      title: '获取订单列表失败',
      icon: 'error',
    })
  } finally {
    orderLoading.value = false
    uni.stopPullDownRefresh()
  }
}

// 跳转到订单详情
const goToOrderDetail = (id: number) => {
  uni.navigateTo({ url: `/pages/orders/detail?id=${id}` })
}

// 跳转到订单列表页
const goToOrderList = () => {
  uni.navigateTo({ url: '/pages/order/list' })
}

// 获取订单状态文本和样式
const getOrderStatusInfo = (status: string) => {
  const statusMap: Record<string, { text: string; color: string }> = {
    PENDING: { text: '待接单', color: '#ff9966' },
    ACCEPTED: { text: '已接单', color: '#95c088' },
    COMPLETED: { text: '已完成', color: '#999999' },
    CANCELLED: { text: '已取消', color: '#ff7875' },
  }
  return statusMap[status] || { text: '未知状态', color: '#999999' }
}

// 处理订单点击
const handleOrderClick = (orderId: number) => {
  goToOrderDetail(orderId)
}

// 处理接单
const handleAcceptOrder = async (orderId: number) => {
  const userStore = useUserStore()

  // 判断是否为骑手
  if (!userStore.isRider) {
    uni.showToast({
      title: '只有骑手才能接单',
      icon: 'none',
    })
    return
  }

  // 判断是否登录
  if (!userStore.isLogin) {
    uni.showToast({
      title: '请先登录',
      icon: 'none',
    })
    return
  }

  try {
    const res = (await acceptOrderAPI(orderId, userStore.user.id)) as ApiResponse
    if (res.code === 200) {
      uni.showToast({
        title: '接单成功',
        icon: 'success',
      })
      // 重新获取订单列表
      getOrderList(true)
    } else {
      uni.showToast({
        title: res.msg || '接单失败',
        icon: 'error',
      })
    }
  } catch (error) {
    uni.showToast({
      title: '接单失败',
      icon: 'error',
    })
  }
}

// onMounted(() => {
//   getBannerList()
//   getNoticeList()
//   getOrderList()
// })

// onLoad(() => {
//   getBannerList()
//   getNoticeList()
//   getOrderList()
// })

// 页面显示时刷新订单列表
onShow(() => {
  getBannerList()
  getNoticeList()
  // 重置分页数据
  pageNum.value = 1
  orderList.value = []
  orderFinished.value = false
  // 重新获取订单列表
  getOrderList(true)
})
</script>

<template>
  <view class="index">
    <!-- 轮播图区域 -->
    <view class="banner-section">
      <swiper
        class="banner-swiper"
        :indicator-dots="swiperConfig.indicatorDots"
        :autoplay="swiperConfig.autoplay"
        :interval="swiperConfig.interval"
        :duration="swiperConfig.duration"
        :circular="swiperConfig.circular"
        indicator-color="rgba(255, 153, 102, 0.3)"
        indicator-active-color="#ff9966"
      >
        <swiper-item v-for="item in bannerList" :key="item.id">
          <image :src="item.image" class="banner-image" mode="aspectFill" />
        </swiper-item>
      </swiper>
    </view>

    <!-- 服务分类 -->
    <view class="service-section">
      <view class="service-grid">
        <view
          class="service-item"
          v-for="item in serviceCategories"
          :key="item.id"
          @click="goToService(item)"
        >
          <view class="icon-wrapper">
            <image :src="item.icon" class="service-icon" mode="aspectFit" />
          </view>
          <text class="service-name">{{ item.name }}</text>
        </view>
      </view>
    </view>

    <!-- 公告区域 -->
    <view class="notice-section">
      <view class="section-title">
        <text class="title">最新公告</text>
      </view>

      <view class="notice-list" v-if="!loading">
        <view
          class="notice-item"
          v-for="notice in noticeList"
          :key="notice.id"
          @click="goToNoticeDetail(notice.id)"
        >
          <view class="notice-content">
            <text class="notice-title">{{ notice.title }}</text>
            <text class="notice-text">{{ notice.content }}</text>
          </view>
          <view class="notice-footer">
            <text class="notice-time">{{ formatDate(notice.createTime) }}</text>
          </view>
        </view>
      </view>

      <view class="loading" v-else>
        <text>加载中...</text>
      </view>

      <view class="empty" v-if="!loading && noticeList.length === 0">
        <text>暂无公告</text>
      </view>
    </view>

    <!-- 订单列表区域 -->
    <view class="order-section">
      <view class="section-title">
        <text class="title">待接单订单</text>
      </view>

      <view class="order-list">
        <OrderCard
          v-for="order in orderList"
          :key="order.id"
          :order="order"
          scene="home"
          @click="handleOrderClick"
          @accept="handleAcceptOrder"
        />

        <view class="loading-more" v-if="orderLoading">
          <text>加载中...</text>
        </view>

        <view class="no-more" v-if="orderFinished && orderList.length > 0">
          <text>没有更多了</text>
        </view>

        <view class="empty" v-if="!orderLoading && orderList.length === 0">
          <text>暂无订单</text>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss">
.index {
  min-height: 100vh;
  background-color: $uni-bg-color-grey;

  .banner-section {
    width: 100%;
    height: 360rpx;
    background-color: $uni-bg-color;

    .banner-swiper {
      width: 100%;
      height: 100%;
    }

    .banner-image {
      width: 100%;
      height: 100%;
    }
  }

  .service-section {
    margin: 20rpx;
    padding: 20rpx;
    background: linear-gradient(135deg, #fff, #fff8f5);
    border-radius: $uni-border-radius-lg;
    box-shadow: 0 4rpx 16rpx rgba(255, 153, 102, 0.1);

    .service-grid {
      display: flex;
      flex-direction: row;
      justify-content: space-between;
      align-items: center;
      width: 100%;
    }

    .service-item {
      width: 25%;
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 16rpx 10rpx;
      position: relative;
      transition: all 0.3s;

      .icon-wrapper {
        width: 110rpx;
        height: 110rpx;
        background: #fff;
        border-radius: 28rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: 16rpx;
        transition: all 0.3s;
        position: relative;
        box-shadow: 0 4rpx 12rpx rgba(255, 153, 102, 0.15);

        &::after {
          content: '';
          position: absolute;
          left: 8rpx;
          right: 8rpx;
          bottom: -6rpx;
          height: 12rpx;
          background: linear-gradient(135deg, rgba(255, 153, 102, 0.2), rgba(255, 153, 102, 0.1));
          filter: blur(4rpx);
          border-radius: 50%;
          z-index: -1;
        }
      }

      .service-icon {
        width: 72rpx;
        height: 72rpx;
        transition: all 0.3s;
      }

      .service-name {
        font-size: 26rpx;
        color: $uni-text-color;
        line-height: 1.4;
        font-weight: 500;
        transition: all 0.3s;
        text-align: center;
      }

      &::after {
        content: '';
        position: absolute;
        right: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 2rpx;
        height: 60%;
        background: linear-gradient(to bottom, transparent, rgba(255, 153, 102, 0.1), transparent);
      }

      &:last-child::after {
        display: none;
      }

      &:active {
        transform: translateY(2rpx);

        .icon-wrapper {
          transform: translateY(-2rpx);
          box-shadow: 0 6rpx 16rpx rgba(255, 153, 102, 0.2);

          &::after {
            transform: scaleX(0.95);
          }
        }

        .service-name {
          color: $uni-color-primary;
        }
      }
    }
  }

  .notice-section {
    margin: 20rpx;
    padding: 20rpx;
    background-color: $uni-bg-color;
    border-radius: $uni-border-radius-lg;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);

    .section-title {
      padding: 20rpx 0;
      border-bottom: 2rpx solid $uni-bg-color-grey;

      .title {
        font-size: 32rpx;
        font-weight: bold;
        color: $uni-text-color;
        position: relative;
        padding-left: 20rpx;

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
    }

    .notice-list {
      .notice-item {
        padding: 20rpx 0;
        border-bottom: 2rpx solid $uni-bg-color-grey;

        &:last-child {
          border-bottom: none;
        }

        .notice-content {
          .notice-title {
            font-size: 28rpx;
            color: $uni-text-color;
            font-weight: bold;
            margin-bottom: 10rpx;
          }

          .notice-text {
            font-size: 26rpx;
            color: $uni-text-color-grey;
            line-height: 1.6;
            display: -webkit-box;
            -webkit-box-orient: vertical;
            -webkit-line-clamp: 2;
            overflow: hidden;
          }
        }

        .notice-footer {
          margin-top: 10rpx;

          .notice-time {
            font-size: 24rpx;
            color: $uni-text-color-grey;
          }
        }

        &:active {
          background-color: $uni-bg-color-hover;
        }
      }
    }

    .loading,
    .empty {
      padding: 40rpx 0;
      text-align: center;
      color: $uni-text-color-grey;
      font-size: 28rpx;
    }
  }

  .order-section {
    margin: 20rpx;
    padding: 20rpx;
    background-color: $uni-bg-color;
    border-radius: $uni-border-radius-lg;
    box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);

    .section-title {
      padding: 20rpx 0;
      margin-bottom: 20rpx;
      border-bottom: 2rpx solid $uni-bg-color-grey;

      .title {
        font-size: 32rpx;
        font-weight: bold;
        color: $uni-text-color;
        position: relative;
        padding-left: 20rpx;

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
    }

    .order-list {
      .loading-more,
      .no-more,
      .empty {
        padding: 30rpx 0;
        text-align: center;
        font-size: 26rpx;
        color: $uni-text-color-grey;
      }
    }
  }
}
</style>
