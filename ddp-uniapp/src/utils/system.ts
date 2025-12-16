import Config from '../config/index.js'
import dayjs from 'dayjs'

/** 获取图片的全路径 */
export const getImageUrl = (url: string) => {
  return Config.baseUrl + url
}

/** 格式化时间 */
export const parseTimeToYMD = (date: string) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD')
}

/** 格式化时间 */
export const parseDateTime = (date: string) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

/** 格式化时间 */
export const parseDateTimeHM = (date: string) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}
