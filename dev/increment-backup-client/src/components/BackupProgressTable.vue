<template>
  <div class="tableTitle">备份进度列表</div>
  <el-table :data="taskList" border max-height=270>
    <el-table-column prop="backupSourceRoot" label="备份信息" width="1200" align="center" :show-overflow-tooltip="true">
      <template #default="scope">
        <div style="display: flex">
          <div>
            <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                id
              </div>
              <span style="margin-left: 5px">
                {{ scope.row.id }}
              </span>
            </div>
            <div class="gapDiv"></div>
            <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                状态
              </div>
              <div style="margin-left: 5px">
                <span v-if="scope.row.backupStatus === 0" style="color: #8a4f03">
                  刚创建
                </span>
                <span v-if="scope.row.backupStatus === 1" style="color: #0d7df8">
                  进行中
                </span>
                <span v-if="scope.row.backupStatus === 2" style="color: #069a1e">
                  完 成
                </span>
                <span v-if="scope.row.backupStatus === 3" style="color: #fa070f">
                  失 败
                </span>
                <span v-if="scope.row.backupStatus === 4" style="color: #f54248">
                  中止
                </span>
              </div>
            </div>
          </div>

          <div style="text-align: center;margin-left: 10px">
            <div style="font-size: 15px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#4783e5;border:#4783e5 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                源
              </div>
              <el-tooltip :content=scope.row.backupSourceRoot>
                <div style="color: #868585;display: flex;align-items: center;margin-left: 5px">
                  {{ truncateString(scope.row.backupSourceRoot, 30) }}
                  <CopyDocument style="width: 1.3em; height: 1.3em;color:#4783e5;margin-left: 5px"
                    @click="$emit('copy-path', scope.row.backupSourceRoot)" />
                </div>
              </el-tooltip>
            </div>
            <div class="gapDiv"></div>
            <div style="font-size: 15px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#fa070f;border:#fa070f 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                终
              </div>
              <el-tooltip :content=scope.row.backupTargetRoot>
                <div style="color: #868585;display: flex;align-items: center;margin-left: 5px">
                  {{ truncateString(scope.row.backupTargetRoot, 30) }}
                  <CopyDocument style="width: 1.3em; height: 1.3em;color:#4783e5;margin-left: 5px"
                    @click="$emit('copy-path', scope.row.backupTargetRoot)" />
                </div>
              </el-tooltip>
            </div>
          </div>

          <div style="align-items:center;margin-left: 10px">
            <div style="font-size: 15px;display: flex;align-items: center">
              <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
                <div
                  style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                  备份时间
                </div>
                <span style="margin-left: 5px">
                  {{ formatTime(scope.row.backupTime) }}
                </span>
              </div>
            </div>
            <div class="gapDiv"></div>
            <div style="font-size: 15px;display: flex;align-items: center">
              <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
                <div
                  style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                  创建时间
                </div>
                <span style="margin-left: 5px">
                  {{ scope.row.createTime }}
                </span>
              </div>
            </div>
          </div>

          <div style="align-items:center;margin-left: 10px">
            <div style="font-size: 15px;display: flex;align-items: center">
              <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
                <div
                  style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                  已备份数
                </div>
                <span style="margin-left: 5px">
                  {{ scope.row.finishFileNum }}
                </span>
              </div>
            </div>
            <div class="gapDiv"></div>
            <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                总文件数
              </div>
              <span style="margin-left: 5px">
                {{ scope.row.totalFileNum }}
              </span>
            </div>
          </div>

          <div style="align-items:center;margin-left: 10px">
            <div style="font-size: 15px;display: flex;align-items: center">
              <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
                <div
                  style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                  已备份大小
                </div>
                <span style="margin-left: 5px">
                  {{ formatBytes(scope.row.finishByteNum) }}
                </span>
              </div>
            </div>
            <div class="gapDiv"></div>
            <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                总文件大小
              </div>
              <span style="margin-left: 5px">
                {{ formatBytes(scope.row.totalByteNum) }}
              </span>
            </div>
          </div>
        </div>
      </template>
    </el-table-column>
    <el-table-column prop="backupSourceRoot" label="备份进度" width="250" align="center" fixed="right">
      <template #default="scope">
        <div style="display:flex;flex-direction: column;justify-content:center;margin-left: 10px">
          <div style="font-size: 15px;display: flex;align-items: center">
            <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                数量进度
              </div>
              <div style="width: 140px;margin-left: 5px">
                <!-- 进度条 -->
                <el-progress :percentage="parseFloat(scope.row.backupNumProgress)" :stroke-width="10"
                  :status="scope.row.backupStatus == 2 ? 'success' : null" striped
                  :striped-flow="scope.row.backupStatus == 1 ? true : false" :duration="10" />
              </div>
            </div>
          </div>
          <div style="height: 8px"></div>
          <div style="font-size: 15px;display: flex;align-items: center">
            <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                大小进度
              </div>
              <div style="width: 140px;margin-left: 5px">
                <!-- 进度条 -->
                <el-progress :percentage="parseFloat(scope.row.backupSizeProgress)" :stroke-width="10"
                  :status="scope.row.backupStatus == 2 ? 'success' : null" striped
                  :striped-flow="scope.row.backupStatus == 1 ? true : false" :duration="10" />
              </div>
            </div>
          </div>
          <div style="height: 8px"></div>
          <div style="font-size: 15px;display: flex;align-items: center">
            <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px;margin-right: 5px">
                当前文件
              </div>
              <el-tooltip :content=scope.row.curTargetFilePath>
                <div style="width: 140px;color: #3f5c8a;display: flex;align-items: center">
                  {{ getFileNameFromPath(scope.row.curTargetFilePath) }}
                </div>
              </el-tooltip>
            </div>
          </div>
        </div>
      </template>
    </el-table-column>
    <el-table-column prop="backupSourceRoot" label="操作" width="80" align="center" fixed="right">
      <template #default="scope">
        <el-button type="danger" plain size="small" v-if="scope.row.backupStatus === 1" @click="stopTask(scope.row.id)">
          停止
        </el-button>
        <el-button type="danger" plain size="small" v-else disabled @click="stopTask(scope.row.id)">
          停止
        </el-button>
      </template>
    </el-table-column>
  </el-table>
