<template>
  <div class="login-container">
    <!-- 动态波浪背景（占页面下半部分 50%） -->
    <div class="wave-container">
      <svg
        class="waves"
        xmlns="http://www.w3.org/2000/svg"
        viewBox="0 0 1440 320"
        preserveAspectRatio="none"
      >
        <path
          d="M0,192L48,197.3C96,203,192,213,288,229.3C384,245,480,267,576,250.7C672,235,768,181,864,181.3C960,181,1056,235,1152,234.7C1248,235,1344,181,1392,154.7L1440,128L1440,320L1392,320C1344,320,1248,320,1152,320C1056,320,960,320,864,320C768,320,672,320,576,320C480,320,384,320,288,320C192,320,96,320,48,320L0,320Z"
          fill="rgba(255, 255, 255, 0.15)"
        ></path>
        <path
          d="M0,160L60,170.7C120,181,240,203,360,213.3C480,224,600,224,720,218.7C840,213,960,203,1080,208C1200,213,1320,235,1380,245.3L1440,256L1440,320L1380,320C1320,320,1200,320,1080,320C960,320,840,320,720,320C600,320,480,320,360,320C240,320,120,320,60,320L0,320Z"
          fill="rgba(255, 255, 255, 0.1)"
        ></path>
        <path
          d="M0,128L72,138.7C144,149,288,171,432,181.3C576,192,720,192,864,186.7C1008,181,1152,171,1296,165.3C1368,162,1404,160,1440,160L1440,320L1404,320C1368,320,1296,320,1152,320C1008,320,864,320,720,320C576,320,432,320,288,320C144,320,72,320,36,320L0,320Z"
          fill="rgba(255, 255, 255, 0.05)"
        ></path>
      </svg>
    </div>

    <!-- 登录卡片 -->
    <el-card class="login-card" shadow="never">
      <div class="header-section">
        <h1 class="system-title">大学生技能评估与就业指导系统</h1>
        <h2 class="login-title">{{ isRegister ? '用户注册' : '欢迎登录' }}</h2>
      </div>

      <el-form ref="loginFormRef" :model="form" :rules="rules" class="login-form" label-width="0">
        <el-form-item prop="account">
          <el-input 
            v-model="form.account" 
            placeholder="账号" 
            :prefix-icon="User" 
            clearable 
            class="custom-input"
          />
        </el-form-item>

        <el-form-item prop="username" v-if="isRegister">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
            clearable
            class="custom-input"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
            clearable
            class="custom-input"
          />
        </el-form-item>

        <el-form-item v-if="isRegister" prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="确认密码" 
            :prefix-icon="Lock"
            show-password 
            clearable 
            class="custom-input"
          />
        </el-form-item>

        <el-form-item class="button-container">
          <el-button 
            type="primary" 
            @click="isRegister ? handleRegister() : handleLogin()" 
            class="submit-button"
          >
            {{ isRegister ? '注册' : '登录' }}
          </el-button>
        </el-form-item>

        <div class="operation-links">
          <el-link type="primary" @click="isRegister = !isRegister" :underline="false">
            {{ isRegister ? '已有账号？去登录' : '没有账号？去注册' }}
          </el-link>
          <el-link v-if="!isRegister" type="primary" @click="handleForgotPassword" :underline="false">
            忘记密码？
          </el-link>
        </div>

        <template v-if="!isRegister">
          <div class="divider">
            <span class="divider-text">其他登录方式</span>
          </div>

          <div class="third-party-login">
            <el-button @click="handleThirdPartyLogin('email')" class="third-party-button">
              <Message style="font-size: 20px; color: #409EFF;" />
            </el-button>
            <el-button @click="handleThirdPartyLogin('qq')" class="third-party-button">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="#12B7F5">
                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 15h-2v-6h2v6zm4 0h-2v-6h2v6zm-1.5-9.5c-.83 0-1.5.67-1.5 1.5s.67 1.5 1.5 1.5 1.5-.67 1.5-1.5-.67-1.5-1.5-1.5z"/>
              </svg>
            </el-button>
            <el-button @click="handleThirdPartyLogin('wechat')" class="third-party-button">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="#07C160">
                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 15H9v-2h2v2zm4 0h-2v-2h2v2zm2.07-7.75l-.9.92C15.65 10.6 15 11.26 15 12h-2v-.5c0-.83.34-1.58.88-2.12l1.12-1.12c.39-.39 1.02-.39 1.41 0 .39.39.39 1.02 0 1.41z"/>
              </svg>
            </el-button>
          </div>
        </template>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { User, Lock, Message } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { userLogin, userRegister } from '@/api/user'
