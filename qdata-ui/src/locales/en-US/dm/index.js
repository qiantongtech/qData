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

// Data model module translation
export default {
  businessCategory: {
    // Business Category
    name: 'Business Category Name',
    namePlaceholder: 'Please enter business category name',
    nameRequired: 'Business category name cannot be empty',
    engName: 'English Abbreviation',
    engNamePlaceholder: 'Please enter English abbreviation',
    engNameRequired: 'English abbreviation cannot be empty',
    engNamePattern: 'Only English letters and underscores are allowed',
    parentId: 'Parent Business Category',
    parentIdPlaceholder: 'Please select parent business category',
    ownerId: 'Responsible Person',
    ownerIdPlaceholder: 'Please select responsible person',
    dataDomain: 'Related Data Domain',
    dataDomainPlaceholder: 'Please select data domain',
    description: 'Description',
    descriptionPlaceholder: 'Please enter description',
    remark: 'Remark',
    remarkPlaceholder: 'Please enter remark',
    addTitle: 'Add Business Category',
    editTitle: 'Edit Business Category',
    detailTitle: 'Business Category Detail',
    confirmDelete: 'Are you sure to delete business category "{name}"?',
    confirmStatusChange: 'Are you sure to "{text}" business category "{name}"?',
    enableText: 'Enable',
    disableText: 'Disable',
    ownerPhone: 'Responsible Person Phone',
    parentCategory: 'Parent Category',
    parentPlaceholder: 'Please select parent',
    dataDomainIds: 'Related Data Domain',
    dataDomainIdsPlaceholder: 'Please select related data domain',
    ownerPhonePlaceholder: 'Please enter responsible person phone',
    categoryEmpty: 'Parent category cannot be empty',
    dataDomainRequired: 'Please select related data domain',
    englishAbbr: 'English Abbreviation',
    upperCategory: 'Parent Business Category',
    relatedDataDomain: 'Related Data Domain',
    detailInfo: 'Detail Information'
  },
  dataDomain: {
    // Data Domain
    name: 'Data Domain Name',
    namePlaceholder: 'Please enter data domain name',
    nameRequired: 'Data domain name cannot be empty',
    engName: 'English Abbreviation',
    engNamePlaceholder: 'Please enter English abbreviation',
    engNameRequired: 'English abbreviation cannot be empty',
    engNamePattern: 'Only English letters and underscores are allowed',
    parentId: 'Parent Data Domain',
    parentIdPlaceholder: 'Please select parent data domain',
    ownerId: 'Responsible Person',
    ownerIdPlaceholder: 'Please select responsible person',
    ownerPhone: 'Responsible Person Phone',
    ownerPhonePlaceholder: 'Please enter responsible person phone',
    businessCategoryId: 'Business Category',
    businessCategoryIdPlaceholder: 'Please select business category',
    description: 'Description',
    descriptionPlaceholder: 'Please enter description',
    remark: 'Remark',
    remarkPlaceholder: 'Please enter remark',
    addTitle: 'Add Data Domain',
    editTitle: 'Edit Data Domain',
    detailTitle: 'Data Domain Detail',
    confirmDelete: 'Are you sure to delete data domain "{id}"?',
    confirmStatusChange: 'Are you sure to "{text}" data domain "{name}"?',
    enableText: 'Enable',
    disableText: 'Disable',
    importTitle: 'Data Domain Import',
    importResult: 'Import Result',
    ownerRequired: 'Responsible person cannot be empty',
    englishOnly: 'Only English characters are allowed',
    dataDomain: 'Data Domain',
    updateExistingData: 'Update existing data domain data',
    confirmDeleteByName: 'Are you sure to delete data domain "{name}"?',
  },
  dataLayer: {
    // Data Warehouse Layer
    name: 'Data Layer Name',
    namePlaceholder: 'Please enter data layer name',
    nameRequired: 'Data layer name cannot be empty',
    engName: 'English Abbreviation',
    engNamePlaceholder: 'Please enter English abbreviation',
    engNameRequired: 'English abbreviation cannot be empty',
    engNamePattern: 'Only English letters and underscores are allowed',
    parentId: 'Parent Data Layer',
    parentIdPlaceholder: 'Please select parent data layer',
    description: 'Description',
    descriptionPlaceholder: 'Please enter description',
    remark: 'Remark',
    remarkPlaceholder: 'Please enter remark',
    addTitle: 'Add Data Layer',
    editTitle: 'Edit Data Layer',
    detailTitle: 'Data Layer Detail',
    confirmDelete: 'Are you sure to delete data layer "{id}"?',
    confirmStatusChange: 'Are you sure to "{text}" data layer "{name}"?',
    enableText: 'Enable',
    disableText: 'Disable',
    layerInfo: 'Layer Info',
    title: 'Data Warehouse Layer',
    prefixName: 'Table Prefix',
    prefixNamePlaceholder: 'Please enter table prefix',
    prefixNameRequired: 'Table prefix cannot be empty',
    businessEngName: 'Business English Abbreviation',
    businessEngNamePlaceholder: 'Please enter business English abbreviation',
    businessEngNameRequired: 'Business English abbreviation cannot be empty',
    ownerUserId: 'Responsible Person',
    ownerUserIdPlaceholder: 'Please select responsible person',
    ownerUserIdRequired: 'Responsible person cannot be empty',
    ownerUserPhoneNumber: 'Responsible Person Phone',
    ownerUserPhoneNumberPlaceholder: 'Please enter responsible person phone',
    specificationDetail: 'Specification Detail',
    addSpecification: 'Add Specification',
    editSpecification: 'Edit Specification',
    confirmDeleteSpecification: 'Are you sure to delete specification "{id}"?',
    confirmStatusChangeSpecification: 'Are you sure to "{text}" specification "{id}"?',
    pleaseSelectLayer: 'Please select a data layer on the left first',
    operationDataLayer: 'Operation Data Layer',
    englishOnly: 'Only English characters are allowed',
    businessDefinition: 'Business Definition',
    namingStandard: 'Naming Core Standard',
    tablePrefixFixed: 'Table name prefix is fixed as'
  },
  themeDomain: {
    // Theme Domain
    name: 'Theme Domain Name',
    namePlaceholder: 'Please enter theme domain name',
    nameRequired: 'Theme domain name cannot be empty',
    engName: 'English Abbreviation',
    engNamePlaceholder: 'Please enter English abbreviation',
    engNameRequired: 'English abbreviation cannot be empty',
    engNamePattern: 'Only English letters and underscores are allowed',
    parentId: 'Parent Theme Domain',
    parentIdPlaceholder: 'Please select parent theme domain',
    parentIdRequired: 'Parent theme domain cannot be empty',
    ownerId: 'Responsible Person',
    ownerIdPlaceholder: 'Please select responsible person',
    ownerRequired: 'Responsible person cannot be empty',
    ownerPhone: 'Responsible Person Phone',
    ownerPhonePlaceholder: 'Please enter responsible person phone',
    dataLayerId: 'Data Layer',
    dataLayerIdPlaceholder: 'Please select data layer',
    dataLayerIdRequired: 'Data layer cannot be empty',
    description: 'Description',
    descriptionPlaceholder: 'Please enter description',
    remark: 'Remark',
    remarkPlaceholder: 'Please enter remark',
    addTitle: 'Add Theme Domain',
    editTitle: 'Edit Theme Domain',
    detailTitle: 'Theme Domain Detail',
    confirmDelete: 'Are you sure to delete theme domain "{name}"?',
    confirmStatusChange: 'Are you sure to "{text}" theme domain "{name}"?',
    enableText: 'Enable',
    disableText: 'Disable',
    englishOnly: 'Only English characters are allowed'
  },
  common: {
    query: 'Search',
    reset: 'Reset',
    add: 'Add',
    edit: 'Edit',
    delete: 'Delete',
    details: 'Details',
    confirm: 'Confirm',
    cancel: 'Cancel',
    enable: 'Enable',
    disable: 'Disable'
  }
}
