<script setup lang="ts">
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import CardIcon1 from "@/assets/cardIcon1.png";
import CardIcon2 from "@/assets/cardIcon2.png";
import CardIcon3 from "@/assets/cardIcon3.png";
import CardIcon4 from "@/assets/cardIcon4.png";
import http from '@/utils/http'

// 数据统计
const statistics = ref({
  userCount: 0,
  photographerCount: 0,
  orderCount: 0,
  weeklyRevenue: 0
})

// 统计卡片配置
const statisticsCards = ref([
  {
    key: 'userCount',
    title: '用户数量',
    icon: CardIcon1,
    alt: '用户',
    class: 'heritage'
  },
  {
    key: 'riderCount',
    title: '骑手数量',
    icon: CardIcon2,
    alt: '骑手',
    class: 'video'
  },
  {
    key: 'orderCount',
    title: '订单数量',
    icon: CardIcon3,
    alt: '订单',
    class: 'user'
  },
  {
    key: 'totalRevenue',
    title: '成交额',
    icon: CardIcon4,
    alt: '成交额',
    class: 'activity'
  }
])

// 图表实例
const lineChart = ref(null)
const barChart = ref(null)
const pieChart = ref(null)
const hotChart = ref(null)

// 获取统计数据
const getStatistics = async () => {
  try {
    const response = await http.get('/statistics/basicData')
    if (response.code === 200) {
      statistics.value = response.data
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// 获取折线图数据
const getLineChartData = async () => {
  try {
    const response = await http.get('/statistics/weeklyRevenue')
    if (response.code === 200) {
      initLineChart(response.data)
    }
  } catch (error) {
    console.error('获取折线图数据失败:', error)
  }
}

// 获取柱状图数据
const getBarChartData = async () => {
  try {
    const response = await http.get('/statistics/monthlyOrders')
    if (response.code == 200) {
      initBarChart(response.data)
    }
  } catch (error) {
    console.error('获取柱状图数据失败:', error)
  }
}

// 获取饼图数据
const getPieChartData = async () => {
  try {
    const response = await http.get('/statistics/orderStatusDistribution')
    if (response.code === 200) {
      initPieChart(response.data)
    }
  } catch (error) {
    console.error('获取饼图数据失败:', error)
  }
}

// 获取热门数据
const getHotServicesData = async () => {
  try {
    const response = await http.get('/statistics/popularServices')
    if (response.code === 200) {
      initHotChart(response.data || [])
    }
  } catch (error) {
    console.error('获取热门数据失败:', error)
  }
}

// 初始化折线图
const initLineChart = (data) => {
  const chart = echarts.init(lineChart.value)
  const option = {
    title: {
      text: '近一周成交金额趋势',
      left: 'center',
      textStyle: {
        fontSize: 16,
        color: '#333'
      }
    },
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        return params[0].name + '<br/>' + 
               params[0].seriesName + ': ¥' + params[0].value
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.labels
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: [
      {
        name: '成交金额',
        type: 'line',
        data: data.data,
        smooth: true,
        itemStyle: { color: '#5470c6' },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: 'rgba(84, 112, 198, 0.3)'
            }, {
              offset: 1, color: 'rgba(84, 112, 198, 0.1)'
            }]
          }
        }
      }
    ]
  }
  chart.setOption(option)
}

// 初始化柱状图
const initBarChart = (data) => {
  const chart = echarts.init(barChart.value)
  const option = {
    title: {
      text: '近12个月订单数量统计',
      left: 'center',
      textStyle: {
        fontSize: 16,
        color: '#333'
      }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: function(params) {
        return params[0].name + '<br/>' + 
               params[0].seriesName + ': ' + params[0].value + '单'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.labels,
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '{value}单'
      }
    },
    series: [
      {
        name: '订单数量',
        type: 'bar',
        data: data.data,
        barWidth: '60%',
        itemStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: '#91cc75'
            }, {
              offset: 1, color: '#5cb85c'
            }]
          }
        }
      }
    ]
  }
  chart.setOption(option)
}

