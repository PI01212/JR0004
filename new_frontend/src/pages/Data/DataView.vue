<template>
  <div class="statistics-dashboard">
    <el-row :gutter="20">
      <!-- 技能分布柱状图 -->
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="chart-header">🔥 学生热门技能 Top {{ topN }}</div>
          </template>
          <div ref="skillChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 职位类型饼图 -->
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="chart-header">📊 招聘职位类型分布</div>
          </template>
          <div ref="jobTypeChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const skillChartRef = ref(null)
const jobTypeChartRef = ref(null)
const topN = ref(10)

let skillChart = null
let jobTypeChart = null

// 获取技能数据
const fetchSkillData = async () => {
  try {
    const res = await axios.get('/api/stats/skills/top', { params: { topN: topN.value } })
    const data = res.data.data || []
    renderSkillChart(data)
  } catch (error) {
    ElMessage.error('加载技能数据失败')
    console.error(error)
  }
}

// 获取职位类型数据
const fetchJobTypeData = async () => {
  try {
    const res = await axios.get('/api/stats/jobs/type')
    const data = res.data.data || []
    renderJobTypeChart(data)
  } catch (error) {
    ElMessage.error('加载职位数据失败')
    console.error(error)
  }
}

// 渲染技能柱状图
const renderSkillChart = (data) => {
  if (!skillChart) {
    skillChart = echarts.init(skillChartRef.value)
  }
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', name: '人数' },
    yAxis: {
      type: 'category',
      data: data.map(item => item.name),
      axisLabel: { rotate: 30 }
    },
    series: [{
      name: '人数',
      type: 'bar',
      data: data.map(item => item.value),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#83bff6' },
          { offset: 0.5, color: '#188df0' },
          { offset: 1, color: '#188df0' }
        ])
      },
      emphasis: { focus: 'series' }
    }]
  }
  skillChart.setOption(option)
}

// 渲染职位类型饼图
const renderJobTypeChart = (data) => {
  if (!jobTypeChart) {
    jobTypeChart = echarts.init(jobTypeChartRef.value)
  }
  const option = {
    tooltip: { trigger: 'item', formatter: '{a} <br/>{b}: {c} ({d}%)' },
    legend: { top: '5%', left: 'center' },
    series: [{
      name: '职位类型',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false, position: 'center' },
      emphasis: {
        label: { show: true, fontSize: '16', fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: data
    }]
  }
  jobTypeChart.setOption(option)
}

// 自适应窗口大小
const resizeCharts = () => {
  skillChart?.resize()
  jobTypeChart?.resize()
}

onMounted(async () => {
  await Promise.all([fetchSkillData(), fetchJobTypeData()])
  window.addEventListener('resize', resizeCharts)
})

// 组件卸载时移除监听
// （如果使用 Vue 3 setup，可选）
// onUnmounted(() => {
//   window.removeEventListener('resize', resizeCharts)
// })
</script>

<style scoped>
.statistics-dashboard {
  padding: 20px;
  background-color: #f5f7fa;
}
.chart-header {
  font-size: 16px;
  font-weight: bold;
  color: #1890ff;
}
.chart-container {
  width: 100%;
  height: 400px;
}
</style>