import { useAuthStore } from '@/utils/auth'

const isRegister = ref(false)
const router = useRouter()
const authStore = useAuthStore()

const form = reactive({
  username: '',
  account: '',
  password: '',
  confirmPassword: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^\S{2,16}$/, message: '用户名长度为2-16位，不能包含空格', trigger: 'blur' }
  ],
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { pattern: /^[\u4e00-\u9fa5a-zA-Z0-9]{2,10}$/, message: '账号长度为2-10位，可包含中文、字母、数字', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: /^\S{5,16}$/, message: '密码长度为5-16位，不能包含空格', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const loginFormRef = ref(null)

const handleRegister = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      const res = await userRegister(form.username, form.account, form.password)
      if (res.code === 200) {
        ElMessage.success('注册成功')
        isRegister.value = false
      }
    }
  })
}

const handleLogin = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      const res = await userLogin(form.account, form.password)
      if (res.code === 200) {
        ElMessage.success('登录成功')
        authStore.login(res.data.token, res.data.userInfo)
        await router.push('/homepage/default')
      }
    }
  })
}

const handleForgotPassword = () => {
  ElMessage.info('请联系管理员或通过邮箱找回密码')
}

const handleThirdPartyLogin = (type) => {
  ElMessage.info(`使用 ${type.toUpperCase()} 登录`)
}
</script>

<style scoped>
.login-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #4a90e2, #7f7fd5);
  overflow: hidden;
}

/* 波浪容器：固定在底部，高度为视口的 50% */
.wave-container {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 50vh; /* 占页面高度的 50% */
  z-index: 1;
}

.waves {
  width: 100%;
  height: 100%;
  animation: waveAnimation 20s linear infinite;
}

@keyframes waveAnimation {
  0% {
    transform: translateX(0) translateY(0);
  }
  50% {
    transform: translateX(-25%) translateY(-5px);
  }
  100% {
    transform: translateX(-50%) translateY(0);
  }
}

/* 登录卡片 */
.login-card {
  position: relative;
  z-index: 10;
  width: 420px;
  padding: 40px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.2);
  animation: fadeInUp 0.6s ease-out;
}

@media (max-width: 480px) {
  .login-card {
    width: 90%;
    padding: 30px 20px;
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.header-section {
  text-align: center;
  margin-bottom: 32px;
}

.system-title {
  font-size: 28px;
  font-weight: 700;
  color: #2575fc;
  margin: 0 0 12px;
  line-height: 1.3;
  text-shadow: 0 2px 4px rgba(37, 117, 252, 0.2);
}

.login-title {
  font-size: 22px;
  color: #333;
  font-weight: 600;
  margin: 0;
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  height: 48px;
  padding: 0 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

.custom-input :deep(.el-input__wrapper):hover,
.custom-input :deep(.el-input__wrapper.is-focused) {
  border-color: #2575fc;
  box-shadow: 0 0 0 2px rgba(37, 117, 252, 0.2);
}

.submit-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(120deg, #2575fc, #6a11cb);
  border: none;
  color: white;
  letter-spacing: 1px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(37, 117, 252, 0.3);
}

.submit-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(37, 117, 252, 0.4);
}

.operation-links {
  display: flex;
  justify-content: space-between;
  margin: 24px 0;
  font-size: 14px;
}

.operation-links .el-link {
  color: #2575fc;
  font-weight: 500;
}

.divider {
  position: relative;
  text-align: center;
  margin: 32px 0 24px;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 38%;
  height: 1px;
  background: #e0e0e0;
}

.divider::before { left: 0; }
.divider::after { right: 0; }

.divider-text {
  background: #fff;
  padding: 0 16px;
  color: #999;
  font-size: 14px;
}

.third-party-login {
  display: flex;
  justify-content: center;
  gap: 18px;
  margin-top: 16px;
}

.third-party-button {
  width: 52px;
  height: 52px;
  padding: 0;
  border-radius: 50%;
  background: #f8f9fa;
  border: 1px solid #eee;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.25s ease;
}

.third-party-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
  background: white;
}
</style>