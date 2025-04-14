<template>
  <div class="container">

    <div style="padding: 10px">
      <el-menu :default-active="activeIndex" class="menuClass" background-color="#D2E8E3" text-color="#2C3532"
        active-text-color="#007566" mode="horizontal" :ellipsis="false" @select="handleSelectActive">
        <el-menu-item index="3">
          <!--          <img-->
          <!--              style="width: 100px"-->
          <!--              src="../assets/EasyBackup.png"-->
          <!--              alt="Element logo"-->
          <!--          />-->
          <span style="color:#265C4B;font-weight: bold">增量备份系统</span>
        </el-menu-item>
        <div class="flex-grow" />
        <el-menu-item index="3">备份</el-menu-item>
        <el-menu-item index="4">备份任务管理</el-menu-item>
        <el-menu-item index="5">备份文件管理</el-menu-item>
        <el-menu-item index="6">备份记录管理</el-menu-item>
        <el-menu-item index="7">
          <el-icon>
            <Setting />
          </el-icon>
        </el-menu-item>

      </el-menu>

      <div class="bodyDiv" v-if="activeIndex === '3'">
        <div class="table1Div">
          <BackupSourceTable :remoteServerList="remoteServerList" @changeSourceChange="changeSourceChange()"
            @fileMessageSourceChange="fileMessageSourceChange()" ref="backupSourceTable"></BackupSourceTable>
        </div>
        <div style="width: 10px"></div>
        <div class="table1Div">
          <BackupTargetTable :remoteServerList="remoteServerList" :selectBackupSource="selectBackupSource">
          </BackupTargetTable>
        </div>
        <div class="table1FooterDiv">
          <ClearProgressTable :task-list="clearTaskList" :truncate-string="truncateString" :format-time="formatTime"
            @copy-path="copyFilePath" />
        </div>
        <div style="width: 10px"></div>
        <div class="table1FooterDiv">
          <BackupProgressTable :task-list="backupTaskList" :truncate-string="truncateString" :format-time="formatTime"
            @copy-path="copyFilePath" />
        </div>
      </div>

      <div v-if="activeIndex === '4'" class="bodyDiv">
        <div class="table2Div">
          <BackupTaskTable></BackupTaskTable>
        </div>
      </div>

      <div v-if="activeIndex === '5'" class="bodyDiv">
        <div class="table2Div">
          <BackupFileTable></BackupFileTable>
        </div>
      </div>

      <div v-if="activeIndex === '6'" class="bodyDiv">
        <div class="table2Div">
          <BackupFileHistoryTable></BackupFileHistoryTable>
        </div>
      </div>

      <div v-if="activeIndex === '10'" class="bodyDiv">
        <div class="table2Div">
          <FileMessageTree :fileMessageSourceId="fileMessageSourceId" :fileMessageBackupName="fileMessageBackupName">
          </FileMessageTree>
        </div>
      </div>

      <!-- 系统参数设置 -->
      <el-dialog v-model="sysParamDialogVisible" title="" width="50%">
        <SysParam ref="sysParamRef" @closeSysParamDialog="sysParamDialogVisible = false"
          @serverListChange="handleServerListChange">
        </SysParam>
      </el-dialog>
    </div>
    <AppFooter style="margin-top: 10px"></AppFooter>
  </div>
</template>