</template>

<script>
import { ElMessage } from 'element-plus';
import { CopyDocument } from '@element-plus/icons-vue';
import storageUtil from "../utils/storageUtil.js";
import backupTaskApi from "../api/backupTaskApi.js";

export default {
  components: {
    CopyDocument
  },
  props: {
    taskList: {
      type: Array,
      default: () => []
    },
    truncateString: {
      type: Function,
      required: true
    },
    formatTime: {
      type: Function,
      required: true
    }
  },
  emits: ['copyPath'],
  methods: {
    /**
     * 停止任务
     */
    stopTask(taskId) {
      backupTaskApi.stopTaskById(taskId).then((res) => {
        ElMessage({
          message: "备份任务暂停完成",
          type: "success",
          duration: 2 * 1000,
        });
      });
    },
    /**
     * 格式化字节
     */
    formatBytes(byteNum) {
      return storageUtil.formatBytes(byteNum);
    },
    /**
     * 从路径中提取文件名
     */
    getFileNameFromPath(path) {
      if (!path) return '暂无文件';
      // 处理Windows和Unix风格的路径分隔符
      const lastSlashIndex = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
      return lastSlashIndex === -1 ? this.truncateString(path, 20) : this.truncateString(path.substring(lastSlashIndex + 1), 20);
    }
  }
}
</script>

<style scoped>
.gapDiv {
  height: 5px;
}

.tableTitle {
  background: #FFCB9A;
  font-size: 18px;
  color: #2C3532;
  font-weight: bold;
  margin-bottom: 5px;
  padding: 8px;

  display: flex;
  justify-content: space-between;
}
</style>