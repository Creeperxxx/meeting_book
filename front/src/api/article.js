//导入request.js请求工具
import request from '@/utils/request.js'

// 发布心得文章
export const addArticleService = (articleData) => {
    return request.post('/article', articleData)
}

// 心得列表查询（支持按会议室、评分、状态筛选）
export const articleListService = (params) => {
    return request.get('/article', { params })
}

// 获取文章详情
export const articleDetailService = (id) => {
    return request.get(`/article/${id}`)
}

// 根据会议室ID查询该会议室的所有心得
export const articleListByRoomIdService = (roomId) => {
    return request.get(`/article/room/${roomId}`)
}

// 编辑心得
export const updateArticleService = (articleData) => {
    return request.put('/article', articleData)
}

// 删除心得
export const deleteArticleService = (id) => {
    return request.delete(`/article/${id}`)
}

// 查询当前用户发布的所有心得
export const myArticleListService = (params) => {
    return request.get('/article/my', { params })
}

