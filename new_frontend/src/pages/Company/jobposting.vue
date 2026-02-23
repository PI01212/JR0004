<template>
  <div class="job-posting-container">
    <!-- 搜索区域 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="searchForm" label-width="80px">
        <el-form-item label="职位名称">
          <el-input
            v-model="searchForm.filterForm.title"
            placeholder="请输入职位名称"
            clearable
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item label="工作地点">
          <el-input
            v-model="searchForm.filterForm.location"
            placeholder="如：北京"
            clearable
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.filterForm.isActive"
            placeholder="全部"
            clearable
            @clear="handleSearch"
            style="width: 120px"
          >
            <el-option :value="true" label="有效" />
            <el-option :value="false" label="无效" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
          <el-button type="success" icon="Plus" @click="openAddDialog">新增岗位</el-button>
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
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="title" label="职位名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="companyName" label="企业名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="location" label="工作地点" width="120" />
        <el-table-column prop="salaryRange" label="薪资范围" width="120" />
        <el-table-column prop="jobType" label="职位类型" width="100" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="scope">
            <el-tag
              :type="scope.row.isActive ? 'success' : 'danger'"
              disable-transitions
            >
              {{ scope.row.isActive ? '有效' : '无效' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="职位描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="160" align="center" />
        <el-table-column prop="updateTime" label="更新时间" width="160" align="center" />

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
    <el-dialog v-model="addDialogVisible" title="新增岗位" width="600px" destroy-on-close>
      <el-form
        ref="addFormRef"
        :model="addForm"
        :rules="addRules"
        label-width="100px"
        @submit.prevent
      >
        <el-form-item label="企业" prop="companyId">
          <el-select
            v-model="addForm.companyId"
            placeholder="请选择企业"
            style="width: 100%"
            filterable
            clearable
          >
            <el-option
              v-for="item in companyOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="职位名称" prop="title">
          <el-input v-model="addForm.title" placeholder="如：Java开发工程师" />
        </el-form-item>

        <el-form-item label="工作地点" prop="location">
          <el-input v-model="addForm.location" placeholder="如：北京市海淀区" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="薪资范围">
              <el-input v-model="addForm.salaryRange" placeholder="如：15k-25k" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职位类型" prop="jobType">
              <el-select v-model="addForm.jobType" placeholder="请选择" style="width: 100%">
                <el-option label="全职" value="全职" />
                <el-option label="兼职" value="兼职" />
                <el-option label="实习" value="实习" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="状态" prop="isActive">
          <el-switch
            v-model="addForm.isActive"
            active-text="有效"
            inactive-text="无效"
            :active-value="true"
            :inactive-value="false"
          />
        </el-form-item>

        <el-form-item label="职位描述" prop="description">
          <el-input
            v-model="addForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述岗位职责与要求"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddForm" :loading="addLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑岗位" width="600px" destroy-on-close>
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
        @submit.prevent
      >
        <el-form-item label="ID">
          <el-input v-model="editForm.id" disabled />
        </el-form-item>

        <el-form-item label="企业" prop="companyId">
          <el-select
            v-model="editForm.companyId"
            placeholder="请选择企业"
            style="width: 100%"
            filterable
            clearable
          >
            <el-option
              v-for="item in companyOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="职位名称" prop="title">
          <el-input v-model="editForm.title" placeholder="如：Java开发工程师" />
        </el-form-item>

        <el-form-item label="工作地点" prop="location">
          <el-input v-model="editForm.location" placeholder="如：北京市海淀区" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="薪资范围">
              <el-input v-model="editForm.salaryRange" placeholder="如：15k-25k" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职位类型" prop="jobType">
              <el-select v-model="editForm.jobType" placeholder="请选择" style="width: 100%">
                <el-option label="全职" value="全职" />
                <el-option label="兼职" value="兼职" />
                <el-option label="实习" value="实习" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="状态" prop="isActive">
          <el-switch
            v-model="editForm.isActive"
            active-text="有效"
            inactive-text="无效"
            :active-value="true"
            :inactive-value="false"
          />
        </el-form-item>

        <el-form-item label="职位描述" prop="description">
          <el-input
            v-model="editForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述岗位职责与要求"
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="创建时间">
              <el-input v-model="editForm.createTime" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="更新时间">
              <el-input v-model="editForm.updateTime" disabled />
            </el-form-item>
          </el-col>
        </el-row>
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
  getJobPostingList,
  addJobPosting,
  updateJobPosting,
  deleteJobPostings
} from '@/api/job'
import { getSimpleCompanyList } from '@/api/company' // 👈 引入企业简单列表 API

export default {
  name: 'JobPostingManagement',
  data() {
    return {
      loading: false,
      tableData: [],
      total: 0,
      currentPage: 1,
      pageSize: 10,

      // 企业下拉选项
      companyOptions: [],

      searchForm: {
        pageNum: 1,
        pageSize: 10,
        filterForm: {
          title: '',
          location: '',
          companyId: null,
          isActive: null
        }
      },

      // 新增
      addDialogVisible: false,
      addForm: {
        companyId: null,
        title: '',
        location: '',
        salaryRange: '',
        jobType: '',
        isActive: true,
        description: ''
      },
      addRules: {
        companyId: [{ required: true, message: '请选择企业', trigger: 'change' }],
        title: [{ required: true, message: '请输入职位名称', trigger: 'blur' }],
        location: [{ required: true, message: '请输入工作地点', trigger: 'blur' }]
      },
      addLoading: false,

      // 编辑
      editDialogVisible: false,
      editForm: {
        id: null,
        companyId: null,
        title: '',
        location: '',
        salaryRange: '',
        jobType: '',
        isActive: true,
        description: '',
        createTime: '',
        updateTime: ''
      },
      editRules: {
        companyId: [{ required: true, message: '请选择企业', trigger: 'change' }],
        title: [{ required: true, message: '请输入职位名称', trigger: 'blur' }],
        location: [{ required: true, message: '请输入工作地点', trigger: 'blur' }]
      },
      editLoading: false
    }
  },

  async created() {
    await this.loadCompanyOptions()
    this.fetchData()
  },

  methods: {
    // 加载企业下拉数据
    async loadCompanyOptions() {
      try {
        const res = await getSimpleCompanyList()
        this.companyOptions = Array.isArray(res.data) ? res.data : []
      } catch (error) {
        console.error('加载企业列表失败:', error)
        this.$message.warning('企业列表加载失败，可能影响岗位创建')
      }
    },

    async fetchData() {
      this.loading = true
      try {
        const params = {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          filterForm: { ...this.searchForm.filterForm }
        }
        const res = await getJobPostingList(params)
        this.tableData = res.data?.rows || []
        this.total = res.data?.total || 0
      } catch (error) {
        this.$message.error('获取岗位列表失败')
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
        companyId: null,
        title: '',
        location: '',
        salaryRange: '',
        jobType: '',
        isActive: true,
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
        await addJobPosting(this.addForm)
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
        await updateJobPosting(this.editForm)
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
      this.$confirm(`确定删除该岗位吗？`, '提示', {
        type: 'warning'
      }).then(async () => {
        try {
          await deleteJobPostings([id])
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
.job-posting-container {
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