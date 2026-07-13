<template>
  <div class="component-upload-image">
    <el-upload
      ref="imageUpload"
      multiple
      :disabled="disabled"
      :action="uploadImgUrl"
      list-type="picture-card"
      :on-success="handleUploadSuccess"
      :before-upload="handleBeforeUpload"
      :data="data"
      :limit="limit"
      :on-error="handleUploadError"
      :on-exceed="handleExceed"
      :on-remove="handleDelete"
      :show-file-list="true"
      :headers="headers"
      :file-list="hkFileList"
      :on-preview="handlePictureCardPreview"
      :class="{ hide: hkFileList.length >= limit }"
    >
      <i class="el-icon-plus"></i>
    </el-upload>

    <div v-if="showTip && !disabled" slot="tip" class="el-upload__tip">
      请上传
      <template v-if="hkFileSize">
        大小不超过 <b style="color: #f56c6c">{{ hkFileSize }}MB</b>
      </template>
      <template v-if="hkFileType">
        格式为 <b style="color: #f56c6c">{{ hkFileType.join('/') }}</b>
      </template>
      的文件
    </div>

    <el-dialog :visible.sync="dialogVisible" title="预览" width="800" append-to-body>
      <img :src="dialogImageUrl" style="display: block; max-width: 100%; margin: 0 auto" />
    </el-dialog>
  </div>
</template>

<script>
import { getToken } from '@/utils/auth'
import Sortable from 'sortablejs'

export default {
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
      default: () => ['png', 'jpg', 'jpeg']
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
      dialogImageUrl: '',
      dialogVisible: false,
      uploadImgUrl: process.env.VUE_APP_BASE_API + this.action,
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
          const list = Array.isArray(val) ? val : this.value.split(',')
          this.hkFileList = list.map(item => {
            if (typeof item === 'string') {
              return { name: item, url: item }
            }
            return item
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
        const element = this.$refs.imageUpload?.$el?.querySelector('.el-upload-list')
        if (!element) {
          return
        }
        Sortable.create(element, {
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
      let isImg = false
      if (this.hkFileType.length) {
        let fileExtension = ''
        if (file.name.lastIndexOf('.') > -1) {
          fileExtension = file.name.slice(file.name.lastIndexOf('.') + 1)
        }
        isImg = this.hkFileType.some(type => {
          if (file.type.indexOf(type) > -1) return true
          if (fileExtension && fileExtension.indexOf(type) > -1) return true
          return false
        })
      } else {
        isImg = file.type.indexOf('image') > -1
      }

      if (!isImg) {
        this.$modal.msgError(`文件格式不正确，请上传${this.hkFileType.join('/')}图片格式文件!`)
        return false
      }
      if (file.name.includes(',')) {
        this.$modal.msgError('文件名不正确，不能包含英文逗号!')
        return false
      }
      if (this.hkFileSize) {
        const isLt = file.size / 1024 / 1024 < this.hkFileSize
        if (!isLt) {
          this.$modal.msgError(`上传头像图片大小不能超过 ${this.hkFileSize} MB!`)
          return false
        }
      }
      this.$modal.loading('正在上传图片，请稍候...')
      this.number++
      return true
    },
    handleExceed() {
      this.$modal.msgError(`上传文件数量不能超过 ${this.limit} 个!`)
    },
    handleUploadSuccess(res, file) {
      if (res.code === 200) {
        this.uploadList.push({ name: res.data.url, url: res.data.url })
        this.uploadedSuccessfully()
      } else {
        this.number--
        this.$modal.closeLoading()
        this.$modal.msgError(res.msg)
        this.$refs.imageUpload.handleRemove(file)
        this.uploadedSuccessfully()
      }
    },
    handleDelete(file) {
      const findex = this.hkFileList.map(f => f.name).indexOf(file.name)
      if (findex > -1) {
        this.hkFileList.splice(findex, 1)
        this.$emit('input', this.listToString(this.hkFileList))
      }
    },
    handleUploadError() {
      this.$modal.msgError('上传图片失败，请重试')
      this.$modal.closeLoading()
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
    handlePictureCardPreview(file) {
      this.dialogImageUrl = file.url
      this.dialogVisible = true
    },
    listToString(list, separator = ',') {
      let strs = ''
      for (const item of list) {
        if (item.url) {
          strs += item.url.replace(this.baseUrl, '') + separator
        }
      }
      return strs ? strs.substr(0, strs.length - 1) : ''
    }
  }
}
</script>

<style scoped lang="scss">
::v-deep.hide .el-upload--picture-card {
  display: none;
}

::v-deep .el-upload-list--picture-card.is-disabled + .el-upload--picture-card {
  display: none !important;
}

::v-deep .el-list-enter-active,
::v-deep .el-list-leave-active {
  transition: all 0s;
}

::v-deep .el-list-enter,
.el-list-leave-active {
  opacity: 0;
  transform: translateY(0);
}
</style>