<script>
import BackupSourceTable from "../components/BackupSourceTable.vue";
import BackupTargetTable from "../components/BackupTargetTable.vue";
import BackupTaskTable from "../components/BackupTaskTable.vue";
import BackupFileTable from "../components/BackupFileTable.vue";
import BackupFileHistoryTable from "../components/BackupFileHistoryTable.vue";
import ClearProgressTable from '../components/ClearProgressTable.vue';
import BackupProgressTable from '../components/BackupProgressTable.vue';
import backupTaskApi from "../api/backupTaskApi.js";
import AppFooter from "../components/AppFooter.vue";
import FileMessageTree from "../components/FileMessageTree.vue";
import { ElMessage, ElNotification } from "element-plus";
import SysParam from "../components/SysParam.vue";
import constant from "../constant.js";
import timeDisplayUtil from "../utils/timeDisplayUtil.js";
import storageUtil from "../utils/storageUtil.js";
import remoteServerApi from "../api/remoteServerApi.js";
export default {
  components: {
    FileMessageTree,
    BackupSourceTable,
    BackupTargetTable,
    BackupTaskTable,
    BackupFileTable,
    BackupFileHistoryTable,
    ClearProgressTable,
    BackupProgressTable,
    AppFooter,
    SysParam
  },
  data() {
    return {
      // 数据源
      selectBackupSource: {},
      //服务器列表
      remoteServerList: [],
      searchServerForm: {},
      // 文件信息树
      fileMessageSourceId: "",
      // 备份任务列表
      backupTaskList: [],
      backupTaskListDialogVisible: false,
      // 当前备份任务的备份目标文件路径
      // curTargetFilePath: "none",
      // 清理任务列表
      clearTaskList: [],
      clearTaskListDialogVisible: false,
      // 系统参数
      sysParamDialogVisible: false,
      // 页面切换
      activeIndex: "3",
      // websocket
      socket: undefined,
      lockReconnect: false,
      heartbeatTime: 1000,
    };
  },
  computed: {},
  watch: {},
  methods: {
    /**
     * 切换数据源
     */
    changeSourceChange() {
      console.log("子组件选中数据源更新");
      this.selectBackupSource = this.$refs.backupSourceTable.selectBackupSource;
    },

    /**
     * 服务器列表更新
     */
    handleServerListChange() {
      this.searchServerForm.current = 1;
      this.searchServerForm.size = 20;
      remoteServerApi.list(this.searchServerForm).then(res => {
        this.remoteServerList = res.data.records;
      })
    },
    /**
     * 查看指定数据源的文件结构
     */
    fileMessageSourceChange() {
      console.log("fileMessageSourceChange");
      this.fileMessageSourceId =
        this.$refs.backupSourceTable.fileMessageSourceId;
      this.fileMessageBackupName =
        this.$refs.backupSourceTable.fileMessageBackupName;
      this.activeIndex = "10";
    },

    /**
     * 查询正在处理的任务
     */
    listProcessingTask() {
      backupTaskApi.listProcessingTask().then((res) => {
        // console.log("res:" + JSON.stringify(res));
        this.backupTaskList = res.data;
      });
    },
    /**
     * 初始化websocket连接
     */
    initWebSocket() {
      let _this = this;
      if (typeof WebSocket == "undefined") {
        console.log("您的浏览器不支持WebSocket协议");
      } else {
        console.log("您的浏览器支持WebSocket协议");
        let socketUrl = "ws://" + constant.DOMAIN + ":35589" + constant.API_PREFIX + "/websocket/Admin";
        // 开启一个websocket服务
        _this.socket = new WebSocket(socketUrl);
        //打开日志事件
        _this.socket.onopen = function () {
          console.log("websocket已打开");
        };
        //浏览器端收消息，获得从服务端发送过来的文本消息
        _this.socket.onmessage = function (msg) {
          // 对收到的json数据进行解析
          let dataMap = JSON.parse(msg.data);

          /// 处于后端发送过来的关于 备份 的通知
          if (
            dataMap.code === 0 ||
            dataMap.code === 2 ||
            dataMap.code === 3 ||
            dataMap.code === 4
          ) {
            let task = dataMap.backupTask;
            let isExist = false;
            for (let i = 0; i < _this.backupTaskList.length; i++) {
              if (_this.backupTaskList[i].id === task.id) {
                task.backupProgress = parseFloat(task.backupProgress);
                _this.backupTaskList[i] = task;
                isExist = true;
                break;
              }
            }
            if (isExist === false) {
              task.backupProgress = parseFloat(task.backupProgress);
              _this.backupTaskList.push(task);
            }
          } else if (dataMap.code === 5) {
            let task = dataMap.backupTask;
            // console.log("task:" + JSON.stringify(task));
            for (let i = 0; i < _this.backupTaskList.length; i++) {
              if (_this.backupTaskList[i].id === task.id) {
                _this.backupTaskList[i].curTargetFilePath = task.curTargetFilePath;
                // console.log("curTargetFilePath:" + _this.backupTaskList[i].curTargetFilePath);
                break;
              }
            }
          }
          if (dataMap.code === 2) {
            ElNotification({
              title: "备份成功通知",
              type: "success",
              message: dataMap.message,
            });
          } else if (dataMap.code === 1) {
            ElNotification({
              title: "备份失败通知",
              type: "error",
              message: dataMap.message,
            });
          }

          /// 处于后端发送过来的关于 清理 的通知
          if (
            dataMap.code === 10 ||
            dataMap.code === 12 ||
            dataMap.code === 13 ||
            dataMap.code === 14
          ) {
            let task = dataMap.clearTask;
            let isExit = false;
            console.log("task:" + JSON.stringify(task));
            for (let i = 0; i < _this.clearTaskList.length; i++) {
              if (_this.clearTaskList[i].id === task.id) {
                task.clearProgress = parseFloat(task.clearProgress);
                _this.clearTaskList[i] = task;
                isExit = true;
              }
            }
            if (isExit === false) {
              task.clearProgress = parseFloat(task.clearProgress);
              _this.clearTaskList.push(task);
            }
          }
          if (dataMap.code === 12) {
            ElNotification({
              title: "清理成功通知",
              type: "success",
              message: dataMap.message,
            });
          } else if (dataMap.code === 11) {
            ElNotification({
              title: "清理失败通知",
              type: "error",
              message: dataMap.message,
            });
          }

          // console.log("收到备份任务进度消息：");
        };
        //关闭事件
        _this.socket.onclose = function () {
          console.log("websocket已关闭");
        };
        //发生了错误事件
        _this.socket.onerror = function () {
          console.log("websocket发生错误");
        };
      }
    },

    /**
     * 切换所激活主题
     */
    handleSelectActive(activeIndex) {
      // console.log("handleSelectActive:" + JSON.stringify(activeIndex));
      if (activeIndex === "1") {
        // console.log("查看任务列表");
        // for (let i = 0; i < this.backupTaskList.length; i++) {
        //   console.log(JSON.stringify(this.backupTaskList[i]));
        // }
        this.clearTaskListDialogVisible = true;
      } else if (activeIndex === "2") {
        // console.log("查看任务列表");
        // for (let i = 0; i < this.backupTaskList.length; i++) {
        //   console.log(JSON.stringify(this.backupTaskList[i]));
        // }
        this.backupTaskListDialogVisible = true;
      } else if (activeIndex === "7") {
        this.sysParamDialogVisible = true;
      } else {
        this.activeIndex = activeIndex;
      }
    },

    /**
     * 格式化日期和时间
     */
    formatDate(row, column, cellValue, index) {
      let date = new Date(cellValue);
      return date.toLocaleDateString() + " " + date.toLocaleTimeString();
    },

    /**
     * 格式化时间
     * @param time
     */
    formatTime(time) {
      return timeDisplayUtil.formatTime(time);
    },

    /**
     * 重新连接
     */
    reconnect() {
      // console.log("重连");
      // 防止重复连接
      if (this.lockReconnect == true) {
        return;
      }
      // 锁定，防止重复连接
      this.lockReconnect = true;
      this.initWebSocket();
      // 连接完成，设置为false
      this.lockReconnect = false;
    },

    /**
     * 心跳，监测websocket是否锻炼
     */
    headbeat() {
      // console.log("websocket心跳");
      let that = this;
      setTimeout(function () {
        if (that.socket !== undefined && that.socket.readyState === 1) {
          // 调用启动下一轮的心跳
          that.headbeat();
        } else {
          // websocket还没有连接成功，重连
          that.reconnect();
          that.headbeat();
        }
      }, that.heartbeatTime);
    },

    truncateString(str, num) {
      // console.log("truncateString:" + str + " " + num);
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
      let eInput = document.createElement("input");
      eInput.value = text;
      document.body.appendChild(eInput);
      eInput.select();
      let copyText = document.execCommand("Copy");
      eInput.style.display = "none";
      if (copyText) {
        ElMessage.success("路径复制成功!");
      }
    },

    stopTaskById(taskId) {
      backupTaskApi.stopTaskById(taskId).then((res) => {
        ElMessage({
          message: "备份任务暂停完成",
          type: "success",
          duration: 2 * 1000,
        });
      });
    },

    formatBytes(byteNum) {
      return storageUtil.formatBytes(byteNum);
    },
  },
  beforeCreate() { },
  created() {
    this.headbeat();
    this.listProcessingTask();
    this.handleServerListChange();
  },
  beforeMount() { },
  mounted() {

  },
  beforeUpdate() { },
  updated() { },
  beforeDestroy() { },
  destroyed() { },
  activated() { },
};
</script>

