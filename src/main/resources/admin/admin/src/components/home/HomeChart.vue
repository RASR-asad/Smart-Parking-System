<template>
  <div class="chart-container">
    <div class="chart-header">
      <h3 class="chart-title">数据趋势分析</h3>
    </div>
    <div ref="chartRef" class="chart-content" style="width:100%;height:400px;"></div>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { onMounted, onUnmounted, ref } from 'vue'

const chartRef = ref(null)
let chartInstance = null

onMounted(() => {
  initChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (chartInstance) {
    chartInstance.dispose()
  }
})

const initChart = () => {
  if (chartRef.value) {
    chartInstance = echarts.init(chartRef.value)
    const option = {
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(255, 255, 255, 0.95)',
        borderColor: '#ebeef5',
        borderWidth: 1,
        textStyle: {
          color: '#303133'
        },
        formatter: function(params) {
          let result = params[0].name + '<br/>'
          params.forEach(item => {
            result += `<span style="display:inline-block;margin-right:5px;border-radius:10px;width:10px;height:10px;background-color:${item.color};"></span>${item.seriesName}: ${item.value}<br/>`
          })
          return result
        }
      },
      legend: {
        data: ['访问量', '用户量', '收入'],
        textStyle: {
          color: '#606266'
        },
        top: 0
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: [
          '1月', '2月', '3月', '4月', '5月', '6月',
          '7月', '8月', '9月', '10月', '11月', '12月'
        ],
        axisLine: {
          lineStyle: {
            color: '#ebeef5'
          }
        },
        axisLabel: {
          color: '#909399'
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
          name: '访问量',
          type: 'line',
          stack: '总量',
          smooth: true,
          symbol: 'circle',
          symbolSize: 8,
          lineStyle: {
            width: 3,
            color: '#409eff'
          },
          itemStyle: {
            color: '#409eff',
            borderColor: '#fff',
            borderWidth: 2
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
            ])
          },
          data: [120, 132, 101, 134, 90, 230, 210, 120, 132, 101, 134, 90]
        },
        {
          name: '用户量',
          type: 'line',
          stack: '总量',
          smooth: true,
          symbol: 'circle',
          symbolSize: 8,
          lineStyle: {
            width: 3,
            color: '#67c23a'
          },
          itemStyle: {
            color: '#67c23a',
            borderColor: '#fff',
            borderWidth: 2
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
              { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
            ])
          },
          data: [220, 182, 191, 234, 290, 330, 310, 182, 191, 234, 290, 330]
        },
        {
          name: '收入',
          type: 'line',
          stack: '总量',
          smooth: true,
          symbol: 'circle',
          symbolSize: 8,
          lineStyle: {
            width: 3,
            color: '#e6a23c'
          },
          itemStyle: {
            color: '#e6a23c',
            borderColor: '#fff',
            borderWidth: 2
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(230, 162, 60, 0.3)' },
              { offset: 1, color: 'rgba(230, 162, 60, 0.05)' }
            ])
          },
          data: [150, 232, 201, 154, 190, 330, 410, 232, 201, 154, 190, 330]
        }
      ]
    }
    chartInstance.setOption(option)
  }
}

const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}
</script>

<style lang="scss" scoped>
.chart-container {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  
  &:hover {
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
}

.chart-header {
  margin-bottom: 20px;
}

.chart-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin: 0;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.chart-content {
  position: relative;
  border-radius: 8px;
  overflow: hidden;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .chart-container {
    padding: 20px;
  }
  
  .chart-content {
    height: 350px !important;
  }
}

@media (max-width: 480px) {
  .chart-container {
    padding: 16px;
  }
  
  .chart-content {
    height: 300px !important;
  }
  
  .chart-title {
    font-size: 14px;
  }
}
</style>
