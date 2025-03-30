<template>
  <div class="tableTitle">清理进度列表</div>
  <el-table :data="taskList" border max-height=190>
    <el-table-column label="清理信息" width="1200" align="center" :show-overflow-tooltip="true">
      <template #default="scope">
        <div style="display: flex">
          <div style="text-align: center;margin-left: 10px">
            <div style="font-size: 15px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#4783e5;border:#4783e5 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                源
              </div>
              <el-tooltip :content=scope.row.clearSourceRoot>
                <div style="color: #868585;display: flex;align-items: center;margin-left: 5px">
                  {{ truncateString(scope.row.clearSourceRoot, 30) }}
                  <CopyDocument style="width: 1.3em; height: 1.3em;color:#4783e5;margin-left: 5px"
                    @click="$emit('copy-path', scope.row.clearSourceRoot)" />
                </div>
              </el-tooltip>
            </div>
            <div class="gapDiv"></div>
            <div style="display: flex">
              <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
                <div
                  style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                  状态
                </div>
                <div style="margin-left: 5px">
                  <span v-if="scope.row.clearStatus === 0" style="color: #8a4f03">刚创建</span>
                  <span v-if="scope.row.clearStatus === 1" style="color: #0d7df8">进行中</span>
                  <span v-if="scope.row.clearStatus === 2" style="color: #069a1e">完 成</span>
                  <span v-if="scope.row.clearStatus === 3" style="color: #fa070f">失 败</span>
                  <span v-if="scope.row.clearStatus === 4" style="color: #f54248">暂 停</span>
                </div>
              </div>
              <div style="font-size: 15px;display: flex;align-items: center;margin-left: 15px">
                <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
                  <div
                    style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                    清理文件数
                  </div>
                  <span style="margin-left: 5px">{{ scope.row.finishDeleteFileNum }}</span>
                </div>
              </div>
            </div>
          </div>
          <div style="align-items:center;margin-left: 10px">
            <div style="font-size: 15px;display: flex;align-items: center">
              <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
                <div
                  style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                  清理时间
                </div>
                <span style="margin-left: 5px">{{ formatTime(scope.row.clearTime) }}</span>
              </div>
            </div>
            <div class="gapDiv"></div>
            <div style="font-size: 15px;display: flex;align-items: center">
              <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
                <div
                  style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                  创建时间
                </div>
                <span style="margin-left: 5px">{{ scope.row.startTime }}</span>
              </div>
            </div>
          </div>
          <div style="align-items:center;margin-left: 10px">
            <div style="font-size: 15px;display: flex;align-items: center">
              <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
                <div
                  style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                  已检查数
                </div>
                <span style="margin-left: 5px">{{ scope.row.finishFileNum }}</span>
              </div>
            </div>
            <div class="gapDiv"></div>
            <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
              <div
                style="display:flex;justify-content: center;align-items: center;color:#888888;border:#c7c7c7 1px solid;border-radius: 2px;padding: 3px 3px;height: 20px">
                总文件数
              </div>
              <span style="margin-left: 5px">{{ scope.row.totalFileNum }}</span>
            </div>
          </div>
        </div>
      </template>
    </el-table-column>
    <el-table-column prop="clearSourceRoot" label="清理进度" width="180" align="center" fixed="right">
      <template #default="scope">
        <div style="display:flex;flex-direction: column;justify-content:center;margin-left: 10px">
          <div style="font-size: 15px;display: flex;align-items: center">
            <div style="color: #868585;font-size: 15px;display: flex;align-items: center">
              <div style="width: 140px;margin-left: 5px">
                <el-progress :percentage="parseFloat(scope.row.clearNumProgress)" :stroke-width="10"
                  :status="scope.row.clearStatus == 2 ? 'success' : null" striped
                  :striped-flow="scope.row.clearStatus == 1 ? true : false" :duration="10" />
              </div>
            </div>
          </div>
        </div>
      </template>
    </el-table-column>
  </el-table>
</template>

<script>
import { CopyDocument } from '@element-plus/icons-vue';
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