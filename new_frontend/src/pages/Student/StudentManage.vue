<template>
  <div class="student-container">
    <!-- 顶部卡片式搜索框 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="formInline" class="demo-form-inline">
        <el-form-item label="学院" prop="college">
          <el-input 
            placeholder="请输入学院" 
            v-model="formInline.filterForm.college" 
            clearable
            @clear="findByLike"
          />
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input 
            placeholder="请输入专业" 
            v-model="formInline.filterForm.major" 
            clearable 
            @clear="findByLike"
          />
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input 
            placeholder="请输入班级" 
            v-model="formInline.filterForm.className" 
            clearable
            @clear="findByLike"
          />
        </el-form-item>
        <el-form-item label="学号" prop="studentNumber">
          <el-input 
            placeholder="请输入学号" 
            v-model="formInline.filterForm.studentNumber" 
            clearable
            @clear="findByLike"
          />
        </el-form-item>
        <el-form-item label="姓名" prop="studentName">
          <el-input 
            placeholder="请输入姓名" 
            v-model="formInline.filterForm.studentName" 
            clearable
            @clear="findByLike"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="findByLike" :loading="listLoading">查询</el-button>
          <el-button type="primary" icon="el-icon-circle-plus-outline" @click="openAddDialog">添加学生</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 主内容区卡片 -->
    <el-card shadow="never" class="table-card">
      <el-table 
        :data="list" 
        style="width: 100%" 
        border 
        stripe 
        highlight-current-row 
        v-loading="listLoading"
        :height="tableHeight"
      >
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="studentNumber" label="学号" min-width="100" show-overflow-tooltip />
        <el-table-column prop="studentName" label="姓名" min-width="80" show-overflow-tooltip />
        <el-table-column prop="gender" label="性别" width="70" align="center">
          <template #default="scope">
            {{ scope.row.gender === 1 ? '男' : scope.row.gender === 2 ? '女' : '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="account" label="账号昵称" min-width="100" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" min-width="110" show-overflow-tooltip />
        <el-table-column prop="email" label="邮箱" min-width="160" show-overflow-tooltip />
        <el-table-column prop="address" label="地址" min-width="120" show-overflow-tooltip />
        <el-table-column prop="enrollmentDate" label="入学日期" width="110" align="center">
          <template #default="scope">
            {{ formatDate(scope.row.enrollmentDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="college" label="学院" width="90" align="center" />
        <el-table-column prop="major" label="专业" width="90" align="center" />
        <el-table-column prop="className" label="班级" width="80" align="center" />
        <el-table-column prop="educationLevel" label="学历" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button type="primary" icon="el-icon-edit" size="small" @click="openEditDialog(scope.row)" plain>
                编辑
              </el-button>
              <el-button type="danger" icon="el-icon-delete" size="small" @click="deleteStudent(scope.row)" plain>
                删除
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pageNum"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        />
      </div>
    </el-card>

    <!-- 添加学生对话框 -->
    <el-dialog 
      title="添加学生信息" 
      v-model="addDialog" 
      width="550px" 
      center
      :close-on-click-modal="false"
      @close="resetAddForm"
    >
      <el-form 
        :model="addForm" 
        :rules="addRules" 
        ref="addFormRef" 
        label-width="100px" 
        class="student-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学号" prop="studentNumber">
              <el-input v-model="addForm.studentNumber" placeholder="请输入学号" maxlength="20" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="studentName">
              <el-input v-model="addForm.studentName" placeholder="请输入姓名" maxlength="20" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="账号昵称" prop="account">
              <el-input v-model="addForm.account" placeholder="请输入账号昵称" maxlength="30" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="密码" prop="password">
              <el-input 
                v-model="addForm.password" 
                type="password" 
                placeholder="请输入密码" 
                maxlength="20"
                show-password
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="addForm.gender" placeholder="请选择性别" style="width:100%">
                <el-option label="男" :value="1" />
                <el-option label="女" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="addForm.phone" placeholder="请输入手机号" maxlength="11" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="addForm.email" placeholder="请输入邮箱" maxlength="50" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学历" prop="educationLevel">
              <el-select v-model="addForm.educationLevel" placeholder="请选择学历" style="width:100%">
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
                <el-option label="专科" value="专科" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学院" prop="college">
              <el-input v-model="addForm.college" placeholder="请输入学院" maxlength="30" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业" prop="major">
              <el-input v-model="addForm.major" placeholder="请输入专业" maxlength="30" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="班级" prop="className">
              <el-input v-model="addForm.className" placeholder="请输入班级" maxlength="20" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="地址" prop="address">
              <el-input v-model="addForm.address" placeholder="请输入地址" maxlength="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item style="text-align: right; margin-top: 10px">
          <el-button type="primary" @click="submitAddForm" :loading="addLoading">立即添加</el-button>
          <el-button @click="addDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>

    <!-- 编辑学生对话框 -->
    <el-dialog 
      title="编辑学生信息" 
      v-model="updateDialog" 
      width="550px" 
      center
      :close-on-click-modal="false"
      @close="resetUpdateForm"
    >
      <el-form 
        :model="updateForm" 
        :rules="updateRules" 
        ref="updateFormRef" 
        label-width="100px" 
        class="student-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学号">
              <el-input v-model="updateForm.studentNumber" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="studentName">
              <el-input v-model="updateForm.studentName" placeholder="请输入姓名" maxlength="20" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="账号昵称" prop="account">
              <el-input v-model="updateForm.account" placeholder="请输入账号昵称" maxlength="30" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="updateForm.gender" placeholder="请选择性别" style="width:100%">
                <el-option label="男" :value="1" />
                <el-option label="女" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="updateForm.phone" placeholder="请输入手机号" maxlength="11" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="updateForm.email" placeholder="请输入邮箱" maxlength="50" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学历" prop="educationLevel">
              <el-select v-model="updateForm.educationLevel" placeholder="请选择学历" style="width:100%">
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
                <el-option label="专科" value="专科" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学院" prop="college">
              <el-input v-model="updateForm.college" placeholder="请输入学院" maxlength="30" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专业" prop="major">
              <el-input v-model="updateForm.major" placeholder="请输入专业" maxlength="30" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="班级" prop="className">
              <el-input v-model="updateForm.className" placeholder="请输入班级" maxlength="20" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="地址" prop="address">
              <el-input v-model="updateForm.address" placeholder="请输入地址" maxlength="100" type="textarea" :rows="2" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item style="text-align: right; margin-top: 10px">
          <el-button type="primary" @click="submitUpdateForm" :loading="updateLoading">立即更新</el-button>
          <el-button @click="updateDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script>
import { 
  getStuList, 
  addStudent, 
  updateStudent, 
  deleteStudent 
} from '@/api/student'
import { useAuthStore } from '@/utils/auth'

export default {
  name: 'StudentManagement',
  data() {
    // 邮箱验证规则
    const validateEmail = (rule, value, callback) => {
      if (value) {
        const reg = /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/
        if (!reg.test(value)) {
          callback(new Error('请输入正确的邮箱格式'))
        } else {
          callback()
        }
      } else {
        callback()
      }
    }
    
    // 手机号验证规则
    const validatePhone = (rule, value, callback) => {
      if (value) {
        const reg = /^1[3-9]\d{9}$/
        if (!reg.test(value)) {
          callback(new Error('请输入正确的手机号'))
        } else {
          callback()
        }
      } else {
        callback()
      }
    }

    return {
      list: [],
      listLoading: false,
      total: 0,
      pageNum: 1,
      pageSize: 10,
      tableHeight: window.innerHeight - 280,
      addDialog: false,
      updateDialog: false,
      addLoading: false,
      updateLoading: false,
      
      formInline: {
        filterForm: {
          college: '',
          major: '',
          className: '',
          studentNumber: '',
          studentName: ''
        }
      },
      
      addForm: {
        studentNumber: '',
        studentName: '',
        account: '',
        password: '',
        gender: '',
        phone: '',
        email: '',
        address: '',
        college: '',
        major: '',
        className: '',
        educationLevel: ''
      },
      
      addRules: {
        studentNumber: [
          { required: true, message: '请输入学号', trigger: 'blur' },
          { min: 4, max: 20, message: '学号长度4-20个字符', trigger: 'blur' }
        ],
        studentName: [
          { required: true, message: '请输入姓名', trigger: 'blur' },
          { min: 2, max: 10, message: '姓名长度2-10个字符', trigger: 'blur' }
        ],
        account: [
          { required: true, message: '请输入账号昵称', trigger: 'blur' },
          { min: 3, max: 30, message: '账号长度3-30个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '密码长度6-20个字符', trigger: 'blur' }
        ],
        gender: [
          { required: true, message: '请选择性别', trigger: 'change' }
        ],
        phone: [
          { validator: validatePhone, trigger: 'blur' }
        ],
        email: [
          { validator: validateEmail, trigger: 'blur' }
        ],
        college: [
          { required: true, message: '请输入学院', trigger: 'blur' }
        ],
        major: [
          { required: true, message: '请输入专业', trigger: 'blur' }
        ],
        className: [
          { required: true, message: '请输入班级', trigger: 'blur' }
        ],
        educationLevel: [
          { required: true, message: '请选择学历', trigger: 'change' }
        ]
      },
      
      updateForm: {
        id: null,
        studentNumber: '',
        studentName: '',
        account: '',
        gender: '',
        phone: '',
        email: '',
        address: '',
        college: '',
        major: '',
        className: '',
        educationLevel: ''
      },
      
      updateRules: {
        studentName: [
          { required: true, message: '请输入姓名', trigger: 'blur' },
          { min: 2, max: 10, message: '姓名长度2-10个字符', trigger: 'blur' }
        ],
        account: [
          { required: true, message: '请输入账号昵称', trigger: 'blur' },
          { min: 3, max: 30, message: '账号长度3-30个字符', trigger: 'blur' }
        ],
        gender: [
          { required: true, message: '请选择性别', trigger: 'change' }
        ],
        phone: [
          { validator: validatePhone, trigger: 'blur' }
        ],
        email: [
          { validator: validateEmail, trigger: 'blur' }
        ],
        college: [
          { required: true, message: '请输入学院', trigger: 'blur' }
        ],
        major: [
          { required: true, message: '请输入专业', trigger: 'blur' }
        ],
        className: [
          { required: true, message: '请输入班级', trigger: 'blur' }
        ],
        educationLevel: [
          { required: true, message: '请选择学历', trigger: 'change' }
        ]
      }
    }
  },
  
  created() {
    this.fetchData()
    // 监听窗口大小变化
    window.addEventListener('resize', this.handleResize)
  },
  
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize)
  },
  
  methods: {
    handleResize() {
      this.tableHeight = window.innerHeight - 280
    },
    
    fetchData() {
      this.listLoading = true
      getStuList({
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        filterForm: this.formInline.filterForm
      }).then(response => {
        this.list = response.data?.rows || []
        this.total = response.data?.total || 0
      }).catch(error => {
        this.$message.error('数据加载失败: ' + (error.response?.data?.msg || error.message || '未知错误'))
        console.error('加载学生列表失败:', error)
      }).finally(() => {
        this.listLoading = false
      })
    },
    
    handleSizeChange(pageSize) {
      this.pageSize = pageSize
      this.pageNum = 1
      this.fetchData()
    },
    
    handleCurrentChange(pageNum) {
      this.pageNum = pageNum
      this.fetchData()
    },
    
    findByLike() {
      this.pageNum = 1
      this.fetchData()
    },
    
    openAddDialog() {
      this.addDialog = true
      // 重置表单
      if (this.$refs.addFormRef) {
        this.$refs.addFormRef.resetFields()
      }
      this.addForm = {
        studentNumber: '',
        studentName: '',
        account: '',
        password: '',
        gender: '',
        phone: '',
        email: '',
        address: '',
        college: '',
        major: '',
        className: '',
        educationLevel: ''
      }
    },
    
    resetAddForm() {
      this.addForm = {
        studentNumber: '',
        studentName: '',
        account: '',
        password: '',
        gender: '',
        phone: '',
        email: '',
        address: '',
        college: '',
        major: '',
        className: '',
        educationLevel: ''
      }
      if (this.$refs.addFormRef) {
        this.$refs.addFormRef.clearValidate()
      }
    },
    
    submitAddForm() {
      this.$refs.addFormRef.validate(valid => {
        if (valid) {
          this.addLoading = true
          addStudent(this.addForm).then(() => {
            this.$message.success('添加学生成功')
            this.addDialog = false
            this.fetchData()
          }).catch(error => {
            this.$message.error('添加失败: ' + (error.response?.data?.msg || '请检查输入信息'))
          }).finally(() => {
            this.addLoading = false
          })
        } else {
          this.$message.warning('请填写完整信息')
        }
      })
    },
    
    openEditDialog(row) {
      this.updateDialog = true
      // 深拷贝避免引用问题
      this.updateForm = {
        id: row.id,
        studentNumber: row.studentNumber,
        studentName: row.studentName,
        account: row.account,
        gender: row.gender,
        phone: row.phone,
        email: row.email,
        address: row.address,
        college: row.college,
        major: row.major,
        className: row.className,
        educationLevel: row.educationLevel
      }
      this.$nextTick(() => {
        if (this.$refs.updateFormRef) {
          this.$refs.updateFormRef.clearValidate()
        }
      })
    },
    
    resetUpdateForm() {
      this.updateForm = {
        id: null,
        studentNumber: '',
        studentName: '',
        account: '',
        gender: '',
        phone: '',
        email: '',
        address: '',
        college: '',
        major: '',
        className: '',
        educationLevel: ''
      }
      if (this.$refs.updateFormRef) {
        this.$refs.updateFormRef.clearValidate()
      }
    },
    
    submitUpdateForm() {
      this.$refs.updateFormRef.validate(valid => {
        if (valid) {
          this.updateLoading = true
          // 构建提交数据（仅包含需要更新的字段）
          const submitData = {
            id: this.updateForm.id,
            studentNumber: this.updateForm.studentNumber,
            studentName: this.updateForm.studentName,
            account: this.updateForm.account,
            gender: this.updateForm.gender,
            phone: this.updateForm.phone,
            email: this.updateForm.email,
            address: this.updateForm.address,
            college: this.updateForm.college,
            major: this.updateForm.major,
            className: this.updateForm.className,
            educationLevel: this.updateForm.educationLevel
          }
          
          updateStudent(submitData).then(() => {
            this.$message.success('更新学生信息成功')
            this.updateDialog = false
            this.fetchData()
          }).catch(error => {
            this.$message.error('更新失败: ' + (error.response?.data?.msg || '请检查输入信息'))
          }).finally(() => {
            this.updateLoading = false
          })
        } else {
          this.$message.warning('请填写完整信息')
        }
      })
    },
    
    deleteStudent(row) {
      this.$confirm(`确定要删除学生 "${row.studentName}" (学号: ${row.studentNumber}) 吗?`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }).then(() => {
        deleteStudent([row.id]).then(() => {
          this.$message.success('删除成功')
          // 如果删除后当前页无数据且不是第一页，返回上一页
          if (this.list.length === 1 && this.pageNum > 1) {
            this.pageNum--
          }
          this.fetchData()
        }).catch(error => {
          this.$message.error('删除失败: ' + (error.response?.data?.msg || '操作失败'))
        })
      }).catch(() => {
        this.$message.info('已取消删除')
      })
    },
    
    getStatusText(status) {
      const statusMap = {
        1: '在读',
        2: '休学', 
        3: '毕业',
        4: '退学'
      }
      return statusMap[status] || '未知'
    },
    
    getStatusType(status) {
      const typeMap = {
        1: 'success',
        2: 'warning',
        3: 'info',
        4: 'danger'
      }
      return typeMap[status] || 'info'
    },
    
    formatDate(date) {
      if (!date) return ''
      const d = new Date(date)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    }
  }
}
</script>

<style lang="scss" scoped>
.student-container {
  padding: 20px;
  background-color: #f0f2f5;
  
  .search-card {
    margin-bottom: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    
    ::v-deep .el-card__body {
      padding: 20px;
    }
    
    .el-form-item {
      margin-bottom: 0;
    }
  }
  
  .table-card {
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    
    ::v-deep .el-card__body {
      padding: 0;
    }
    
    .el-table {
      font-size: 14px;
      
      th {
        background-color: #f8f9fa;
        font-weight: 600;
        color: #303133;
      }
      
      .el-button-group .el-button {
        padding: 6px 10px;
        font-size: 13px;
      }
    }
    
    .pagination-container {
      padding: 16px;
      text-align: right;
      border-top: 1px solid #ebeef5;
    }
  }
  
  .student-form {
    ::v-deep .el-form-item__label {
      font-weight: 500;
    }
    
    .el-input, .el-select {
      width: 100%;
    }
  }
}

// 响应式调整
@media (max-width: 768px) {
  .student-container {
    padding: 15px;
    
    .search-card {
      margin-bottom: 15px;
    }
    
    .el-dialog {
      width: 90% !important;
    }
  }
}
</style>


