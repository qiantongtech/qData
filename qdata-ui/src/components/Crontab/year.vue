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
    <el-form>
        <el-form-item>
            <el-radio v-model="radioValue" :value="1" @change="onRadioChange">
                {{ td('common.crontab.year.wildcard') }}
            </el-radio>
        </el-form-item>

        <el-form-item>
            <el-radio v-model="radioValue" :value="2" @change="onRadioChange"> {{ td('common.crontab.year.every') }} </el-radio>
        </el-form-item>

        <el-form-item>
            <el-radio v-model="radioValue" :value="3" @change="onRadioChange">
                {{ td('common.crontab.cycleFrom') }}
                <el-input-number v-model="cycle01" :min="fullYear" :max="2098" /> -
                <el-input-number
                    v-model="cycle02"
                    :min="cycle01 ? cycle01 + 1 : fullYear + 1"
                    :max="2099"
                />
            </el-radio>
        </el-form-item>

        <el-form-item>
            <el-radio v-model="radioValue" :value="4" @change="onRadioChange">
                {{ td('common.crontab.year.averagePrefix') }}
                <el-input-number v-model="average01" :min="fullYear" :max="2098" /> {{ td('common.crontab.year.averageMiddle') }}
                <el-input-number v-model="average02" :min="1" :max="2099 - average01 || fullYear" />
                {{ td('common.crontab.year.averageSuffix') }}
            </el-radio>
        </el-form-item>

        <el-form-item>
            <el-radio v-model="radioValue" :value="5" @change="onRadioChange">
                {{ td('common.crontab.specify') }}
                <el-select
                    clearable
                    v-model="checkboxList"
                    :placeholder="td('common.crontab.multiSelect')"
                    multiple
                    :multiple-limit="8"
                >
                    <el-option
                        v-for="item in 9"
                        :key="item"
                        :value="item - 1 + fullYear"
                        :label="item - 1 + fullYear"
                    />
                </el-select>
            </el-radio>
        </el-form-item>
    </el-form>
</template>

<script setup>
    import useDefaultLang from "@/composables/useDefaultLang.js";
    const { td } = useDefaultLang();
    const emit = defineEmits(['update']);
    const props = defineProps({
        cron: {
            type: Object,
            default: {
                second: '0',
                min: '*',
                hour: '*',
                day: '*',
                month: '*',
                week: '?',
                year: ''
            }
        },
        check: {
            type: Function,
            default: () => {}
        }
    });
    const fullYear = ref(0);
    const maxFullYear = ref(0);
    const radioValue = ref(1);
    const cycle01 = ref(0);
    const cycle02 = ref(0);
    const average01 = ref(0);
    const average02 = ref(1);
    const checkboxList = ref([]);
    const checkCopy = ref([]);
    const cycleTotal = computed(() => {
        console.log('1');

        cycle01.value = props.check(cycle01.value, fullYear.value, maxFullYear.value - 1);
        cycle02.value = props.check(cycle02.value, cycle01.value + 1, maxFullYear.value);
        return cycle01.value + '-' + cycle02.value;
    });
    const averageTotal = computed(() => {
        console.log('2');
        average01.value = props.check(average01.value, fullYear.value, maxFullYear.value - 1);
        average02.value = props.check(average02.value, 1, 10);
        return average01.value + '/' + average02.value;
    });
    const checkboxString = computed(() => {
        console.log('3');
        return checkboxList.value.join(',');
    });
    watch(
        () => props.cron.year,
        (value) => changeRadioValue(value)
    );
    watch([radioValue, cycleTotal, averageTotal, checkboxString], () => onRadioChange());
    function changeRadioValue(value) {
        console.log(value, 'ccccnnn');

        if (value === '') {
            radioValue.value = 1;
        } else if (value === '*') {
            radioValue.value = 2;
        } else if (value.indexOf('-') > -1) {
            const indexArr = value.split('-');
            cycle01.value = Number(indexArr[0]);
            cycle02.value = Number(indexArr[1]);
            radioValue.value = 3;
        } else if (value.indexOf('/') > -1) {
            const indexArr = value.split('/');
            average01.value = Number(indexArr[1]);
            average02.value = Number(indexArr[0]);
            radioValue.value = 4;
        } else {
            checkboxList.value = [...new Set(value.split(',').map((item) => Number(item)))];
            radioValue.value = 5;
        }
    }
    function onRadioChange() {
        console.log(radioValue.value);

        switch (radioValue.value) {
            case 1:
                emit('update', 'year', '', 'year');
                break;
            case 2:
                emit('update', 'year', '*', 'year');
                break;
            case 3:
                emit('update', 'year', cycleTotal.value, 'year');
                break;
            case 4:
                emit('update', 'year', averageTotal.value, 'year');
                break;
            case 5:
                if (checkboxList.value.length === 0) {
                    checkboxList.value.push(checkCopy.value[0]);
                } else {
                    checkCopy.value = checkboxList.value;
                }
                emit('update', 'year', checkboxString.value, 'year');
                break;
        }
    }
    onMounted(() => {
        fullYear.value = Number(new Date().getFullYear());
        maxFullYear.value = fullYear.value + 10;
        cycle01.value = fullYear.value;
        cycle02.value = cycle01.value + 1;
        average01.value = fullYear.value;
        checkCopy.value = [fullYear.value];
    });
</script>

<style lang="scss" scoped>
    .el-input-number--small,
    .el-select,
    .el-select--small {
        margin: 0 0.2rem;
    }
    .el-select,
    .el-select--small {
        width: 18.8rem;
    }
</style>
