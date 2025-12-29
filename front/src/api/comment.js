//导入request.js请求工具
import request from '@/utils/request.js'

// 发表评论
export const addCommentService = (commentData) => {
    return request.post('/comment', commentData)
}

// 根据文章ID查询评论列表
export const commentListService = (articleId) => {
    return request.get(`/comment/article/${articleId}`)
}

// 编辑评论
export const updateCommentService = (commentData) => {
    return request.put('/comment', commentData)
}

// 删除评论
export const deleteCommentService = (id) => {
    return request.delete(`/comment/${id}`)
}

// 获取评论详情
export const commentDetailService = (id) => {
    return request.get(`/comment/${id}`)
}