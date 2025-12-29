//导入request.js请求工具
import request from '@/utils/request.js'

// //获取会议室详细信息
// export const roomInfoService = ()=>{
//     return request.get('/room/roomInfo')
// }

// 修改会议室信息
export const roomInfoUpdateService = (roomInfoData)=>{
   return request.put('/room/update', roomInfoData)
}

// 会议室列表查询
export const roomListService = (params)=>{
    // 处理categoryIds数组
    // Spring Boot的@RequestParam List<Integer>可以接收 categoryIds=1&categoryIds=2 格式
    // 如果categoryIds是空数组，删除该参数
    if (params.categoryIds && Array.isArray(params.categoryIds) && params.categoryIds.length === 0) {
        delete params.categoryIds
    }
    // axios会将数组自动转换为 categoryIds=1&categoryIds=2 格式（需要配置paramsSerializer）
    // 或者手动转换为逗号分隔的字符串
    // 这里先尝试数组格式，如果后端不支持，可以改为字符串格式
    return request.get('/room/list', {
        params: params,
        paramsSerializer: {
            indexes: null // 使用 categoryIds=1&categoryIds=2 而不是 categoryIds[]=1&categoryIds[]=2
        }
    })
 }

// 新增会议室
 export const addRoomService = (roomData)=>{
    return  request.post('/room/add', roomData)
 }


 // 删除会议室
export const deleteRoomService = (id)=>{
    return request.delete('/room/delete?id='+id)
}