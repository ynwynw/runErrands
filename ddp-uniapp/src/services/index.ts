// 全局请求封装
import { useUserStore } from '@/stores'

const base_url = 'http://localhost:8080/api/'
// 请求超出时间
const timeout = 5000

export interface ApiResponse<T = any> {
  code: number
  data: T
  msg?: string
  description?: string
}

// 需要修改token，和根据实际修改请求头
export default (params: any) => {
  const user = useUserStore().user
  const url = params.url
  const method = params.method || 'get'
  const data = params.data || {}
  let header = {
    'source-client': 'miniapp',
    'Content-Type': 'application/json;charset=UTF-8',
    Authorization: useUserStore()?.token || '',
    ...params.header,
  }
  if (method === 'post') {
    header = {
      ...header,
      'Content-Type': 'application/json', // 自定义，跟后台约定好传什么格式的
    }
  }
  return new Promise((resolve, reject) => {
    uni.request({
      url: base_url + url,
      method: method,
      header: header,
      data: data,
      timeout,
      success(response) {
        const res = response.data
        // 根据返回的状态码做出对应的操作
        //获取成功
        if (res.code === 200) {
          resolve(res)
        } else {
          uni.clearStorageSync()
          // 只处理需要登录的情况
          if (res.code === 520) {
            uni.showModal({
              title: '提示',
              content: '请登录',
              showCancel: false,
              success() {
                setTimeout(() => {
                  uni.navigateTo({
                    url: '/pages/login/login',
                  })
                }, 1000)
              },
            })
          }
          // 其他错误码直接返回响应数据，由业务层处理
          resolve(res)
        }
      },
      fail(err) {
        console.log(err)
        if (err.errMsg.indexOf('request:fail') !== -1) {
          uni.showToast({
            title: '网络异常',
            icon: 'error',
            duration: 2000,
          })
        } else {
          uni.showToast({
            title: '未知异常',
            duration: 2000,
          })
        }
        reject(err)
      },
      complete() {
        // 不管成功还是失败都会执行
        uni.hideLoading()
        uni.hideToast()
      },
    })
  }).catch(() => {})
}
