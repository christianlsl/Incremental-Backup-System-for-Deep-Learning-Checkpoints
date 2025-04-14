<template>
  <div class="common-layout">
    <el-container class="sys-param-container">
      <el-header class="sys-param-header">系统参数设置</el-header>
      <el-container class="remote-server-container">
        <el-header class="remote-server-header">远程服务器设置</el-header>
        <el-main>
          <div class="tableTitle">
            <div>
              远程服务器信息
            </div>
            <div style="display: flex;justify-content: center">
              <el-tooltip class="box-item" effect="dark" content="增加服务器" placement="top">
                <el-icon style="font-size:22px;  margin-right: 8px;color:#e9ecf0;">
                  <CirclePlus @click="addServerDialog()" />
                </el-icon>
              </el-tooltip>
            </div>
          </div>
          <el-table :data="remoteServerList" border>
            <el-table-column prop="connectionName" label="服务器信息" min-width="120">
              <template #default="scope">
                <div style="display: flex">
                  <div>
                    <div>
                      <el-tooltip :content="(scope.row.connectionName != null && !('' === scope.row.connectionName)) ?
                        scope.row.connectionName :
                        '用户未设置服务器介绍'">
                        <span>
                          {{
                            truncateString((scope.row.connectionName != null && !('' === scope.row.connectionName)) ?
                              scope.row.connectionName :
                              "用户未设置服务器介绍", 10)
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
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="host" label="主机" min-width="120" :show-overflow-tooltip="true" />
            <el-table-column prop="port" label="端口" :show-overflow-tooltip="true" />
            <el-table-column prop="username" label="用户名" :show-overflow-tooltip="true" />
            <el-table-column fixed="right" label="删除">
              <template #default="scope">
                <el-button link type="danger" size="small" @click="handleDelete(scope.row.id)">
                  删除
                </el-button>
              </template>
            </el-table-column>
            <el-table-column fixed="right" label="修改">
              <template #default="scope">
                <el-button link type="primary" size="small" @click="handleEdit(scope.row.id)">
                  修改
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div style="padding: 10px">
            <el-pagination background layout="total, sizes, prev, pager, next, jumper" :page-sizes="[5, 10, 15]"
              :total=ServerTotal v-model:current-page="ServerCurrent" v-model:page-size="ServerSize" size="small"
              @size-change="handleServerSizeChange" @current-change="handleServerCurrentChange" />
          </div>
        </el-main>
      </el-container>
      <el-main style=" width: 100%;display: flex;">
        <div class="ignore-file-container">
          <div class="tableTitle">
            <div>
              忽略文件设置
            </div>
            <div style="display: flex;justify-content: center">
              <el-input v-model="ignoreFileInput" placeholder="输入忽略文件名" size="small" style="margin-right: 10px" />
              <CirclePlus style="width: 1.3em; height: 1.3em; margin-right: 8px;color:#0368c5;"
                @click="addIgnoreFile()" />
              <Delete style="width: 1.3em; height: 1.3em; margin-right: 8px;color:#f54248"
                @click="deleteIgnoreFile()" />
            </div>
          </div>
          <el-table :data="ignoreFileList" border @selection-change="handleIgnoreFileSelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column prop="value" label="文件名" :show-overflow-tooltip="true" />
          </el-table>
        </div>
        <div class="ignore-file-container">
          <div class="tableTitle">
            <div>
              忽略目录设置
            </div>
            <div style="display: flex;justify-content: center">
              <el-input v-model="ignoreDirectoryInput" placeholder="输入忽略目录名" size="small" style="margin-right: 10px" />
              <CirclePlus style="width: 1.3em; height: 1.3em; margin-right: 8px;color:#0368c5;"
                @click="addIgnoreDirectory()" />
              <Delete style="width: 1.3em; height: 1.3em; margin-right: 8px;color:#f54248"
                @click="deleteIgnoreDirectory()" />
            </div>
          </div>
          <el-table :data="ignoreDirectoryList" border @selection-change="handleIgnoreDirectorySelectionChange">
            <el-table-column type="selection" width="55" align="center" />
            <el-table-column prop="value" label="目录名" :show-overflow-tooltip="true" />
          </el-table>
        </div>
      </el-main>
      <el-footer>
        <div class="footer">
          <el-button @click="closeSysParam()">取 消</el-button>
          <el-button @click="saveSysParam()" color="#589A8D" plain>保 存</el-button>
        </div>
      </el-footer>

      <!-- 修改服务器信息 -->
      <el-dialog v-model="updateServerDialogVisible" :title=addOrUpdateServerTitle width="400px">
        <el-form :model="addOrUpdateServerForm" label-width="120px" ref="updateServerDialogRef">
          <el-form-item label="连接名称">
            <el-input v-model="addOrUpdateServerForm.connectionName" placeholder="connectionName" />
          </el-form-item>
          <el-form-item label="主机">
            <el-input v-model="addOrUpdateServerForm.host" placeholder="host" />
          </el-form-item>
          <el-form-item label="端口">
            <el-input v-model="addOrUpdateServerForm.port" placeholder="port" />
          </el-form-item>
          <el-form-item label="用户名">
            <el-input v-model="addOrUpdateServerForm.username" placeholder="username" />
          </el-form-item>
          <el-form-item label="原密码">
            <el-input v-model="addOrUpdateServerForm.oldPassword" placeholder="oldPassword" />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="addOrUpdateServerForm.newPassword" placeholder="newPassword" show-password />
          </el-form-item>
        </el-form>
        <el-button plain style="float: left;margin-left: 80px" type="success"
          @click="testConnection('update')">测试连接</el-button>
        <div v-loading="loading" style="margin-top: 10px"></div>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="updateServerDialogVisible = false">取 消</el-button>
            <el-button type="primary" @click="updateServer">
              确 定
            </el-button>
          </span>
        </template>
      </el-dialog>
      <!-- 添加服务器信息 -->
      <el-dialog v-model="addServerDialogVisible" :title=addOrUpdateServerTitle width="400px">
        <el-form :model="addOrUpdateServerForm" :rules="rules" label-width="120px" ref="addServerDialogRef">
          <el-form-item label="连接名称" prop="connectionName">
            <el-input v-model="addOrUpdateServerForm.connectionName" placeholder="connectionName" />
          </el-form-item>
          <el-form-item label="主机" prop="host">
            <el-input v-model="addOrUpdateServerForm.host" placeholder="host" />
          </el-form-item>
          <el-form-item label="端口" prop="port">
            <el-input v-model="addOrUpdateServerForm.port" placeholder="port" />
          </el-form-item>
          <el-form-item label="用户名" prop="username">
            <el-input v-model="addOrUpdateServerForm.username" placeholder="username" />
          </el-form-item>
          <el-form-item label="密码" prop="newPassword">
            <el-input v-model="addOrUpdateServerForm.newPassword" placeholder="Password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button plain type="success" @click="testConnection('add')">测试连接</el-button>
            <div v-loading="loading" style="margin-top: 10px"></div>
          </el-form-item>
          <el-form-item>

            <el-button @click="addServerDialogVisible = false">取 消</el-button>
            <el-button type="primary" @click="addServer">
              确 定
            </el-button>

          </el-form-item>
        </el-form>


      </el-dialog>
    </el-container>
  </div>
</template>

<script>
import remoteServerApi from "../api/remoteServerApi.js";
import sysParamApi from "../api/sysParamApi.js";
import { ElMessage } from "element-plus";

export default {
  components: {},
  data() {
    return {
      // 系统参数修改
      ignoreFileList: [],
      ignoreDirectoryList: [],
      ignoreFileInput: '',
      ignoreDirectoryInput: '',
      selectIgnoreFileList: [],
      selectIgnoreDirectoryList: [],
      // 远程服务器列表
      remoteServerList: [],
      // 修改或新增远程服务器
      updateServerDialogVisible: false,
      addServerDialogVisible: false,
      addOrUpdateServerTitle: '添加或修改服务器信息',
      addOrUpdateServerForm: { port: 22 },
      // 分页查询
      searchServerForm: {},
      ServerCurrent: 1,
      ServerSize: 5,
      ServerTotal: 0,
      loading: false,
      rules: {
        connectionName: [
          { required: true, message: '连接名称不能为空', trigger: 'blur' },
          { min: 3, max: 15, message: '连接名称长度应在3到15个字符之间', trigger: 'blur' }
        ],
        host: [
          { required: true, message: '主机不能为空', trigger: 'blur' },
          { type: 'ip', message: '请输入有效的IP地址', trigger: 'blur' }
        ],
        port: [
          { required: true, message: '端口不能为空', trigger: 'blur' },
          { type: "number", min: 1, max: 65535, message: '端口范围应在1到65535之间', trigger: 'blur' }
        ],
        username: [
          { required: true, message: '用户名不能为空', trigger: 'blur' },
        ],
        newPassword: [
          { required: true, message: '密码不能为空', trigger: 'blur' },
        ]
      }
    }
  },
  computed: {},
  watch: {},
  methods: {
    listServer() {
      this.searchServerForm.current = this.ServerCurrent;
      this.searchServerForm.size = this.ServerSize;
      remoteServerApi.list(this.searchServerForm).then(res => {
        this.remoteServerList = res.data.records;
        this.ServerTotal = res.data.total;
        this.$emit("serverListChange");
      })
    },
    /**
     * 分页大小改变
     */
    handleServerSizeChange(val) {
      this.ServerSize = val;
      this.listServer(false);
    },
    /**
     * 分页页数改变
     */
    handleServerCurrentChange(val) {
      this.ServerCurrent = val;
      this.listServer(false);
    },
    addServerDialog() {
      this.addServerDialogVisible = true;
      this.addOrUpdateServerTitle = "添加服务器信息";
      this.addOrUpdateServerForm = { port: 22 };
    },
    handleEdit(index) {
      this.updateServerDialogVisible = true;
      this.addOrUpdateServerTitle = "修改服务器信息";
      this.addOrUpdateServerForm = this.remoteServerList.find(item => item.id === index);
    },
    handleDelete(index) {
      console.log("删除服务器id: " + index);
      remoteServerApi.removeById(index).then(res => {
        this.listServer(false);
        ElMessage({
          message: "删除成功",
          type: 'success',
          duration: 2 * 1000
        })
      }).catch(err => {
        ElMessage({
          message: "删除失败" + err,
          type: 'error',
          duration: 2 * 1000
        })
      })
    },
    updateServer() {
      if (this.addOrUpdateServerForm.newPassword != null && this.addOrUpdateServerForm.oldPassword == null || this.addOrUpdateServerForm.oldPassword == "") {
        ElMessage({
          message: "请输入原密码",
          type: 'error',
          duration: 2 * 1000
        })
        return;
      }
      if (this.addOrUpdateServerForm.oldPassword != null && this.addOrUpdateServerForm.newPassword == null || this.addOrUpdateServerForm.newPassword == "") {
        ElMessage({
          message: "请输入新密码",
          type: 'error',
          duration: 2 * 1000
        })
        return;
      }
      remoteServerApi.update(this.addOrUpdateServerForm).then(res => {
        this.listServer(false);
        this.updateServerDialogVisible = false;
        ElMessage({
          message: "修改成功",
          type: 'success',
          duration: 2 * 1000
        })
      }).catch(err => {
        ElMessage({
          message: "修改失败" + err,
          type: 'error',
          duration: 2 * 1000
        })
      })
    },
    addServer() {
      this.$refs.addServerDialogRef.validate(valid => {
        //表单验证失败
        if (!valid) {
          //提示语
          ElMessage({
            message: "请输入完整信息",
            type: 'error',
            duration: 2 * 1000
          })
          return false;
        }
        remoteServerApi.save(this.addOrUpdateServerForm).then(res => {
          this.listServer(false);
          this.addServerDialogVisible = false;
          ElMessage({
            message: "添加成功",
            type: 'success',
            duration: 2 * 1000
          })
        }).catch(err => {
          ElMessage({
            message: "添加失败" + err,
            type: 'error',
            duration: 2 * 1000
          })
        })
      })
    },
    testConnection(formRef) {
      const ref = formRef === 'add' ? this.$refs.addServerDialogRef : this.$refs.updateServerDialogRef;
      ref && ref.validate(valid => {
        //表单验证失败
        if (!valid) {
          //提示语
          ElMessage({
            message: "请输入完整信息",
            type: 'error',
            duration: 2 * 1000
          })
          return false;
        }
        if (this.addOrUpdateServerForm.newPassword == null || this.addOrUpdateServerForm.newPassword == '') {
          ElMessage({
            message: "密码不能为空，请在新密码框中输入密码",
            type: 'error',
            duration: 2 * 1000
          })
          return;
        }
        this.loading = true;
        remoteServerApi.testConnection(this.addOrUpdateServerForm).then(res => {
          ElMessage({
            message: "测试连接成功",
            type: 'success',
            duration: 2 * 1000
          })
        }).catch(err => {
          ElMessage({
            message: "测试连接失败 ",
            type: 'error',
            duration: 2 * 1000
          })
        }).finally(() => {
          this.loading = false;
        })
      })
    },
    /**
     * 添加忽略文件名
     */
    addIgnoreFile() {
      console.log("添加忽略文件名");
      if ("" === this.ignoreFileInput) {
        ElMessage({
          message: "文件名不能为空",
          type: 'error',
          duration: 2 * 1000
        })
        return;
      }
      for (let i = 0; i < this.ignoreFileList.length; i++) {
        if (this.ignoreFileInput === this.ignoreFileList[i].value) {
          ElMessage({
            message: "文件名已经存在",
            type: 'error',
            duration: 2 * 1000
          })
          return;
        }
      }
      this.ignoreFileList.push({ id: this.ignoreFileList.length, value: this.ignoreFileInput });
      this.ignoreFileInput = '';
    },
    handleIgnoreFileSelectionChange(val) {
      this.selectIgnoreFileList = val;
      // console.log("val:" + JSON.stringify(val))
    },
    deleteIgnoreFile() {
      this.ignoreFileList = this.ignoreFileList.filter(item => !this.selectIgnoreFileList.includes(item));
    },
    /**
     * 添加忽略目录名
     */
    addIgnoreDirectory() {
      console.log("添加忽略文件名");
      if ("" === this.ignoreDirectoryInput) {
        ElMessage({
          message: "文件名不能为空",
          type: 'error',
          duration: 2 * 1000
        })
        return;
      }
      for (let i = 0; i < this.ignoreDirectoryList.length; i++) {
        if (this.ignoreDirectoryInput === this.ignoreDirectoryList[i].value) {
          ElMessage({
            message: "文件名已经存在",
            type: 'error',
            duration: 2 * 1000
          })
          return;
        }
      }
      this.ignoreDirectoryList.push({ id: this.ignoreDirectoryList.length, value: this.ignoreDirectoryInput });
      this.ignoreDirectoryInput = '';
    },
    handleIgnoreDirectorySelectionChange(val) {
      this.selectIgnoreDirectoryList = val;
      // console.log("val:" + JSON.stringify(val))
    },
    deleteIgnoreDirectory() {
      this.ignoreDirectoryList = this.ignoreDirectoryList.filter(item => !this.selectIgnoreDirectoryList.includes(item));
    },
    saveSysParam() {
      let ignoreFileParam = {
        paramName: "ignore_file_name",
        ignoreParamList: this.ignoreFileList
      };
      sysParamApi.updateIgnore(ignoreFileParam).then(res => {
        let ignoreDirectoryParam = {
          paramName: "ignore_directory_name",
          ignoreParamList: this.ignoreDirectoryList
        };
        sysParamApi.updateIgnore(ignoreDirectoryParam).then(res1 => {
          ElMessage({
            message: "保存成功",
            type: 'success',
            duration: 2 * 1000
          })
        })
      })
      this.$emit("closeSysParamDialog");
    },
    closeSysParam() {
      this.$emit("closeSysParamDialog");
    },
    truncateString(str, num) {
      if (str.length <= num) {
        return str;
      } else {
        return str.slice(0, num) + "...";
      }
    },
  },

  beforeCreate() {
  },

  created() {
    sysParamApi.getByParamName("ignore_file_name").then(res => {
      this.ignoreFileList = res.data;
      // console.log("this.ignoreFileList:" + JSON.stringify(this.ignoreFileList));
    })
    sysParamApi.getByParamName("ignore_directory_name").then(res => {
      this.ignoreDirectoryList = res.data;
    })
    this.listServer();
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
.sys-param-container {
  background-color: rgba(219, 248, 232, 0.8);
  padding: 10px;
  border-radius: 10px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.sys-param-container .el-header {
  position: relative;
  width: 100%;
  background-color: #589A8D;
  color: #1a1a1a;
  border-radius: 10px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.sys-param-container .sys-param-header {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 15px;
  padding: 8px;
  display: flex;
  justify-content: center;

}

.remote-server-container {
  width: 90%;
  display: flex;
  justify-content: center;
  background-color: rgba(255, 255, 255, 0.8);
  padding: 3px;
  border-radius: 10px;
}

.remote-server-container .remote-server-header {
  height: 40px;
  font-size: 15px;
  font-weight: bold;
  margin-bottom: 15px;
  background: #8FC1B5;
  display: flex;
  justify-content: center;
  align-items: center;
}

.ignore-file-container {
  width: 48%;
  margin: 3px;
  padding: 5px;
  background-color: rgba(255, 255, 255, 0.8);
  border-radius: 10px;
}

.tableTitle {
  background: #8FC1B5;
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 5px;
  padding: 8px;
  color: #1a1a1a;
  border-radius: 10px;
  display: flex;
  justify-content: space-between;
}

.footer {
  //background: #069ad2;
  display: flex;
  justify-content: flex-end;
  align-items: center;
}
</style>
