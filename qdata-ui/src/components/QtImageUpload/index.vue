<!--
  This file is part of qData.

  Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<template>
    <div class="component-upload-image">
        <el-upload
          multiple
          :action="uploadImgUrl"
          list-type="picture-card"
          :on-success="handleUploadSuccess"
          :before-upload="handleBeforeUpload"
          :limit="limit"
          :on-error="handleUploadError"
          :on-exceed="handleExceed"
          ref="imageUpload"
          :before-remove="handleDelete"
          :show-file-list="true"
          :headers="headers"
          :file-list="fileList"
          :on-preview="handlePictureCardPreview"
          :class="{ hide: fileList.length >= limit }"
          :data="uploadData"
        >
            <el-icon class="avatar-uploader-icon">
                <plus />
            </el-icon>
        </el-upload>
        <!-- Upload tips -->
        <!-- <div class="el-upload__tip" v-if="showTip">
      Please upload
      <template v-if="fileSize">
        No larger than <b style="color: #f56c6c">{{ fileSize }}MB</b>
      </template>
<template v-if="fileType">
        The format is <b style="color: #f56c6c">{{ fileType.join("/") }}</b>
      </template>
files
</div> -->

        <el-dialog
          v-model="dialogVisible"
          :title="t('components.imageUpload.preview')"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
        >
            <img :src="dialogImageUrl" style="display: block; max-width: 100%; margin: 0 auto" />
        </el-dialog>
    </div>
</template>

<script setup name="QtImageUpload">
import { useI18n } from 'vue-i18n';

import { getToken } from "@/utils/auth";

const { t } = useI18n();

const props = defineProps({
    modelValue: { type: [String, Object, Array], default: undefined },
    // Picture quantity limit
    limit: {
        type: Number,
        default: 5,
    },
    // Size limit(MB)
    fileSize: {
        type: Number,
        default: 5,
    },
    // File types, such as ['png', 'jpg', 'jpeg']
    fileType: {
        type: Array,
        default: () => ["png", "jpg", "jpeg"],
    },
    // Whether to display prompts
    isShowTip: {
        type: Boolean,
        default: true
    },
    // platform parameters
    platForm: {
        type: String,
        default: ""
    },
});

const { proxy } = getCurrentInstance();
const emit = defineEmits(["update:modelValue"]);
const number = ref(0);
const uploadList = ref([]);
const dialogImageUrl = ref("");
const dialogVisible = ref(false);
const baseUrl = import.meta.env.VITE_APP_BASE_API;
const uploadImgUrl = ref(import.meta.env.VITE_APP_BASE_API + "/upload"); // Uploaded image server address
const headers = ref({ Authorization: "Bearer " + getToken() });
const fileList = ref([]);
const uploadData = ref({
    platForm: props.platForm
});
const showTip = computed(
    () => props.isShowTip && (props.fileType || props.fileSize)
);

watch(() => props.modelValue, val => {
    if (val) {
        // First convert the value into an array
        const list = Array.isArray(val) ? val : props.modelValue.split(",");
        // Then convert the array into an object array
        fileList.value = list.map(item => {
            // If item is a string, it will be processed into an object.
            if (typeof item === "string") {
                const url = item.indexOf(baseUrl) === -1 && props.platForm === '' ? baseUrl + item : item;
                return { name: url, url };
            }
            // If item is already an object, return directly
            return item;
        });
        // fileList.value = list.map(item => {
        //   if (typeof item === "string") {
        //     if (item.indexOf(baseUrl) === -1) {
        //       item = { name: baseUrl + item, url: baseUrl + item };
        //     } else {
        //       item = { name: item, url: item };
        //     }
        //   }
        //   return item;
        // });
    } else {
        fileList.value = [];
        return [];
    }
}, { deep: true, immediate: true });

// loading before uploading
function handleBeforeUpload(file) {
    let isImg = false;
    if (props.fileType.length) {
        let fileExtension = "";
        if (file.name.lastIndexOf(".") > -1) {
            fileExtension = file.name.slice(file.name.lastIndexOf(".") + 1);
        }
        isImg = props.fileType.some(type => {
            if (file.type.indexOf(type) > -1) return true;
            if (fileExtension && fileExtension.indexOf(type) > -1) return true;
            return false;
        });
    } else {
        isImg = file.type.indexOf("image") > -1;
    }
    if (!isImg) {
        proxy.$modal.msgError(t('components.imageUpload.fileFormatError', { fileTypes: props.fileType.join("/") }));
        return false;
    }
    if (props.fileSize) {
        const isLt = file.size / 1024 / 1024 < props.fileSize;
        if (!isLt) {
            proxy.$modal.msgError(t('components.imageUpload.fileSizeError', { fileSize: props.fileSize }));
            return false;
        }
    }
    proxy.$modal.loading(t('components.imageUpload.uploading'));
    number.value++;
}

// The number of files exceeds
function handleExceed() {
    proxy.$modal.msgError(t('components.imageUpload.exceedLimit', { limit: props.limit }));
}

// Upload success callback
function handleUploadSuccess(res, file) {
    if (res.url) {
        uploadList.value.push({ name: '/profile/' + res.path + res.filename, url: res.url });
        uploadedSuccessfully();
    } else {
        number.value--;
        proxy.$modal.closeLoading();
        proxy.$modal.msgError(res.msg);
        proxy.$refs.imageUpload.handleRemove(file);
        uploadedSuccessfully();
    }
}

// Delete picture
function handleDelete(file) {
    const findex = fileList.value.map(f => f.name).indexOf(file.name);
    if (findex > -1 && uploadList.value.length === number.value) {
        fileList.value.splice(findex, 1);
        emit("update:modelValue", listToString(fileList.value));
        return false;
    }
}

// Upload end processing
function uploadedSuccessfully() {
    if (number.value > 0 && uploadList.value.length === number.value) {
        fileList.value = fileList.value.filter(f => f.url !== undefined).concat(uploadList.value);
        uploadList.value = [];
        number.value = 0;
        emit("update:modelValue", listToString(fileList.value));
        proxy.$modal.closeLoading();
    }
}

// Upload failed
function handleUploadError() {
    proxy.$modal.msgError(t('components.imageUpload.uploadError'));
    proxy.$modal.closeLoading();
}

// Preview
function handlePictureCardPreview(file) {
    let url = file.url;
    if (!url.includes(baseUrl)) {
        url = baseUrl + url;
    }
    dialogImageUrl.value = url;
    dialogVisible.value = true;
}

// Convert the object to the specified string delimited
function listToString(list, initialSeparator) {
    let separator = initialSeparator;
    let strs = "";
    separator = separator || ",";
    for (let i in list) {
        if (undefined !== list[i].url && list[i].url.indexOf("blob:") !== 0) {
            strs += list[i].url.replace(baseUrl, "") + separator;
        }
    }
    return strs != "" ? strs.substr(0, strs.length - 1) : "";
}
</script>

<style scoped lang="scss">
// .el-upload--picture-card controls the plus part
:deep(.hide .el-upload--picture-card) {
    opacity: 0;
    pointer-events: none;
    height: 0px !important;
}

:deep(.el-upload-list--picture-card .el-upload-list__item) {
    width: 80px !important;
    height: 80px !important;
}

:deep(.el-upload--picture-card) {
    width: 80px !important;
    height: 80px !important;
    line-height: 80px !important;
}

:deep(.el-upload-list__item-thumbnail) {
    object-fit: cover;
    width: 100% !important;
    height: 100% !important;
    border-radius: var(--qt-radius-medium);
}
</style>
