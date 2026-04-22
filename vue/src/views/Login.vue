<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <h1>保险理赔管理系统</h1>
        <p>欢迎回来，请登录您的账户</p>
      </div>

      <el-form
          :model="form"
          class="login-form"
          @submit.prevent="handleLogin"
      >
        <el-form-item>
          <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              size="large"
              prefix-icon="User"
              clearable
              required
          />
        </el-form-item>

        <el-form-item>
          <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              prefix-icon="Lock"
              show-password
              required
          />
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              native-type="submit"
              size="large"
              :loading="loading"
              class="login-btn"
          >
            {{ loading ? '登录中...' : '立即登录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        没有账号？
        <router-link to="/register" class="link">前往注册</router-link>
      </div>

      <div v-if="errorMsg" class="error-tip">
        <el-icon><Warning /></el-icon>
        {{ errorMsg }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Warning } from '@element-plus/icons-vue'
import { userApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({ username: '', password: '' })
const loading = ref(false)
const errorMsg = ref('')

const handleLogin = async () => {
  loading.value = true
  errorMsg.value = ''

  try {

    const res = await userApi.login(form)

    if (res.code === 200) {

      userStore.setToken(res.data.token)
      userStore.setUserInfo(res.data.userInfo)

      ElMessage.success('登录成功')
      await router.push('/dashboard')
    } else {
      errorMsg.value = res.message
    }
  } catch (err) {
    errorMsg.value = '登录失败，请检查账号密码'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4eaf5 100%);
}
.login-card {
  width: 460px;
  padding: 50px 45px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
  box-sizing: border-box;
}
.login-header {
  text-align: center;
  margin-bottom: 40px;
}
.login-header h1 {
  margin: 0 0 10px;
  font-size: 26px;
  font-weight: 600;
  color: #1f2937;
}
.login-header p {
  margin: 0;
  font-size: 15px;
  color: #6b7280;
}
.login-form {
  margin-bottom: 25px;
}
.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
}
.login-footer {
  text-align: center;
  font-size: 14px;
  color: #6b7280;
}
.link {
  color: #409eff;
  text-decoration: none;
  margin-left: 4px;
}
.link:hover {
  text-decoration: underline;
}
.error-tip {
  margin-top: 15px;
  text-align: center;
  font-size: 13px;
  color: #f53f3f;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
}
</style>