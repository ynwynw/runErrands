import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

// 定义 Store
export const useUserStore = defineStore(
  'user',
  () => {
    const user = ref()
    const token = ref('')
    // 是否登录
    const isLogin = computed(() => token.value !== '')
    // 是否为骑手
    const isRider = computed(() => user.value?.roleFlag === 'rider')

    // 保存用户信息
    const setUserInfo = (val: any) => {
      user.value = val
      token.value = val.token
      console.log(token.value)
    }

    // 清除用户信息
    const clearUserInfo = () => {
      user.value = undefined
      token.value = ''
    }

    // 记得 return
    return {
      user,
      token,
      isLogin,
      isRider,
      setUserInfo,
      clearUserInfo,
    }
  },
  {
    persist: {
      storage: {
        getItem: uni.getStorageSync,
        setItem: uni.setStorageSync,
      },
    },
  },
)
