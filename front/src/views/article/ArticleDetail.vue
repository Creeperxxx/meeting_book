<script setup>
  import { ref, onMounted } from 'vue'
  import { articleDetailService, deleteArticleService } from '@/api/article.js'
  import { roomListService } from '@/api/room.js'
  import { addCommentService, commentListService, updateCommentService, deleteCommentService } from '@/api/comment.js'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { Edit, Delete } from '@element-plus/icons-vue'
  import { useRouter, useRoute } from 'vue-router'
  import useUserInfoStore from '@/stores/userInfo.js'

  const router = useRouter()
  const route = useRoute()
  const userInfoStore = useUserInfoStore();
  const userInfo = ref({...userInfoStore.info})

  const articleId = ref(route.params.id)
  const article = ref({})
  const roomList = ref([])
  // 评论相关数据
  const comments = ref([])
  const commentContent = ref('')
  const editingCommentId = ref(null)
  const editingContent = ref('')

  // 获取文章详情
  const getArticleDetail = async () => {
    try {
      const result = await articleDetailService(articleId.value)
      if (result?.code === 0) {
        article.value = result.data
        // 获取会议室信息
        await getRoomList()
      } else {
        ElMessage.error('获取文章详情失败')
        router.back()
      }
    } catch (error) {
      console.error('获取文章详情失败', error)
      ElMessage.error('获取文章详情失败')
      router.back()
    }
  }

  // 获取会议室列表
  const getRoomList = async () => {
    try {
      const result = await roomListService({ pageNum: 1, pageSize: 1000 })
      if (result?.code === 0) {
        roomList.value = result.data.items || []
      }
    } catch (error) {
      console.error('获取会议室列表失败', error)
    }
  }

  // 获取会议室名称
  const getRoomName = (roomId) => {
    const room = roomList.value.find(r => r.id === roomId)
    return room ? room.roomname : '未知会议室'
  }

  // 判断是否是作者本人
  const isAuthor = () => {
    return article.value.createUser === userInfo.value.id
  }

  // 编辑心得
  const editArticle = () => {
    router.push(`/article/edit/${articleId.value}`)
  }

  // 删除心得
  const handleDelete = async () => {
    ElMessageBox.confirm(
          '你确认要删除该心得吗?',
          '温馨提示',
          {
              confirmButtonText: '确认',
              cancelButtonText: '取消',
              type: 'warning',
          }
      )
          .then(async () => {
              let result = await deleteArticleService(articleId.value);
              if(result?.code === 0) {
                ElMessage.success('删除成功');
                router.push('/article/list')
              } else {
                ElMessage.error('删除失败')
              }
          }).catch(() => {})
  }

  // 获取评论列表
  const getComments = async () => {
    try {
      const result = await commentListService(articleId.value)
      if (result?.code === 0) {
        comments.value = result.data || []
      }
    } catch (error) {
      console.error('获取评论列表失败', error)
      ElMessage.error('获取评论列表失败')
    }
  }

  // 发表评论
  const submitComment = async () => {
    if (!commentContent.value.trim()) {
      ElMessage.warning('评论内容不能为空')
      return
    }

    try {
      const result = await addCommentService({
        articleId: articleId.value,
        content: commentContent.value.trim()
      })
      if (result?.code === 0) {
        ElMessage.success('评论发表成功')
        commentContent.value = ''
        // 重新获取评论列表
        await getComments()
      }
    } catch (error) {
      console.error('发表评论失败', error)
      ElMessage.error('发表评论失败')
    }
  }

  // 开始编辑评论
  const startEdit = (comment) => {
    editingCommentId.value = comment.id
    editingContent.value = comment.content
  }

  // 取消编辑
  const cancelEdit = () => {
    editingCommentId.value = null
    editingContent.value = ''
  }

  // 保存编辑
  const saveEdit = async () => {
    if (!editingContent.value.trim()) {
      ElMessage.warning('评论内容不能为空')
      return
    }

    try {
      const result = await updateCommentService({
        id: editingCommentId.value,
        articleId: articleId.value,
        content: editingContent.value.trim()
      })
      if (result?.code === 0) {
        ElMessage.success('评论编辑成功')
        editingCommentId.value = null
        editingContent.value = ''
        // 重新获取评论列表
        await getComments()
      }
    } catch (error) {
      console.error('编辑评论失败', error)
      ElMessage.error('编辑评论失败')
    }
  }

  // 删除评论
  const handleDeleteComment = async (commentId) => {
    try {
      await ElMessageBox.confirm(
        '你确认要删除该评论吗?',
        '温馨提示',
        {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
      
      const result = await deleteCommentService(commentId)
      if (result?.code === 0) {
        ElMessage.success('评论删除成功')
        // 重新获取评论列表
        await getComments()
      }
    } catch (error) {
      console.error('删除评论失败', error)
      if (error !== 'cancel') {
        ElMessage.error('删除评论失败')
      }
    }
  }

  // 判断是否是评论作者本人
  const isCommentAuthor = (comment) => {
    return comment.createUser === userInfo.value.id
  }

  // 初始化
  onMounted(async () => {
    await getArticleDetail()
    await getComments()
  })

</script>
<template>
    <el-card class="page-container">
        <template #header>
            <div class="header">
                <span>心得详情</span>
                <div class="extra" v-if="isAuthor()">
                    <el-button type="primary" :icon="Edit" @click="editArticle">编辑</el-button>
                    <el-button type="danger" :icon="Delete" @click="handleDelete">删除</el-button>
                </div>
            </div>
        </template>
        
        <div v-if="article.id" class="article-detail">
            <!-- 标题 -->
            <h1 class="article-title">{{ article.title }}</h1>
            
            <!-- 文章信息 -->
            <div class="article-meta">
                <el-tag type="info">会议室：{{ getRoomName(article.roomId) }}</el-tag>
                <el-rate :model-value="article.rating" disabled show-score text-color="#ff9900" style="margin-left: 20px;" />
                <span style="margin-left: 20px; color: #999;">发布时间：{{ article.createTime }}</span>
            </div>

            <!-- 封面图片 -->
            <div v-if="article.coverImg" class="article-cover">
                <el-image 
                  :src="article.coverImg" 
                  fit="cover"
                  style="width: 100%; max-height: 400px; border-radius: 8px;"
                />
            </div>

            <!-- 文章内容 -->
            <div class="article-content" v-html="article.content"></div>
        </div>
        
        <el-empty v-else description="文章不存在" />
        
        <!-- 评论区域 -->
        <div class="comment-section">
          <h2 class="comment-title">评论</h2>
          
          <!-- 评论输入框 -->
          <div class="comment-input">
            <el-input
              v-model="commentContent"
              type="textarea"
              :rows="3"
              placeholder="写下你的评论..."
              maxlength="500"
              show-word-limit
            />
            <div style="margin-top: 10px; text-align: right;">
              <el-button type="primary" @click="submitComment">提交评论</el-button>
            </div>
          </div>
          
          <!-- 评论列表 -->
          <div class="comment-list">
            <div v-if="comments.length > 0" class="comment-item" v-for="comment in comments" :key="comment.id">
              <div class="comment-header">
                <span class="comment-author">{{ comment.username || '用户' + comment.createUser }}</span>
                <span class="comment-time">{{ comment.createTime }}</span>
                <div class="comment-actions" v-if="isCommentAuthor(comment)">
                  <el-button
                    v-if="editingCommentId !== comment.id"
                    type="text"
                    size="small"
                    @click="startEdit(comment)"
                  >
                    编辑
                  </el-button>
                  <el-button
                    v-if="editingCommentId === comment.id"
                    type="text"
                    size="small"
                    @click="saveEdit"
                  >
                    保存
                  </el-button>
                  <el-button
                    v-if="editingCommentId === comment.id"
                    type="text"
                    size="small"
                    @click="cancelEdit"
                  >
                    取消
                  </el-button>
                  <el-button
                    type="text"
                    size="small"
                    text-color="#ff4d4f"
                    @click="handleDeleteComment(comment.id)"
                  >
                    删除
                  </el-button>
                </div>
              </div>
              <div class="comment-content">
                <el-input
                  v-if="editingCommentId === comment.id"
                  v-model="editingContent"
                  type="textarea"
                  :rows="2"
                  maxlength="500"
                  show-word-limit
                />
                <span v-else>{{ comment.content }}</span>
              </div>
            </div>
            <el-empty v-else description="暂无评论" />
          </div>
        </div>
    </el-card>
</template>
<style lang="scss" scoped>
  .page-container {
      min-height: 100%;
      box-sizing: border-box;

      .header {
          display: flex;
          align-items: center;
          justify-content: space-between;
      }
  }

  .article-detail {
      padding: 20px;
  }

  .article-title {
      font-size: 28px;
      font-weight: bold;
      margin-bottom: 20px;
      color: #333;
  }

  .article-meta {
      display: flex;
      align-items: center;
      margin-bottom: 20px;
      padding-bottom: 20px;
      border-bottom: 1px solid #eee;
  }

  .article-cover {
      margin-bottom: 30px;
  }

  .article-content {
      line-height: 1.8;
      color: #666;
      font-size: 16px;
      min-height: 200px;
      
      :deep(img) {
          max-width: 100%;
          height: auto;
      }
  }

  .comment-section {
      margin-top: 40px;
      padding-top: 20px;
      border-top: 1px solid #eee;
  }

  .comment-title {
      font-size: 20px;
      font-weight: bold;
      margin-bottom: 20px;
      color: #333;
  }

  .comment-input {
      margin-bottom: 30px;
  }

  .comment-list {
      margin-top: 30px;
  }

  .comment-item {
      padding: 15px 0;
      border-bottom: 1px solid #eee;
  }

  .comment-header {
      display: flex;
      align-items: center;
      margin-bottom: 10px;
  }

  .comment-author {
      font-weight: bold;
      color: #333;
      margin-right: 10px;
  }

  .comment-time {
      color: #999;
      font-size: 12px;
      flex: 1;
  }

  .comment-actions {
      display: flex;
      gap: 10px;
  }

  .comment-content {
      color: #666;
      line-height: 1.6;
  }
</style>

