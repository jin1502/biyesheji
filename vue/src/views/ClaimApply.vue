<template>
  <div class="claim-apply-page">
    <!-- 顶部返回栏 -->
    <div class="page-header">
      <el-button text icon="ArrowLeft" @click="$router.back()">
        返回
      </el-button>
      <h2>申请理赔</h2>
    </div>

    <!-- 表单卡片 -->
    <div class="form-card">
      <el-form
          :model="form"
          label-width="110px"
          label-position="right"
          @submit.prevent="submit"
      >
        <el-form-item label="保单类型" required>
          <el-select v-model="form.policyType" placeholder="请选择保单类型" style="width: 100%">
            <el-option label="人身保险" value="人身保险" />
            <el-option label="人寿保险" value="人寿保险" />
            <el-option label="健康保险" value="健康保险" />
            <el-option label="意外保险" value="意外保险" />
            <el-option label="财产保险" value="财产保险" />
          </el-select>
        </el-form-item>

        <el-form-item label="出险日期" required>
          <el-date-picker
              v-model="form.claimDate"
              type="date"
              placeholder="选择出险日期"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="理赔金额" required>
          <div style="display: flex; align-items: center; width: 100%;">

            <el-button  type="info" plain   style="margin-right: 2px;" :disabled="(form.claimAmount || 0) < 1000" @click="form.claimAmount = Math.max(0, (form.claimAmount || 0) - 1000)">-1000</el-button>
            

            <el-input-number
                v-model="form.claimAmount"
                :min="0"
                :step="10"
                :precision="2"
                placeholder="请输入理赔金额"
                style="flex: 1;"
            />
            

            <el-button  type="info" plain style="margin-left: 2px;" @click="form.claimAmount = (form.claimAmount || 0) + 1000">+1000</el-button>
          </div>
        </el-form-item>

        <el-form-item label="手机号">
          <el-input v-model="userPhone" disabled placeholder="系统自动获取" />
        </el-form-item>

        <el-form-item label="身份证号">
          <el-input v-model="userIdCard" disabled placeholder="系统自动获取" />
        </el-form-item>

        <el-form-item label="银行卡号" required>
          <el-input v-model="form.bankCard" placeholder="请输入银行卡号" />
        </el-form-item>

        <el-form-item label="申请原因" required>
          <el-input
              v-model="form.diagnosis"
              type="textarea"
              :rows="4"
              placeholder="请详细描述申请原因"
          />
        </el-form-item>

        <el-form-item label="理赔材料">
          <el-upload
              :on-change="handleFileChange"
              :file-list="fileList"
              multiple
              type="drag"
              accept=".jpg,.png,.pdf"
          >
            <template #trigger>
              <el-button type="primary">点击上传</el-button>
            </template>

          </el-upload>
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              native-type="submit"
              :loading="loading"
              style="width: 100%; padding: 10px 0"
          >
            {{ loading ? '提交中...' : '提交理赔申请' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { policyApi, claimApi, userApi } from '@/api'

const router = useRouter()
const policies = ref([])
const fileList = ref([])
const loading = ref(false)
const userPhone = ref('')
const userIdCard = ref('')
const userInfo = ref({})

const form = reactive({
  policyType: '人身保险',
  claimDate: new Date().toISOString().split('T')[0],
  claimAmount: 0,
  bankCard: '',
  diagnosis: ''
})

// 手机号脱敏
const maskPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

// 身份证号脱敏
const maskIdCard = (idCard) => {
  if (!idCard) return ''
  return idCard.replace(/(\d{6})\d{8}(\d{4})/, '$1********$2')
}

// 获取当前用户信息
const loadUserInfo = async () => {
  try {
    const res = await userApi.getProfile()
    console.log('获取到用户信息:', res)
    if (res && res.data) {
      userInfo.value = res.data
      userPhone.value = maskPhone(res.data.phone || '')
      userIdCard.value = maskIdCard(res.data.idCard || '')
    }
  } catch (err) {
    console.error('获取用户信息失败:', err)
  }
}

// 组件加载时获取用户信息
onMounted(() => {
  loadUserInfo()
})

// 文件上传
const handleFileChange = (file) => {
  fileList.value.push(file)
}

// 提交申请
const submit = async () => {
  // 表单验证
  if (!form.policyType) {
    ElMessage.error('请选择保单类型')
    return
  }
  if (!form.claimDate) {
    ElMessage.error('请选择出险日期')
    return
  }
  if (!form.claimAmount || form.claimAmount <= 0) {
    ElMessage.error('请输入有效的理赔金额')
    return
  }
  if (!form.bankCard) {
    ElMessage.error('请输入银行卡号')
    return
  }
  if (!form.diagnosis) {
    ElMessage.error('请输入申请原因')
    return
  }

  loading.value = true
  try {
    console.log('开始提交理赔申请，表单数据:', form)
    const res = await claimApi.submit(form)
    console.log('提交成功，返回结果:', res)
    console.log('返回结果类型:', typeof res)
    console.log('返回结果.code:', res.code)
    console.log('返回结果.message:', res.message)
    console.log('返回结果.data:', res.data)
    console.log('返回结果.data?.id:', res.data?.id)
    console.log('返回结果本身是否有id:', res.id)
    // 检查 res 是否是一个数字
    if (typeof res === 'number') {
            const claimId = res
            console.log('res 是一个数字，直接作为 claimId:', claimId)
            console.log('claimId 类型:', typeof claimId)
            
            if (!claimId) {
                throw new Error('未获取到理赔ID')
            }
            
            // 上传材料
            if (fileList.value.length > 0) {
                console.log('开始上传材料，文件数量:', fileList.value.length)
                for (const file of fileList.value) {
                    await claimApi.uploadMaterial(claimId, file.raw, userInfo.value.id)
                }
                console.log('材料上传完成')
            }
            
            ElMessage.success('提交成功')
            router.push(`/claim/detail/${claimId}`)
        } else {
            // 检查 res 是否是 Result 对象
            if (res.code && res.data) {
                // 如果是 Result 对象，从 res.data 中获取 id
                const claimId = res.data?.id
                console.log('res 是 Result 对象，从 res.data 中获取 claimId:', claimId)
                console.log('claimId 类型:', typeof claimId)
                
                if (!claimId) {
                    throw new Error('未获取到理赔ID')
                }
                
                // 上传材料
                if (fileList.value.length > 0) {
                    console.log('开始上传材料，文件数量:', fileList.value.length)
                    for (const file of fileList.value) {
                        await claimApi.uploadMaterial(claimId, file.raw, userInfo.value.id)
                    }
                    console.log('材料上传完成')
                }
                
                ElMessage.success('提交成功')
                router.push(`/claim/detail/${claimId}`)
            } else {
            // 否则，尝试从 res 中直接获取 id
            const claimId = res.data?.id || res.id
            console.log('获取到 claimId:', claimId)
            console.log('claimId 类型:', typeof claimId)
            
            if (!claimId) {
                throw new Error('未获取到理赔ID')
            }
            
            // 上传材料
            if (fileList.value.length > 0) {
                console.log('开始上传材料，文件数量:', fileList.value.length)
                for (const file of fileList.value) {
                    await claimApi.uploadMaterial(claimId, file.raw, userInfo.value.id)
                }
                console.log('材料上传完成')
            }
            
            ElMessage.success('提交成功')
            router.push(`/claim/detail/${claimId}`)
        }
        }
  } catch (err) {
    console.error('提交失败:', err)
    const errorMsg = err.response?.data?.message || err.message || '提交失败，请重试'
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}

// 加载保单 - 已移除，现在直接选择保单类型
</script>

<style scoped>
/* 页面容器 */
.claim-apply-page {
  max-width: 750px;
  margin: 30px auto;
  padding: 0 20px;
}

/* 顶部栏 */
.page-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 25px;
}

.page-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: #303133;
}

/* 表单卡片 */
.form-card {
  background: #fff;
  border-radius: 12px;
  padding: 35px 30px;
  box-shadow: 0 2px 15px rgba(0, 0, 0, 0.06);
}
</style>