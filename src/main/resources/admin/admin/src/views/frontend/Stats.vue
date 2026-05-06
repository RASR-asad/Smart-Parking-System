<template>
  <div class="frontend-stats">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <div class="back-button" @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回</span>
      </div>
      <h1>数据统计</h1>
      <div class="placeholder"></div>
    </div>

    <!-- 数据概览 -->
    <div class="stats-overview">
      <div class="stat-card">
        <div class="stat-icon parking">
          <el-icon><Location /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalSpaces }}</div>
          <div class="stat-label">总车位数</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon vehicle">
          <el-icon><Van /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.currentParking }}</div>
          <div class="stat-label">当前停车数</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon user">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.todayBookings }}</div>
          <div class="stat-label">今日预约</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon income">
          <el-icon><Money /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.todayIncome }}元</div>
          <div class="stat-label">今日收入</div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-container">
      <div class="chart-card">
        <div class="chart-header">
          <h3>车位使用情况</h3>
        </div>
        <div ref="pieChart" class="chart-body"></div>
      </div>

      <div class="chart-card">
        <div class="chart-header">
          <h3>预约趋势</h3>
        </div>
        <div ref="lineChart" class="chart-body"></div>
      </div>

      <div class="chart-card full-width">
        <div class="chart-header">
          <h3>停车场空车位数量</h3>
        </div>
        <div ref="parkingSpacesChart" class="chart-body"></div>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-overlay">
      <div class="loading-spinner">加载中...</div>
    </div>
  </div>
</template>

<script>
import { ArrowLeft, Location, Money, User, Van } from '@element-plus/icons-vue';
import * as echarts from 'echarts';

