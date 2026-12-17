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
    <div id="tags-view-container" class="tags-view-container">
        <scroll-pane ref="scrollPaneRef" class="tags-view-wrapper" @scroll="handleScroll">
            <router-link
              v-for="tag in visitedViews"
              :key="tag.path"
              :data-path="tag.path"
              :class="isActive(tag) ? 'active' : ''"
              :to="{ path: tag.path, query: tag.query, fullPath: tag.fullPath }"
              class="tags-view-item"
              :style="activeStyle(tag)"
              @click.middle="!isAffix(tag) ? closeSelectedTag(tag) : ''"
              @contextmenu.prevent="openMenu(tag, $event)"
            >
                {{ td(`router.${tag.meta.lang}`, tag.meta.title) }}
                <span v-if="!isAffix(tag)" @click.prevent.stop="closeSelectedTag(tag)">
                    <close
                        class="el-icon-close"
                        style="width: 1em; height: 1em; vertical-align: middle"
                    />
                </span>
            </router-link>
        </scroll-pane>
        <ul v-show="visible" :style="{ left: left + 'px', top: top + 'px' }" class="contextmenu">
            <li @click="refreshSelectedTag(selectedTag)">
                <refresh-right style="width: 1em; height: 1em" /> {{ td('components.tagsView.refreshPage') }}
            </li>
            <li v-if="!isAffix(selectedTag)" @click="closeSelectedTag(selectedTag)">
                <close style="width: 1em; height: 1em" /> {{ td('components.tagsView.closeCurrent') }}
            </li>
            <li @click="closeOthersTags">
                <circle-close style="width: 1em; height: 1em" /> {{ td('components.tagsView.closeOthers') }}
            </li>
            <li v-if="!isFirstView()" @click="closeLeftTags">
                <back style="width: 1em; height: 1em" /> {{ td('components.tagsView.closeLeft') }}
            </li>
            <li v-if="!isLastView()" @click="closeRightTags">
                <right style="width: 1em; height: 1em" /> {{ td('components.tagsView.closeRight') }}
            </li>
            <li @click="closeAllTags(selectedTag)">
                <circle-close style="width: 1em; height: 1em" /> {{ td('components.tagsView.closeAll') }}
            </li>
        </ul>
    </div>
</template>

<script setup>
    import ScrollPane from './ScrollPane';
    import { getNormalPath } from '@/utils/anivia.js';
    import useTagsViewStore from '@/store/system/tagsView';
    import useSettingsStore from '@/store/system/settings';
    import usePermissionStore from '@/store/system/permission';
    import useDefaultLang from "@/composables/useDefaultLang";

    const { td } = useDefaultLang();
    const visible = ref(false);
    const top = ref(0);
    const left = ref(0);
    const selectedTag = ref({});
    const affixTags = ref([]);
    const scrollPaneRef = ref(null);

    const { proxy } = getCurrentInstance();
    const route = useRoute();
    const router = useRouter();

    const visitedViews = computed(() => useTagsViewStore().visitedViews);
    const routes = computed(() => usePermissionStore().routes);
    const theme = computed(() => useSettingsStore().theme);

    watch(route, () => {
        addTags();
        moveToCurrentTag();
    });

    watch(visible, (value) => {
        if (value) {
            document.body.addEventListener('click', closeMenu);
        } else {
            document.body.removeEventListener('click', closeMenu);
        }
    });

    onMounted(() => {
        initTags();
        addTags();
    });

    function isActive(r) {
        return r.path === route.path;
    }

    function activeStyle(tag) {
        if (!isActive(tag)) return {};
        return {
            'background-color': 'var(--qt-primary, ' + theme.value + ')',
            'border-color': 'var(--qt-primary, ' + theme.value + ')'
        };
    }

    function isAffix(tag) {
        return tag.meta && tag.meta.affix;
    }

    function isFirstView() {
        try {
            return (
                selectedTag.value.fullPath === '/index' ||
                selectedTag.value.fullPath === visitedViews.value[1].fullPath
            );
        } catch (err) {
            return false;
        }
    }

    function isLastView() {
        try {
            return (
                selectedTag.value.fullPath ===
                visitedViews.value[visitedViews.value.length - 1].fullPath
            );
        } catch (err) {
            return false;
        }
    }

    function filterAffixTags(routes, basePath = '') {
        let tags = [];
        routes.forEach((route) => {
            if (route.meta && route.meta.affix) {
                const tagPath = getNormalPath(basePath + '/' + route.path);
                tags.push({
                    fullPath: tagPath,
                    path: tagPath,
                    name: route.name,
                    meta: { ...route.meta }
                });
            }
            if (route.children) {
                const tempTags = filterAffixTags(route.children, route.path);
                if (tempTags.length >= 1) {
                    tags = [...tags, ...tempTags];
                }
            }
        });
        return tags;
    }

    function initTags() {
        const res = filterAffixTags(routes.value);
        affixTags.value = res;
        for (const tag of res) {
            // Must have tag name
            if (tag.name) {
                useTagsViewStore().addVisitedView(tag);
            }
        }
    }

    function addTags() {
        const { name } = route;
        if (name) {
            useTagsViewStore().addView(route);
            if (route.meta.link) {
                useTagsViewStore().addIframeView(route);
            }
        }
        return false;
    }

    function moveToCurrentTag() {
        nextTick(() => {
            for (const r of visitedViews.value) {
                if (r.path === route.path) {
                    scrollPaneRef.value.moveToTarget(r);
                    // when query is different then update
                    if (r.fullPath !== route.fullPath) {
                        useTagsViewStore().updateVisitedView(route);
                    }
                }
            }
        });
    }

    function refreshSelectedTag(view) {
        console.log(view, 'view');

        proxy.$tab.refreshPage(view);
        if (route.meta.link) {
            useTagsViewStore().delIframeView(route);
        }
    }

    function closeSelectedTag(view) {
        proxy.$tab.closePage(view).then(({ visitedViews }) => {
            if (isActive(view)) {
                toLastView(visitedViews, view);
            }
        });
    }

    function closeRightTags() {
        proxy.$tab.closeRightPage(selectedTag.value).then((visitedViews) => {
            if (!visitedViews.find((i) => i.fullPath === route.fullPath)) {
                toLastView(visitedViews);
            }
        });
    }

    function closeLeftTags() {
        proxy.$tab.closeLeftPage(selectedTag.value).then((visitedViews) => {
            if (!visitedViews.find((i) => i.fullPath === route.fullPath)) {
                toLastView(visitedViews);
            }
        });
    }

    function closeOthersTags() {
        router.push(selectedTag.value).catch(() => {});
        proxy.$tab.closeOtherPage(selectedTag.value).then(() => {
            moveToCurrentTag();
        });
    }

    function closeAllTags(view) {
        proxy.$tab.closeAllPage().then(({ visitedViews }) => {
            if (affixTags.value.some((tag) => tag.path === route.path)) {
                return;
            }
            toLastView(visitedViews, view);
        });
    }

    function toLastView(visitedViews, view) {
        const latestView = visitedViews.slice(-1)[0];
        if (latestView) {
            router.push(latestView.fullPath);
        } else {
            // now the default is to redirect to the home page if there is no tags-view,
            // you can adjust it according to your needs.
            if (view.name === 'Dashboard') {
                // to reload home page
                router.replace({ path: '/redirect' + view.fullPath });
            } else {
                router.push('/');
            }
        }
    }

    function openMenu(tag, e) {
        const menuMinWidth = 105;
        const offsetLeft = proxy.$el.getBoundingClientRect().left; // container margin left
        const offsetWidth = proxy.$el.offsetWidth; // container width
        const maxLeft = offsetWidth - menuMinWidth; // left boundary
        const l = e.clientX - offsetLeft + 15; // 15: margin right

        if (l > maxLeft) {
            left.value = maxLeft;
        } else {
            left.value = l;
        }

        top.value = e.clientY;
        visible.value = true;
        selectedTag.value = tag;
    }

    function closeMenu() {
        visible.value = false;
    }

    function handleScroll() {
        closeMenu();
    }
