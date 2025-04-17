<template>
  <div>
    <div class="tableTitle">
      <div>
        数据备份目标目录管理
      </div>
      <div>
        <el-tooltip class="box-item" effect="dark" content="增加备份目标目录" placement="top">
          <CirclePlus style="width: 1.3em; height: 1.3em; margin-right: 8px;color:#e9ecf0;"
            @click="addBackupTargetDialog()" />
        </el-tooltip>
        <el-tooltip class="box-item" effect="dark" content="删除备份目标目录" placement="top">
          <Remove style="width: 1.3em; height: 1.3em; margin-right: 8px;color:#e9ecf0"
            @click="removeByBackupTargetIds" />
        </el-tooltip>
        <el-tooltip class="box-item" effect="dark" content="修改备份目标目录" placement="top">
          <Edit style="width: 1.3em; height: 1.3em; margin-right: 8px;color:#e9ecf0"
            @click="updateBackupTargetDialog()" />
        </el-tooltip>
        <el-tooltip class="box-item" effect="dark" content="条件查询" placement="top">
          <Search style="width: 1.3em; height: 1.3em; margin-right: 8px;color:#e9ecf0"
            @click="searchBackupTargetDialogVisible = true" />
        </el-tooltip>
      </div>
    </div>
    <div class="table">
      <el-table :data="backupTargetList" @selection-change="handleBackupTargetSelectionChange" border
        :header-cell-style="{ background: '#f7f8fa', color: '#606266' }" max-height=400>
        <el-table-column type="selection" width="40" align="center" />
        <el-table-column prop="targetRootPath" label="目标目录信息" width="auto" resizable :show-overflow-tooltip="true">
          <template #default="scope">
            <div style="display: flex;align-items: center;">
              <div>
                <div style="color: #a4a4a4;font-size: 12px;display: flex;align-items: center">

                  <div
                    style="display:flex;justify-content: center;align-items: center;color:#2d7a77;border:#84c1c0 1px solid;border-radius: 2px;padding: 0px 3px;margin-right: 5px;height: 18px">
                    <div v-if="scope.row.isRemote == true">
                      <!-- 根据remoteServerId查询remoteServer的connectionName -->
                      {{
                        remoteServerList.find(s => s.id == scope.row.remoteServerId)?.connectionName
                        || '未知服务器'
                      }}
                    </div>
                    <div v-if="scope.row.isRemote == false">
                      本地目录
                    </div>
                  </div>
                  <el-tooltip :content=scope.row.targetRootPath>
                    <div style="color: #3f5c8a;display: flex;align-items: center">
                      {{ truncateString(scope.row.targetRootPath, 50) }}
                    </div>
                  </el-tooltip>
                </div>
                <div style="color: #a4a4a4;font-size: 12px;display: flex;align-items: center">
                  <div
                    style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 0px 3px;height: 18px">
                    id
                  </div>
                  <span style="margin-left: 3px">
                    {{ scope.row.id }}
                  </span>
                </div>
              </div>

              <el-tooltip content="复制备份目标目录路径">
                <CopyDocument style="width: 1.3em; height: 1.3em;color:#4783e5;margin-left: 5px"
                  @click="copyFilePath(scope.row.targetRootPath)" />
              </el-tooltip>

            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="相关时间" width="180" resizable :show-overflow-tooltip="true">
          <template #default="scope">
            <div style="font-size: 12px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 0px 3px;height: 18px">
                创建
              </div>
              <span style="margin-left: 5px">
                {{ scope.row.createTime }}
              </span>
            </div>
            <div style="font-size: 12px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 0px 3px;height: 18px">
                修改
              </div>
              <span style="margin-left: 5px">
                {{ scope.row.updateTime }}
              </span>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div style="padding: 10px">
        <el-pagination background layout="total, sizes, prev, pager, next, jumper" :page-sizes="[10, 20, 30, 40]"
          :total=backupTargetTotal v-model:current-page="backupTargetCurrent" v-model:page-size="backupTargetSize"
          size="small" @size-change="handleBackupTargetSizeChange" @current-change="handleBackupTargetCurrentChange" />
      </div>
    </div>
    <!-- 添加或修改备份目标目录 -->
    <el-dialog v-model="addOrUpdateBackupTargetDialogVisible" :title=addOrUpdateBackupTargetTitle width="30%">
      <el-form :model="addOrUpdateBackupTargetForm">
        <el-form-item label="备份目标类型" :label-width="110" required>
          <el-radio-group v-model="addOrUpdateBackupTargetForm.isRemote">
            <el-radio-button value="false">本地</el-radio-button>
            <el-radio-button value="true">服务器</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="addOrUpdateBackupTargetForm.isRemote == 'true'" label="服务器地址" :label-width="110">
          <el-select v-model="addOrUpdateBackupTargetForm.remoteServerId" placeholder="select server">
            <el-option v-for="item in remoteServerList" :key="item.id" :label="item.connectionName" :value="item.id">
              <span style="float: left">{{ item.connectionName }}</span>
              <span style="
          float: right;
          color: var(--el-text-color-secondary);
          font-size: 13px;  
        ">
                {{ item.host }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="目标目录路径" :label-width="110" required>
          <el-input v-model="addOrUpdateBackupTargetForm.targetRootPath" autocomplete="off" />
        </el-form-item>
        <el-form-item label="数据源根目录" :label-width="110">
          <el-input v-model="addOrUpdateBackupTargetForm.rootPath" autocomplete="off" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addOrUpdateBackupTargetDialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="addOrUpdateBackupTarget">
            确 定
          </el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 查询备份目标目录 -->
    <el-dialog v-model="searchBackupTargetDialogVisible" title="请输入要查询的字段，不需要查询的可以空着" width="30%">
      <el-form :model="searchBackupTargetForm">
        <el-form-item label="目标目录路径" :label-width="110">
          <el-input v-model="searchBackupTargetForm.targetRootPath" autocomplete="off" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="searchBackupTargetDialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="listBackupTarget(true)">
            查 询
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>

import backupTargetApi from "../api/backupTargetApi.js";
import { ElMessage } from "element-plus";

export default {
  components: {},
  props: {
    selectBackupSource: Object,
    remoteServerList: Array
  },
  data() {
    return {
      backupTargetList: [],
      // 增加或修改备份目标目录
      addOrUpdateBackupTargetDialogVisible: false,
      addOrUpdateBackupTargetTitle: '',
      addOrUpdateBackupTargetForm: {},
      // 查询备份目标目录
      searchBackupTargetDialogVisible: false,
      searchBackupTargetForm: {},
      backupTargetCurrent: 1,
      backupTargetSize: 10,
      backupTargetTotal: 0,
      // 选择的备份目标目录id数组
      selectBackupTargetIdArr: [],
    };
  },
  computed: {},
  /**
   * 监听父组件的数据变化
   */
  watch: {
    selectBackupSource: {
      handler(newValue, oldValue) {
        // console.log("父组件数据更新")
        this.listBackupTarget(false);
      },
    },
    remoteServerList: {
      handler(newValue, oldValue) {
        // console.log("父组件数据更新")
      },
    }
  },
  methods: {
    /**
     * 分页查询备份目标目录
     */
    listBackupTarget(isSearch) {
      if (this.selectBackupSource && this.selectBackupSource.length > 0) {
        this.searchBackupTargetForm.current = this.backupTargetCurrent;
        this.searchBackupTargetForm.size = this.backupTargetSize;
        this.searchBackupTargetForm.backupSourceId = this.selectBackupSource[this.selectBackupSource.length - 1].id;
        backupTargetApi.list(this.searchBackupTargetForm).then(res => {
          // console.log(JSON.stringify(res))
          this.backupTargetList = res.data.records;
          this.backupTargetTotal = res.data.total;
          if (isSearch === true) {
            this.searchBackupTargetDialogVisible = false;
            this.searchBackupTargetForm = {};
            ElMessage({
              message: "查询成功",
              type: 'success',
              duration: 2 * 1000
            })
          }
        })
      } else {
        this.backupTargetList = [];
      }
    },
    addBackupTargetDialog() {
      if (this.selectBackupSource && this.selectBackupSource.length > 0) {
        // console.log("已经勾选数据源")
        // console.log("this.selectBackupSource:" + JSON.stringify(this.selectBackupSource))
        this.addOrUpdateBackupTargetTitle = "增加备份目标目录";
        this.addOrUpdateBackupTargetForm = {};
        this.addOrUpdateBackupTargetForm.backupSourceId = this.selectBackupSource[this.selectBackupSource.length - 1].id;
        this.addOrUpdateBackupTargetForm.rootPath = this.selectBackupSource[this.selectBackupSource.length - 1].rootPath;
        this.addOrUpdateBackupTargetDialogVisible = true;
        // console.log("this.addOrUpdateBackupTargetForm:" + JSON.stringify(this.addOrUpdateBackupTargetForm))
      } else {
        ElMessage({
          message: "请先选中数据源，再为其添加目标备份目录",
          type: 'error',
          duration: 2 * 1000
        })
      }
    },
    updateBackupTargetDialog() {
      if (this.selectBackupTargetIdArr.length == 1) {
        this.addOrUpdateBackupTargetTitle = "修改备份目标目录";
        this.addOrUpdateBackupTargetDialogVisible = true;
        backupTargetApi.getById(this.selectBackupTargetIdArr[0]).then(res => {
          console.log("根据id查询备份目标目录：" + JSON.stringify(res));
          this.addOrUpdateBackupTargetForm = res.data;
          this.addOrUpdateBackupTargetForm.rootPath = this.selectBackupSource[this.selectBackupSource.length - 1].rootPath;
        })
      } else if (this.selectBackupTargetIdArr.length > 1) {
        ElMessage({
          message: "所选中的备份目标目录数据超过一个，无法修改",
          type: 'error',
          duration: 2 * 1000
        })
      } else {
        ElMessage({
          message: "没有选中数据，无法修改",
          type: 'error',
          duration: 2 * 1000
        })
      }
    },
    /**
     * 增加或修改备份目标目录
     */
    addOrUpdateBackupTarget() {
      if (this.addOrUpdateBackupTargetForm.id) {
        backupTargetApi.update(this.addOrUpdateBackupTargetForm).then(res => {
          this.addOrUpdateBackupTargetDialogVisible = false;
          this.listBackupTarget(false);
          // 情况表单
          this.addOrUpdateBackupTargetForm = {};
          ElMessage({
            message: "修改成功，并已删除与该数据目标相关的备份文件",
            type: 'success',
            duration: 2 * 1000
          })
        }
        )
      } else {
        backupTargetApi.save(this.addOrUpdateBackupTargetForm).then(res => {
          this.addOrUpdateBackupTargetDialogVisible = false;
          this.listBackupTarget(false);
          // 情况表单
          this.addOrUpdateBackupTargetForm = {};

          ElMessage({
            message: "添加成功",
            type: 'success',
            duration: 2 * 1000
          })
        }
        )
      }
    },
    /**
     * 选中的备份目标目录发生变化
     * @param val
     */
    handleBackupTargetSelectionChange(val) {
      this.selectBackupTargetIdArr = [];
      val.forEach((item) => {
        this.selectBackupTargetIdArr.push(item.id);
      })
      // console.log("选中ID数组：" + JSON.stringify(this.selectBackupTargetIdArr));
    },
    /**
     * 删除选中的数据
     */
    removeByBackupTargetIds() {
      backupTargetApi.removeByIds(this.selectBackupTargetIdArr).then(res => {
        this.listBackupTarget(false);
        ElMessage({
          message: "删除成功",
          type: 'success',
          duration: 2 * 1000
        })
      })
    },

    /**
     * 分页大小改变
     */
    handleBackupTargetSizeChange(val) {
      this.backupTargetSize = val;
      this.listBackupTarget(false);
    },
    /**
     * 分页页数改变
     */
    handleBackupTargetCurrentChange(val) {
      this.backupTargetCurrent = val;
      this.listBackupTarget(false);
    },

    /**
     * 格式化日期和时间
     */
    formatDate(row, column, cellValue, index) {
      let date = new Date(cellValue);
      return date.toLocaleDateString() + " " + date.toLocaleTimeString();
    },

    truncateString(str, num) {
      if (str.length <= num) {
        return str;
      } else {
        return str.slice(0, num) + "...";
      }
    },

    /**
     * 复制文件路径
     * @param text
     */
    copyFilePath(text) {
      let eInput = document.createElement('input')
      eInput.value = text
      document.body.appendChild(eInput)
      eInput.select()
      let copyText = document.execCommand('Copy')
      eInput.style.display = 'none'
      if (copyText) {
        ElMessage.success('备份目标目录路径复制成功!')
      }
    },
  },
  beforeCreate() {
  },

  created() {
  },

  beforeMount() {

  },

  mounted() {

  },

  beforeUpdate() {

  },

  updated() {

  },

  beforeDestroy() {

  },
  destroyed() {

  },

  activated() {

  },
}


</script>

<style scoped lang="scss">
.tableTitle {
  background: #589A8D;
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 5px;
  padding: 8px;

  display: flex;
  justify-content: space-between;
}

.table {
  background: rgba(255, 255, 255, 1);
}

:deep(.el-table-column--selection) {
  .el-checkbox__label {
    color: #c0c4cc;
  }

  .el-checkbox__input.is-checked .el-checkbox__inner,
  .el-checkbox__input.is-indeterminate .el-checkbox__inner {
    background-color: #589A8D;
    border-color: #589A8D
  }

  .el-checkbox__input.is-focus .el-checkbox__inner,
  .el-checkbox__inner:hover {
    border-color: #589A8D;
  }
}

:deep(.el-pagination) {

  // 常规按钮样式
  .btn-prev,
  .btn-next,
  .number:not(.is-active) {
    color: #606266; // 普通文字颜色

    &:hover {
      color: #589A8D; // 悬停颜色
    }
  }

  // 当前选中页
  .number.is-active {
    background-color: #589A8D !important;
    border-color: #589A8D !important;
    color: white !important;
  }

  // 每页显示数量选择器
  .el-select .el-input {
    .el-input__wrapper {
      &:hover {
        box-shadow: 0 0 0 1px #589A8D inset;
      }

      &.is-focus {
        box-shadow: 0 0 0 1px #589A8D inset;
      }
    }
  }

  // 禁用状态
  button.disabled {
    color: #c0c4cc;
  }

  // 跳页输入框
  .el-pagination__editor {

    input:hover,
    input:focus {
      border-color: #589A8D;
    }
  }
}
</style>
