<script setup>
  import {
      Edit,
      Delete,
      PriceTag,
      Document
  } from '@element-plus/icons-vue'

  import { ref, onMounted } from 'vue'
  import { roomListService, addRoomService, deleteRoomService, roomInfoUpdateService } from '@/api/room.js'
  import { categoryListService } from '@/api/category.js'
  import { getCategoryIdsByRoomIdService, addCategoriesToRoomService, removeCategoryFromRoomService } from '@/api/roomCategory.js'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import useUserInfoStore from '@/stores/userInfo.js'
  import { useRouter } from 'vue-router'

  const userInfoStore = useUserInfoStore();
  const userInfo = ref({...userInfoStore.info})
  const router = useRouter()
  
  // 判断是否是管理员
  const isAdmin = ref(userInfo.value.userRole === 'ADMIN')

  //列表数据模型
  const dataInfo = ref([])

  //分页条数据模型
  const pageNum = ref(1)//当前页
  const total = ref(20)//总条数
  const pageSize = ref(10)//每页条数

  //当每页条数发生了变化，调用此函数
  const onSizeChange = (size) => {
      pageSize.value = size
      getList()
  }
  //当前页码发生变化，调用此函数
  const onCurrentChange = (num) => {
      pageNum.value = num
      getList()
  }

  const searchData = ref({});
  const searchFormRef = ref();
  const resetForm = (formEl) => {
    if (!formEl) return
    formEl.resetFields()
    // 重置时清空标签筛选
    selectedCategoryIds.value = []
    getList()
  }

  // 标签相关数据
  const categoryList = ref([]) // 所有标签列表
  const selectedCategoryIds = ref([]) // 选中的标签ID（用于筛选）
  const roomCategoryMap = ref({}) // 会议室ID -> 标签ID数组的映射

  // 获取所有标签列表
  const getCategoryList = async () => {
    try {
      const result = await categoryListService()
      if (result?.code === 0) {
        categoryList.value = result.data || []
      }
    } catch (error) {
      console.error('获取标签列表失败', error)
    }
  }

  // 获取会议室的所有标签
  const getRoomCategories = async (roomId) => {
    try {
      const result = await getCategoryIdsByRoomIdService(roomId)
      if (result?.code === 0) {
        roomCategoryMap.value[roomId] = result.data || []
        return result.data || []
      }
    } catch (error) {
      console.error('获取会议室标签失败', error)
      return []
    }
  }

  // 获取会议室列表数据
  const getList = async () => {
      let params = {
          pageNum: pageNum.value,
          pageSize: pageSize.value,
          roomname: searchData.value.roomname || null,
          username: searchData.value.username || null,
          categoryIds: selectedCategoryIds.value.length > 0 ? selectedCategoryIds.value : null
      }
      let result = await roomListService(params);

      //渲染视图
      total.value = result.data.total;
      dataInfo.value = (result.data.items || [])
      
      // 获取每个会议室的标签
      if (dataInfo.value.length > 0) {
        for (const room of dataInfo.value) {
          await getRoomCategories(room.id)
        }
      }
  }

  // 标签筛选变化
  const onCategoryFilterChange = () => {
    pageNum.value = 1 // 重置到第一页
    getList()
  }

  // 初始化
  onMounted(() => {
    getCategoryList()
    getList()
  })

  import { createRoomTool } from '@/utils/common.js'

  //添加表单数据模型
  const addOrEditModel = ref({
    ...createRoomTool(),
    categoryIds: [] // 标签ID数组
  })

  //清空模型的数据
  const clearData = () => {
    addOrEditModel.value = {
      ...createRoomTool(),
      categoryIds: []
    };
  }

  //控制添加会议室弹窗
  const dialogVisible = ref(false);
  //定义变量,控制标题的展示
  const title = ref('');
  // 定义操作状态
  const isAdd = ref(true);
  const ruleFormRef = ref();


  // 自定义校验手机号
  const checkPhonePass = (rule, value, callback) => {
    let pattern = /(^1\d{10}$)|(^[0-9]\d{7}$)/;
    const pass = pattern.test(value);
    if (value && !pass) {
      callback(new Error("手机号格式错误"));
    } else {
      callback();
    }
  }

  //添加会议室表单校验
  const rules = {
      roomname: [
        { required: true, message: '请输入' + '会议室名称', trigger: 'blur' },
      ],
      location: [
        { required: true, message: '请输入' + '地点', trigger: 'blur' },
      ],
      capacity: [
        { required: true, message: '请输入' + '容纳人数', trigger: 'blur' },
      ],
      phone: [
        { validator: checkPhonePass, trigger: 'blur' }
      ]
  }

  // 删除会议室
  const handleDelete = async (row) => {
    ElMessageBox.confirm(
          '你确认要删除该会议室吗?',
          '温馨提示',
          {
              confirmButtonText: '确认',
              cancelButtonText: '取消',
              type: 'warning',
          }
      )
          .then(async () => {
              //调用接口
              let result = await deleteRoomService(row.id);
              if(result?.code === 0) {
                ElMessage.success('删除成功');
                //刷新列表
                getList();
              } else {
                ElMessage.error('删除失败')
              }
          }).catch(() => {})
  }

  //展示编辑弹窗
  const showDialog = async (row) => {
      dialogVisible.value = true;
      title.value = '编辑会议室'
      isAdd.value = false
      //数据拷贝
      addOrEditModel.value = {...row};
      // 加载该会议室的标签
      if (isAdmin.value) {
        const categoryIds = await getRoomCategories(row.id)
        addOrEditModel.value.categoryIds = categoryIds || []
      }
  }

  const handleUpdate = async() => {
    const params = {
      ...addOrEditModel.value,
    }
    // 保存标签信息（如果有）
    const categoryIds = addOrEditModel.value.categoryIds || []

    let result = await roomInfoUpdateService(params);

    if(result?.code === 0) {
      // 更新标签（仅管理员且标签有变化时）
      if (isAdmin.value && params.id) {
        try {
          const existingIds = roomCategoryMap.value[params.id] || []
          // 找出需要删除的标签
          const toRemove = existingIds.filter(id => !categoryIds.includes(id))
          // 找出需要添加的标签
          const toAdd = categoryIds.filter(id => !existingIds.includes(id))
          
          // 删除标签
          for (const categoryId of toRemove) {
            await removeCategoryFromRoomService(params.id, categoryId)
          }
          
          // 添加标签
          if (toAdd.length > 0) {
            await addCategoriesToRoomService(params.id, toAdd)
          }
        } catch (error) {
          console.error('更新标签失败', error)
        }
      }
      
      ElMessage.success('操作成功')
      dialogVisible.value = false;
      getList();
    } else {
      ElMessage.error('操作失败')
    }
    
  }

  const handleAdd = async() => {
    const params = {
      ...(addOrEditModel.value),
      createrid: userInfo.value.id,
      creater: userInfo.value.username
    }
    // 保存标签信息（如果有）
    const categoryIds = addOrEditModel.value.categoryIds || []
    
    let result = await addRoomService(params);

    if(result?.code === 0) {
      dialogVisible.value = false;
      
      // 添加标签（仅管理员且选择了标签时）
      if (isAdmin.value && categoryIds.length > 0) {
        try {
          // 刷新列表以获取新创建的会议室ID
          await getList()
          
          // 等待一下确保数据已更新到响应式变量中
          await new Promise(resolve => setTimeout(resolve, 100))
          
          // 通过会议室名称和创建人信息找到新创建的会议室
          const newRoom = dataInfo.value.find(room => 
            room.roomname === params.roomname && 
            room.createrid === params.createrid
          )
          
          if (newRoom && newRoom.id) {
            await addCategoriesToRoomService(newRoom.id, categoryIds)
            // 再次刷新列表以显示标签
            await getList()
            ElMessage.success('操作成功')
          } else {
            ElMessage.warning('会议室创建成功，但未找到新创建的会议室，标签添加失败')
            getList()
          }
        } catch (error) {
          console.error('添加标签失败', error)
          ElMessage.warning('会议室创建成功，但标签添加失败，请稍后手动添加')
          getList()
        }
      } else {
        // 没有标签时直接刷新列表
        ElMessage.success('操作成功')
        getList()
      }
    } else {
      ElMessage.error('操作失败')
    }
  }

  // 提交表单
  const submitForm = (formEl) => {
    if (!formEl) return
    formEl.validate((valid) => {
      if (valid) {
        title.value == '添加会议室' ? handleAdd() : handleUpdate()
      } else {
        
      }
    })
  }

  // 标签管理相关
  const categoryDialogVisible = ref(false)
  const currentRoomId = ref(null)
  const currentRoomCategories = ref([]) // 当前会议室已选中的标签

  // 打开标签管理对话框
  const openCategoryDialog = async (row) => {
    currentRoomId.value = row.id
    categoryDialogVisible.value = true
    // 获取当前会议室的标签
    const categoryIds = await getRoomCategories(row.id)
    currentRoomCategories.value = [...categoryIds]
  }

  // 保存会议室标签
  const saveRoomCategories = async () => {
    if (!currentRoomId.value) return
    
    try {
      // 先移除所有标签，再添加新标签（简化处理）
      // 获取当前已有的标签
      const existingIds = roomCategoryMap.value[currentRoomId.value] || []
      
      // 找出需要删除的标签
      const toRemove = existingIds.filter(id => !currentRoomCategories.value.includes(id))
      // 找出需要添加的标签
      const toAdd = currentRoomCategories.value.filter(id => !existingIds.includes(id))
      
      // 删除标签
      for (const categoryId of toRemove) {
        await removeCategoryFromRoomService(currentRoomId.value, categoryId)
      }
      
      // 添加标签
      if (toAdd.length > 0) {
        await addCategoriesToRoomService(currentRoomId.value, toAdd)
      }
      
      ElMessage.success('标签分配成功')
      categoryDialogVisible.value = false
      // 刷新列表和标签
      await getRoomCategories(currentRoomId.value)
      getList()
    } catch (error) {
      ElMessage.error('标签分配失败')
    }
  }

  // 获取标签名称
  const getCategoryName = (categoryId) => {
    const category = categoryList.value.find(c => c.id === categoryId)
    return category ? category.categoryName : ''
  }

  // 查看会议室的心得
  const viewRoomArticles = (roomId) => {
    router.push(`/article/list?roomId=${roomId}`)
  }

