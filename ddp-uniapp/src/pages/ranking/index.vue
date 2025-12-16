<template>
  <view class="ranking-container">
    <!-- 页面标题 -->
    <view class="header">
      <text class="title">骑手排行榜</text>
      <text class="subtitle">根据完成订单数量排名</text>
    </view>

    <!-- 前三名特殊布局 -->
    <view class="top-three" v-if="rankingList.length >= 3">
      <!-- 第二名 -->
      <view class="rank-item rank-second">
        <view class="rank-number">2</view>
        <view class="avatar-container">
          <image 
            :src="getImageUrl(rankingList[1].avatar)" 
            class="avatar"
            mode="aspectFill"
          />
        </view>
        <view class="user-info">
          <text class="nickname">{{ rankingList[1].nickName }}</text>
          <text class="order-count">{{ rankingList[1].orderCount }}单</text>
        </view>
      </view>

      <!-- 第一名 -->
      <view class="rank-item rank-first">
        <view class="crown">👑</view>
        <view class="rank-number">1</view>
        <view class="avatar-container">
          <image 
            :src="getImageUrl(rankingList[0].avatar)" 
            class="avatar"
            mode="aspectFill"
          />
        </view>
        <view class="user-info">
          <text class="nickname">{{ rankingList[0].nickName }}</text>
          <text class="order-count">{{ rankingList[0].orderCount }}单</text>
        </view>
      </view>

      <!-- 第三名 -->
      <view class="rank-item rank-third">
        <view class="rank-number">3</view>
        <view class="avatar-container">
          <image 
            :src="getImageUrl(rankingList[2].avatar)" 
            class="avatar"
            mode="aspectFill"
          />
        </view>
        <view class="user-info">
          <text class="nickname">{{ rankingList[2].nickName }}</text>
          <text class="order-count">{{ rankingList[2].orderCount }}单</text>
        </view>
      </view>
    </view>

    <!-- 第四名及以后的排名 -->
    <view class="other-ranks" v-if="rankingList.length > 3">
      <view 
        class="rank-row" 
        v-for="(item, index) in rankingList.slice(3)" 
        :key="item.id"
      >
        <view class="rank-number-circle">{{ index + 4 }}</view>
        <image 
          :src="getImageUrl(item.avatar)" 
          class="avatar-small"
          mode="aspectFill"
        />
        <view class="user-details">
          <text class="nickname">{{ item.nickName }}</text>
          <text class="username">@{{ item.username }}</text>
        </view>
        <view class="order-count-badge">{{ item.orderCount }}单</view>
      </view>
    </view>

    <!-- 空状态 -->
    <view class="empty-state" v-if="rankingList.length === 0 && !loading">
      <text class="empty-text">暂无排行榜数据</text>
    </view>

    <!-- 加载状态 -->
    <view class="loading-state" v-if="loading">
      <uni-load-more status="loading" />
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getRiderRankingAPI } from '@/services/api'
import { getImageUrl } from '@/utils/system'

interface RiderRanking {
  id: number
  username: string
  nickName: string
  avatar: string
  gender: number
  age: number
  orderCount: number
  ranking: number
}

interface ApiResponse<T> {
  code: number
  data: T
  msg?: string
}

const rankingList = ref<RiderRanking[]>([])
const loading = ref(false)

// 获取排行榜数据
const getRankingData = async () => {
  loading.value = true
  try {
    const res = (await getRiderRankingAPI(10)) as ApiResponse<RiderRanking[]>
    if (res.code === 200) {
      rankingList.value = res.data || []
    } else {
      uni.showToast({
        title: '获取排行榜失败',
        icon: 'error'
      })
    }
  } catch (error) {
    console.error('获取排行榜失败：', error)
    uni.showToast({
      title: '获取排行榜失败',
      icon: 'error'
    })
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getRankingData()
})
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.ranking-container {
  min-height: 100vh;
  background: linear-gradient(135deg, $uni-color-primary 0%, lighten($uni-color-primary, 10%) 100%);
  padding: 20rpx;
}

.header {
  text-align: center;
  padding: 40rpx 0;
  
  .title {
    display: block;
    font-size: 48rpx;
    font-weight: bold;
    color: $uni-text-color-inverse;
    margin-bottom: 10rpx;
  }
  
  .subtitle {
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.8);
  }
}

.top-three {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  margin-bottom: 40rpx;
  padding: 0 20rpx;
}

