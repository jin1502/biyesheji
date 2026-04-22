<template>
  <div class="dashboard-page">
    <el-container style="height: 100vh">
      <!-- 顶部导航栏 -->
      <el-header class="dashboard-header">
        <div class="header-left">
          <h2>保险理赔管理系统</h2>
        </div>
        <div class="header-right">
          <el-icon><User /></el-icon>
          <span class="username">{{ userInfo?.realName || userInfo?.username }}</span>
          <el-button text @click="$router.push('/profile')">个人中心</el-button>
          <el-button type="danger" text @click="logout">退出登录</el-button>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="dashboard-main">
        <!-- 统计卡片 -->
        <el-row :gutter="20" class="stat-row">
          <el-col :span="6" v-for="item in stats" :key="item.title">
            <el-card :shadow="item.shadow" class="stat-card" :style="{ borderLeft: `4px solid ${item.color}` }">
              <div class="stat-inner">
                <div class="stat-info">
                  <p class="stat-label">{{ item.title }}</p>
                  <p class="stat-value">{{ item.value }}</p>
                </div>
                <div class="stat-icon" :style="{ color: item.color }">
                  <el-icon :size="38"><component :is="item.icon" /></el-icon>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 最近理赔 -->
        <el-card class="table-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <h3>最近理赔记录</h3>
              <el-button type="primary" icon="View" @click="$router.push('/claim/list')">
                查看全部
              </el-button>
            </div>
          </template>

          <el-table :data="recentClaims" stripe border align="center" v-loading="loading">
            <el-table-column prop="claimNo" label="理赔单号" />
            <el-table-column prop="claimAmount" label="理赔金额">
              <template #default="{ row }">
                <span class="text-money">¥{{ row.claimAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="submitTime" label="提交时间" />
            <el-table-column prop="status" label="审核状态">
              <template #default="{ row }">
                <el-tag :type="statusTag(row.status)" size="small">{{ statusText[row.status] }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button type="primary" link @click="$router.push(`/claim/detail/${row.id}`)">
                  查看详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { claimApi } from '@/api'
import {
  List,
  Clock,
  Checked,
  Wallet,
  User
} from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

const stats = ref([
  { title: '理赔总数', value: 0, icon: List, color: '#409eff', shadow: 'hover' },
  { title: '待审核', value: 0, icon: Clock, color: '#ff9800', shadow: 'hover' },
  { title: '已通过', value: 0, icon: Checked, color: '#00c48c', shadow: 'hover' },
  { title: '总赔付金额', value: '¥0.00', icon: Wallet, color: '#f56c6c', shadow: 'hover' }
])

const recentClaims = ref([])
const statusText = ['待审核', '已通过', '已驳回']

const statusTag = (status) => {
  if (status === 0) return 'warning'
  if (status === 1) return 'success'
  return 'danger'
}

// 退出登录
const logout = () => {
  localStorage.clear()
  ElMessage.success('退出成功')
  router.push('/login')
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await claimApi.getList({ pageSize: 100 })
    const list = res.data.list || []

    stats.value[0].value = list.length
    stats.value[1].value = list.filter(c => c.status === 0).length
    stats.value[2].value = list.filter(c => c.status === 1).length

    const totalAmount = list.reduce((sum, item) => sum + Number(item.claimAmount || 0), 0)
    stats.value[3].value = `¥${totalAmount.toFixed(2)}`

    recentClaims.value = list.slice(0, 5)
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
/* 整体页面 */
.dashboard-page {
  background: #f5f7fa;
  height: 100vh;
}

/* 顶部导航 */
.dashboard-header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.dashboard-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
}

.username {
  font-weight: 500;
  color: #333;
}

/* 内容区域 */
.dashboard-main {
  padding: 28px 30px;
}

/* 统计卡片 */
.stat-row {
  margin-bottom: 28px;
}

.stat-card {
  border-radius: 10px;
  overflow: hidden;
}

.stat-inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-label {
  font-size: 14px;
  color: #6b7280;
  margin: 0 0 6px 0;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
}



/* 表格卡片 */
.table-card {
  border-radius: 12px;
  overflow: hidden;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

/* 金额高亮 */
.text-money {
  color: #ff7d00;
  font-weight: 600;
}
</style>