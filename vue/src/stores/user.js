import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
    const token = ref(localStorage.getItem('token') || '')
    let userInfoTemp = null
    try {
        userInfoTemp = JSON.parse(localStorage.getItem('userInfo') || 'null')
    } catch (e) {
        userInfoTemp = null
    }
    const userInfo = ref(userInfoTemp)

    const setToken = (t) => {
        token.value = t
        localStorage.setItem('token', t)
    }

    const setUserInfo = (info) => {
        userInfo.value = info
        localStorage.setItem('userInfo', JSON.stringify(info))
    }

    const logout = () => {
        token.value = ''
        userInfo.value = null
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
    }

    return { token, userInfo, setToken, setUserInfo, logout }
})