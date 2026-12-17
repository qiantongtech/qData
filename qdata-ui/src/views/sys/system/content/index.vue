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
    <div class="data-body">
        <el-row class="form-container" :gutter="20">
            <!-- Logo upload -->
            <el-col :span="24">
                <div class="form-item">
                    <div class="form-label">{{ td('sys.system.content.loginLogo') }}</div>
                    <div class="form-input">
                        <qt-image-upload
                          v-model="loginLogoModelValue"
                          :limit="1"
                          :fileSize="10"
                          :isShowTip="true"
                          @update:modelValue="loginLogoUpdate"
                          :platForm="platForm"
                        />  <!-- Use components -->
                    </div>
                </div>
            </el-col>

            <el-col :span="24">
            <div class="form-item">
                <div class="form-label">{{ td('sys.system.content.systemLogo') }}</div>
                <div class="form-input">
                    <qt-image-upload
                      v-model="logoModelValue"
                      :limit="1"
                      :fileSize="10"
                      :isShowTip="true"
                      @update:modelValue="logoUpdate"
                      :platForm="platForm"
                    />  <!-- Use components -->
                </div>
            </div>
            </el-col>

            <el-col :span="24">
                <div class="form-item">
                    <div class="form-label">{{ td('sys.system.content.loginCarousel') }}</div>
                    <div class="form-input">
                        <qt-image-upload
                          v-model="carouselImageModelValue"
                          :limit="3"
                          :fileSize="10"
                          :isShowTip="true"
                          @update:modelValue="carouselImageUpdate"
                          :platForm="platForm"
                        />  <!-- Use components -->
                    </div>
                </div>
            </el-col>

            <!-- Contact number -->
            <el-col :span="24" :xs="24">
                <div class="form-item">
                    <div class="form-label">{{ td('sys.system.content.contactPhone') }}</div>
                    <div class="form-input-i">
                        <el-input v-model="contentDetail.contactNumber" :placeholder="td('sys.system.content.contactPhonePlaceholder')"></el-input>
                    </div>
                </div>
            </el-col>

            <!-- Email -->
            <el-col :span="24" :xs="24">
                <div class="form-item">
                    <div class="form-label">{{ td('sys.system.content.email') }}</div>
                    <div class="form-input-i">
                        <el-input v-model="contentDetail.email" :placeholder="td('sys.system.content.emailPlaceholder')"></el-input>
                    </div>
                </div>
            </el-col>

            <!-- Copyright owner -->
            <el-col :span="24" :xs="24">
                <div class="form-item">
                    <div class="form-label">{{ td('sys.system.content.copyrightOwner') }}</div>
                    <div class="form-input-i">
                        <el-input v-model="contentDetail.copyright" :placeholder="td('sys.system.content.copyrightOwnerPlaceholder')"></el-input>
                    </div>
                </div>
            </el-col>

            <!-- Registration number -->
            <el-col :span="24" :xs="24">
                <div class="form-item">
                    <div class="form-label">{{ td('sys.system.content.recordNo') }}</div>
                    <div class="form-input-i">
                        <el-input v-model="contentDetail.recordNumber" :placeholder="td('sys.system.content.recordNoPlaceholder')"></el-input>
                    </div>
                </div>
            </el-col>

<!--            {{contentDetail}}-->
            <div style="margin-top: var(--qt-space-5);">
                <!--                <el-button @click="update" v-show="status">{{ td('common.button.update') }}</el-button>-->
                <!--                <el-button @click="confirm" v-show="!status">{{ td('common.button.save') }}</el-button>-->
                <el-button :loading="submitLoading" @click="confirm">{{ td('common.button.save') }}</el-button>
            </div>

        </el-row>
    </div>

</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang";

