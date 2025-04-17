<template>
  <div>
    <div class="tableTitle">
      <div>
        数据源目录管理
      </div>
      <div style="display: flex;align-items: center">
        <el-tooltip class="box-item" effect="dark" content="删除无用的数据，如数据源中已经删除的数据，将其从备份目录中删除，并相应删除其备份记录" placement="top">
          <el-icon style="font-size:22px; margin-right: 8px;color:#333d52;">
            <Delete @click="clearBySourceId()" />
          </el-icon>
        </el-tooltip>
        <el-tooltip class="box-item" effect="dark" content="为勾选的数据源执行备份" placement="top">
          <el-icon style="font-size:22px;  margin-right: 8px;color:#333d52;">
            <DocumentCopy @click="backupBySourceId()" />
          </el-icon>
        </el-tooltip>
        <el-tooltip class="box-item" effect="dark" content="增加数据源" placement="top">
          <el-icon style="font-size:22px;  margin-right: 8px;color:#e9ecf0;">
            <CirclePlus @click="addBackupSourceDialog()" />
          </el-icon>
        </el-tooltip>
        <el-tooltip class="box-item" effect="dark" content="删除数据源" placement="top">
          <el-icon style="font-size:22px;  margin-right: 8px;color:#e9ecf0;">
            <Remove @click="removeByBackupSourceIds()" />
          </el-icon>
        </el-tooltip>
        <el-tooltip class="box-item" effect="dark" content="修改数据源" placement="top">
          <el-icon style="font-size:22px;  margin-right: 8px;color:#e9ecf0;">
            <Edit @click="updateBackupSourceDialog()" />
          </el-icon>
        </el-tooltip>
        <el-tooltip class="box-item" effect="dark" content="条件查询" placement="top">
          <el-icon style="font-size:22px;  margin-right: 8px;color:#e9ecf0;">
            <Search @click="searchBackupSourceDialogVisible = true" />
          </el-icon>

        </el-tooltip>
      </div>
    </div>
    <div class="table">
      <el-table :data="sourceList" @selection-change="handleBackupSourceSelectionChange" @select="changeSource" border
        fit :header-cell-style="{ background: '#f7f8fa', color: '#606266' }" max-height=400>
        <el-table-column type="selection" width="40" align="center" />
        <!--        <el-table-column prop="id" label="编号" width="100" resizable :show-overflow-tooltip="true"/>-->
        <el-table-column prop="backupName" label="数据源信息" min-width="700" resizable :show-overflow-tooltip="true">
          <template #default="scope">
            <div style="display: flex">
              <div>
                <div>
                  <el-tooltip :content="(scope.row.backupName != null && !('' === scope.row.backupName)) ?
                    scope.row.backupName :
                    '用户未设置数据源介绍'">
                    <span>
                      {{
                        truncateString((scope.row.backupName != null && !('' === scope.row.backupName)) ?
                          scope.row.backupName :
                          "用户未设置数据源介绍", 10)
                      }}
                    </span>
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

              <div style="display: flex;align-items: center;margin-left: 20px">
                <div style="margin-right: 5px;">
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
                    <el-tooltip :content=scope.row.rootPath style="margin-left: 5px">
                      <div style="color: #3f5c8a;display: flex;align-items: center">
                        {{ truncateString(scope.row.rootPath, 30) }}
                      </div>
                    </el-tooltip>
                  </div>
                  <div style="color: #a4a4a4;font-size: 12px;display: flex;align-items: center">
                    <div
                      style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 0px 3px;height: 18px">
                      备份方式
                    </div>
                    <span style="margin-left: 3px">
                      <span v-if="scope.row.backupType == 0"
                        @click="seeFileMessage(scope.row.id, scope.row.backupName)">
                        数据全部备份到多个目标目录中
                      </span>
                      <span v-if="scope.row.backupType == 1"
                        @click="seeFileMessage(scope.row.id, scope.row.backupName)">
                        数据分散备份到多个目标目录中
                      </span>
                    </span>
                  </div>
                </div>

                <el-tooltip content="复制数据源根目录路径">
                  <CopyDocument style="width: 1.3em; height: 1.3em;color:#4783e5;margin-left: 5px"
                    @click="copyFilePath(scope.row.rootPath)" />
                </el-tooltip>

                <el-tooltip content="查看数据源对应文件结构">
                  <Files style="width: 1.3em; height: 1.3em;color:#4783e5;margin-left: 5px"
                    @click="seeFileMessage(scope.row.id, scope.row.backupName)" />
                </el-tooltip>

                <div style="font-size:12px;margin-left: 10px;text-align: center;">
                  <div
                    style="display:flex;justify-content: center;align-items: center;color:#888888;font-size: 12px;border:#c7c7c7 1px solid;border-radius: 2px;padding: 0px 3px;height: 18px">
                    是否压缩
                  </div>
                  <div>
                    {{ scope.row.isCompress === 0 ? '否' : '是' }}
                  </div>
                </div>
                <div style="font-size:12px;margin-left: 10px;text-align: center;">
                  <div
                    style="display:flex;justify-content: center;align-items: center;color:#888888;font-size: 12px;border:#c7c7c7 1px solid;border-radius: 2px;padding: 0px 3px;height: 18px">
                    备份次数
                  </div>
                  <div>
                    {{ scope.row.backupNum }}
                  </div>
                </div>

              </div>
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
          :total=backupSourceTotal v-model:current-page="backupSourceCurrent" v-model:page-size="backupSourceSize"
          size="small" @size-change="handleBackupSourceSizeChange" @current-change="handleBackupSourceCurrentChange" />
      </div>
    </div>
    <!-- 添加或修改数据源 -->
    <el-dialog v-model="addOrUpdateBackupSourceDialogVisible" :title=addOrUpdateBackupSourceTitle width="30%">
      <el-form :model="addOrUpdateBackupSourceForm">
        <el-form-item label="数据源类型" :label-width="110" required>
          <el-radio-group v-model="addOrUpdateBackupSourceForm.isRemote">
            <el-radio-button value="false">本地</el-radio-button>
            <el-radio-button value="true">服务器</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="addOrUpdateBackupSourceForm.isRemote == 'true'" label="服务器地址" :label-width="110">
          <el-select v-model="addOrUpdateBackupSourceForm.remoteServerId" placeholder="select server">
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
        <el-form-item label="根目录" :label-width="110" required>
          <el-input v-model="addOrUpdateBackupSourceForm.rootPath" autocomplete="off" />
        </el-form-item>
        <el-form-item label="基 本 介 绍" :label-width="110">
          <el-input v-model="addOrUpdateBackupSourceForm.backupName" autocomplete="off" />
        </el-form-item>
        <el-form-item label="备 份 类 型" :label-width="110">
          <el-select v-model="addOrUpdateBackupSourceForm.backupType" placeholder="请选择备份类型">
            <el-option v-for="item in backupTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="是 否 压 缩" :label-width="110">
          <el-radio-group v-model="addOrUpdateBackupSourceForm.isCompress" class="ml-4">
            <el-radio v-for="item in isCompressOptions" :value="item.value" size="default">{{ item.label }}</el-radio>
          </el-radio-group>
        </el-form-item>

      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addOrUpdateBackupSourceDialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="addOrUpdateBackupSource">
            确 定
          </el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 查询数据源 -->
    <el-dialog v-model="searchBackupSourceDialogVisible" title="请输入要查询的字段，不需要查询的可以空着" width="30%">
      <el-form :model="searchBackupSourceForm">
        <el-form-item label="数据源根目录" :label-width="110">
          <el-input v-model="searchBackupSourceForm.rootPath" autocomplete="off" />
        </el-form-item>
        <el-form-item label="基 本 介 绍" :label-width="110">
          <el-input v-model="searchBackupSourceForm.backupName" autocomplete="off" />
        </el-form-item>
        <el-form-item label="备 份 类 型" :label-width="110">
          <el-select v-model="searchBackupSourceForm.backupType" class="m-2" placeholder="请选择备份类型">
            <el-option v-for="item in backupTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="searchBackupSourceDialogVisible = false">取 消</el-button>
          <el-button @click="clearSearch()">清 空</el-button>
          <el-button type="primary" @click="listBackupSource(true)">
            查 询
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>

