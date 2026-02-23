<template>
  <div class="skills-container">
    <!-- 搜索区域 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="searchForm" label-width="80px">
        <el-form-item label="技能名称">
          <el-input
            v-model="searchForm.filterForm.skillName"
            placeholder="请输入技能名称"
            clearable
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item label="熟练度">
          <el-input
            v-model="searchForm.filterForm.proficiencyLevel"
            placeholder="如：精通、良好"
            clearable
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
          <el-button type="success" icon="Plus" @click="openAddDialog">新增技能</el-button>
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
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="studentName" label="学生姓名" min-width="100" show-overflow-tooltip />
        <el-table-column prop="skillName" label="技能名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="proficiencyLevel" label="熟练度" min-width="100" />
        <el-table-column prop="certificate" label="证书" min-width="120" show-overflow-tooltip />
        <el-table-column prop="acquiredDate" label="获取日期" width="120" align="center" />
        <el-table-column prop="educationLevel" label="学历" width="90" align="center" />
        <el-table-column prop="reportURL" label="报告链接" min-width="150" show-overflow-tooltip>
          <template #default="scope">
            <el-link
              v-if="scope.row.reportURL && !['未关联报告', '报告不存在'].includes(scope.row.reportURL)"
              :href="scope.row.reportURL"
              target="_blank"
              type="primary"
            >
              查看报告
            </el-link>
            <span v-else>{{ scope.row.reportURL }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button size="small" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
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
    <el-dialog v-model="addDialogVisible" title="新增学生技能" width="500px" destroy-on-close>
      <el-form
        ref="addFormRef"
        :model="addForm"
        :rules="addRules"
        label-width="100px"
        @submit.prevent
      >
        <el-form-item label="学生" prop="studentId">
          <el-select
            v-model="addForm.studentId"
            placeholder="请选择学生"
            filterable
            clearable
            style="width: 100%"
            :loading="loadingStudents"
          >
            <el-option
              v-for="stu in studentOptions"
              :key="stu.id"
              :label="`${stu.studentName} (${stu.studentNumber})`"
              :value="stu.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="技能名称" prop="skillName">
          <el-input v-model="addForm.skillName" placeholder="如：Java、Python" />
        </el-form-item>
        <el-form-item label="熟练度" prop="proficiencyLevel">
          <el-select
            v-model="addForm.proficiencyLevel"
            placeholder="请选择或输入"
            allow-create
            filterable
            style="width: 100%"
          >
            <el-option label="初级" value="初级" />
            <el-option label="中级" value="中级" />
            <el-option label="高级" value="高级" />
            <el-option label="专家" value="专家" />
          </el-select>
        </el-form-item>
        <el-form-item label="证书" prop="certificate">
          <el-input v-model="addForm.certificate" placeholder="如：软考中级、PMP" />
        </el-form-item>
        <el-form-item label="获取日期" prop="acquiredDate">
          <el-date-picker
            v-model="addForm.acquiredDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddForm" :loading="addLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑学生技能" width="500px" destroy-on-close>
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
        @submit.prevent
      >
        <el-form-item label="ID" prop="id">
          <el-input v-model="editForm.id" disabled />
        </el-form-item>
        <el-form-item label="学生" prop="studentId">
          <el-select
            v-model="editForm.studentId"
            placeholder="请选择学生"
            filterable
            clearable
            style="width: 100%"
            :loading="loadingStudents"
          >
            <el-option
              v-for="stu in studentOptions"
              :key="stu.id"
              :label="`${stu.studentName} (${stu.studentNumber})`"
              :value="stu.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="技能名称" prop="skillName">
          <el-input v-model="editForm.skillName" placeholder="如：Java、Python" />
        </el-form-item>
        <el-form-item label="熟练度" prop="proficiencyLevel">
          <el-select
            v-model="editForm.proficiencyLevel"
            placeholder="请选择或输入"
            allow-create
            filterable
            style="width: 100%"
          >
            <el-option label="初级" value="初级" />
            <el-option label="中级" value="中级" />
            <el-option label="高级" value="高级" />
            <el-option label="专家" value="专家" />
          </el-select>
        </el-form-item>
        <el-form-item label="证书" prop="certificate">
          <el-input v-model="editForm.certificate" placeholder="如：软考中级、PMP" />
        </el-form-item>
        <el-form-item label="获取日期" prop="acquiredDate">
          <el-date-picker
            v-model="editForm.acquiredDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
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
  getSkillsList,
  addSkill,
  updateSkill,
  deleteSkills
} from '@/api/skills'
import { getSimpleStudentList } from '@/api/student'

export default {
  name: 'StudentSkillsManagement',
  data() {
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
          skillName: '',
          proficiencyLevel: ''
        }
      },

      // 学生下拉选项
      studentOptions: [],
      loadingStudents: false,

      // 新增
      addDialogVisible: false,
      addForm: {
        studentId: null,
        skillName: '',
        proficiencyLevel: '',
        certificate: '',
        acquiredDate: ''
      },
      addRules: {
        studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
        skillName: [{ required: true, message: '请输入技能名称', trigger: 'blur' }],
        proficiencyLevel: [{ required: true, message: '请选择熟练度', trigger: 'change' }]
      },
      addLoading: false,

      // 编辑
      editDialogVisible: false,
      editForm: {
        id: null,
        studentId: null,
        skillName: '',
        proficiencyLevel: '',
        certificate: '',
        acquiredDate: ''
      },
      editRules: {
        studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
        skillName: [{ required: true, message: '请输入技能名称', trigger: 'blur' }],
        proficiencyLevel: [{ required: true, message: '请选择熟练度', trigger: 'change' }]
      },
      editLoading: false
    }
  },

  created() {
    this.fetchData()
    this.loadStudentOptions()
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
        const res = await getSkillsList(params)
        this.tableData = res.data?.rows || []
        this.total = res.data?.total || 0
      } catch (error) {
        this.$message.error('获取技能列表失败')
        console.error(error)
      } finally {
        this.loading = false
      }
    },

    async loadStudentOptions() {
      this.loadingStudents = true
      try {
        const res = await getSimpleStudentList()
        this.studentOptions = Array.isArray(res.data) ? res.data : []
      } catch (error) {
        this.$message.error('加载学生列表失败')
        console.error(error)
      } finally {
        this.loadingStudents = false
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
        studentId: null,
        skillName: '',
        proficiencyLevel: '',
        certificate: '',
        acquiredDate: ''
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
        await addSkill(this.addForm)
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
        await updateSkill(this.editForm)
        this.$message.success('更新成功')
        this.editDialogVisible = false
        this.fetchData()
      } catch (error) {
        this.$message.error('更新失败')
      } finally {
        this.editLoading = false
      }
    },

    handleDelete(row) {
      this.$confirm(`确定删除技能 "${row.skillName}" 吗？`, '提示', {
        type: 'warning'
      }).then(async () => {
        try {
          await deleteSkills([row.id])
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
.skills-container {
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