<template>
  <div class="claim-list-page">
    <!-- 顶部返回栏 -->
    <div class="page-header">
      <el-button text icon="ArrowLeft" @click="$router.push('/dashboard')">
        返回
      </el-button>
      <h2>理赔记录</h2>
    </div>

    <!-- 卡片容器 -->
    <el-card shadow="hover" class="list-card">
      <!-- 头部 -->
      <template #header>
        <div class="card-header">
          <h3>理赔记录列表</h3>
          <el-button type="primary" icon="CirclePlus" @click="$router.push('/claim/apply')">
            申请理赔
          </el-button>
        </div>
      </template>

      <!-- 查询条件 -->
      <div class="search-form">
        <el-form :inline="true" :model="search" class="query-form">
          <el-form-item label="理赔单号">
            <el-input v-model="search.claimNo" clearable placeholder="请输入单号" />
          </el-form-item>
          <el-form-item label="审核状态">
            <el-select style="width: 150px " v-model="search.status" clearable placeholder="全部">
              <el-option label="待审核" :value="0" />
              <el-option label="已通过" :value="1" />
              <el-option label="已驳回" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="loadData">查询</el-button>
            <el-button icon="Refresh" @click="reset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 表格 -->
      <el-table
          :data="list"
          v-loading="loading"
          border
          stripe
          size="default"
          align="center"
      >
        <el-table-column prop="claimNo" label="理赔单号" />
        <el-table-column prop="claimAmount" label="理赔金额">
          <template #default="{ row }">
            <span class="text-money">¥{{ row.claimAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" />
        <el-table-column prop="status" label="审核状态">
          <template #default="{ row }">
            <el-tag :type="tagType(row.status)" size="small">
              {{ statusText[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/claim/detail/${row.id}`)">
              查看详情
            </el-button>
            <el-button
                v-if="row.status === 0 && isAuditor"
                type="success"
                link
                @click="openAudit(row)"
            >
              立即审核
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-box">
        <el-pagination
            v-model:current-page="page"
            v-model:page-size="size"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadData"
            @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" title="理赔审核" width="500px">
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.result">
            <el-radio :value="1">审核通过</el-radio>
            <el-radio :value="2">审核驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input
              v-model="auditForm.comment"
              type="textarea"
              rows="4"
              placeholder="请输入审核意见（驳回必填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="auditVisible = false">取消</el-button>
          <el-button type="primary" @click="doAudit">确认提交</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { claimApi } from '@/api'
import { useUserStore } from '@/stores/user'

const store = useUserStore()
const isAuditor = computed(() => store.userInfo?.role === 1 || store.userInfo?.role === 2)

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)
const search = ref({ claimNo: '', status: '' })

const auditVisible = ref(false)
const auditForm = ref({ result: 1, comment: '' })
let currentClaim = null

// 状态文本
const statusText = ['待审核', '已通过', '已驳回']
const tagType = (status) => {
  if (status === 0) return 'warning'
  if (status === 1) return 'success'
  return 'danger'
}

// 加载列表
const loadData = async () => {
  loading.value = true
  try {
    const res = await claimApi.getList({
      pageNum: page.value,
      pageSize: size.value,
      ...search.value
    })
    list.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (err) {
    ElMessage.error('获取理赔列表失败')
  } finally {
    loading.value = false
  }
}

// 重置
const reset = () => {
  search.value = { claimNo: '', status: '' }
  page.value = 1
  loadData()
}

// 打开审核
const openAudit = (row) => {
  currentClaim = row
  auditForm.value = { result: 1, comment: '' }
  auditVisible.value = true
}

// 执行审核
const doAudit = async () => {
  if (auditForm.value.result === 2 && !auditForm.value.comment.trim()) {
    ElMessage.warning('驳回必须填写意见')
    return
  }
  try {
    await claimApi.audit({
      claimId: currentClaim.id,
      status: auditForm.value.result,
      comment: auditForm.value.comment
    })
    ElMessage.success('审核完成')
    auditVisible.value = false
    loadData()
  } catch {
    ElMessage.error('审核失败')
  }
}

onMounted(loadData)
</script>

<style scoped>
/* 页面容器 */
.claim-list-page {
  padding: 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

/* 顶部返回栏 */
.page-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: #303133;
}

/* 卡片 */
.list-card {
  border-radius: 12px;
  overflow: hidden;
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

/* 查询表单 */
.search-form {
  background: #fafbfc;
  padding: 16px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

/* 金额高亮 */
.text-money {
  color: #ff7d00;
  font-weight: 600;
}

/* 分页 */
.pagination-box {
  text-align: right;
  margin-top: 20px;
}

/* 弹窗底部 */
.dialog-footer {
  text-align: right;
}
</style>