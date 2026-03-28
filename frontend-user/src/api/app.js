import request from './request'

// 获取APP列表
export function getAppList(params) {
  return request.get('/apps', { params })
}

// 获取APP详情
export function getAppDetail(id) {
  return request.get(`/apps/${id}`)
}

// 获取分类列表
export function getCategories() {
  return request.get('/apps/categories')
}

// 获取版本列表
export function getVersionList(appId, params) {
  return request.get(`/apps/${appId}/versions`, { params })
}

// 获取下载信息
export function getDownloadInfo(versionId) {
  return request.get(`/download/${versionId}/info`)
}

// 下载文件 - 返回带token的下载URL
export function downloadFile(versionId) {
  const token = localStorage.getItem('token')
  if (token) {
    return `/api/download/${versionId}?token=${token}`
  }
  return `/api/download/${versionId}`
}

// 用户登录
export function login(data) {
  return request.post('/user/login', data)
}

// 用户注册
export function register(data) {
  return request.post('/user/register', data)
}

// 获取下载历史
export function getDownloadHistory(params) {
  return request.get('/download/history', { params })
}

// 确认下载成功（记录下载）
export function confirmDownload(versionId) {
  return request.post(`/download/${versionId}/confirm`)
}
