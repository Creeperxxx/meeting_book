export const createUserTool = () => {
  return {
    username: '', // 用户名
    userRole: 'USER', // 用户角色(ADMIN:管理员，USER:普通用户)
    phone: '', // 手机号
    department: '', // 部门
    position: '', // 职位
    // password: '', // 密码
    nickname: '', // 昵称
    email: '', // 邮箱
    userPic: '' // 头像
  }
}


export const createRoomTool = () => {
  return {
    roomname: '', // 会议室名称
    capacity: null, // 容纳人数
    location: '', // 地点
    username: '', // 负责人
    phone: '', // 负责人电话
  }
}

export const createCategoryTool = () => {
  return {
    categoryName: '', // 标签名称
    categoryAlias: '', // 标签别名
  }
}

export const createArticleTool = () => {
  return {
    title: '', // 文章标题
    content: '', // 文章内容
    coverImg: '', // 封面图片URL
    roomId: null, // 关联的会议室ID
    rating: null, // 评分（1-5星）
    state: '已发布' // 发布状态（已发布/草稿）
  }
}