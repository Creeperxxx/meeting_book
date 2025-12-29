//导入request.js请求工具
import request from '@/utils/request.js'

// 为会议室分配单个标签
export const addCategoryToRoomService = (roomId, categoryId) => {
    return request.post(`/room-category/add?roomId=${roomId}&categoryId=${categoryId}`)
}

// 为会议室分配多个标签
export const addCategoriesToRoomService = (roomId, categoryIds) => {
    return request.post(`/room-category/add-batch?roomId=${roomId}`, categoryIds)
}

// 移除会议室的某个标签
export const removeCategoryFromRoomService = (roomId, categoryId) => {
    return request.delete(`/room-category/remove?roomId=${roomId}&categoryId=${categoryId}`)
}

// 查询会议室的所有标签ID
export const getCategoryIdsByRoomIdService = (roomId) => {
    return request.get(`/room-category/room/${roomId}`)
}

// 查询标签关联的所有会议室ID
export const getRoomIdsByCategoryIdService = (categoryId) => {
    return request.get(`/room-category/category/${categoryId}`)
}

