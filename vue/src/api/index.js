import request from '@/utils/request'

/**
 * @typedef {Object} ApiResponse
 * @property {number} code - 状态码，200表示成功
 * @property {string} message - 提示信息
 * @property {any} data - 业务数据
 */

// ==================== 用户相关 ====================
export const userApi = {
    /**
     * 用户登录
     * @param {{username: string, password: string}} data
     * @returns {Promise<ApiResponse & {data: {token: string, userInfo: object}}>}
     */
    login(data) {
        return request.post('/login', data)
    },
    /**
     * 用户注册
     * @param {{username: string, password: string, realName?: string, phone?: string, idCard?: string}} data
     * @returns {Promise<ApiResponse>}
     */
    register(data) {
        return request.post('/register', data)
    },
    /**
     * 获取用户个人信息
     * @returns {Promise<ApiResponse & {data: import('@/entity/User').User}>}
     */
    getProfile() {
        return request.get('/profile')
    }
}

// ==================== 保单相关 ====================
export const policyApi = {
    /**
     * 获取当前用户的保单列表
     * @returns {Promise<ApiResponse & {data: import('@/entity/Policy').Policy[]}>}
     */
    getList() {
        return request.get('/policy/list')
    }
}

// ==================== 理赔相关 ====================
export const claimApi = {
    /**
     * 获取理赔列表（分页）
     * @param {{pageNum?: number, pageSize?: number, claimNo?: string, status?: number}} params
     * @returns {Promise<ApiResponse & {data: {list: any[], total: number}}>}
     */
    getList(params) {
        return request.get('/claim/list', { params })
    },

    /**
     * 获取理赔详情
     * @param {number|string} id
     * @returns {Promise<ApiResponse & {data: any}>}
     */
    getDetail(id) {
        return request.get(`/claim/detail/${id}`)
    },

    /**
     * 提交理赔申请
     * @param {{policyNo: string, claimDate: string, claimAmount: number, idCard: string, bankCard: string, diagnosis: string}} data
     * @returns {Promise<ApiResponse & {data: {id: number}}>}
     */
    submit(data) {
        return request.post('/claim/submit', data)
    },

    /**
     * 审核理赔
     * @param {{claimId: number, status: number, comment?: string}} data
     * @returns {Promise<ApiResponse>}
     */
    audit(data) {
        return request.post('/claim/audit', data)
    },

    /**
     * 获取理赔材料列表
     * @param {number|string} claimId
     * @returns {Promise<ApiResponse & {data: any[]}>}
     */
    getMaterials(claimId) {
        return request.get(`/claim/material/list/${claimId}`)
    },

    /**
     * 上传理赔材料
     * @param {number|string} claimId
     * @param {File} file
     * @returns {Promise<ApiResponse>}
     */
    uploadMaterial(claimId, file) {
        const formData = new FormData()
        formData.append('claimId', claimId)
        formData.append('file', file)
        return request.post('/claim/material/upload', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        })
    },

    /**
     * 删除理赔材料
     * @param {number|string} id
     * @returns {Promise<ApiResponse>}
     */
    deleteMaterial(id) {
        return request.delete(`/claim/material/${id}`)
    }
}