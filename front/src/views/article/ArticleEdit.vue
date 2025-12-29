<script setup>
  import { ref, onMounted } from 'vue'
  import { addArticleService, updateArticleService, articleDetailService } from '@/api/article.js'
  import { roomListService } from '@/api/room.js'
  import { ElMessage } from 'element-plus'
  import { useRouter, useRoute } from 'vue-router'
  import { QuillEditor } from '@vueup/vue-quill'
  import '@vueup/vue-quill/dist/vue-quill.snow.css'
  import { Plus } from '@element-plus/icons-vue'
  import { useTokenStore } from '@/stores/token.js'
  import useUserInfoStore from '@/stores/userInfo.js'

  const router = useRouter()
  const route = useRoute()
  const tokenStore = useTokenStore()
  const userInfoStore = useUserInfoStore()
  const userInfo = ref({...userInfoStore.info})

  const articleId = ref(route.params.id)
  const isEdit = ref(!!articleId.value)
  
  // 表单数据模型
  const articleModel = ref({
    title: '',
    content: '',
    coverImg: '',
    roomId: null,
    rating: null,
    state: '已发布'
  })

  const roomList = ref([])
  const ruleFormRef = ref()
  const uploadRef = ref()

  // 表单验证规则
  const rules = {
    title: [
      { required: true, message: '请输入文章标题', trigger: 'blur' },
      { min: 1, max: 50, message: '标题长度在1-50字之间', trigger: 'blur' }
    ],
    content: [
      { required: true, message: '请输入文章内容', trigger: 'blur' }
    ],
    roomId: [
      { required: true, message: '请选择会议室', trigger: 'change' }
    ],
    rating: [
      { required: true, message: '请进行评分', trigger: 'change' }
    ]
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

  // 如果是编辑，获取文章详情
  const getArticleDetail = async () => {
    if (!isEdit.value) return
    
    try {
      const result = await articleDetailService(articleId.value)
      if (result?.code === 0) {
        articleModel.value = {
          title: result.data.title || '',
          content: result.data.content || '',
          coverImg: result.data.coverImg || '',
          roomId: result.data.roomId,
          rating: result.data.rating,
          state: result.data.state || '已发布'
        }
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

  // 图片上传成功回调
  const uploadSuccess = (result) => {
    if (result?.code === 0) {
      articleModel.value.coverImg = result.data
      ElMessage.success('图片上传成功')
    } else {
      ElMessage.error('图片上传失败')
    }
  }

  // 图片上传前验证
  const beforeAvatarUpload = (file) => {
    const suffix = file.name.split('.').pop().toLowerCase()
    const size = file.size / 1024 / 1024 < 5 // 5MB
    if(['png','jpeg','jpg','gif'].indexOf(suffix) < 0){
      ElMessage.error('上传图片只支持 png、jpeg、jpg、gif 格式！');
      return false
    }
    if(!size){
      ElMessage.error('上传文件大小不能超过 5MB!');
      return false
    }
    return true
  }

  // 提交表单
  const submitForm = async (formEl) => {
    if (!formEl) return
    formEl.validate(async (valid) => {
      if (valid) {
        try {
          let result
          if (isEdit.value) {
            // 编辑
            result = await updateArticleService({
              ...articleModel.value,
              id: articleId.value
            })
          } else {
            // 新增
            result = await addArticleService(articleModel.value)
          }
          
          if (result?.code === 0) {
            ElMessage.success(isEdit.value ? '更新成功' : '发布成功')
            router.push('/article/list')
          } else {
            ElMessage.error(result.message || '操作失败')
          }
        } catch (error) {
          console.error('操作失败', error)
          ElMessage.error('操作失败')
        }
      }
    })
  }

  // 保存草稿
  const saveDraft = async () => {
    if (!articleModel.value.title && !articleModel.value.content) {
      ElMessage.warning('请至少填写标题或内容')
      return
    }
    
    try {
      articleModel.value.state = '草稿'
      let result
      if (isEdit.value) {
        result = await updateArticleService({
          ...articleModel.value,
          id: articleId.value
        })
      } else {
        result = await addArticleService(articleModel.value)
      }
      
      if (result?.code === 0) {
        ElMessage.success('草稿保存成功')
        router.push('/article/list')
      } else {
        ElMessage.error(result.message || '保存失败')
      }
    } catch (error) {
      console.error('保存失败', error)
      ElMessage.error('保存失败')
    }
  }

  // 初始化
  onMounted(() => {
    getRoomList()
    if (isEdit.value) {
      getArticleDetail()
    }
  })

</script>
<template>
    <el-card class="page-container">
        <template #header>
            <div class="header">
                <span>{{ isEdit ? '编辑心得' : '发布心得' }}</span>
            </div>
        </template>
        
        <el-form 
          :model="articleModel" 
          :rules="rules"
          ref="ruleFormRef" 
          label-width="100px" 
          style="padding-right: 30px"
        >
            <el-form-item label="文章标题" prop="title">
                <el-input
                  v-model="articleModel.title"
                  placeholder="请输入文章标题（1-50字）"
                  maxlength="50"
                  show-word-limit
                ></el-input>
            </el-form-item>
            
            <el-form-item label="选择会议室" prop="roomId">
                <el-select 
                  v-model="articleModel.roomId" 
                  placeholder="请选择会议室" 
                  style="width: 100%"
                >
                    <el-option
                      v-for="room in roomList"
                      :key="room.id"
                      :label="room.roomname"
                      :value="room.id"
                    />
                </el-select>
            </el-form-item>
            
            <el-form-item label="评分" prop="rating">
                <el-rate 
                  v-model="articleModel.rating" 
                  :max="5"
                  show-score
                  text-color="#ff9900"
                  score-template="{value} 星"
                />
            </el-form-item>
            
            <el-form-item label="封面图片">
                <el-upload 
                  ref="uploadRef"
                  class="avatar-uploader" 
                  :show-file-list="false"
                  :auto-upload="true"
                  action="/api/upload"
                  name="file"
                  :headers="{'Authorization': tokenStore.token}"
                  :on-success="uploadSuccess"
                  :before-upload="beforeAvatarUpload"
                >
                    <img v-if="articleModel.coverImg" :src="articleModel.coverImg" class="avatar" />
                    <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
                    <div class="upload-tip">点击上传封面图片（可选）</div>
                </el-upload>
            </el-form-item>
            
            <el-form-item label="发布状态">
                <el-radio-group v-model="articleModel.state">
                    <el-radio label="已发布">已发布</el-radio>
                    <el-radio label="草稿">草稿</el-radio>
                </el-radio-group>
            </el-form-item>
            
            <el-form-item label="文章内容" prop="content">
                <div class="editor-container">
                    <QuillEditor 
                      v-model:content="articleModel.content" 
                      contentType="html"
                      theme="snow"
                      style="height: 400px;"
                    />
                </div>
            </el-form-item>
            
            <el-form-item>
                <el-button type="primary" @click="submitForm(ruleFormRef)">
                  {{ isEdit ? '更新' : '发布' }}
                </el-button>
                <el-button @click="saveDraft">保存草稿</el-button>
                <el-button @click="router.back()">取消</el-button>
            </el-form-item>
        </el-form>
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

  .avatar-uploader {
      :deep(.el-upload) {
          border: 1px dashed var(--el-border-color);
          border-radius: 6px;
          cursor: pointer;
          position: relative;
          overflow: hidden;
          transition: var(--el-transition-duration-fast);
      }

      :deep(.el-upload:hover) {
          border-color: var(--el-color-primary);
      }

      .avatar {
          width: 200px;
          height: 200px;
          display: block;
          object-fit: cover;
      }

      .avatar-uploader-icon {
          font-size: 28px;
          color: #8c939d;
          width: 200px;
          height: 200px;
          text-align: center;
          line-height: 200px;
      }

      .upload-tip {
          margin-top: 10px;
          color: #999;
          font-size: 12px;
      }
  }

  .editor-container {
      width: 100%;
      
      :deep(.ql-container) {
          height: calc(400px - 42px) !important;
      }
      
      :deep(.ql-editor) {
          min-height: 100%;
      }
  }
</style>

