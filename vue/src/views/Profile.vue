<template>
  <div class="profile-container">
    <!-- 顶部返回 -->
    <div class="profile-header">
      <el-button text icon="ArrowLeft" @click="$router.back()">
        返回
      </el-button>
      <h2>个人中心</h2>
    </div>

    <!-- 加载状态 -->
    <el-loading v-loading="loading" element-loading-text="加载中..." fullscreen>
    </el-loading>

    <!-- 用户信息卡片 -->
    <div class="user-info-card" v-if="userInfo">
      <div class="user-avatar-section">
        <el-avatar :size="100" class="user-avatar">{{ avatarText }}</el-avatar>
        <h3>{{ displayName }}</h3>
        <el-tag :type="roleType" size="small" class="user-role-tag">
          {{ roleName }}
        </el-tag>
      </div>
    </div>

    <!-- 详细信息卡片 -->
    <div class="profile-card" v-if="userInfo">
      <el-descriptions
          :column="1"
          border
          size="large"
          title="详细信息"
      >
        <el-descriptions-item label="用户名">
          <span class="primary-text">{{ username }}</span>
        </el-descriptions-item>

        <el-descriptions-item label="真实姓名">
          {{ realName }}
        </el-descriptions-item>

        <el-descriptions-item label="手机号">
          {{ phone }}
        </el-descriptions-item>

        <el-descriptions-item label="身份证号">
          {{ idCard }}
        </el-descriptions-item>

        <el-descriptions-item label="注册时间">
          {{ createTime }}
        </el-descriptions-item>
      </el-descriptions>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api'

// 用户信息
const userInfo = ref(null)
// 加载状态
const loading = ref(true)

// 角色映射
const roleMap = {
  1: '管理员',
  2: '理赔员',
  3: '普通用户'
}

// 身份证脱敏
const maskIdCard = (id) => {
  if (!id) return ''
  return id.slice(0, 6) + '********' + id.slice(-4)
}

// 角色标签颜色
const getRoleType = (role) => {
  const map = {
    1: 'danger',
    2: 'success',
    3: 'info'
  }
  return map[role] || 'info'
}

// 计算属性
const avatarText = computed(() => {
  if (!userInfo.value) return 'U'
  if (userInfo.value.realName) {
    return userInfo.value.realName.charAt(0)
  } else if (userInfo.value.username) {
    return userInfo.value.username.charAt(0)
  }
  return 'U'
})

const displayName = computed(() => {
  if (!userInfo.value) return ''
  return userInfo.value.realName || userInfo.value.username || ''
})

const roleName = computed(() => {
  if (!userInfo.value) return '普通用户'
  return roleMap[userInfo.value.role] || '普通用户'
})

const roleType = computed(() => {
  if (!userInfo.value) return 'info'
  return getRoleType(userInfo.value.role)
})

const username = computed(() => {
  if (!userInfo.value) return '-'
  return userInfo.value.username || '-'
})

const realName = computed(() => {
  if (!userInfo.value) return '-'
  return userInfo.value.realName || '-'
})

const phone = computed(() => {
  if (!userInfo.value) return '-'
  return userInfo.value.phone || '-'
})

const idCard = computed(() => {
  if (!userInfo.value) return '-'
  if (userInfo.value.idCard) {
    return maskIdCard(userInfo.value.idCard)
  }
  return '-'
})

const createTime = computed(() => {
  if (!userInfo.value) return '-'
  return userInfo.value.createTime || '-'
})

// 获取用户信息
const loadUserInfo = async () => {
  try {
    loading.value = true
    console.log('开始获取用户信息')
    console.log('从localStorage获取的token:', localStorage.getItem('token'))
    const res = await userApi.getProfile()
    console.log('获取用户信息响应:', res)
    if (res.code === 200) {
      userInfo.value = res.data
      console.log('用户信息设置成功:', userInfo.value)
    } else {
      ElMessage.error('获取用户信息失败')
      console.error('获取用户信息失败:', res.message)
    }
  } catch (err) {
    ElMessage.error('网络错误，请稍后重试')
    console.error('获取用户信息失败:', err)
  } finally {
    loading.value = false
  }
}

// 组件加载时获取用户信息
onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
/* 整体容器 */
.profile-container {
  max-width: 700px;
  margin: 30px auto;
  padding: 0 20px;
}

/* 顶部栏 */
.profile-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.profile-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: #303133;
}

/* 用户信息卡片 */
.user-info-card {
  background: #fff;
  border-radius: 12px;
  padding: 40px 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
  margin-bottom: 24px;
  text-align: center;
}

.user-avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.user-avatar {
  background: linear-gradient(135deg, #409eff, #69c0ff);
  font-size: 40px;
  font-weight: 600;
  color: white;
}

.user-avatar-section h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.user-role-tag {
  font-size: 14px;
  padding: 4px 16px;
}

/* 详细信息卡片 */
.profile-card {
  background: #fff;
  border-radius: 12px;
  padding: 28px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
}

/* 高亮用户名 */
.primary-text {
  color: #409eff;
  font-weight: 500;
}

/* 表格样式优化 */
.el-descriptions-item__label {
  background-color: #f8f9fa;
  font-weight: 500;
}
</style>