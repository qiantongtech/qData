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
  <!-- // video  -->
  <template v-if="form.type == '5'">
    <el-form-item
        :label="td('dpp.asset.add.video.platform')"
        prop="daAssetVideo.platform"
        :rules="[
        {
          required: true,
          message: td('dpp.asset.add.video.platformRequired'),
          trigger: 'blur',
        },
      ]"
    >
      <el-select v-model="form.daAssetVideo.platform" :placeholder="td('dpp.asset.add.video.platformPlaceholder')">
        <el-option
            v-for="dict in da_asset_video_platform"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
        />
      </el-select>
    </el-form-item>
    <el-form-item
        :label="td('dpp.asset.add.video.platformIp')"
        prop="daAssetVideo.ip"
        :rules="[
        {
          required: true,
          message: td('dpp.asset.add.video.platformIpRequired'),
          trigger: 'blur',
        },
      ]"
    >
      <el-input v-model="form.daAssetVideo.ip" :placeholder="td('dpp.asset.add.video.platformIpPlaceholder')" />
    </el-form-item>

    <el-form-item
        :label="td('dpp.asset.add.video.platformPort')"
        prop="daAssetVideo.port"
        :rules="[
        {
          required: true,
          message: td('dpp.asset.add.video.platformPortRequired'),
          trigger: 'blur',
        },
      ]"
    >
      <el-input
          v-model="localForm.daAssetVideo.port"
          :placeholder="td('dpp.asset.add.video.platformPortPlaceholder')"
      />
    </el-form-item>
    <el-form-item
        :label="td('dpp.asset.add.video.cameraCode')"
        prop="daAssetVideo.config.cameraCode"
        :rules="[
        {
          required: true,
          message: td('dpp.asset.add.video.cameraCodeRequired'),
          trigger: 'blur',
        },
      ]"
    >
      <el-input
          v-model="localForm.daAssetVideo.config.cameraCode"
          :placeholder="td('dpp.asset.add.video.cameraCodePlaceholder')"
      />
    </el-form-item>

    <el-form-item
        :label="td('dpp.asset.add.video.cameraName')"
        prop="daAssetVideo.config.cameraName"
        :rules="[
        {
          required: true,
          message: td('dpp.asset.add.video.cameraNameRequired'),
          trigger: 'blur',
        },
      ]"
    >
      <el-input
          v-model="localForm.daAssetVideo.config.cameraName"
          :placeholder="td('dpp.asset.add.video.cameraNamePlaceholder')"
      />
    </el-form-item>
    <el-form-item
        :label="td('dpp.asset.add.video.artemisPath')"
        prop="daAssetVideo.config.artemisPath"
        :rules="[
        {
          required: true,
          message: td('dpp.asset.add.video.artemisPathRequired'),
          trigger: 'blur',
        },
      ]"
    >
      <el-input
          v-model="localForm.daAssetVideo.config.artemisPath"
          placeholder="/artemis"
      />
    </el-form-item>

    <el-form-item
        :label="td('dpp.asset.add.video.appkey')"
        prop="daAssetVideo.config.appkey"
        :rules="[
        {
          required: true,
          message: td('dpp.asset.add.video.appkeyRequired'),
          trigger: 'blur',
        },
      ]"
    >
      <el-input
          v-model="localForm.daAssetVideo.config.appkey"
          :placeholder="td('dpp.asset.add.video.appkeyPlaceholder')"
      />
    </el-form-item>
    <el-form-item
        :label="td('dpp.asset.add.video.appSecret')"
        prop="daAssetVideo.config.appSecret"
        :rules="[
        {
          required: true,
          message: td('dpp.asset.add.video.appSecretRequired'),
          trigger: 'blur',
        },
      ]"
    >
      <el-input
          v-model="localForm.daAssetVideo.config.appSecret"
          :placeholder="td('dpp.asset.add.video.appSecretPlaceholder')"
      />
    </el-form-item>
  </template>
  <!-- tableComment -->
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang"
import { ref, watch, getCurrentInstance } from "vue";
import { ElMessage } from "element-plus";
import useUserStore from "@/store/system/user.js";

const { td } = useDefaultLang();
import {
  getTablesByDataSourceId,
  getColumnByAssetId,
} from "@/api/dpp/task/index.js";
import { dppNoPageList } from "@/api/da/asset/asset.js";
import { getDaDatasource, listDaDatasourceNoKafkaByProjectCode } from "@/api/da/dataSource/dataSource.js";
const props = defineProps({
  form: Object,
});
const emit = defineEmits(["update:form"]);

const { proxy } = getCurrentInstance();
const { da_asset_video_platform } = proxy.useDict("da_asset_video_platform");

let localForm = ref({});

watchEffect(() => {
  localForm.value = { ...props.form };

});

</script>
