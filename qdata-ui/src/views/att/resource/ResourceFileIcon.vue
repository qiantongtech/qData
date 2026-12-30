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
  <img class="resource-file-icon" :src="icon" alt="" />
</template>

<script setup>
import { computed } from 'vue';
import archiveIcon from '@/assets/modules/att/icons/file-type/archive.svg';
import codeIcon from '@/assets/modules/att/icons/file-type/code.svg';
import confIcon from '@/assets/modules/att/icons/file-type/conf.svg';
import csvIcon from '@/assets/modules/att/icons/file-type/csv.svg';
import defaultIcon from '@/assets/modules/att/icons/file-type/default.svg';
import excelIcon from '@/assets/modules/att/icons/file-type/excel.svg';
import imageIcon from '@/assets/modules/att/icons/file-type/image.svg';
import jarIcon from '@/assets/modules/att/icons/file-type/jar.svg';
import jsonIcon from '@/assets/modules/att/icons/file-type/json.svg';
import markdownIcon from '@/assets/modules/att/icons/file-type/md.svg';
import pdfIcon from '@/assets/modules/att/icons/file-type/pdf.svg';
import powerpointIcon from '@/assets/modules/att/icons/file-type/ppt.svg';
import pythonIcon from '@/assets/modules/att/icons/file-type/python.svg';
import shellIcon from '@/assets/modules/att/icons/file-type/shell.svg';
import sqlIcon from '@/assets/modules/att/icons/file-type/sql.svg';
import textIcon from '@/assets/modules/att/icons/file-type/text.svg';
import wordIcon from '@/assets/modules/att/icons/file-type/word.svg';
import xmlIcon from '@/assets/modules/att/icons/file-type/xml.svg';
import yamlIcon from '@/assets/modules/att/icons/file-type/yaml.svg';
import { normalizeFileType } from './resourceDisplay';

const props = defineProps({ type: { type: String, default: '' } });
const icons = new Map([
  [['XLSX', 'XLS'], excelIcon],
  [['DOCX', 'DOC'], wordIcon],
  [['PPTX', 'PPT'], powerpointIcon],
  [['PDF'], pdfIcon],
  [['TXT', 'LOG'], textIcon],
  [['MD'], markdownIcon],
  [['CSV', 'TSV'], csvIcon],
  [['JSON'], jsonIcon],
  [['XML'], xmlIcon],
  [['YAML', 'YML'], yamlIcon],
  [['PROPERTIES', 'CONF', 'INI'], confIcon],
  [['SQL'], sqlIcon],
  [['PY'], pythonIcon],
  [['SH'], shellIcon],
  [['JAVA', 'SCALA', 'CPP', 'CC', 'CXX', 'H', 'HPP'], codeIcon],
  [['ZIP', 'TAR', 'TAR.GZ', 'TGZ', 'GZ', '7Z', 'RAR'], archiveIcon],
  [['PNG', 'JPG', 'JPEG'], imageIcon],
  [['JAR'], jarIcon],
].flatMap(([types, icon]) => types.map(type => [type, icon])));
const icon = computed(() => icons.get(normalizeFileType(props.type)) || defaultIcon);
</script>

<style scoped>
.resource-file-icon {
  width: 16px;
  height: 16px;
  object-fit: contain;
  flex: none;
  vertical-align: middle;
}
</style>