export default {
  components: {
    ArrowLeft,
    Location,
    Van,
    User,
    Money
  },
  data() {
    return {
      loading: false,
      stats: {
        totalSpaces: 0,
        currentParking: 0,
        todayBookings: 0,
        todayIncome: 0,
        occupancyRate: 0
      },
      pieChart: null,
      lineChart: null,
      parkingSpacesChart: null,
      debouncedResize: null,
      resizeTimeout: null
    }
  },
  mounted() {
    this.fetchData()
    // 使用防抖处理 resize 事件
    this.debouncedResize = this.debounce(this.handleResize, 200)
    window.addEventListener('resize', this.debouncedResize)
  },
  beforeUnmount() {
    // 清除所有定时器
    if (this.resizeTimeout) {
      clearTimeout(this.resizeTimeout)
    }
    // 移除事件监听器
    if (this.debouncedResize) {
      window.removeEventListener('resize', this.debouncedResize)
    }
    // 确保图表实例被正确销毁
    this.disposeCharts()
  },
  methods: {
    // 防抖函数
    debounce(func, wait) {
      return function executedFunction(...args) {
        if (this.resizeTimeout) {
          clearTimeout(this.resizeTimeout)
        }
        this.resizeTimeout = setTimeout(() => {
          func.apply(this, args)
        }, wait)
      }.bind(this)
    },
    // 销毁图表实例
    disposeCharts() {
      try {
        if (this.pieChart && this.pieChart.dispose) {
          this.pieChart.dispose()
          this.pieChart = null
        }
        if (this.lineChart && this.lineChart.dispose) {
          this.lineChart.dispose()
          this.lineChart = null
        }
        if (this.parkingSpacesChart && this.parkingSpacesChart.dispose) {
          this.parkingSpacesChart.dispose()
          this.parkingSpacesChart = null
        }
      } catch (error) {
        console.error('销毁图表实例失败:', error)
      }
    },
    goBack() {
      this.$router.back()
    },
    async fetchData() {
      this.loading = true
      try {
        const response = await this.$http({ url: 'chart/allData', method: 'get' })
        
        if (response && response.data && response.data.code === 0) {
          const data = response.data.data
          
          // 更新统计数据
          this.stats.totalSpaces = data.parkingUsage.totalSpaces
          this.stats.currentParking = data.parkingUsage.usedSpaces
          this.stats.occupancyRate = Math.round(data.parkingUsage.usageRate)
          
          // 计算今日预约和收入
          const today = new Date()
          const todayStr = today.toISOString().split('T')[0]
          
          // 计算今日预约数
          if (data.bookingTrend && data.bookingTrend.xData) {
            const todayIndex = data.bookingTrend.xData.indexOf(todayStr)
            if (todayIndex !== -1) {
              this.stats.todayBookings = data.bookingTrend.seriesData[todayIndex]
            }
          }
          
          // 计算今日收入
          if (data.incomeData && data.incomeData.xData) {
            const currentMonth = todayStr.substring(0, 7)
            const monthIndex = data.incomeData.xData.indexOf(currentMonth)
            if (monthIndex !== -1) {
              // 这里简化处理，实际应该根据具体日期计算
              this.stats.todayIncome = Math.round(data.incomeData.seriesData[monthIndex] / 30)
            }
          }
          
          // 初始化图表
          this.initCharts(data)
        } else {
          this.$message.error('获取数据失败: ' + (response.data.msg || '未知错误'))
        }
      } catch (error) {
        console.error('获取数据失败:', error)
        this.$message.error('获取数据失败，请检查网络连接')
      } finally {
        this.loading = false
      }
    },
    initCharts(data) {
      // 先销毁之前的图表实例
      this.disposeCharts()
      
      // 初始化饼图
      if (this.$refs.pieChart) {
        this.pieChart = echarts.init(this.$refs.pieChart)
        // 确保 parkingUsage 数据存在
        const parkingUsageData = data.parkingUsage || { seriesData: [] }
        // 确保 seriesData 是数组
        if (!Array.isArray(parkingUsageData.seriesData)) {
          parkingUsageData.seriesData = []
        }
        const pieOption = {
          tooltip: {
            trigger: 'item'
          },
          legend: {
            orient: 'vertical',
            left: 10,
            data: parkingUsageData.seriesData.map(item => item.name) || []
          },
          series: [
            {
              name: '车位使用情况',
              type: 'pie',
              radius: ['40%', '60%'],
              center: ['60%', '50%'],
              data: parkingUsageData.seriesData || [],
              label: {
                show: true,
                formatter: '{b}: {d}%'
              }
            }
          ]
        }
        this.pieChart.setOption(pieOption)
      }

      // 初始化折线图 - 预约趋势
      if (this.$refs.lineChart) {
        this.lineChart = echarts.init(this.$refs.lineChart)
        // 确保 bookingTrend 数据存在
        const bookingTrendData = data.bookingTrend || { xData: [], seriesData: [] }
        // 确保 seriesData 是数组
        if (!Array.isArray(bookingTrendData.seriesData)) {
          bookingTrendData.seriesData = []
        }
        // 确保 xData 是数组
        if (!Array.isArray(bookingTrendData.xData)) {
          bookingTrendData.xData = []
        }
        // 最简单的折线图配置
        const lineOption = {
          xAxis: {
            type: 'category',
            data: bookingTrendData.xData
          },
          yAxis: {
            type: 'value'
          },
          series: [{
            data: bookingTrendData.seriesData,
            type: 'line'
          }]
        }
        this.lineChart.setOption(lineOption)
      }

      
      // 初始化柱状图 - 停车场空车位数量
      if (this.$refs.parkingSpacesChart) {
        this.parkingSpacesChart = echarts.init(this.$refs.parkingSpacesChart)
        // 确保 parkingLotUsage 数据存在
        const parkingLotData = data.parkingLotUsage || { xData: [], seriesData: [] }
        // 确保 seriesData 是数组
        if (!Array.isArray(parkingLotData.seriesData)) {
          parkingLotData.seriesData = []
        }
        // 确保 xData 是数组
        if (!Array.isArray(parkingLotData.xData)) {
          parkingLotData.xData = []
        }
        const parkingSpacesOption = {
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            },
            backgroundColor: 'rgba(255, 255, 255, 0.95)',
            borderColor: '#ebeef5',
            borderWidth: 1,
            textStyle: {
              color: '#303133'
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
            data: parkingLotData.xData,
            axisLine: {
              lineStyle: {
                color: '#ebeef5'
              }
            },
            axisLabel: {
              color: '#909399',
              rotate: 45
            }
          },
          yAxis: {
            type: 'value',
            axisLine: {
              show: false
            },
            axisTick: {
              show: false
            },
            splitLine: {
              lineStyle: {
                color: '#f0f2f5'
              }
            },
            axisLabel: {
              color: '#909399'
            }
          },
          series: [
            {
              name: '空车位数量',
              type: 'bar',
              data: parkingLotData.seriesData,
              itemStyle: {
                borderRadius: [4, 4, 0, 0],
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: '#409eff' },
                  { offset: 1, color: '#79bbff' }
                ])
              },
              emphasis: {
                itemStyle: {
                  color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                    { offset: 0, color: '#66b1ff' },
                    { offset: 1, color: '#91d5ff' }
                  ])
                }
              },
              label: {
                show: true,
                position: 'top',
                color: '#303133'
              }
            }
          ]
        }
        this.parkingSpacesChart.setOption(parkingSpacesOption)
      }
    },
    useMockData() {
      const mockData = {
        parkingUsage: {
          totalSpaces: 200,
          usedSpaces: 85,
          freeSpaces: 115,
          usageRate: 42.5,
          seriesData: [
            { value: 85, name: '已使用' },
            { value: 115, name: '空闲' }
          ]
        },
        bookingTrend: {
          xData: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
          seriesData: [12, 15, 10, 18, 20, 16, 22]
        },
        parkingLotUsage: {
          xData: ['停车场A', '停车场B', '停车场C', '停车场D'],
          seriesData: [65, 45, 80, 30]
        },

      }
      
      this.stats.totalSpaces = mockData.parkingUsage.totalSpaces
      this.stats.currentParking = mockData.parkingUsage.usedSpaces
      this.stats.todayBookings = 22
      this.stats.todayIncome = 450
      
      this.initCharts(mockData)
    },
    handleResize() {
      try {
        // 检查组件是否已被销毁
        if (!this.$refs) return
        
        if (this.pieChart && this.pieChart.resize) {
          this.pieChart.resize()
        }
        if (this.lineChart && this.lineChart.resize) {
          this.lineChart.resize()
        }
        if (this.parkingSpacesChart && this.parkingSpacesChart.resize) {
          this.parkingSpacesChart.resize()
        }
      } catch (error) {
        console.error('调整图表大小失败:', error)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.frontend-stats {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: 20px;

  .top-nav {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 24px;
    background: #2196F3;
    color: white;

    .back-button {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      font-size: 16px;
    }

    h1 {
      font-size: 18px;
      font-weight: 600;
      margin: 0;
    }

    .placeholder {
      width: 60px;
    }
  }

  .stats-overview {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    padding: 20px;

    .stat-card {
      background: white;
      border-radius: 12px;
      padding: 20px;
      display: flex;
      align-items: center;
      gap: 16px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;

        .el-icon {
          font-size: 28px;
          color: white;
        }

        &.parking {
          background: linear-gradient(135deg, #409eff, #79bbff);
        }

        &.vehicle {
          background: linear-gradient(135deg, #67c23a, #95d475);
        }

        &.user {
          background: linear-gradient(135deg, #e6a23c, #eebe77);
        }

        &.income {
          background: linear-gradient(135deg, #f56c6c, #f89898);
        }
      }

      .stat-info {
        flex: 1;

        .stat-value {
          font-size: 24px;
          font-weight: 700;
          color: #303133;
          margin-bottom: 4px;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
    }
  }

  .charts-container {
    padding: 0 20px;
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;

    .chart-card {
      background: white;
      border-radius: 12px;
      padding: 20px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);

      &.full-width {
        grid-column: 1 / -1;
      }

      .chart-header {
        margin-bottom: 16px;

        h3 {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
          margin: 0;
        }
      }

      .chart-body {
        width: 100%;
        height: 300px;
      }
    }
  }

  .loading-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(255, 255, 255, 0.8);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 9999;

    .loading-spinner {
      font-size: 18px;
      color: #409eff;
      font-weight: 500;
    }
  }
}

@media (max-width: 768px) {
  .stats-overview {
    grid-template-columns: 1fr;
  }

  .charts-container {
    grid-template-columns: 1fr;

    .chart-card.full-width {
      grid-column: 1;
    }
  }
}
</style>