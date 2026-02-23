<template>
  <div class="report-generator">
    <div class="header">
      <h1>AI技能分析报告生成</h1>
      <p>填写学生信息，生成个性化的技能分析报告</p>
    </div>

    <div class="form-container">
      <el-form :model="formData" :rules="rules" ref="reportForm" label-width="150px">
        <!-- 学生选择 -->
        <el-form-item label="选择学生" prop="studentId">
          <el-select
            v-model="formData.studentId"
            placeholder="请选择学生"
            filterable
            clearable
            @change="handleStudentChange"
            style="width: 100%"
            :disabled="loading"
          >
            <el-option
              v-for="student in studentOptions"
              :key="student.id"
              :label="student.label"
              :value="student.id"
            >
              <div class="student-option">
                <span class="student-name">{{ student.name }}</span>
                <span class="student-info">
                  {{ student.educationLevel }} | {{ student.skillsCount }}项技能
                </span>
              </div>
            </el-option>
          </el-select>
          <div v-if="selectedStudent" class="student-details">
            <el-tag type="info" size="small">{{ selectedStudent.educationLevel }}</el-tag>
            <el-tag 
              v-for="cert in selectedStudent.certificates" 
              :key="cert" 
              type="success" 
              size="small"
              class="cert-tag"
            >
              {{ cert }}
            </el-tag>
          </div>
        </el-form-item>

        <!-- 教育水平 -->
        <el-form-item label="教育水平">
          <el-select v-model="formData.educationLevel" placeholder="请选择教育水平" :disabled="loading">
            <el-option label="高中" value="高中"></el-option>
            <el-option label="大专" value="大专"></el-option>
            <el-option label="本科" value="本科"></el-option>
            <el-option label="硕士" value="硕士"></el-option>
            <el-option label="博士" value="博士"></el-option>
          </el-select>
        </el-form-item>

        <!-- 技能列表 -->
        <el-form-item label="技能">
          <div class="skills-section">
            <div class="existing-skills" v-if="selectedStudent && selectedStudent.skills.length > 0">
              <div class="section-title">已有技能：</div>
              <el-tag
                v-for="(skill, index) in selectedStudent.skills"
                :key="'existing-' + index"
                type="info"
                class="skill-tag"
                @click="addExistingSkill(skill)"
                :disabled="loading"
              >
                {{ skill.name }} ({{ skill.level }})
                <el-icon class="add-icon"><Plus /></el-icon>
              </el-tag>
            </div>
            <div class="custom-skills">
              <div class="section-title">自定义技能：</div>
              <el-tag
                v-for="(skill, index) in formData.skills"
                :key="index"
                closable
                @close="removeSkill(index)"
                class="skill-tag custom"
                :disabled="loading"
              >
                {{ skill }}
              </el-tag>
              <el-input
                v-if="skillInputVisible"
                v-model="skillInputValue"
                ref="skillInput"
                size="small"
                @keyup.enter="addSkill"
                @blur="addSkill"
                class="input-new-tag"
                placeholder="输入技能名称"
                :disabled="loading"
              ></el-input>
              <el-button v-else size="small" @click="showSkillInput" :disabled="loading">
                + 添加技能
              </el-button>
            </div>
          </div>
        </el-form-item>

        <!-- 证书列表 -->
        <el-form-item label="证书">
          <div class="certificates-section">
            <div class="existing-certs" v-if="selectedStudent && selectedStudent.certificates.length > 0">
              <div class="section-title">已有证书：</div>
              <el-tag
                v-for="(cert, index) in selectedStudent.certificates"
                :key="'existing-cert-' + index"
                type="info"
                class="cert-tag"
                @click="addExistingCertificate(cert)"
                :disabled="loading"
              >
                {{ cert }}
                <el-icon class="add-icon"><Plus /></el-icon>
              </el-tag>
            </div>
            <div class="custom-certs">
              <div class="section-title">自定义证书：</div>
              <el-tag
                v-for="(cert, index) in formData.certificates"
                :key="index"
                closable
                @close="removeCertificate(index)"
                class="cert-tag custom"
                :disabled="loading"
              >
                {{ cert }}
              </el-tag>
              <el-input
                v-if="certInputVisible"
                v-model="certInputValue"
                ref="certInput"
                size="small"
                @keyup.enter="addCertificate"
                @blur="addCertificate"
                class="input-new-tag"
                placeholder="输入证书名称"
                :disabled="loading"
              ></el-input>
              <el-button v-else size="small" @click="showCertInput" :disabled="loading">
                + 添加证书
              </el-button>
            </div>
          </div>
        </el-form-item>


        <!-- 操作按钮 -->
        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="loading" :disabled="!formData.studentId">
            {{ loading ? '生成中...' : '生成报告' }}
          </el-button>
          <el-button @click="resetForm" :disabled="loading">重置</el-button>
          <el-button @click="fillSampleData" :disabled="loading">填充示例数据</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 结果展示 -->
    <div v-if="reportResult" class="result-container">
      <h2>报告生成结果</h2>
      <div class="result-content">
        <el-alert
          v-if="reportResult.success"
          title="报告生成成功！"
          type="success"
          :closable="false"
          show-icon
          class="result-alert"
        />
        <el-alert
          v-else
          :title="`报告生成失败：${reportResult.msg || '未知错误'}`"
          type="error"
          :closable="false"
          show-icon
          class="result-alert"
        />
        
        <div class="result-details">
          <h3>报告详情：</h3>
          <div class="detail-item">
            <span class="label">报告ID：</span>
            <span class="value">{{ reportResult.data?.reportId || 'N/A' }}</span>
          </div>
          <div class="detail-item">
            <span class="label">生成时间：</span>
            <span class="value">{{ formatDate(reportResult.data?.generatedAt) }}</span>
          </div>
          <div class="detail-item" v-if="reportResult.data?.reportURL">
            <span class="label">报告链接：</span>
            <el-button type="text" @click="downloadReport(reportResult.data.reportURL)" class="download-btn">
              下载报告
            </el-button>
          </div>
        </div>

        <div class="raw-data" v-if="showRawData">
          <h3>原始数据：</h3>
          <pre>{{ JSON.stringify(reportResult, null, 2) }}</pre>
        </div>
        
        <div class="result-actions">
          <el-button type="text" @click="showRawData = !showRawData">
            {{ showRawData ? '隐藏原始数据' : '显示原始数据' }}
          </el-button>
          <el-button type="primary" @click="generateNewReport" v-if="reportResult.success">
            生成新报告
          </el-button>
        </div>
      </div>
    </div>

    <!-- 生成进度提示 -->
    <el-dialog
      v-model="progressDialogVisible"
      title="报告生成中"
      width="400px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
    >
      <div class="progress-content">
        <el-progress
          :percentage="progressPercentage"
          :status="progressStatus"
          :indeterminate="progressPercentage === 0"
        />
        <p class="progress-text">{{ progressText }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import { getReportInfo } from '@/api/skills'
import { generateReport } from '@/api/aireport'

export default {
  name: 'ReportGenerator',
  components: {
    Plus,
    Delete
  },
  data() {
    return {
      formData: {
        studentId: null,
        educationLevel: '',
        skills: [],
        certificates: [],
        reportType: '技能分析报告',
        analysisFocus: '技能分析',
        additionalInfo: {}
      },
      rules: {
        studentId: [
          { required: true, message: '请选择学生', trigger: 'change' }
        ]
      },
      // 学生数据
      studentOptions: [],
      selectedStudent: null,
      // 输入控制
      skillInputVisible: false,
      skillInputValue: '',
      certInputVisible: false,
      certInputValue: '',
      newInfoKey: '',
      loading: false,
      reportResult: null,
      showRawData: false,
      // 进度提示
      progressDialogVisible: false,
      progressPercentage: 0,
      progressText: '正在生成报告，请稍候...'
    }
  },
  computed: {
    progressStatus() {
      return this.progressPercentage === 100 ? 'success' : undefined
    }
  },
  mounted() {
    this.loadStudentOptions()
  },
  methods: {
    // 加载学生选项
    async loadStudentOptions() {
      try {
        const response = await getReportInfo()
        if (response.code === 200) {
          this.processStudentData(response.data)
          ElMessage.success('学生数据加载成功')
        } else {
          ElMessage.error('加载学生数据失败')
        }
      } catch (error) {
        console.error('加载学生信息失败:', error)
        ElMessage.error('加载学生信息失败')
      }
    },
    
    // 处理学生数据
    processStudentData(data) {
      const studentMap = new Map()
      
      data.forEach(item => {
        if (!studentMap.has(item.studentId)) {
          studentMap.set(item.studentId, {
            id: item.studentId,
            name: item.studentName,
            educationLevel: item.educationLevel,
            skills: [],
            certificates: new Set()
          })
        }
        
        const student = studentMap.get(item.studentId)
        
        // 添加技能
        if (item.skillName) {
          student.skills.push({
            name: item.skillName,
            level: item.proficiencyLevel
          })
        }
        
        // 添加证书
        if (item.certificate) {
          student.certificates.add(item.certificate)
        }
      })
      
      // 转换为选项格式
      this.studentOptions = Array.from(studentMap.values()).map(student => ({
        id: student.id,
        name: student.name,
        label: `${student.name} (${student.educationLevel})`,
        educationLevel: student.educationLevel,
        skills: student.skills,
        certificates: Array.from(student.certificates),
        skillsCount: student.skills.length
      }))
    },
    
    // 学生选择变化
    handleStudentChange(studentId) {
      if (studentId) {
        const student = this.studentOptions.find(s => s.id === studentId)
        this.selectedStudent = student
        // 自动填充教育水平
        this.formData.educationLevel = student.educationLevel
      } else {
        this.selectedStudent = null
        this.formData.educationLevel = ''
      }
    },
    
    // 添加已有技能
    addExistingSkill(skill) {
      if (!this.formData.skills.includes(skill.name)) {
        this.formData.skills.push(skill.name)
        ElMessage.success(`已添加技能: ${skill.name}`)
      } else {
        ElMessage.warning(`技能 ${skill.name} 已存在`)
      }
    },
    
    // 添加已有证书
    addExistingCertificate(cert) {
      if (!this.formData.certificates.includes(cert)) {
        this.formData.certificates.push(cert)
        ElMessage.success(`已添加证书: ${cert}`)
      } else {
        ElMessage.warning(`证书 ${cert} 已存在`)
      }
    },
    
    // 技能相关方法
    showSkillInput() {
      this.skillInputVisible = true
      this.$nextTick(() => {
        this.$refs.skillInput.focus()
      })
    },
    addSkill() {
      if (this.skillInputValue && !this.formData.skills.includes(this.skillInputValue)) {
        this.formData.skills.push(this.skillInputValue)
        this.skillInputValue = ''
      }
      this.skillInputVisible = false
    },
    removeSkill(index) {
      this.formData.skills.splice(index, 1)
    },
    
    // 证书相关方法
    showCertInput() {
      this.certInputVisible = true
      this.$nextTick(() => {
        this.$refs.certInput.focus()
      })
    },
    addCertificate() {
      if (this.certInputValue && !this.formData.certificates.includes(this.certInputValue)) {
        this.formData.certificates.push(this.certInputValue)
        this.certInputValue = ''
      }
      this.certInputVisible = false
    },
    removeCertificate(index) {
      this.formData.certificates.splice(index, 1)
    },
    
    // 附加信息相关方法
    addAdditionalInfo() {
      if (this.newInfoKey && !this.formData.additionalInfo[this.newInfoKey]) {
        this.$set(this.formData.additionalInfo, this.newInfoKey, '')
        this.newInfoKey = ''
      }
    },
    removeAdditionalInfo(key) {
      this.$delete(this.formData.additionalInfo, key)
    },
    getAdditionalInfoLabel(key) {
      const labels = {
        careerGoal: '职业目标',
        majorBackground: '专业背景',
        workExperience: '工作经历',
        projectExperience: '项目经验',
        selfEvaluation: '自我评价'
      }
      return labels[key] || key
    },
    getAdditionalInfoPlaceholder(key) {
      const placeholders = {
        careerGoal: '例如：成为全栈开发工程师',
        majorBackground: '例如：计算机科学与技术专业',
        workExperience: '例如：2年前端开发经验',
        projectExperience: '例如：参与过电商平台开发',
        selfEvaluation: '例如：学习能力强，善于团队协作'
      }
      return placeholders[key] || '请输入相关信息'
    },
    
// 表单提交
async submitForm() {
  this.$refs.reportForm.validate(async (valid) => {
    if (valid) {
      try {
        this.loading = true
        this.progressDialogVisible = true
        this.progressPercentage = 0
        
        // 模拟进度更新
        const progressInterval = setInterval(() => {
          if (this.progressPercentage < 90) {
            this.progressPercentage += 10
          }
        }, 500)
        
        // 准备提交数据，确保格式与后端一致
        const submitData = {
          studentId: this.formData.studentId,
          educationLevel: this.formData.educationLevel,
          skills: this.formData.skills,
          certificates: this.formData.certificates,
          reportType: this.formData.reportType,
          analysisFocus: this.formData.analysisFocus,
          additionalInfo: this.formData.additionalInfo
        }
        
        console.log('提交的数据:', submitData) // 调试用
        
        // 调用API
        const response = await generateReport(submitData)
        console.log('API响应:', response) // 调试用
        
        clearInterval(progressInterval)
        this.progressPercentage = 100
        this.progressText = '报告生成完成！'
        
        setTimeout(() => {
          this.progressDialogVisible = false
          
          // 处理后端响应 - 根据实际响应结构调整
          if (response.code === 200) {
            this.reportResult = {
              success: true,
              data: {
                reportId: response.data, // 如果后端直接返回URL字符串
                reportURL: response.data, // 或者根据实际结构调整
                generatedAt: new Date().toISOString()
              }
            }
            ElMessage.success('报告生成成功！')
          } else {
            this.reportResult = {
              success: false,
              msg: response.msg || '生成报告失败'
            }
            ElMessage.error(`报告生成失败：${response.msg}`)
          }
        }, 1000)
        
      } catch (error) {
        console.error('生成报告失败:', error)
        this.progressDialogVisible = false
        this.reportResult = {
          success: false,
          msg: error.message || '网络请求失败'
        }
        ElMessage.error('报告生成失败，请重试')
      } finally {
        this.loading = false
        this.progressPercentage = 0
      }
    } else {
      ElMessage.error('请检查表单填写是否正确')
      return false
    }
  })
},
    
    // 下载报告
    downloadReport(url) {
      if (url) {
        window.open(url, '_blank')
      } else {
        ElMessage.warning('报告链接不存在')
      }
    },
    
    // 生成新报告
    generateNewReport() {
      this.reportResult = null
      this.showRawData = false
      this.resetForm()
    },
    
    resetForm() {
      this.$refs.reportForm.resetFields()
      this.formData.skills = []
      this.formData.certificates = []
      this.formData.additionalInfo = {}
      this.formData.reportType = '技能分析报告'
      this.formData.analysisFocus = '技能分析'
      this.selectedStudent = null
      this.reportResult = null
      this.showRawData = false
    },
    
    fillSampleData() {
      // 如果有学生数据，选择第一个学生
      if (this.studentOptions.length > 0) {
        const sampleStudent = this.studentOptions[0]
        this.formData.studentId = sampleStudent.id
        this.selectedStudent = sampleStudent
        this.formData.educationLevel = sampleStudent.educationLevel
        
        // 添加一些示例技能和证书
        if (sampleStudent.skills.length > 0) {
          this.formData.skills = [sampleStudent.skills[0].name]
        }
        if (sampleStudent.certificates.length > 0) {
          this.formData.certificates = [sampleStudent.certificates[0]]
        }
      } else {
        // 如果没有学生数据，使用默认示例
        this.formData.studentId = 1
        this.formData.educationLevel = '本科'
        this.formData.skills = ['Java', 'Spring Boot']
        this.formData.certificates = ['Java高级工程师']
      }
      
      // 添加示例附加信息
      this.formData.additionalInfo = {
        careerGoal: '成为全栈开发工程师',
        majorBackground: '计算机科学与技术'
      }
      
      ElMessage.info('示例数据已填充')
    },
    
    // 格式化日期
    formatDate(dateString) {
      if (!dateString) return 'N/A'
      try {
        const date = new Date(dateString)
        return date.toLocaleString('zh-CN')
      } catch {
        return dateString
      }
    }
  }
}
</script>

<style scoped>
.report-generator {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.header {
  text-align: center;
  margin-bottom: 30px;
}

.header h1 {
  color: #303133;
  margin-bottom: 10px;
}

.header p {
  color: #606266;
}

.form-container {
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.student-option {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.student-name {
  font-weight: bold;
  color: #303133;
}

.student-info {
  font-size: 12px;
  color: #909399;
}

.student-details {
  margin-top: 8px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.skills-section,
.certificates-section {
  width: 100%;
}

.section-title {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
  font-weight: 500;
}

.existing-skills,
.existing-certs {
  margin-bottom: 16px;
}

.skill-tag,
.cert-tag {
  margin-right: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.skill-tag:hover,
.cert-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.skill-tag.custom,
.cert-tag.custom {
  cursor: default;
}

.skill-tag.custom:hover,
.cert-tag.custom:hover {
  transform: none;
  box-shadow: none;
}

.add-icon {
  margin-left: 4px;
  font-size: 12px;
}

.input-new-tag {
  width: 120px;
}

.additional-info {
  width: 100%;
}

.info-item {
  margin-bottom: 15px;
}

.info-input {
  margin-bottom: 10px;
}

.add-info-controls {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

.info-select {
  flex: 1;
}

.result-container {
  margin-top: 30px;
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.result-content {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 4px;
}

.result-alert {
  margin-bottom: 20px;
}

.result-details {
  margin-bottom: 20px;
}

.detail-item {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
}

.detail-item .label {
  font-weight: bold;
  min-width: 80px;
  color: #606266;
}

.detail-item .value {
  color: #303133;
}

.download-btn {
  padding: 0;
  height: auto;
}

.raw-data {
  margin-top: 20px;
  padding: 15px;
  background: #fff;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}

.raw-data h3 {
  margin-top: 0;
  color: #303133;
}

.raw-data pre {
  margin: 0;
  font-family: 'Consolas', monospace;
  font-size: 12px;
  line-height: 1.4;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.result-actions {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.progress-content {
  text-align: center;
}

.progress-text {
  margin-top: 10px;
  color: #606266;
  font-size: 14px;
}
</style>