// 初始化饼图
const initPieChart = (data) => {
  const chart = echarts.init(pieChart.value)
  // 整合数据
  const values = [];
  for (let i = 0; i < data.data?.length; i++) {
    values.push({
      name: data.labels[i],
      value: data.data[i]
    })
  }
  
  const option = {
    title: {
      text: data.title,
      left: 'center',
      textStyle: {
        fontSize: 16,
        color: '#333'
      }
    },
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c}个 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '订单状态',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        data: values,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        label: {
          show: false,
          position: 'center'
        },
        labelLine: {
          show: false
        }
      }
    ]
  }
  chart.setOption(option)
}

// 初始化热门数据图表
const initHotChart = (data) => {
  const chart = echarts.init(hotChart.value)
  const option = {
    title: {
      text: '热门服务排行榜',
      left: 'center',
      textStyle: {
        fontSize: 16,
        color: '#333'
      }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: function(params) {
        return params[0].name + '<br/>' + 
               '订单: ' + params[0].value + '次'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      axisLabel: {
        formatter: '{value}次'
      }
    },
    yAxis: {
      type: 'category',
      data: data.labels,
      axisLabel: {
        interval: 0,
        formatter: function(value) {
          return value.length > 8 ? value.substring(0, 8) + '...' : value
        }
      }
    },
    series: [
      {
        name: '订单量',
        type: 'bar',
        data: data.data,
        barWidth: '60%',
        itemStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 1,
            y2: 0,
            colorStops: [{
              offset: 0, color: '#fac858'
            }, {
              offset: 1, color: '#ee6666'
            }]
          }
        }
      }
    ]
  }
  chart.setOption(option)
}

// 页面挂载时获取数据
onMounted(() => {
  getStatistics()
  getLineChartData()
  getBarChartData()
  getPieChartData()
  getHotServicesData()
})
</script>

<template>
  <div class="chart-page">
    <!-- 数据统计卡片 -->
    <div class="statistics-cards">
      <div class="card" v-for="card in statisticsCards" :key="card.key">
        <div class="card-icon">
          <img :src="card.icon" :alt="card.alt" class="icon-image" />
        </div>
        <div class="card-content">
          <div class="card-title">{{ card.title }}</div>
          <div class="card-value">{{ statistics[card.key] }}</div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-container">
      <div class="chart-row">
        <div class="chart-item">
          <div ref="lineChart" class="chart"></div>
        </div>
        <div class="chart-item">
          <div ref="pieChart" class="chart"></div>
        </div>
      </div>
      
      <div class="chart-row">
        <div class="chart-item">
          <div ref="barChart" class="chart"></div>
        </div>
        <div class="chart-item">
          <div ref="hotChart" class="chart"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.chart-page {
  padding: 20px;
  background-color: #f5f5f5;
  min-height: 100vh;
}

.statistics-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 30px;
  
  .card {
    background: white;
    border-radius: 8px;
    padding: 20px;
    display: flex;
    align-items: center;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    transition: transform 0.2s;
    
    &:hover {
      transform: translateY(-2px);
    }
    
    .card-icon {
      width: 60px;
      height: 60px;
      background-color: (var(--front-primary));
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 15px;
      
      i {
        font-size: 24px;
        color: white;
      }
      
      .icon-image {
        width: 32px;
        height: 32px;
        object-fit: contain;
      }
      
      &.heritage {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
      
      &.video {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      
      &.user {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }
      
      &.activity {
        background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
      }
    }
    
    .card-content {
      flex: 1;
      
      .card-title {
        font-size: 14px;
        color: #666;
        margin-bottom: 5px;
      }
      
      .card-value {
        font-size: 28px;
        font-weight: bold;
        color: #333;
      }
    }
  }
}

.charts-container {
  .chart-row {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;
    margin-bottom: 20px;
    
    .chart-item {
      background: white;
      border-radius: 8px;
      padding: 20px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      
      .chart {
        width: 100%;
        height: 400px;
      }
    }
  }
}

@media (max-width: 1200px) {
  .statistics-cards {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .charts-container .chart-row {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .statistics-cards {
    grid-template-columns: 1fr;
  }
  
  .chart-page {
    padding: 10px;
  }
}
</style>