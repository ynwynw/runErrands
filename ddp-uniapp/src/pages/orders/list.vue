<template>
  <view class="orders-list">
    <view class="list-container">
      <view v-if="orderList.length > 0" class="list-content">
        <OrderCard
          v-for="order in orderList"
          :key="order.id"
          :order="order"
          scene="list"
          @click="handleOrderClick"
        />
      </view>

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
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getPendingOrdersWithSortAPI, acceptOrderAPI } from '@/services/api'
import { getImageUrl } from '@/utils/system'
import { useUserStore } from '@/stores/modules/user'
import OrderCard from '@/components/OrderCard.vue'

// 在 script setup 的开头添加类型定义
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
  userId: number
}

// 搜索和排序相关
const searchValue = ref('')
const timeSort = ref('')
const priceSort = ref('')

// 分页相关
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const orderList = ref<Order[]>([])
const loading = ref(false)
const finished = ref(false)

// 排序选项
const sortOptions = {
  time: [
    { text: '时间排序', value: '' },
    { text: '时间升序', value: 'desc' },
    { text: '时间降序', value: 'asc' },
  ],
  price: [
    { text: '价格排序', value: '' },
    { text: '价格升序', value: 'asc' },
    { text: '价格降序', value: 'desc' },
  ],
}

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
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      name: searchValue.value,
      timeSort: timeSort.value,
      priceSort: priceSort.value,
    }
    const res = (await getPendingOrdersWithSortAPI(params)) as ApiResponse<PageResult<Order>>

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

// 搜索处理
const handleSearch = () => {
  getOrderList(true)
}

// 排序处理
const handleSortChange = (type: 'time' | 'price', value: string) => {
  if (type === 'time') {
    timeSort.value = value
    // 选择时间排序时，清空价格排序
    if (value) {
      priceSort.value = ''
    }
  } else {
    priceSort.value = value
    // 选择价格排序时，清空时间排序
    if (value) {
      timeSort.value = ''
    }
  }
  getOrderList(true)
}

// 处理订单点击
const handleOrderClick = (orderId: number) => {
  uni.navigateTo({ url: `/pages/orders/detail?id=${orderId}` })
}

// 接单处理
const handleAcceptOrder = async (orderId: number, event: Event) => {
  event.stopPropagation()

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
      pageNum.value = 1
      orderList.value = []
      finished.value = false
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

// 页面加载时获取数据
onMounted(() => {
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
.orders-list {
  min-height: 100vh;
  background-color: $uni-bg-color-grey;

  .list-container {
    padding: 20rpx;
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
