<template>
  <view class="wallet">
    <!-- 余额卡片 -->
    <view class="balance-card">
      <view class="title">我的余额</view>
      <view class="amount">¥{{ userStore.user?.account || '0.00' }}</view>
      <view class="actions">
        <button class="action-btn recharge" @click="handleRecharge">充值</button>
        <button class="action-btn withdraw" @click="handleWithdraw">提现</button>
      </view>
    </view>

    <!-- 收支明细列表 -->
    <view class="records-section">
      <view class="section-title">收支明细</view>
      <scroll-view
        scroll-y
        class="records-list"
        @scrolltolower="loadMore"
        :refresher-enabled="true"
        :refresher-triggered="isRefreshing"
        @refresherrefresh="onRefresh"
      >
        <view class="record-item" v-for="item in recordsList" :key="item.id">
          <view class="record-info">
            <view class="record-header">
              <text class="content">{{ item.content }}</text>
              <text
                class="type-tag"
                :class="{ income: item.type === '收入', expense: item.type === '支出' }"
              >
                {{ item.type }}
              </text>
            </view>
            <text class="time">{{ item.createTime }}</text>
          </view>
          <text
            class="amount"
            :class="{ income: item.type === '收入', expense: item.type === '支出' }"
          >
            {{ item.type === '收入' ? '+' : '-' }}{{ item.money }}
          </text>
        </view>

        <!-- 加载更多 - 只在有数据时显示 -->
        <uni-load-more v-if="recordsList.length > 0" :status="loadMoreStatus" />

        <!-- 空状态 - 只在没有数据时显示 -->
        <view v-if="recordsList.length === 0" class="empty-state">
          <image src="/static/images/empty.png" mode="aspectFit" class="empty-image" />
          <text class="empty-text">暂无收支记录</text>
        </view>
      </scroll-view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/modules/user'
import { getRecordsPageAPI } from '@/services/api'
import type { ApiResponse } from '@/services'
import { onShow } from '@dcloudio/uni-app'

interface RecordItem {
  id: number
  userId: number
  money: number
  content: string
  type: string
  createTime: string
  updateTime: string
}

interface RecordsPageResult {
  records: RecordItem[]
  total: number
  current: number
  size: number
}

const userStore = useUserStore()

// 收支记录列表
const recordsList = ref<RecordItem[]>([])
// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
// 加载更多状态
const loadMoreStatus = ref<'more' | 'loading' | 'noMore'>('more')
// 是否正在刷新
const isRefreshing = ref(false)

// 获取收支记录列表
const getRecordsList = async (type: 'refresh' | 'more' = 'refresh') => {
  try {
    if (type === 'more') {
      loadMoreStatus.value = 'loading'
    }

    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      userId: userStore.user?.id,
    }

    const res = (await getRecordsPageAPI(params)) as ApiResponse<RecordsPageResult>
    const { records, total } = res.data

    if (type === 'refresh') {
      recordsList.value = records
    } else {
      recordsList.value.push(...records)
    }

    // 判断是否还有更多数据
    loadMoreStatus.value = recordsList.value.length >= total ? 'noMore' : 'more'
  } catch (error) {
    console.error('获取收支记录失败：', error)
    uni.showToast({
      title: '获取收支记录失败',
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
  await getRecordsList('refresh')
}

// 加载更多
const loadMore = async () => {
  if (loadMoreStatus.value === 'noMore') return
  pageNum.value++
  await getRecordsList('more')
}

// 处理充值
const handleRecharge = () => {
  uni.navigateTo({
    url: '/pages/wallet/recharge',
  })
}

// 处理提现
const handleWithdraw = () => {
  uni.navigateTo({
    url: '/pages/wallet/withdraw',
  })
}

// 页面加载时获取数据
onShow(() => {
  getRecordsList()
})
</script>

<style lang="scss">
.wallet {
  min-height: 100vh;
  background-color: #f8f8f8;
  padding: 20rpx;

  .balance-card {
    background: linear-gradient(135deg, $uni-color-primary, lighten($uni-color-primary, 15%));
    border-radius: 20rpx;
    padding: 40rpx;
    color: #fff;
    margin-bottom: 20rpx;

    .title {
      font-size: 28rpx;
      opacity: 0.9;
      margin-bottom: 20rpx;
    }

    .amount {
      font-size: 60rpx;
      font-weight: bold;
      margin-bottom: 40rpx;
    }

    .actions {
      display: flex;
      gap: 20rpx;

      .action-btn {
        flex: 1;
        height: 80rpx;
        line-height: 80rpx;
        text-align: center;
        border-radius: 40rpx;
        font-size: 28rpx;
        border: none;

        &.recharge {
          background-color: #fff;
          color: $uni-color-primary;
        }

        &.withdraw {
          background-color: rgba(255, 255, 255, 0.2);
          color: #fff;
        }

        &:active {
          opacity: 0.8;
        }
      }
    }
  }

  .records-section {
    background-color: #fff;
    border-radius: 20rpx;
    padding: 20rpx;

    .section-title {
      font-size: 32rpx;
      font-weight: bold;
      margin-bottom: 20rpx;
      padding-left: 20rpx;
      border-left: 6rpx solid $uni-color-primary;
    }

    .records-list {
      height: calc(100vh - 400rpx);

      .record-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 30rpx 20rpx;
        border-bottom: 2rpx solid #f5f5f5;

        .record-info {
          .record-header {
            display: flex;
            align-items: center;
            gap: 12rpx;
            margin-bottom: 8rpx;
          }

          .content {
            font-size: 28rpx;
            color: #333;
          }

          .type-tag {
            font-size: 22rpx;
            padding: 4rpx 12rpx;
            border-radius: 20rpx;

            &.income {
              color: #52c41a;
              background-color: rgba(82, 196, 26, 0.1);
            }

            &.expense {
              color: #ff4d4f;
              background-color: rgba(255, 77, 79, 0.1);
            }
          }

          .time {
            font-size: 24rpx;
            color: #999;
          }
        }

        .amount {
          font-size: 32rpx;
          font-weight: bold;
          color: #ff4d4f;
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
}
</style>
