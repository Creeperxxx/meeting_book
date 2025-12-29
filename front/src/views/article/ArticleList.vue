<script setup>
  import { ref, onMounted } from 'vue'
  import { articleListService, deleteArticleService } from '@/api/article.js'
  import { roomListService } from '@/api/room.js'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { Edit, Delete, View, Plus } from '@element-plus/icons-vue'
  import { useRouter, useRoute } from 'vue-router'
  import useUserInfoStore from '@/stores/userInfo.js'

  const router = useRouter()
  const route = useRoute()
  const userInfoStore = useUserInfoStore();
  const userInfo = ref({...userInfoStore.info})

  //列表数据模型
  const dataInfo = ref([])

  //分页条数据模型
  const pageNum = ref(1)
  const total = ref(0)
  const pageSize = ref(10)

  //当每页条数发生了变化，调用此函数
  const onSizeChange = (size) => {
      pageSize.value = size
      pageNum.value = 1
      getList()
  }
  //当前页码发生变化，调用此函数
  const onCurrentChange = (num) => {
      pageNum.value = num
      getList()
  }

  const searchData = ref({
    state: '已发布' // 默认只显示已发布的
  });
  const searchFormRef = ref();
  const resetForm = (formEl) => {
    if (!formEl) return
    formEl.resetFields()
    getList()
  }

  // 会议室列表（用于筛选）
  const roomList = ref([])

  //获取会议室列表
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

  //获取心得列表数据
  const getList = async () => {
      try {
        let params = {
            pageNum: pageNum.value,
            pageSize: pageSize.value,
            roomId: searchData.value.roomId || null,
            rating: searchData.value.rating || null,
            state: searchData.value.state || null // 如果state为null，则获取所有状态的文章
        }
        let result = await articleListService(params);
        if (result?.code === 0) {
          total.value = result.data.total;
          dataInfo.value = result.data.items || []
        }
      } catch (error) {
        console.error('获取心得列表失败', error)
      }
  }

  // 获取会议室名称
  const getRoomName = (roomId) => {
    const room = roomList.value.find(r => r.id === roomId)
    return room ? room.roomname : '未知会议室'
  }

  // 删除心得
  const handleDelete = async (row) => {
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
              let result = await deleteArticleService(row.id);
              if(result?.code === 0) {
                ElMessage.success('删除成功');
                getList();
              } else {
                ElMessage.error('删除失败')
              }
          }).catch(() => {})
  }

  // 查看详情
  const viewDetail = (id) => {
    router.push(`/article/detail/${id}`)
  }

  // 编辑心得
  const editArticle = (id) => {
    router.push(`/article/edit/${id}`)
  }

  // 判断是否是作者本人
  const isAuthor = (article) => {
    return article.createUser === userInfo.value.id
  }

  // 初始化
  onMounted(() => {
    getRoomList()
    // 如果URL中有roomId参数，设置到搜索条件中
    if (route.query.roomId) {
      searchData.value.roomId = parseInt(route.query.roomId)
    }
    getList()
  })

</script>
<template>
    <el-card class="page-container">
        <template #header>
            <div class="header">
                <span>使用心得</span>
                <div class="extra">
                    <el-button type="primary" :icon="Plus" @click="router.push('/article/edit')">发布心得</el-button>
                </div>
            </div>
        </template>
        <!-- 搜索表单 -->
        <el-form 
          inline 
          ref="searchFormRef" 
          :model="searchData" 
        >
            <el-form-item label="会议室：">
                <el-select 
                  v-model="searchData.roomId" 
                  placeholder="请选择会议室" 
                  clearable
                  style="width: 200px"
                >
                    <el-option
                      v-for="room in roomList"
                      :key="room.id"
                      :label="room.roomname"
                      :value="room.id"
                    />
                </el-select>
            </el-form-item>
            <el-form-item label="评分：">
                <el-select 
                  v-model="searchData.rating" 
                  placeholder="请选择评分" 
                  clearable
                  style="width: 150px"
                >
                    <el-option label="5星" :value="5" />
                    <el-option label="4星" :value="4" />
                    <el-option label="3星" :value="3" />
                    <el-option label="2星" :value="2" />
                    <el-option label="1星" :value="1" />
                </el-select>
            </el-form-item>
            <el-form-item label="发布状态：">
                <el-select 
                  v-model="searchData.state" 
                  placeholder="全部" 
                  clearable
                  style="width: 150px"
                >
                    <el-option label="已发布" :value="'已发布'" />
                    <el-option label="草稿" :value="'草稿'" />
                </el-select>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" @click="getList">搜索</el-button>
                <el-button @click="resetForm(searchFormRef)">重置</el-button>
            </el-form-item>
        </el-form>
        <!-- 心得列表 -->
        <el-table :data="dataInfo" style="width: 100%">
            <el-table-column label="标题" prop="title" width="200">
              <template #default="{ row }">
                <el-link type="primary" @click="viewDetail(row.id)" :underline="false">
                  {{ row.title }}
                </el-link>
              </template>
            </el-table-column>
            <el-table-column label="会议室" width="150">
              <template #default="{ row }">
                {{ getRoomName(row.roomId) }}
              </template>
            </el-table-column>
            <el-table-column label="评分" width="150">
              <template #default="{ row }">
                <el-rate :model-value="row.rating" disabled show-score text-color="#ff9900" />
              </template>
            </el-table-column>
            <el-table-column label="作者ID" prop="createUser" width="100"></el-table-column>
            <el-table-column label="发布时间" prop="createTime" width="180"></el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.state === '已发布' ? 'success' : 'info'">{{ row.state }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
                <template #default="{ row }">
                    <el-button 
                    :icon="View" 
                    circle 
                    plain 
                    type="primary"
                    @click="viewDetail(row.id)"
                    title="查看详情"
                    ></el-button>
                    <el-button 
                    v-if="isAuthor(row)"
                    :icon="Edit" 
                    circle 
                    plain 
                    type="success"
                    @click="editArticle(row.id)"
                    title="编辑"
                    ></el-button>
                    <el-button 
                    v-if="isAuthor(row)"
                    :icon="Delete" 
                    circle 
                    plain 
                    type="danger"
                    @click="handleDelete(row)"
                    title="删除"
                    ></el-button>
                </template>
            </el-table-column>
            <template #empty>
                <el-empty description="没有数据" />
            </template>
        </el-table>
        <!-- 分页条 -->
        <el-pagination 
          v-model:current-page="pageNum" 
          v-model:page-size="pageSize" 
          :page-sizes="[10, 15, 20]"
          layout="jumper, total, sizes, prev, pager, next" 
          background 
          :total="total" 
          @size-change="onSizeChange"
          @current-change="onCurrentChange" 
          style="margin-top: 20px; justify-content: flex-end" 
        />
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
</style>

