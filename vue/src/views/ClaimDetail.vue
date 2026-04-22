<template>
  <div class="claim-detail-page" v-loading="loading">
    <!-- 顶部返回栏 -->
    <div class="page-header">
      <el-button text icon="ArrowLeft" @click="$router.push('/claim/list')">
        返回
      </el-button>
      <h2>理赔详情</h2>
    </div>

    <!-- 信息卡片 -->
    <div class="detail-card" v-if="detail">
      <el-descriptions
          :column="2"
          border
          size="large"
          title="理赔基本信息"
      >
        <el-descriptions-item label="理赔单号">
          <span class="text-blue">{{ detail.claimNo }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="statusTag(detail.status)" size="small">
            {{ statusText(detail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="理赔金额">
          <span class="text-orange">¥{{ detail.claimAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="出险日期">
          {{ detail.claimDate }}
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">
          {{ detail.submitTime }}
        </el-descriptions-item>
        <el-descriptions-item label="审核时间">
          {{ detail.auditTime || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="身份证号码">
          {{ maskIdCard(detail.idCard) }}
        </el-descriptions-item>
        <el-descriptions-item label="银行卡号码">
          {{ maskBankCard(detail.bankCard) }}
        </el-descriptions-item>
        <el-descriptions-item label="申请原因" :span="2">
          <div class="text-desc">{{ detail.diagnosis }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="理赔材料" :span="2">
          <div class="text-desc">
            <div v-if="materials && materials.length > 0">
              <div v-for="m in materials" :key="m?.id" class="material-item" v-if="m">
                <el-icon><Document /></el-icon>
                <a :href="`/claim/material/view/${m.id}`" target="_blank" class="file-name">
                  {{ m.fileName }}
                </a>
                <div class="operate">
                  <el-button
                      v-if="isOwner && detail.status === 0"
                      type="danger"
                      size="small"
                      @click="delMaterial(m.id)"
                  >
                    删除
                  </el-button>
                </div>
              </div>
            </div>
            <div v-else class="empty-material">
              暂无理赔材料
            </div>
            <!-- 上传按钮 -->
            <div class="upload-area" v-if="isOwner && detail.status === 0">
              <el-upload
                  :before-upload="uploadMaterial"
                  action="#"
                  :show-file-list="false"
              >
                <el-button type="primary" icon="Upload">
                  上传理赔材料
                </el-button>
              </el-upload>
            </div>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="审核意见" :span="2">
          <div class="text-desc">{{ detail.auditComment || '-' }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </div>

    <!-- 审核按钮 -->
    <div class="audit-box" v-if="isAuditor && detail && detail.status === 0">
      <el-button type="success" size="default" @click="audit(1)">
        <el-icon><Check /></el-icon>审核通过
      </el-button>
      <el-button type="danger" size="default" @click="audit(2)">
        <el-icon><Close /></el-icon>审核驳回
      </el-button>
    </div>

    <!-- 空状态提示 -->
    <div v-if="!loading && !detail" class="empty-state">
      <el-empty description="暂无数据" />
    </div>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditDialogVisible" title="审核意见" width="500px">
      <el-input
          v-model="auditComment"
          type="textarea"
          rows="3"
          placeholder="请输入驳回原因"
      />
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="auditDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAudit">确定提交</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { claimApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Close, Document, Upload } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const detail = ref(null)
const materials = ref([])
const loading = ref(false)
const auditDialogVisible = ref(false)
const auditComment = ref('')
let auditResult = 1

const isOwner = computed(() => detail.value?.userId === userStore.userInfo?.id)
const isAuditor = computed(() => userStore.userInfo?.role === 1 || userStore.userInfo?.role === 2)

const statusText = (status) => ({ 0: '待审核', 1: '已通过', 2: '已驳回' }[status])
const statusTag = (status) => ({ 0: 'warning', 1: 'success', 2: 'danger' }[status])
const maskIdCard = (id) => id ? id.slice(0,6) + '********' + id.slice(-4) : ''
const maskBankCard = (card) => card ? card.slice(0,4) + '****' + card.slice(-4) : ''

const loadDetail = async () => {
  loading.value = true
  try {
    const id = Number(route.params.id)
    console.log('路由参数 id:', route.params.id, '转换后:', id)
    if (!id) {
      ElMessage.error('无效的理赔单号')
      return
    }
    const res = await claimApi.getDetail(id)
    console.log('API 返回数据:', res)
    // 根据后端返回的数据结构调整
    detail.value = res.data || res
    console.log('detail 赋值后:', detail.value)
    // 获取材料列表
    const matRes = await claimApi.getMaterials(id)
    materials.value = matRes.data || matRes || []
  } catch (err) {
    console.error('获取理赔详情失败:', err)
    ElMessage.error('获取理赔详情失败')
  } finally {
    loading.value = false
  }
}

const uploadMaterial = async (file) => {
  try {
    await claimApi.uploadMaterial(detail.value.id, file)
    ElMessage.success('上传成功')
    loadDetail()
  } catch (err) {
    ElMessage.error('上传失败')
  }
  return false
}

const delMaterial = async (id) => {
  await ElMessageBox.confirm('确认删除该材料？', '提示')
  await claimApi.deleteMaterial(id)
  ElMessage.success('删除成功')
  loadDetail()
}



const audit = (result) => {
  if (result === 2) {
    auditResult = 2
    auditDialogVisible.value = true
  } else {
    submitAuditResult(1, '')
  }
}

const submitAuditResult = async (status, comment) => {
  try {
    await claimApi.audit({ claimId: detail.value.id, status, comment })
    ElMessage.success('审核完成')
    router.push('/claim/list')
  } catch (err) {
    ElMessage.error('审核失败')
  }
}

const submitAudit = () => {
  if (!auditComment.value.trim()) {
    ElMessage.warning('请填写驳回原因')
    return
  }
  submitAuditResult(2, auditComment.value)
  auditDialogVisible.value = false
}

onMounted(loadDetail)

// 监听路由参数变化，当id变化时重新加载数据
watch(() => route.params.id, (newId, oldId) => {
  if (newId && newId !== oldId) {
    loadDetail()
  }
})
</script>

<style scoped>
/* 页面容器 */
.claim-detail-page {
  max-width: 900px;
  margin: 30px auto;
  padding: 0 20px;
}

/* 顶部栏 */
.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 25px;
}

.page-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: #303133;
}

/* 卡片通用样式 */
.detail-card,
.material-card {
  background: #fff;
  border-radius: 12px;
  padding: 28px 30px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

/* 文字高亮 */
.text-blue {
  color: #409eff;
  font-weight: 500;
}

.text-orange {
  color: #ff7d00;
  font-weight: 600;
}

.text-desc {
  line-height: 1.6;
  color: #444;
}

.material-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 12px;
  background: #f9fafb;
  border-radius: 6px;
  margin-bottom: 8px;
}

.file-name {
  flex: 1;
  color: #409eff;
  text-decoration: none;
}

.upload-area {
  margin-top: 12px;
  text-align: left;
}

.empty-material {
  padding: 20px 0;
  color: #999;
}

/* 审核按钮区 */
.audit-box {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 10px;
}

/* 弹窗底部 */
.dialog-footer {
  text-align: right;
}

/* 空状态 */
.empty-state {
  padding: 60px 0;
}
</style>