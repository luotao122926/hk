<template>
  <div>
    <div class="user-info-head" @click="editCropper">
      <img :src="options.img" class="img-circle img-lg" title="点击上传头像"/>
    </div>
    <el-dialog :title="title" :visible.sync="open" append-to-body width="800px" @close="closeDialog"
               @opened="modalOpened">
      <el-row>
        <el-col :md="12" :style="{height: '350px'}" :xs="24">
          <vue-cropper
            v-if="visible"
            ref="cropper"
            :autoCrop="options.autoCrop"
            :autoCropHeight="options.autoCropHeight"
            :autoCropWidth="options.autoCropWidth"
            :fixedBox="options.fixedBox"
            :img="options.img"
            :info="true"
            :outputType="options.outputType"
            @realTime="realTime"
          />
        </el-col>
        <el-col :md="12" :style="{height: '350px'}" :xs="24">
          <div class="avatar-upload-preview">
            <img :src="previews.url" :style="previews.img"/>
          </div>
        </el-col>
      </el-row>
      <br/>
      <el-row>
        <el-col :lg="2" :sm="3" :xs="3">
          <el-upload :before-upload="beforeUpload" :http-request="requestUpload" :show-file-list="false" action="#">
            <el-button size="small">
              选择
              <i class="el-icon-upload el-icon--right"></i>
            </el-button>
          </el-upload>
        </el-col>
        <el-col :lg="{span: 1, offset: 2}" :sm="2" :xs="2">
          <el-button icon="el-icon-plus" size="small" @click="changeScale(1)"></el-button>
        </el-col>
        <el-col :lg="{span: 1, offset: 1}" :sm="2" :xs="2">
          <el-button icon="el-icon-minus" size="small" @click="changeScale(-1)"></el-button>
        </el-col>
        <el-col :lg="{span: 1, offset: 1}" :sm="2" :xs="2">
          <el-button icon="el-icon-refresh-left" size="small" @click="rotateLeft"></el-button>
        </el-col>
        <el-col :lg="{span: 1, offset: 1}" :sm="2" :xs="2">
          <el-button icon="el-icon-refresh-right" size="small" @click="rotateRight"></el-button>
        </el-col>
        <el-col :lg="{span: 2, offset: 6}" :sm="2" :xs="2">
          <el-button size="small" type="primary" @click="uploadImg">提交</el-button>
        </el-col>
      </el-row>
    </el-dialog>
  </div>
</template>

<script>
import store from '@/store'
import {VueCropper} from 'vue-cropper'
import {uploadAvatar} from '@/hk-api/hk-system/user'
import {debounce} from '@/utils'

export default {
  components: {VueCropper},
  data() {
    return {
      open: false,
      visible: false,
      title: '修改头像',
      options: {
        img: store.getters.avatar,
        autoCrop: true,
        autoCropWidth: 200,
        autoCropHeight: 200,
        fixedBox: true,
        outputType: 'png',
        fileName: 'avatar.png'
      },
      previews: {},
      resizeHandler: null
    }
  },
  methods: {
    editCropper() {
      this.open = true
    },
    modalOpened() {
      this.visible = true
      if (!this.resizeHandler) {
        this.resizeHandler = debounce(() => this.refresh(), 100)
      }
      window.addEventListener('resize', this.resizeHandler)
    },
    refresh() {
      this.$refs.cropper.refresh()
    },
    requestUpload() {
    },
    rotateLeft() {
      this.$refs.cropper.rotateLeft()
    },
    rotateRight() {
      this.$refs.cropper.rotateRight()
    },
    changeScale(num) {
      this.$refs.cropper.changeScale(num || 1)
    },
    beforeUpload(file) {
      if (file.type.indexOf('image/') === -1) {
        this.$modal.msgError('文件格式错误，请上传图片类型文件')
        return false
      }
      const reader = new FileReader()
      reader.readAsDataURL(file)
      reader.onload = () => {
        this.options.img = reader.result
        this.options.fileName = file.name
      }
      return true
    },
    uploadImg() {
      this.$refs.cropper.getCropBlob(data => {
        const formData = new FormData()
        formData.append('avatarfile', data, this.options.fileName)
        uploadAvatar(formData).then(response => {
          this.open = false
          this.options.img = response.imgUrl
          store.commit('SET_AVATAR', this.options.img)
          this.$modal.msgSuccess('修改成功')
          this.visible = false
        })
      })
    },
    realTime(data) {
      this.previews = data
    },
    closeDialog() {
      this.options.img = store.getters.avatar
      this.visible = false
      if (this.resizeHandler) {
        window.removeEventListener('resize', this.resizeHandler)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.user-info-head {
  position: relative;
  display: inline-block;
  height: 120px;
}

.user-info-head:hover:after {
  content: '+';
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  color: #eee;
  background: rgba(0, 0, 0, 0.5);
  font-size: 24px;
  font-style: normal;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  cursor: pointer;
  line-height: 110px;
  border-radius: 50%;
}
</style>