<style scoped lang="scss">
.container {
  margin: 0;
  height: 100vh;
  //background-color: #abc6f8;
  //background-image: radial-gradient(closest-side, rgb(255, 255, 255), rgba(235, 105, 78, 0)), radial-gradient(closest-side, rgb(250, 203, 203), rgba(243, 11, 164, 0)), radial-gradient(closest-side, rgb(237, 252, 202), rgba(254, 234, 131, 0)), radial-gradient(closest-side, rgb(197, 248, 241), rgba(170, 142, 245, 0)), radial-gradient(closest-side, rgb(206, 200, 243), rgba(248, 192, 147, 0));
  //background-size: 130vmax 130vmax, 80vmax 80vmax, 90vmax 90vmax, 110vmax 110vmax, 90vmax 90vmax;
  //background-position: -80vmax -80vmax, 60vmax -30vmax, 10vmax 10vmax, -30vmax -10vmax, 50vmax 50vmax;
  //background-repeat: no-repeat;
  //animation: 4s movement linear infinite;

  background-color: #8FC1B5;

  font-family: Arial, Helvetica, sans-serif, Times New Roman;

  .menuClass {
    border-radius: 5px;
    height: 60px;
    box-shadow: 0px 0px 10px 0px rgba(20, 20, 20, 0.2);

    .badge {
      display: flex;
      align-items: center;
      justify-content: center;
      background-color: #f00;
      color: #fff;
      font-size: 12px;
      height: 15px;
      width: 15px;
      border-radius: 10%;
      position: absolute;
      top: 5px;
      right: -17px;
    }

    .flex-grow {
      flex-grow: 1;
    }
  }

  .item {
    margin-top: 0px;
    margin-right: 5px;
  }

  .head {
    text-align: center;
    background: rgba(255, 255, 255, 0.8);
    box-shadow: 0px 0px 10px 0px rgba(20, 20, 20, 0.2);
    border-radius: 5px;
    padding: 10px 0;
  }

  .gapDiv {
    height: 5px;
  }

  .bodyDiv {
    margin-top: 10px;
    display: flex;
    flex-wrap: wrap;
    height: calc(100vh - 20px - 50px - 50px);

    .table1Div {
      background: rgba(255, 255, 255, 0.8);
      box-shadow: 0px 0px 10px 0px rgba(20, 20, 20, 0.116);
      border-radius: 5px;
      padding: 5px;
      width: calc(50% - 15px);
      height: 55%;
    }

    .table1FooterDiv {
      background: rgba(255, 255, 255, 0.8);
      box-shadow: 0px 0px 10px 0px rgba(20, 20, 20, 0.116);
      border-radius: 5px;
      padding: 5px;
      margin-top: 5px;
      width: calc(50% - 15px);
      height: 40%;
    }

    .table2Div {
      background: rgba(255, 255, 255, 0.8);
      box-shadow: 0px 0px 10px 0px rgba(20, 20, 20, 0.116);
      border-radius: 5px;
      padding: 5px;
      width: calc(100% - 10px);
      height: 100%;

      //添加垂直滚动条
      overflow-y: auto;
      overflow-x: auto;
    }

    /* 定义滚动条的轨道和滑块样式 */
    .table2Div:hover::-webkit-scrollbar-track {
      background-color: #f1f1f1;
    }

    .table2Div:hover::-webkit-scrollbar-thumb {
      background-color: #d2d2d2;
      border-radius: 5px;
    }

    .table2Div:hover::-webkit-scrollbar-button {
      background-color: #d2d2d2;
      height: 5px;
    }

    /* 隐藏滚动条 */
    .table2Div::-webkit-scrollbar {
      // 隐藏滚动条宽度
      // width: 0 !important;
      // 隐藏滚动条高度
      // height: 0 !important;
      // 隐藏滚动条背景
      background-color: transparent;
      width: 10px;
      height: 5px;
    }

    /* 鼠标进来的时候显示滚动条 */
    .table2Div:hover::-webkit-scrollbar {
      // background-color: #f1f1f1;
      width: 10px;
      height: 5px;
    }
  }
}
</style>