</script>

<style lang="scss" scoped>
    .tags-view-container {
        height: 34px;
        width: 100%;
        background: var(--qt-surface-background);
        border-bottom: 1px solid #d8dce5;
        box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.12), 0 0 3px 0 rgba(0, 0, 0, 0.04);
        .tags-view-wrapper {
            .tags-view-item {
                display: inline-block;
                position: relative;
                cursor: pointer;
                height: 26px;
                line-height: 26px;
                border: 1px solid #d8dce5;
                color: #495060;
                background: var(--qt-surface-background);
                padding: 0 var(--qt-space-2);
                font-size: 12px;
                margin-left: 5px;
                margin-top: var(--qt-space-1);
                &:first-of-type {
                    margin-left: 15px;
                }
                &:last-of-type {
                    margin-right: 15px;
                }
                &.active {
                    background-color: #42b983;
                    color: var(--qt-text-inverse);
                    border-color: #42b983;
                    &::before {
                        content: '';
                        background: var(--qt-surface-background);
                        display: inline-block;
                        width: 8px;
                        height: 8px;
                        border-radius: 50%;
                        position: relative;
                        margin-right: 5px;
                    }
                }
            }
        }
        .contextmenu {
            margin: 0;
            background: var(--qt-surface-background);
            z-index: 3000;
            position: absolute;
            list-style-type: none;
            padding: 5px 0;
            border-radius: var(--qt-radius-medium);
            font-size: 12px;
            font-weight: var(--qt-font-weight-regular);
            color: var(--qt-text-primary);
            box-shadow: 2px 2px 3px 0 rgba(0, 0, 0, 0.3);
            li {
                margin: 0;
                padding: 7px var(--qt-space-4);
                cursor: pointer;
                &:hover {
                    background: #eee;
                }
            }
        }
    }
</style>

<style lang="scss">
    //reset element css of el-icon-close
    .tags-view-wrapper {
        .tags-view-item {
            .el-icon-close {
                width: 16px;
                height: 16px;
                vertical-align: 2px;
                border-radius: 50%;
                text-align: center;
                transition: all var(--qt-motion-duration) cubic-bezier(0.645, 0.045, 0.355, 1);
                transform-origin: 100% 50%;
                &:before {
                    transform: scale(0.6);
                    display: inline-block;
                    vertical-align: -3px;
                }
                &:hover {
                    background-color: #b4bccc;
                    color: var(--qt-text-inverse);
                    width: 12px !important;
                    height: 12px !important;
                }
            }
        }
    }
</style>
