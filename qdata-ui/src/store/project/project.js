/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

import { defineStore } from 'pinia'

import { getTreeData as getAssetTree } from "@/api/da/asset/asset"
import { getTreeData as getModelTree } from "@/api/dp/model/model"

export const useProjectStore = defineStore('project', {
    state: () => ({
        project: {},
        assetDeptTree: [],
        modelDeptTree: []
    }),
    actions: {
        // Set up the entire project object
        setProject(newProject) {
            this.project = newProject
        },
        // Set a property in the project
        setProjectField(field, value) {
            this.project[field] = value
        },
        // Get asset category tree
        async getAssetDeptTree(refresh = false) {
            if (this.assetDeptTree.length > 0 && !refresh) {
                return this.assetDeptTree
            }
            try {
                const response = await getAssetTree({ validFlag: true })
                this.assetDeptTree = response.data || []
                return this.assetDeptTree
            } catch (error) {
                console.error("Failed to fetch asset category tree:", error)
                return []
            }
        },
        // Get model category tree
        async getModelDeptTree(refresh = false) {
            if (this.modelDeptTree.length > 0 && !refresh) {
                return this.modelDeptTree
            }
            try {
                const response = await getModelTree({ validFlag: true })
                this.modelDeptTree = response.data || []
                return this.modelDeptTree
            } catch (error) {
                console.error("Failed to fetch model category tree:", error)
                return []
            }
        }
    }
})
