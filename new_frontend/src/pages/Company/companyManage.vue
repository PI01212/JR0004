<template>
  <div class="company-container">
    <!-- 搜索区域 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="searchForm" label-width="80px">
        <el-form-item label="企业名称">
          <el-input
            v-model="searchForm.filterForm.name"
            placeholder="请输入企业名称"
            clearable
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
          <el-button type="success" icon="Plus" @click="openAddDialog">新增企业</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" class="table-card">
      <el-table
        :data="tableData"
        border
        stripe
        v-loading="loading"
        style="width: 100%"
        height="600"
      >
        <el-table-column prop="id" label="ID" width="100" align="center" />
        <el-table-column prop="name" label="企业名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="address" label="地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column prop="email" label="邮箱" min-width="160" show-overflow-tooltip />
        <el-table-column prop="website" label="官网" min-width="160" show-overflow-tooltip>
          <template #default="scope">
            <el-link
              v-if="scope.row.website"
              :href="scope.row.website.startsWith('http') ? scope.row.website : 'http://' + scope.row.website"
              target="_blank"
              type="primary"
            >
              {{ scope.row.website }}
            </el-link>
            <span v-else>—</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="简介" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="160" align="center" />
        <el-table-column prop="updateTime" label="更新时间" width="160" align="center" />

        <!-- 职位数量（可选） -->
        <el-table-column label="招聘职位" width="100" align="center">
          <template #default="scope">
            <el-tag size="small" type="info">{{ scope.row.jobPostings?.length || 0 }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button size="small" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          @size-change="handleSizeChange"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <!-- 新增对话框 -->
    <el-dialog v-model="addDialogVisible" title="新增企业" width="600px" destroy-on-close>
      <el-form
        ref="addFormRef"
        :model="addForm"
        :rules="addRules"
        label-width="100px"
        @submit.prevent
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="企业名称" prop="name">
              <el-input v-model="addForm.name" placeholder="如：腾讯科技有限公司" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="addForm.phone" placeholder="如：0755-88888888" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="地址" prop="address">
          <el-input v-model="addForm.address" placeholder="详细地址" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="addForm.email" placeholder="contact@company.com" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="官网" prop="website">
              <el-input v-model="addForm.website" placeholder="https://www.example.com" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="企业简介" prop="description">
          <el-input
            v-model="addForm.description"
            type="textarea"
            :rows="3"
            placeholder="简要介绍企业业务、规模等"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddForm" :loading="addLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑企业" width="600px" destroy-on-close>
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
        @submit.prevent
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="ID" prop="id">
              <el-input v-model="editForm.id" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="企业名称" prop="name">
              <el-input v-model="editForm.name" placeholder="如：腾讯科技有限公司" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="地址" prop="address">
          <el-input v-model="editForm.address" placeholder="详细地址" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="editForm.phone" placeholder="如：0755-88888888" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="editForm.email" placeholder="contact@company.com" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="官网" prop="website">
              <el-input v-model="editForm.website" placeholder="https://www.example.com" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="创建时间" prop="createTime">
              <el-input v-model="editForm.createTime" disabled />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="企业简介" prop="description">
          <el-input
            v-model="editForm.description"
            type="textarea"
            :rows="3"
            placeholder="简要介绍企业业务、规模等"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEditForm" :loading="editLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import {
  getCompanyList,
  addCompany,
  updateCompany,
  deleteCompanies
} from '@/api/company'

export default {
  name: 'CompanyManagement',
  data() {
    const validateWebsite = (rule, value, callback) => {
      if (!value) return callback()
      const urlRegex = /^(https?:\/\/)?([\da-z\.-]+)\.([a-z\.]{2,6})([\/\w \.-]*)*\/?$/
      if (urlRegex.test(value)) {
        callback()
      } else {
        callback(new Error('请输入有效的网址'))
      }
    }

    const validateEmail = (rule, value, callback) => {
      if (!value) return callback()
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      if (emailRegex.test(value)) {
        callback()
      } else {
        callback(new Error('请输入有效的邮箱'))
      }
    }

    return {
      loading: false,
      tableData: [],
      total: 0,
      currentPage: 1,
      pageSize: 10,

      searchForm: {
        pageNum: 1,
        pageSize: 10,
        filterForm: {
          name: ''
        }
      },

      // 新增
      addDialogVisible: false,
      addForm: {
        name: '',
        address: '',
        phone: '',
        email: '',
        website: '',
        description: ''
      },
      addRules: {
        name: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
        address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
        phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
      },
      addLoading: false,

      // 编辑
      editDialogVisible: false,
      editForm: {
        id: null,
        name: '',
        address: '',
        phone: '',
        email: '',
        website: '',
        description: '',
        createTime: '',
        updateTime: ''
      },
      editRules: {
        name: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
        address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
        phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
        email: [{ validator: validateEmail, trigger: 'blur' }],
        website: [{ validator: validateWebsite, trigger: 'blur' }]
      },
      editLoading: false
    }
  },

  created() {
    this.fetchData()
  },

  methods: {
    async fetchData() {
      this.loading = true
      try {
        const params = {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          filterForm: { ...this.searchForm.filterForm }
        }
        const res = await getCompanyList(params)
        this.tableData = res.data?.rows || []
        this.total = res.data?.total || 0
      } catch (error) {
        this.$message.error('获取企业列表失败')
        console.error(error)
      } finally {
        this.loading = false
      }
    },

    handleSearch() {
      this.currentPage = 1
      this.fetchData()
    },

    handleSizeChange(val) {
      this.pageSize = val
      this.fetchData()
    },

    openAddDialog() {
      this.addForm = {
        name: '',
        address: '',
        phone: '',
        email: '',
        website: '',
        description: ''
      }
      this.addDialogVisible = true
      this.$nextTick(() => {
        if (this.$refs.addFormRef) this.$refs.addFormRef.clearValidate()
      })
    },

    async submitAddForm() {
      await this.$refs.addFormRef.validate()
      this.addLoading = true
      try {
        await addCompany(this.addForm)
        this.$message.success('新增成功')
        this.addDialogVisible = false
        this.fetchData()
      } catch (error) {
        this.$message.error('新增失败')
      } finally {
        this.addLoading = false
      }
    },

    openEditDialog(row) {
      this.editForm = { ...row }
      this.editDialogVisible = true
      this.$nextTick(() => {
        if (this.$refs.editFormRef) this.$refs.editFormRef.clearValidate()
      })
    },

    async submitEditForm() {
      await this.$refs.editFormRef.validate()
      this.editLoading = true
      try {
        await updateCompany(this.editForm)
        this.$message.success('更新成功')
        this.editDialogVisible = false
        this.fetchData()
      } catch (error) {
        this.$message.error('更新失败')
      } finally {
        this.editLoading = false
      }
    },

    handleDelete(id) {
      this.$confirm(`确定删除该企业吗？`, '提示', {
        type: 'warning'
      }).then(async () => {
        try {
          await deleteCompanies([id])
          this.$message.success('删除成功')
          this.fetchData()
        } catch (error) {
          this.$message.error('删除失败')
        }
      }).catch(() => {})
    }
  }
}
</script>

<style scoped lang="scss">
.company-container {
  padding: 20px;
  background-color: #f5f7fa;

  .search-card {
    margin-bottom: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  }

  .table-card {
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

    ::v-deep .el-card__body {
      padding: 0;
    }

    .pagination-container {
      padding: 16px;
      text-align: right;
      border-top: 1px solid #eee;
    }
  }
}
</style>