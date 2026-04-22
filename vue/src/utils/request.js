import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
    baseURL: '/api',
    timeout: 30000
})

request.interceptors.request.use(config => {
    const path = config.url.split('?')[0]
    if (!path.includes('login') && !path.includes('register')) {
        const token = localStorage.getItem('token')
        console.log('请求路径:', path)
        console.log('从localStorage获取的token:', token)
        if (token) {
            config.headers.Authorization = 'Bearer ' + token
            console.log('设置Authorization头:', config.headers.Authorization)
        }
    }
    return config
})

request.interceptors.response.use(
    response => response.data,
    error => {
        if (error.response?.status === 401) {
            ElMessage.error('登录已过期')
            localStorage.clear()
            location.href = '/login'
        } else {
            ElMessage.error(error.message || '网络错误')
        }
        return Promise.reject(error)
    }
)

export default request