.rank-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin: 0 20rpx;
  position: relative;
}

.rank-first {
  .rank-number {
    width: 60rpx;
    height: 60rpx;
    background: linear-gradient(135deg, $uni-color-warning, lighten($uni-color-warning, 15%));
    color: $uni-text-color;
    border-radius: $uni-border-radius-circle;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 32rpx;
    font-weight: bold;
    margin-bottom: 20rpx;
    box-shadow: 0 8rpx 20rpx rgba($uni-color-warning, 0.4);
  }
  
  .crown {
    position: absolute;
    top: -30rpx;
    font-size: 40rpx;
  }
  
  .avatar-container {
    width: 120rpx;
    height: 120rpx;
    margin-bottom: 20rpx;
    
    .avatar {
      width: 100%;
      height: 100%;
      border-radius: $uni-border-radius-circle;
      border: 6rpx solid $uni-color-warning;
      box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.2);
    }
  }
  
  .user-info {
    text-align: center;
    
    .nickname {
      display: block;
      font-size: 32rpx;
      font-weight: bold;
      color: $uni-text-color-inverse;
      margin-bottom: 8rpx;
    }
    
    .order-count {
      font-size: 24rpx;
      color: red;
      font-weight: bold;
    }
  }
}

.rank-second, .rank-third {
  .rank-number {
    width: 50rpx;
    height: 50rpx;
    background: linear-gradient(135deg, $uni-color-success, lighten($uni-color-success, 10%));
    color: $uni-text-color-inverse;
    border-radius: $uni-border-radius-circle;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28rpx;
    font-weight: bold;
    margin-bottom: 20rpx;
    box-shadow: 0 6rpx 15rpx rgba($uni-color-success, 0.4);
  }
  
  .avatar-container {
    width: 100rpx;
    height: 100rpx;
    margin-bottom: 20rpx;
    
    .avatar {
      width: 100%;
      height: 100%;
      border-radius: $uni-border-radius-circle;
      border: 4rpx solid $uni-color-success;
      box-shadow: 0 6rpx 15rpx rgba(0, 0, 0, 0.15);
    }
  }
  
  .user-info {
    text-align: center;
    
    .nickname {
      display: block;
      font-size: 28rpx;
      font-weight: bold;
      color: $uni-text-color-inverse;
      margin-bottom: 8rpx;
    }
    
    .order-count {
      font-size: 22rpx;
      color: rgba(255, 255, 255, 0.8);
    }
  }
}

.rank-third .rank-number {
  background: linear-gradient(135deg, darken($uni-color-success, 15%), $uni-color-success);
}

.other-ranks {
  background: $uni-bg-color;
  border-radius: $uni-border-radius-lg;
  padding: 20rpx;
  margin: 0 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.rank-row {
  display: flex;
  align-items: center;
  padding: 20rpx;
  border-bottom: 1rpx solid $uni-border-color;
  transition: background-color 0.3s ease;
  
  &:last-child {
    border-bottom: none;
  }
  
  &:hover {
    background-color: $uni-bg-color-hover;
  }
}

.rank-number-circle {
  width: 60rpx;
  height: 60rpx;
  background: linear-gradient(135deg, $uni-color-primary, darken($uni-color-primary, 10%));
  color: $uni-text-color-inverse;
  border-radius: $uni-border-radius-circle;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: bold;
  margin-right: 20rpx;
}

.avatar-small {
  width: 80rpx;
  height: 80rpx;
  border-radius: $uni-border-radius-circle;
  margin-right: 20rpx;
  border: 2rpx solid $uni-border-color;
}

.user-details {
  flex: 1;
  
  .nickname {
    display: block;
    font-size: 32rpx;
    font-weight: bold;
    color: $uni-text-color;
    margin-bottom: 8rpx;
  }
  
  .username {
    font-size: 24rpx;
    color: $uni-text-color-grey;
  }
}

.order-count-badge {
  background: linear-gradient(135deg, $uni-color-primary, darken($uni-color-primary, 10%));
  color: $uni-text-color-inverse;
  padding: 10rpx 20rpx;
  border-radius: 30rpx;
  font-size: 24rpx;
  font-weight: bold;
}

.empty-state {
  text-align: center;
  padding: 100rpx 0;
  
  .empty-text {
    font-size: 32rpx;
    color: rgba(255, 255, 255, 0.8);
  }
}

.loading-state {
  padding: 40rpx 0;
  text-align: center;
}
</style>