</script>
<template>
    <el-card class="page-container">
        <template #header>
            <div class="header">
                <span>会议室信息管理</span>
                <div class="extra">
                    <el-button type="primary" @click="dialogVisible = true; title = '添加会议室'; isAdd = true; clearData()">添加会议室</el-button>
                </div>
            </div>
        </template>
        <!-- 搜索表单 -->
        <el-form 
          inline 
          ref="searchFormRef" 
          :model="searchData" 
        >
            <el-form-item label="负责人：" prop="username">
                <el-input v-model="searchData.username" placeholder='请输入' clearable></el-input>
            </el-form-item>

            <el-form-item label="会议室：" prop="roomname">
              <el-input v-model="searchData.roomname" placeholder="请输入" clearable></el-input>
            </el-form-item>
            <el-form-item label="标签筛选：">
              <el-select 
                v-model="selectedCategoryIds" 
                multiple 
                placeholder="请选择标签" 
                clearable
                @change="onCategoryFilterChange"
                style="width: 300px"
              >
                <el-option
                  v-for="category in categoryList"
                  :key="category.id"
                  :label="category.categoryName"
                  :value="category.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item>
                <el-button type="primary" @click="getList">搜索</el-button>
                <el-button @click="resetForm(searchFormRef)">重置</el-button>
            </el-form-item>
        </el-form>
        <!-- 会议室列表 -->
        <el-table :data="dataInfo" style="width: 100%">
            <el-table-column label="会议室号" prop="id" width="80px"></el-table-column>
            <el-table-column label="会议室名称" prop="roomname"></el-table-column>
            <el-table-column label="容纳人数" prop="capacity"></el-table-column>
            <el-table-column label="地点" prop="location"></el-table-column>
            <el-table-column label="负责人" prop="username"></el-table-column>
            <el-table-column label="手机号" prop="phone"></el-table-column>
            <el-table-column label="标签" width="200">
              <template #default="{ row }">
                <el-tag
                  v-for="categoryId in (roomCategoryMap[row.id] || [])"
                  :key="categoryId"
                  style="margin-right: 5px; margin-bottom: 5px;"
                  type="info"
                  size="small"
                >
                  {{ getCategoryName(categoryId) }}
                </el-tag>
                <span v-if="!roomCategoryMap[row.id] || roomCategoryMap[row.id].length === 0" style="color: #999;">暂无标签</span>
              </template>
            </el-table-column>
            <el-table-column label="修改时间" prop="updateTime"></el-table-column>
            <el-table-column label="操作" :width="isAdmin ? '250' : '150'">
                <template #default="{ row }">
                    <el-button 
                    :icon="Edit" 
                    circle 
                    plain 
                    type="primary"
                    @click="isAdd = false; showDialog(row)"
                    title="编辑"
                    ></el-button>
                    <el-button 
                    v-if="isAdmin"
                    :icon="PriceTag" 
                    circle 
                    plain 
                    type="success"
                    @click="openCategoryDialog(row)"
                    title="管理标签"
                    ></el-button>
                    <el-button 
                    :icon="Document" 
                    circle 
                    plain 
                    type="info"
                    @click="viewRoomArticles(row.id)"
                    title="查看心得"
                    ></el-button>
                    <el-button 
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
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :page-sizes="[10, 15, 20]"
            layout="jumper, total, sizes, prev, pager, next" background :total="total" @size-change="onSizeChange"
            @current-change="onCurrentChange" style="margin-top: 20px; justify-content: flex-end" />

       <!-- 添加会议室弹窗 -->
      <el-dialog 
        v-model="dialogVisible" 
        :title="title" 
        width="750px"
        destroy-on-close
      >
            <el-form 
              :model="addOrEditModel" 
              :rules="rules"
              inline
              ref="ruleFormRef" 
              label-width="100px" 
              style="padding-right: 30px"
            >
                <el-form-item label="会议室名称" prop="roomname">
                    <el-input
                      v-model="addOrEditModel.roomname"
                      placeholder="请输入"
                    ></el-input>
                </el-form-item>
                <el-form-item label="容纳人数" prop="capacity">
                  <el-input
                      v-model="addOrEditModel.capacity"
                      placeholder="请输入"
                      type="number"
                    ></el-input>
                </el-form-item>
                
                <el-form-item label="地点" prop="location">
                    <el-input
                      v-model="addOrEditModel.location"
                      placeholder="请输入"
                    ></el-input>
                </el-form-item>
                <el-form-item label="负责人" prop="username">
                    <el-input
                      v-model="addOrEditModel.username"
                      placeholder="请输入"
                    ></el-input>
                </el-form-item>
                <el-form-item label="负责人电话" prop="phone">
                    <el-input
                      v-model="addOrEditModel.phone"
                      placeholder="请输入"
                    ></el-input>
                </el-form-item>
                <el-form-item label="标签" v-if="isAdmin">
                  <el-select 
                    v-model="addOrEditModel.categoryIds" 
                    multiple 
                    placeholder="请选择标签" 
                    clearable
                    style="width: 100%"
                  >
                    <el-option
                      v-for="category in categoryList"
                      :key="category.id"
                      :label="category.categoryName"
                      :value="category.id"
                    />
                  </el-select>
                </el-form-item>
            </el-form>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="dialogVisible = false">取消</el-button>
                    <el-button 
                    type="primary"
                    @click="submitForm(ruleFormRef)"
                    > 确认 </el-button>
                </span>
            </template>
        </el-dialog>

        <!-- 标签管理弹窗（管理员） -->
        <el-dialog 
          v-model="categoryDialogVisible" 
          title="管理会议室标签" 
          width="500px"
          destroy-on-close
          v-if="isAdmin"
        >
          <el-form label-width="100px">
            <el-form-item label="选择标签：">
              <el-select 
                v-model="currentRoomCategories" 
                multiple 
                placeholder="请选择标签" 
                style="width: 100%"
              >
                <el-option
                  v-for="category in categoryList"
                  :key="category.id"
                  :label="category.categoryName"
                  :value="category.id"
                />
              </el-select>
            </el-form-item>
          </el-form>
          <template #footer>
            <span class="dialog-footer">
              <el-button @click="categoryDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="saveRoomCategories">确认</el-button>
            </span>
          </template>
        </el-dialog>
    </el-card>
</template>
<style lang="scss" scoped>

  ::v-deep(.el-input.el-input--suffix)  {
      width: 190px;
  }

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