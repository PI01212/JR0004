<template>
  <div class="recommend-page">
    <el-card class="filter-card">
      <el-form :model="form" label-width="80px" inline>
        <el-form-item label="选择学生：">
          <el-select
            v-model="form.studentId"
            placeholder="请选择学生"
            style="width: 240px"
            clearable
            filterable
          >
            <el-option
              v-for="stu in studentList"
              :key="stu.id"
              :label="`${stu.studentNumber} - ${stu.studentName}`"
              :value="stu.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="handleRecommend"
            :loading="loading"
            :disabled="!form.studentId"
          >
            推荐企业
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="result-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>推荐企业列表</span>
          <el-tag v-if="companyList.length > 0" type="success" size="small">
            共 {{ companyList.length }} 家
          </el-tag>
          <el-tag v-else type="info" size="small">暂无匹配企业</el-tag>
        </div>
      </template>

      <el-empty v-if="companyList.length === 0" description="未找到匹配的企业" />

      <el-timeline v-else>
        <el-timeline-item
          v-for="(company, index) in companyList"
          :key="company.id"
          :timestamp="`第 ${index + 1} 名`"
          placement="top"
        >
          <el-card>
            <h4>{{ company.name }}</h4>
            <p><strong>地址：</strong>{{ company.address || '暂无' }}</p>
            <p><strong>电话：</strong>{{ company.phone || '暂无' }}</p>
            <p><strong>官网：</strong>
              <a v-if="company.website" :href="company.website" target="_blank" rel="noopener noreferrer">
                {{ company.website }}
              </a>
              <span v-else>暂无</span>
            </p>
            <p><strong>简介：</strong>{{ company.description || '暂无企业简介' }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
// 引入你的 API 方法
import { getSimpleStudentList } from '@/api/student' // 请根据实际路径调整

// 假设你也有推荐企业的 API（需自行创建）
// 如果还没有，请先在 api/job.js 中定义
import { recommendCompaniesByStudentId } from '@/api/job'

const form = ref({
  studentId: null
})
const studentList = ref([])
const companyList = ref([])
const loading = ref(false)

// 获取学生列表
const fetchStudents = async () => {
  try {
    const res = await getSimpleStudentList()
    // 假设你的返回结构是 { data: [...] }
    studentList.value = res.data || []
  } catch (error) {
    ElMessage.error('获取学生列表失败')
    console.error('获取学生列表失败:', error)
  }
}

// 推荐企业
const handleRecommend = async () => {
  if (!form.value.studentId) {
    ElMessage.warning('请选择一位学生')
    return
  }

  loading.value = true
  companyList.value = []
  try {
    const res = await recommendCompaniesByStudentId(form.value.studentId)
    // 假设返回结构为 { data: [...] }
    companyList.value = res.data || []
    ElMessage.success(`成功推荐 ${companyList.value.length} 家企业`)
  } catch (error) {
    ElMessage.error('推荐失败，请稍后重试')
    console.error('推荐企业失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchStudents()
})
</script>

<style scoped>
.recommend-page {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}
.filter-card {
  border-radius: 8px;
}
.result-card {
  border-radius: 8px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.el-timeline {
  padding-left: 4px;
}
.el-timeline-item__node--normal {
  background-color: #409eff;
}
</style>