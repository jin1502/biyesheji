<template>
  <div class="register-container">
    <div class="register-card">
      <h2 class="register-title">用户注册</h2>

      <el-form @submit.prevent="handleRegister" class="register-form">
        <!-- 用户名 -->
        <el-form-item>
          <el-input v-model="form.username" placeholder="请输入用户名" required size="large">
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 密码 -->
        <el-form-item>
          <el-input
              v-model="form.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入密码"
              required
              size="large"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
            <template #suffix>
              <el-icon @click="showPassword = !showPassword" style="cursor:pointer">
                <View v-if="showPassword" />
                <Hide v-else />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 确认密码 → 新增！ -->
        <el-form-item>
          <el-input
              v-model="confirmPassword"
              :type="showConfirmPassword ? 'text' : 'password'"
              placeholder="请再次输入密码确认"
              required
              size="large"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
            <template #suffix>
              <el-icon @click="showConfirmPassword = !showConfirmPassword" style="cursor:pointer">
                <View v-if="showConfirmPassword" />
                <Hide v-else />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 真实姓名 -->
        <el-form-item>
          <el-input v-model="form.realName" placeholder="请输入真实姓名" size="large">
            <template #prefix>
              <el-icon><Avatar /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 手机号 -->
        <el-form-item>
          <el-input v-model="form.phone" placeholder="请输入手机号" size="large">
            <template #prefix>
              <el-icon><Phone /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 身份证号 -->
        <el-form-item>
          <el-input v-model="form.idCard" placeholder="请输入身份证号" size="large">
            <template #prefix>
              <el-icon><CreditCard /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <!-- 注册按钮 -->
        <el-form-item>
          <el-button
              type="primary"
              size="large"
              native-type="submit"
              :loading="loading"
              class="register-btn"
          >
            {{ loading ? '注册中...' : '注册' }}
          </el-button>
        </el-form-item>
      </el-form>

      <p class="login-link">
        已有账号？<router-link to="/login">立即登录</router-link>
      </p>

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
import { userApi } from '@/api'
import {
  User, Lock, Avatar, Phone, CreditCard, Warning, View, Hide
} from '@element-plus/icons-vue'

const router = useRouter()

const form = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  idCard: ''
})

// 确认密码 → 新增
const confirmPassword = ref('')

const loading = ref(false)
const errorMsg = ref('')

// 眼睛状态
const showPassword = ref(false)
const showConfirmPassword = ref(false)

const handleRegister = async () => {
  loading.value = true
  errorMsg.value = ''

  // 密码一致性校验 → 新增
  if (form.password !== confirmPassword.value) {
    errorMsg.value = '两次输入的密码不一致'
    loading.value = false
    return
  }

  try {
    const res = await userApi.register(form)
    if (res.code === 200) {
      alert('注册成功，请登录')
      router.push('/login')
    } else {
      errorMsg.value = res.message
    }
  } catch (err) {
    errorMsg.value = err.response?.data?.message || '注册失败'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.register-card {
  width: 100%;
  max-width: 500px;
  padding: 45px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}
.register-title {
  text-align: center;
  font-size: 26px;
  margin-bottom: 30px;
  color: #333;
}
.register-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.register-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
}
.login-link {
  text-align: center;
  margin-top: 20px;
  color: #666;
}
.login-link a {
  color: #667eea;
}
.error-tip {
  margin-top: 12px;
  padding: 10px 14px;
  border-radius: 6px;
  background: #fef2f2;
  color: #dc2626;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}
</style>