import backupSourceApi from "../api/backupSourceApi.js";
import { ElMessage } from "element-plus";
import backupApi from "../api/backupApi.js";

const addOrUpdateBackupSourceFormConst = {
  backupType: 0,
  isCompress: 0
}

export default {
  components: {},
  props: {
    remoteServerList: Array
  },
  data() {
    return {
      sourceList: [],
      // 增加或修改数据源
      addOrUpdateBackupSourceDialogVisible: false,
      addOrUpdateBackupSourceTitle: '',
      addOrUpdateBackupSourceForm: {
        isRemote: "false",
      },
      backupTypeOptions: [
        {
          value: 0,
          label: '数据源的数据全部备份到每个目标目录中',
        },
        {
          value: 1,
          label: '数据源的数据分散备份到多个目标目录中',
        }
      ],
      isCompressOptions: [
        {
          value: 0,
          label: '否',
        },
        {
          value: 1,
          label: '是',
        }
      ],
      // 查询数据源
      searchBackupSourceDialogVisible: false,
      searchBackupSourceForm: {},
      backupSourceCurrent: 1,
      backupSourceSize: 10,
      backupSourceTotal: 0,
      // 选择的数据源id数组
      selectBackupSourceIdArr: [],

      selectBackupSource: '',
      fileMessageSourceId: '',
    };
  },
  computed: {},
  watch: {
    remoteServerList: {
      handler(newValue, oldValue) {
        // console.log("remoteServerList父组件数据更新:" + JSON.stringify(newValue));
      },
    }
  },
  methods: {
    /**
     * 分页查询数据源
     */
    listBackupSource(isSearch) {
      this.searchBackupSourceForm.current = this.backupSourceCurrent;
      this.searchBackupSourceForm.size = this.backupSourceSize;
      backupSourceApi.list(this.searchBackupSourceForm).then(res => {
        // console.log(JSON.stringify(res))
        this.sourceList = res.data.records;
        this.backupSourceTotal = res.data.total;
        if (isSearch == true) {
          this.searchBackupSourceDialogVisible = false;
          ElMessage({
            message: "查询成功",
            type: 'success',
            duration: 2 * 1000
          })
        }
      })
    },
    /**
     * 清空查询条件
     */
    clearSearch() {
      this.searchBackupSourceDialogVisible = false;
      this.searchBackupSourceForm = {};
      this.listBackupSource(true);
    },
    addBackupSourceDialog() {
      this.addOrUpdateBackupSourceTitle = "增加数据源";
      this.addOrUpdateBackupSourceDialogVisible = true;
      this.addOrUpdateBackupSourceForm = {};
      this.addOrUpdateBackupSourceForm = JSON.parse(JSON.stringify(addOrUpdateBackupSourceFormConst));
    },
    updateBackupSourceDialog() {
      if (this.selectBackupSourceIdArr.length == 1) {
        this.addOrUpdateBackupSourceTitle = "修改数据源";
        this.addOrUpdateBackupSourceDialogVisible = true;
        backupSourceApi.getById(this.selectBackupSourceIdArr[0]).then(res => {
          // console.log("根据id查询数据源：" + JSON.stringify(res));
          this.addOrUpdateBackupSourceForm = res.data;
        })
      } else if (this.selectBackupSourceIdArr.length > 1) {
        ElMessage({
          message: "所选中的数据源数据超过一个，无法修改",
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
     * 增加或修改数据源
     */
    addOrUpdateBackupSource() {
      if (this.addOrUpdateBackupSourceForm.id) {
        backupSourceApi.update(this.addOrUpdateBackupSourceForm).then(res => {
          this.addOrUpdateBackupSourceDialogVisible = false;
          this.listBackupSource(false);
          // 情况表单
          this.addOrUpdateBackupSourceForm = {};
          ElMessage({
            message: "修改成功，并已删除与该数据源相关的备份文件",
            type: 'success',
            duration: 2 * 1000
          })
        }
        )
      } else {
        // console.log("this.addOrUpdateBackupSourceForm:" + JSON.stringify(this.addOrUpdateBackupSourceForm))
        backupSourceApi.save(this.addOrUpdateBackupSourceForm).then(res => {
          this.addOrUpdateBackupSourceDialogVisible = false;
          this.listBackupSource(false);
          // 情况表单
          this.addOrUpdateBackupSourceForm = {};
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
     * 选中的数据源发生变化
     * @param val
     */
    handleBackupSourceSelectionChange(val) {
      this.selectBackupSourceIdArr = [];
      val.forEach((item) => {
        this.selectBackupSourceIdArr.push(item.id);
      })
      // console.log("选中ID数组：" + JSON.stringify(this.selectBackupSourceIdArr));
    },
    /**
     * 删除选中的数据
     */
    removeByBackupSourceIds() {
      backupSourceApi.removeByIds(this.selectBackupSourceIdArr).then(res => {
        this.listBackupSource(false);
        this.changeSource([]);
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
    handleBackupSourceSizeChange(val) {
      this.backupSourceSize = val;
      this.listBackupSource(false);
    },
    /**
     * 分页页数改变
     */
    handleBackupSourceCurrentChange(val) {
      this.backupSourceCurrent = val;
      this.listBackupSource(false);
    },

    /**
     * 点击表格的一行触发
     * @param val 所点击行的数据
     */
    changeSource(val) {
      // console.log("changeSource,val:" + JSON.stringify(val));
      this.selectBackupSource = val;
      this.$emit("changeSourceChange", this.selectBackupSource);
    },

    /**
     * 格式化日期和时间
     */
    formatDate(row, column, cellValue, index) {
      let date = new Date(cellValue);
      return date.toLocaleDateString() + " " + date.toLocaleTimeString();
    },

    /**
     * 对指定的数据源进行备份
     */
    backupBySourceId() {
      if (this.selectBackupSourceIdArr.length > 0) {
        for (let i = 0; i < this.selectBackupSourceIdArr.length; i++) {
          backupApi.backupBySourceId(this.selectBackupSourceIdArr[i]).then(res => {
            ElMessage({
              message: "数据源：" + this.selectBackupSourceIdArr[i] + " 添加备份成功，正在准备备份信息，请耐心等候",
              type: 'success',
              duration: 2 * 1000
            })
          })
        }
      } else {
        ElMessage({
          message: "没有选中数据源，无法备份",
          type: 'error',
          duration: 2 * 1000
        })
      }
    },

    /**
     * 对指定的数据源删除无效数据
     */
    clearBySourceId() {
      if (this.selectBackupSourceIdArr.length > 0) {
        for (let i = 0; i < this.selectBackupSourceIdArr.length; i++) {
          backupApi.clearBySourceId(this.selectBackupSourceIdArr[i]).then(res => {
            ElMessage({
              message: "数据源：" + this.selectBackupSourceIdArr[i] + " 开始清理",
              type: 'success',
              duration: 2 * 1000
            })
          })
        }
      } else {
        ElMessage({
          message: "没有选中数据源，无法备份",
          type: 'error',
          duration: 2 * 1000
        })
      }
    },
    /**
     * 查看sourceId对应的文件结构
     * @param sourceId
     */
    seeFileMessage(sourceId, backupName) {
      console.log("seeFileMessage：" + sourceId);
      this.fileMessageSourceId = sourceId;
      this.fileMessageBackupName = backupName;
      this.$emit("fileMessageSourceChange", this.fileMessageSourceId, this.fileMessageBackupName);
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
        ElMessage.success('数据源根目录路径复制成功!')
      }
    },
  },

  beforeCreate() {
  },

  created() {
    this.listBackupSource(false);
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

/* Element Plus 自定义样式 */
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
