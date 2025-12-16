<template>
  <view class="about-container">
    <!-- Logo部分 -->
    <view class="logo-section">
      <image class="logo" src="/static/images/logo.png" mode="aspectFit" />
      <text class="app-name">叮当跑</text>
      <text class="version">Version 1.0.0</text>
    </view>

    <!-- 项目介绍 -->
    <view class="info-section">
      <view class="section-title">项目介绍</view>
      <view class="content-text">
        叮当跑是一个专注于校园配送服务的小程序平台。我们致力于为校园师生提供快捷、安全、便利的配送服务，让校园生活更加便捷。
      </view>
    </view>

    <!-- 主要功能 -->
    <view class="info-section">
      <view class="section-title">主要功能</view>
      <view class="feature-list">
        <view class="feature-item">
          <text class="feature-dot">•</text>
          <text>快速下单：简单几步，轻松发布配送需求</text>
        </view>
        <view class="feature-item">
          <text class="feature-dot">•</text>
          <text>实时追踪：随时查看订单状态和配送进度</text>
        </view>
        <view class="feature-item">
          <text class="feature-dot">•</text>
          <text>安全保障：严格的骑手审核和订单保障机制</text>
        </view>
        <view class="feature-item">
          <text class="feature-dot">•</text>
          <text>评价反馈：完善的评价体系，提供更好服务</text>
        </view>
      </view>
    </view>

    <!-- 联系我们 -->
    <view class="info-section">
      <view class="section-title">联系我们</view>
      <view class="contact-list">
        <view class="contact-item">
          <text class="label">客服电话：</text>
          <text class="value">400-XXX-XXXX</text>
        </view>
        <view class="contact-item">
          <text class="label">服务时间：</text>
          <text class="value">周一至周日 8:00-22:00</text>
        </view>
        <view class="contact-item">
          <text class="label">商务合作：</text>
          <text class="value">business@example.com</text>
        </view>
      </view>
    </view>

    <!-- 版权信息 -->
    <view class="copyright">
      <text>Copyright © 2024 叮当跑</text>
      <text>All Rights Reserved</text>
    </view>
  </view>
</template>

<script setup lang="ts">
// 可以根据需要添加交互逻辑
</script>

<style lang="scss">
.about-container {
  min-height: 100vh;
  padding: 30rpx;
  background-color: #f8f8f8;
}

.logo-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 0;

  .logo {
    width: 160rpx;
    height: 160rpx;
    margin-bottom: 20rpx;
  }

  .app-name {
    font-size: 36rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 10rpx;
  }

  .version {
    font-size: 24rpx;
    color: #999;
  }
}

.info-section {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);

  .section-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 20rpx;
    position: relative;
    padding-left: 20rpx;

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 6rpx;
      height: 28rpx;
      background-color: $uni-color-primary;
      border-radius: 3rpx;
    }
  }

  .content-text {
    font-size: 28rpx;
    color: #666;
    line-height: 1.6;
  }
}

.feature-list {
  .feature-item {
    display: flex;
    align-items: flex-start;
    margin-bottom: 16rpx;
    font-size: 28rpx;
    color: #666;

    .feature-dot {
      color: $uni-color-primary;
      margin-right: 10rpx;
      font-size: 32rpx;
      line-height: 1;
    }
  }
}

.contact-list {
  .contact-item {
    display: flex;
    margin-bottom: 16rpx;
    font-size: 28rpx;

    .label {
      color: #666;
      min-width: 140rpx;
    }

    .value {
      color: #333;
    }
  }
}

.copyright {
  text-align: center;
  padding: 40rpx 0;
  font-size: 24rpx;
  color: #999;

  text {
    display: block;
    line-height: 1.6;
  }
}
</style>
