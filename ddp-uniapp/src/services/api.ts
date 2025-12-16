import request from './index'

/**
 * 登录
 * @param data
 * @returns
 */
export function loginAPI(data: any) {
  return request({
    url: 'login',
    method: 'post',
    data,
  })
}

/**
 * 注册
 * @param data
 * @returns
 */
export function registerAPI(data: any) {
  return request({
    url: 'register',
    method: 'post',
    data,
  })
}

/**
 * 获取公告列表
 * @returns
 */
export function getNoticeListAPI() {
  return request({
    url: 'notice/list',
    method: 'get',
  })
}

/**
 * 获取订单列表
 * @param params
 * @returns
 */
export function getOrderListAPI(params: any) {
  return request({
    url: `orders/page?pageNum=${params.pageNum}&pageSize=${params.pageSize}`,
    method: 'get',
  })
}

/**
 * 获取轮播图列表
 * @returns
 */
export function getBannerListAPI() {
  return request({
    url: 'banner/list',
    method: 'get',
  })
}

/**
 * 获取待接单订单列表
 * @param params
 * @returns
 */
export function getPendingOrdersAPI(params: any) {
  return request({
    url: `orders/pending?pageNum=${params.pageNum}&pageSize=${params.pageSize}`,
    method: 'get',
  })
}

/**
 * 获取待接单订单列表(带排序)
 * @param params 查询参数
 * @returns 订单列表
 */
export function getPendingOrdersWithSortAPI(params: {
  pageNum: number
  pageSize: number
  name?: string
  timeSort?: string
  priceSort?: string
}) {
  const { pageNum, pageSize, name = '', timeSort = '', priceSort = '' } = params
  return request({
    url: `orders/pending/sort?pageNum=${pageNum}&pageSize=${pageSize}&name=${name}&timeSort=${timeSort}&priceSort=${priceSort}`,
    method: 'get',
  })
}

// 订单相关接口
export const orderAddAPI = (data: any) => {
  return request({
    url: 'orders/add',
    method: 'POST',
    data,
  })
}

/**
 * 获取订单详情
 * @param id 订单ID
 * @returns 订单详情
 */
export const orderGetByIdAPI = (id: number) => {
  return request({
    url: `orders/${id}`,
    method: 'GET',
  })
}

/**
 * 骑手接单
 * @param orderId 订单ID
 * @param userId 骑手ID
 * @returns 接单结果
 */
export const acceptOrderAPI = (orderId: number, userId: number) => {
  return request({
    url: `orders/accept?orderId=${orderId}&userId=${userId}`,
    method: 'GET',
  })
}

// 地址相关接口
export const addressGetByUserIdAPI = (userId: number) => {
  return request({
    url: `address/getByUserId?userId=${userId}`,
    method: 'get',
  })
}

export const addressAddAPI = (data: any) => {
  return request({
    url: 'address/add',
    method: 'POST',
    data,
  })
}

export const addressEditAPI = (id: number, data: any) => {
  return request({
    url: `address/edit?id=${id}`,
    method: 'POST',
    data,
  })
}

export const addressDelAPI = (id: number) => {
  return request({
    url: `address/del?id=${id}`,
    method: 'GET',
  })
}

/**
 * 编辑用户信息
 * @param data 用户信息
 * @returns
 */
export function editUserInfoAPI(data: any) {
  return request({
    url: 'user/edit',
    method: 'POST',
    data,
  })
}

/**
 * 提交骑手认证
 * @param data 认证信息
 * @returns
 */
export function submitCertificationAPI(data: any) {
  return request({
    url: 'certification/add',
    method: 'POST',
    data,
  })
}

/**
 * 编辑骑手认证
 * @param data 认证信息
 * @returns
 */
export function editCertificationAPI(data: any) {
  return request({
    url: 'certification/edit',
    method: 'POST',
    data,
  })
}

/**
 * 获取用户认证信息
 * @param userId 用户ID
 * @returns 认证信息
 */
export function getCertificationByUserIdAPI(userId: number) {
  return request({
    url: `certification/getByUserId?userId=${userId}`,
    method: 'GET',
  })
}

/**
 * 获取用户或骑手的订单列表
 * @param params 查询参数
 * @returns 订单列表
 */
