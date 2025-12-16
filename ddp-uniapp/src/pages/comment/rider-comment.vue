<template>
  <view class="comment-list">
    <!-- 评价列表 -->
    <scroll-view
      scroll-y
      class="scroll-view"
      @scrolltolower="loadMore"
      :refresher-enabled="true"
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onRefresh"
    >
      <!-- 评价卡片列表 -->
      <view class="comment-cards">
        <view v-for="item in commentList" :key="item.id" class="comment-card">
          <view class="comment-header">
            <text class="order-no">订单号：{{ item.ordersNo }}</text>
            <text class="date">{{ item.createTime }}</text>
          </view>
          <view class="comment-content">
            <view class="rating">
              <text class="label">评分：</text>
              <uni-rate :value="Number(item.star)" :size="18" :readonly="true" :show-text="false" />
            </view>
            <view class="comment-text">
              <text class="label">评价：</text>
              <text class="content">{{ item.content }}</text>
            </view>
          </view>
          <view class="comment-footer">
            <view class="user-info">
              <text class="label">用户：</text>
              <text class="name">{{ item.nickName }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 加载更多 - 只在有数据时显示 -->
      <uni-load-more v-if="commentList.length > 0" :status="loadMoreStatus" />

      <!-- 空状态 - 只在没有数据时显示 -->
      <view v-if="commentList.length === 0" class="empty-state">
        <image src="/static/images/empty.png" mode="aspectFit" class="empty-image" />
        <text class="empty-text">暂无评价记录</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getCommentByUserOrRiderAPI } from '@/services/api'
import { useUserStore } from '@/stores/modules/user'

// 定义评价数据接口
interface CommentItem {
  id: number
  userId: number
  riderId: number
  orderId: number
  star: number
  content: string
  createTime: string
  nickName: string
  ordersNo: string
  riderNickName: string
}

// 定义API响应接口
interface ApiResponse {
  code: number
  data: {
    records: CommentItem[]
    total: number
    current: number
    size: number
  }
  message: string
}

const userStore = useUserStore()

// 评价列表数据
const commentList = ref<CommentItem[]>([])
// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
// 加载更多状态
const loadMoreStatus = ref<'more' | 'loading' | 'noMore'>('more')
// 是否正在刷新
const isRefreshing = ref(false)

// 获取评价列表
const getCommentList = async (type: 'refresh' | 'more' = 'refresh') => {
  try {
    if (type === 'more') {
      loadMoreStatus.value = 'loading'
    }

    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      riderId: userStore.user?.id,
    }

    const res = (await getCommentByUserOrRiderAPI(params)) as ApiResponse
    const { records, total } = res.data

    if (type === 'refresh') {
      commentList.value = records
    } else {
      commentList.value.push(...records)
    }

    // 判断是否还有更多数据
    loadMoreStatus.value = commentList.value.length >= total ? 'noMore' : 'more'
  } catch (error) {
    console.error('获取评价列表失败：', error)
    uni.showToast({
      title: '获取评价列表失败',
      icon: 'error',
    })
  } finally {
    if (type === 'refresh') {
      isRefreshing.value = false
    }
  }
}

// 刷新
const onRefresh = async () => {
  isRefreshing.value = true
  pageNum.value = 1
  await getCommentList('refresh')
}

// 加载更多
const loadMore = async () => {
  if (loadMoreStatus.value === 'noMore') return
  pageNum.value++
  await getCommentList('more')
}

// 页面加载时获取数据
onMounted(() => {
  getCommentList()
})
</script>

<style lang="scss">
.comment-list {
  min-height: 100vh;
  background-color: #f8f8f8;

  .scroll-view {
    height: 100vh;
  }

  .comment-cards {
    padding: 20rpx;

    .comment-card {
      background-color: #fff;
      border-radius: 12rpx;
      padding: 20rpx;
      margin-bottom: 20rpx;
      box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);

      .comment-header {
        display: flex;
        justify-content: space-between;
        margin-bottom: 16rpx;

        .order-no {
          font-size: 28rpx;
          color: #333;
        }

        .date {
          font-size: 24rpx;
          color: #999;
        }
      }

      .comment-content {
        margin-bottom: 16rpx;

        .rating {
          display: flex;
          align-items: center;
          margin-bottom: 12rpx;

          .label {
            font-size: 28rpx;
            color: #666;
            margin-right: 12rpx;
          }
        }

        .comment-text {
          .label {
            font-size: 28rpx;
            color: #666;
            margin-right: 12rpx;
          }

          .content {
            font-size: 28rpx;
            color: #333;
            line-height: 1.5;
          }
        }
      }

      .comment-footer {
        display: flex;
        justify-content: space-between;
        border-top: 2rpx solid #f5f5f5;
        padding-top: 16rpx;

        .user-info {
          display: flex;
          align-items: center;

          .label {
            font-size: 26rpx;
            color: #666;
            margin-right: 8rpx;
          }

          .name {
            font-size: 26rpx;
            color: #333;
          }
        }
      }
    }
  }

  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 120rpx 0;

    .empty-image {
      width: 240rpx;
      height: 240rpx;
      margin-bottom: 20rpx;
    }

    .empty-text {
      font-size: 28rpx;
      color: #999;
    }
  }
}
</style>