import { ref } from 'vue';

    import { getContent,listContent, updateContent } from "@/api/system/system/content";
    import QtImageUpload from "@/components/QtImageUpload/index.vue"

    const { td } = useDefaultLang();
    const { proxy } = getCurrentInstance();
    const submitLoading = ref(false);

    const loginLogoModelValue = ref([])
    const logoModelValue = ref([])
    const carouselImageModelValue = ref([])

    //Storage platform name
    const platForm = ref('aliyun-oss-qt')
    //Store locally on the server
    // const platForm = ref('')

    const status = ref(true)
    // Initialize contentDetail data
    const contentDetail = ref({
        sysName: '',
        loginLogo: '',
        carouselImage: '',
        logo: '',
        contactNumber: '',
        email: '',
        copyright: '',
        recordNumber: '',
    });

    const loginLogoUpdate = (updatedFileList) => {
        contentDetail.value.loginLogo = updatedFileList
    };

    const logoUpdate = (updatedFileList) => {
        contentDetail.value.logo = updatedFileList
    };

    const carouselImageUpdate = (updatedFileList) => {
        contentDetail.value.carouselImage = updatedFileList
    };

    // Use getContent to get data instead of redefining a getContent function
    const fetchContent = async () => {
        try {
            contentDetail.value = {}
            // Call the getContent method you imported from the API
            const res = await getContent(1);  // Assume that the request is for data with id 1
            if(res.code == 200){
                const data = res.data
                if(data.loginLogo){
                    const loginLogoList = data.loginLogo.splitd(',')
                    const arr = []
                    loginLogoList.forEach(e=>{
                        arr.push({url: e})
                    })
                    loginLogoModelValue.value = arr
                }
                if(data.logo){
                    const logoList = data.logo.splitd(',')
                    const arr = []
                    logoList.forEach(e=>{
                        arr.push({url: e})
                    })
                    logoModelValue.value = arr
                }
                if(data.carouselImage){
                    const carouselImageList = data.carouselImage.splitd(',')
                    const arr = []
                    carouselImageList.forEach(e=>{
                        arr.push({url: e})
                    })
                    carouselImageModelValue.value = arr
                }
                contentDetail.value = {
                    id: data.id,
                    sysName: data.sysName,
                    loginLogo: data.loginLogo,
                    logo: data.logo,
                    carouselImage: data.carouselImage,
                    contactNumber: data.contactNumber,
                    email: data.email,
                    copyright: data.copyright,
                    recordNumber: data.recordNumber,
                };
                // console.log('------contentDetail.value-------',contentDetail.value)
            }

            // this.$message.success('Content loaded successfully');
        } catch (error) {
            // Error handling
            // this.$message.error('Content loading failed');
            console.error(td('sys.system.content.dataLoadFailed'), error);
        }
    };

    // Automatically call fetchContent when the page loads
    onMounted(() => {
        fetchContent();
    });

    // Update button click event
    const update = () => {
        status.value = !status.value
    };

    // Confirm button click event
    const confirm =  () => {
        if (submitLoading.value) return;
        submitLoading.value = true;
        proxy.$modal.confirm(td('sys.system.content.confirmSave')).then(function() {}).then(async () => {
            status.value = !status.value
            try {
                const item = contentDetail.value
                const res = await updateContent(item)
                if (res.code == 200) {
                    fetchContent();
                    proxy.$modal.msgSuccess(td('sys.system.content.saveSuccess'));
                } else {
                    // If the response code is not 200, the request failed
                    proxy.$modal.msgError(td('sys.system.content.saveFailed'));
                }
            } catch (error) {
                // Capture network errors or failed requests
                console.error("Request failed:", error);
                proxy.$modal.msgError(td('sys.system.content.saveException') + error.message);
            } finally {
                submitLoading.value = false;
            }
        }).catch(() => {
            submitLoading.value = false;
        });
    };
</script>

<style scoped>
    .data-body {
        min-height: calc(100vh - 115px);
        margin: var(--qt-space-5) 30px;
    }

    .form-container {
        padding: var(--qt-space-5);
        background-color: #f9f9f9;
        border-radius: 8px;
    }

    .form-item {
        margin-bottom: var(--qt-space-5);
        display: flex; /* Using Flexbox layout */
        align-items: center; /* vertical center alignment */
    }

    .form-label {
        font-size: 16px;
        font-weight: 600;
        color: var(--qt-text-primary);
        width: 120px; /* label width */
        margin-right: 10px; /* spacing between label and input box */
    }

    .form-input {
        display: flex;
        align-items: center; /* Input box vertical center alignment */
        width: 100%; /* Make the input box fill the remaining width */
    }
    .form-input-i {
        display: flex;
        align-items: center; /* Input box vertical center alignment */
        width: 30%; /* Make the input box fill the remaining width */
    }

    .el-input {
        flex-grow: 1; /* Make the input box fill the remaining space */
        width: 30%; /* Make sure the input box occupies 100% of the width */
    }

    .upload-demo {
        display: inline-block;
        margin-top: 10px;
    }

    .uploaded-img img {
        margin-top: 10px;
        border-radius: 8px;
    }

    .el-button {
        background-color: var(--qt-primary);
        color: var(--qt-text-inverse);
    }

    .el-button:hover {
        background-color: #66b1ff;
    }

    @media (max-width: 768px) {
        .form-item {
            flex-direction: column; /* When the screen is smaller, labels and input boxes are arranged vertically */
            align-items: flex-start; /* left aligned */
        }

        .form-label {
            margin-right: 0;
            margin-bottom: 10px; /* Vertical spacing between label and input box */
        }
    }
</style>
