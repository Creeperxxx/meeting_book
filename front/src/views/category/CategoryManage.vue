<script setup>
  import {
      Edit,
      Delete
  } from '@element-plus/icons-vue'

  import { ref, onMounted } from 'vue'
  import { categoryListService, addCategoryService, updateCategoryService, deleteCategoryService } from '@/api/category.js'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import useUserInfoStore from '@/stores/userInfo.js'

  const userInfoStore = useUserInfoStore();
  const userInfo = ref({...userInfoStore.info})
  
  // 判断是否是管理员
  const isAdmin = ref(userInfo.value.userRole === 'ADMIN')

  //列表数据模型
  const dataInfo = ref([])

  const searchFormRef = ref();

  //获取标签列表数据
  const getList = async () => {
      try {
        let result = await categoryListService();
        if (result?.code === 0) {
          dataInfo.value = result.data || []
        }
      } catch (error) {
        console.error('获取标签列表失败', error)
      }
  }

  // 初始化
  onMounted(() => {
    getList()
  })

  import { createCategoryTool } from '@/utils/common.js'

  //添加表单数据模型
  const addOrEditModel = ref(createCategoryTool())

  //清空模型的数据
  const clearData = () => {
    addOrEditModel.value = createCategoryTool();
  }

  //控制添加标签弹窗
  const dialogVisible = ref(false);
  //定义变量,控制标题的展示
  const title = ref('');
  // 定义操作状态
  const isAdd = ref(true);
  const ruleFormRef = ref();

  //添加标签表单校验
  const rules = {
      categoryName: [
        { required: true, message: '请输入标签名称', trigger: 'blur' },
      ],
      categoryAlias: [
        { required: true, message: '请输入标签别名', trigger: 'blur' },
      ]
  }

  // 删除标签
  const handleDelete = async (row) => {
    ElMessageBox.confirm(
          '你确认要删除该标签吗?删除后，该标签将从所有会议室中移除。',
          '温馨提示',
          {
              confirmButtonText: '确认',
              cancelButtonText: '取消',
              type: 'warning',
          }
      )
          .then(async () => {
              //调用接口
              let result = await deleteCategoryService(row.id);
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
  const showDialog = (row) => {
      dialogVisible.value = true;
      title.value = '编辑标签'
      isAdd.value = false
      //数据拷贝
      addOrEditModel.value = {...row};
  }

  const handleUpdate = async() => {
    const params = {
      ...addOrEditModel.value,
    }

    let result = await updateCategoryService(params);

    if(result?.code === 0) {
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
    }
    let result = await addCategoryService(params);

    if(result?.code === 0) {
      ElMessage.success('操作成功')
        dialogVisible.value = false;
        getList();
    } else {
      ElMessage.error('操作失败')
    }
  }

  // 提交表单
  const submitForm = (formEl) => {
    if (!formEl) return
    formEl.validate((valid) => {
      if (valid) {
        title.value == '添加标签' ? handleAdd() : handleUpdate()
      } else {
        
      }
    })
  }

</script>
<template>
    <el-card class="page-container">
        <template #header>
            <div class="header">
                <span>分类标签管理</span>
                <div class="extra" v-if="isAdmin">
                    <el-button type="primary" @click="dialogVisible = true; title = '添加标签'; isAdd = true; clearData()">添加标签</el-button>
                </div>
            </div>
        </template>
        
        <!-- 提示信息 -->
        <el-alert
          v-if="!isAdmin"
          title="您没有权限管理标签，请联系管理员"
          type="warning"
          :closable="false"
          style="margin-bottom: 20px;"
        />

        <!-- 标签列表 -->
        <el-table :data="dataInfo" style="width: 100%">
            <el-table-column label="标签ID" prop="id" width="80px"></el-table-column>
            <el-table-column label="标签名称" prop="categoryName"></el-table-column>
            <el-table-column label="标签别名" prop="categoryAlias"></el-table-column>
            <el-table-column label="创建时间" prop="createTime"></el-table-column>
            <el-table-column label="更新时间" prop="updateTime"></el-table-column>
            <el-table-column label="操作" width="150" v-if="isAdmin">
                <template #default="{ row }">
                    <el-button 
                    :icon="Edit" 
                    circle 
                    plain 
                    type="primary"
                    @click="showDialog(row)"
                    title="编辑"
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

       <!-- 添加/编辑标签弹窗 -->
      <el-dialog 
        v-model="dialogVisible" 
        :title="title" 
        width="500px"
        destroy-on-close
        v-if="isAdmin"
      >
            <el-form 
              :model="addOrEditModel" 
              :rules="rules"
              ref="ruleFormRef" 
              label-width="100px" 
              style="padding-right: 30px"
            >
                <el-form-item label="标签名称" prop="categoryName">
                    <el-input
                      v-model="addOrEditModel.categoryName"
                      placeholder="请输入标签名称（如：教学、会议、研讨）"
                    ></el-input>
                </el-form-item>
                <el-form-item label="标签别名" prop="categoryAlias">
                  <el-input
                      v-model="addOrEditModel.categoryAlias"
                      placeholder="请输入标签别名（英文）"
                    ></el-input>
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