export const getUserOrdersAPI = (params: {
  pageNum: number
  pageSize: number
  userId?: number
  acceptId?: number
}) => {
  const { pageNum, pageSize, userId, acceptId } = params
  let url = `orders/user?pageNum=${pageNum}&pageSize=${pageSize}`
  if (userId) url += `&userId=${userId}`
  if (acceptId) url += `&acceptId=${acceptId}`
  return request({
    url,
    method: 'GET',
  })
}

/**
 * 编辑订单状态
 * @param id 订单ID
 * @param data 订单数据
 * @returns
 */
export const editOrderAPI = (id: number, data: any) => {
  return request({
    url: `orders/edit?id=${id}`,
    method: 'POST',
    data,
  })
}

/**
 * 删除订单
 * @param id 订单ID
 * @returns 删除结果
 */
export const deleteOrderAPI = (id: number) => {
  return request({
    url: `orders/${id}`,
    method: 'DELETE',
  })
}

/**
 * 确认收货并支付骑手
 * @param id 订单ID
 * @returns 确认结果
 */
export const confirmDeliveryAPI = (id: number) => {
  return request({
    url: `orders/confirmDelivery/${id}`,
    method: 'GET',
  })
}

/**
 * 新增评价
 * @param data 评价信息
 * @returns 评价ID
 */
export const addCommentAPI = (data: {
  userId: number
  orderId: number
  star: number
  content: string
}) => {
  return request({
    url: 'comment/add',
    method: 'POST',
    data,
  })
}

/**
 * 获取评价列表
 * @param params 查询参数
 * @returns 评价列表
 */
export const getCommentListAPI = (params: {
  pageNum: number
  pageSize: number
  userId?: number
}) => {
  return request({
    url: 'comment/page',
    method: 'GET',
    params,
  })
}

/**
 * 根据用户ID或骑手ID获取评价列表
 * @param params 查询参数
 * @returns 评价列表
 */
export const getCommentByUserOrRiderAPI = (params: {
  pageNum: number
  pageSize: number
  userId?: number
  riderId?: number
}) => {
  const { pageNum, pageSize, userId, riderId } = params
  let url = `comment/queryByUserOrRider?pageNum=${pageNum}&pageSize=${pageSize}`
  if (userId) url += `&userId=${userId}`
  if (riderId) url += `&riderId=${riderId}`
  return request({
    url,
    method: 'GET',
  })
}

/**
 * 删除评价
 * @param id 评价ID
 * @returns 删除结果
 */
export const deleteCommentAPI = (id: number) => {
  return request({
    url: `comment/del?id=${id}`,
    method: 'GET',
  })
}

// 钱包相关接口
interface RecordItem {
  id: number
  userId: number
  money: number
  content: string
  type: string
  createTime: string
  updateTime: string
}

interface RecordsPageResult {
  records: RecordItem[]
  total: number
  current: number
  size: number
}

interface ApiResponse<T> {
  code: number
  data: T
  msg?: string
  description?: string
}

/**
 * 分页查询收支明细
 */
export const getRecordsPageAPI = (params: {
  pageNum: number
  pageSize: number
  userId?: number
  createTime?: string
}) => {
  return request<ApiResponse<RecordsPageResult>>({
    method: 'GET',
    url: 'records/page',
    data: params,
  })
}

/**
 * 新增收支记录
 */
export const addRecordAPI = (data: {
  userId: number
  money: number
  content: string
  type: string
}) => {
  return request<ApiResponse<number>>({
    method: 'POST',
    url: 'records/add',
    data,
  })
}

/**
 * 删除收支记录
 */
export const deleteRecordAPI = (id: number) => {
  return request<ApiResponse<boolean>>({
    method: 'GET',
    url: 'records/del',
    data: { id },
  })
}

// 用户相关接口
interface UserLoginVO {
  id: number
  username: string
  nickName: string
  age: number
  gender: number
  avatar: string
  profile: string
  roleFlag: string
  account: number
  token: string
}

/**
 * 获取当前登录用户信息
 * @returns 用户信息
 */
export const getCurrentUserInfoAPI = () => {
  return request<ApiResponse<UserLoginVO>>({
    url: 'user/current',
    method: 'GET',
  })
}

/**
 * 获取骑手排行榜
 * @param limit 获取数量
 * @returns 排行榜数据
 */
export const getRiderRankingAPI = (limit: number = 10) => {
  return request({
    url: `user/ranking?limit=${limit}`,
    method: 'GET',
  })
}
