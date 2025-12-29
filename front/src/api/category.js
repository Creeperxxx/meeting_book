//导入request.js请求工具
import request from '@/utils/request.js'

// 获取所有分类标签列表
export const categoryListService = () => {
    return request.get('/category')
}

// 获取分类标签详情
export const categoryDetailService = (id) => {
    return request.get('/category/detail?id=' + id)
}

// 新增分类标签
export const addCategoryService = (categoryData) => {
    return request.post('/category', categoryData)
}

// 更新分类标签
export const updateCategoryService = (categoryData) => {
    return request.put('/category', categoryData)
}

// 删除分类标签
export const deleteCategoryService = (id) => {
    return request.delete('/category?id=' + id)
}

