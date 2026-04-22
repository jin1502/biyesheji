<template>
  <el-container class="layout">
    <el-aside width="220px">
      <div class="logo">保险理赔系统</div>
      <el-menu router :default-active="$route.path">
        <el-menu-item index="/"><el-icon><Odometer /></el-icon>首页</el-menu-item>
        <el-menu-item index="/claim/apply"><el-icon><Edit /></el-icon>申请理赔</el-menu-item>
        <el-menu-item index="/claim/list"><el-icon><List /></el-icon>理赔列表</el-menu-item>
        <el-menu-item index="/profile"><el-icon><User /></el-icon>个人中心</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header>
        <div class="header-right">
          <span>{{ userInfo?.realName || userInfo?.username }}</span>
          <el-button type="text" @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const store = useUserStore()
const userInfo = store.userInfo

const logout = () => {
  store.logout()
  router.push('/login')
  ElMessage.success('已退出')
}
</script>

<style scoped>
.layout { height: 100vh; }
.el-aside { background-color: #304156; color: #fff; }
.logo { height: 60px; line-height: 60px; text-align: center; font-size: 18px; font-weight: bold; }
.el-header { background: #fff; border-bottom: 1px solid #e6e6e6; display: flex; justify-content: flex-end; align-items: center; padding: 0 20px; }
.header-right { display: flex; align-items: center; gap: 10px; }
.el-menu { border-right: none; }
</style>