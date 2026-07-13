<template>
  <div class="upload-hk-file">
    <el-upload
      v-if="!disabled"
      ref="hkFileUpload"
      multiple
      class="upload-hk-file-uploader"
      :action="uploadFileUrl"
      :before-upload="handleBeforeUpload"
      :file-list="hkFileList"
      :data="data"
      :limit="limit"
      :on-error="handleUploadError"
      :on-exceed="handleExceed"
      :on-success="handleUploadSuccess"
      :show-file-list="false"
      :headers="headers"
    >
      <el-button size="mini" type="primary">选择文件</el-button>
      <div v-if="showTip" slot="tip" class="el-upload__tip">
        请上传
        <template v-if="hkFileSize">
          大小不超过 <b style="color: #f56c6c">{{ hkFileSize }}MB</b>
        </template>
        <template v-if="hkFileType">
          格式为 <b style="color: #f56c6c">{{ hkFileType.join('/') }}</b>
        </template>
        的文件
      </div>
    </el-upload>

    <transition-group
      ref="uploadFileList"
      class="upload-hk-file-list el-upload-list el-upload-list--text"
      name="el-fade-in-linear"
      tag="ul"
    >
      <li
        v-for="(file, index) in hkFileList"
        :key="file.url"
        class="el-upload-list__item ele-upload-list__item-content"
      >
        <el-link :href="file.url" :underline="false" target="_blank">
          <span class="el-icon-document">{{ getFileName(file.name) }}</span>
        </el-link>
        <div class="ele-upload-list__item-content-action">
          <el-link
            v-if="!disabled"
            :underline="false"
            type="danger"
            @click="handleDelete(index)"
          >
            删除
          </el-link>
        </div>
      </li>
    </transition-group>
  </div>
</template>

<script>
import { getToken } from '@/utils/auth'
import Sortable from 'sortablejs'

export default {
  name: 'FileUpload',
  props: {
    value: [String, Object, Array],
    action: {
      type: String,
      default: '/hk-file/upload'
    },
    data: {
      type: Object,
      default: undefined
    },
    limit: {
      type: Number,
      default: 5
    },
    hkFileSize: {
      type: Number,
      default: 5
    },
    hkFileType: {
      type: Array,
      default: () => ['doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt', 'pdf']
    },
    isShowTip: {
      type: Boolean,
      default: true
    },
    disabled: {
      type: Boolean,
      default: false
    },
    drag: {
      type: Boolean,
      default: true
    }
  },
  data() {
    return {
      number: 0,
      uploadList: [],
      uploadFileUrl: process.env.VUE_APP_BASE_API + this.action,
      headers: {
        Authorization: `Bearer ${getToken()}`
      },
      hkFileList: []
    }
  },
  computed: {
    showTip() {
      return this.isShowTip && (this.hkFileType || this.hkFileSize)
    }
  },
  watch: {
    value: {
      handler(val) {
        if (val) {
          let temp = 1
          const list = Array.isArray(val) ? val : this.value.split(',')
          this.hkFileList = list.map(item => {
            let nextItem = item
            if (typeof nextItem === 'string') {
              nextItem = { name: nextItem, url: nextItem }
            }
            nextItem.uid = nextItem.uid || new Date().getTime() + temp++
            return nextItem
          })
        } else {
          this.hkFileList = []
        }
      },
      deep: true,
      immediate: true
    }
  },
  mounted() {
    if (this.drag && !this.disabled) {
      this.$nextTick(() => {
        const element = this.$refs.uploadFileList?.$el || this.$refs.uploadFileList
        Sortable.create(element, {
          ghostClass: 'hk-file-upload-darg',
          onEnd: evt => {
            const movedItem = this.hkFileList.splice(evt.oldIndex, 1)[0]
            this.hkFileList.splice(evt.newIndex, 0, movedItem)
            this.$emit('input', this.listToString(this.hkFileList))
          }
        })
      })
    }
  },
  methods: {
    handleBeforeUpload(file) {
      if (this.hkFileType) {
        const fileNameParts = file.name.split('.')
        const fileExt = fileNameParts[fileNameParts.length - 1]
        const isTypeOk = this.hkFileType.indexOf(fileExt) >= 0
        if (!isTypeOk) {
          this.$modal.msgError(`文件格式不正确，请上传${this.hkFileType.join('/')}格式文件!`)
          return false
        }
      }
      if (file.name.includes(',')) {
        this.$modal.msgError('文件名不正确，不能包含英文逗号!')
        return false
      }
      if (this.hkFileSize) {
        const isLt = file.size / 1024 / 1024 < this.hkFileSize
        if (!isLt) {
          this.$modal.msgError(`上传文件大小不能超过 ${this.hkFileSize} MB!`)
          return false
        }
      }
      this.$modal.loading('正在上传文件，请稍候...')
      this.number++
      return true
    },
    handleExceed() {
      this.$modal.msgError(`上传文件数量不能超过 ${this.limit} 个!`)
    },
    handleUploadError() {
      this.$modal.msgError('上传文件失败，请重试')
      this.$modal.closeLoading()
    },
    handleUploadSuccess(res, file) {
      if (res.code === 200) {
        this.uploadList.push({ name: res.data.url, url: res.data.url })
        this.uploadedSuccessfully()
      } else {
        this.number--
        this.$modal.closeLoading()
        this.$modal.msgError(res.msg)
        this.$refs.hkFileUpload.handleRemove(file)
        this.uploadedSuccessfully()
      }
    },
    handleDelete(index) {
      this.hkFileList.splice(index, 1)
      this.$emit('input', this.listToString(this.hkFileList))
    },
    uploadedSuccessfully() {
      if (this.number > 0 && this.uploadList.length === this.number) {
        this.hkFileList = this.hkFileList.concat(this.uploadList)
        this.uploadList = []
        this.number = 0
        this.$emit('input', this.listToString(this.hkFileList))
        this.$modal.closeLoading()
      }
    },
    getFileName(name) {
      if (name.lastIndexOf('/') > -1) {
        return name.slice(name.lastIndexOf('/') + 1)
      }
      return name
    },
    listToString(list, separator = ',') {
      let strs = ''
      for (const item of list) {
        strs += item.url + separator
      }
      return strs ? strs.substr(0, strs.length - 1) : ''
    }
  }
}
</script>

<style scoped lang="scss">
.hk-file-upload-darg {
  opacity: 0.5;
  background: #c8ebfb;
}

.upload-hk-file-uploader {
  margin-bottom: 5px;
}

.upload-hk-file-list .el-upload-list__item {
  border: 1px solid #e4e7ed;
  line-height: 2;
  margin-bottom: 10px;
  position: relative;
}

.upload-hk-file-list .ele-upload-list__item-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: inherit;
}

.ele-upload-list__item-content-action .el-link {
  margin-right: 10px;
}
</style>
