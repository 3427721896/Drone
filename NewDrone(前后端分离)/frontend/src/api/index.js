import axios from 'axios'
//数据层，管理后端接口请求。装Axios配置。Axios是一个基于Promise的 HTTP客户端，适用于浏览器和 Node.js。

const http = axios.create({ //创建 Axios 实例。
  baseURL: '', //基础 URL。根据实际情况设置，如 '/api'。
  timeout: 30000, //请求超时时间，单位毫秒。
  withCredentials: true // 允许携带跨域请求的凭证（如 cookies）。根据后端配置决定是否需要。
})

http.interceptors.response.use(//响应拦截器，处理全局错误。
  response => response, //正确响应直接返回数据。
  error => {
    if (error.response && error.response.status === 401) {
      // 未授权（登录过期），清除用户信息并跳转到登录页。
      sessionStorage.removeItem('currentUser')
      window.location.hash = '#/login'
    }
    return Promise.reject(error)
  }
)

export function login(username, password, rememberMe) { //用户登录。
  const params = new URLSearchParams()
  params.append('username', username)
  params.append('password', password)
  params.append('rememberMe', rememberMe || false)
  return http.post('/doLogin', params)
}

export function logout() { //用户登出。
  return http.post('/logout')
}

export function getCurrentUser() { //获取当前登录用户信息。
  return http.get('/user/current')
}

export function getDroneList(params) { //获取无人机列表。
  return http.get('/drone/list', { params })
}

export function getDroneById(id) { //获取单个无人机详情。
  return http.get('/drone/detail/' + id)
}

export function saveDrone(data) { //保存或更新无人机信息。
  return http.post('/drone/save', data)
}

export function deleteDrone(id) { //删除单个无人机。
  return http.delete('/drone/delete/' + id)
}

export function deleteDroneBatch(ids) { //批量删除无人机。
  return http.post('/drone/deleteBatch', null, { params: { ids: ids }, paramsSerializer: { indexes: null } })
}

export function generateDroneAttributes(droneName, manufacturer) { //AI 生成无人机属性。
  const params = new URLSearchParams()
  params.append('droneName', droneName)
  if (manufacturer) {
    params.append('manufacturer', manufacturer)
  }
  return http.post('/drone/generate', params)
}

export function checkSerialNumber(serialNumber, excludeId) { //检查序列号是否重复。
  return http.get('/drone/checkSerialNumber', { params: { serialNumber, excludeId } })
}

export function getAllDrones() { //获取所有无人机。
  return http.get('/drone/all')
}

export function getStatistics() { //获取统计数据。
  return http.get('/api/drones/statistics')
}

export default http