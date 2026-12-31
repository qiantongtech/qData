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

export default {
  resource: {
    enableAction: "Enable",
    disableAction: "Disable",
    resourceName: "Resource name",
    resourceType: "Resource type",
    fileType: "File type",
    engineType: "Compute type",
    status: "Status",
    id: "ID",
    info: "Resource information",
    path: "Storage path",
    refCount: "Task references",
    size: "Size",
    owner: "Owner",
    creator: "Created by",
    createdAt: "Created at",
    updatedAt: "Updated at",
    action: "Actions",
    enabled: "Enabled",
    disabled: "Disabled",
    inactive: "Disabled",
    all: "All",
    add: "Add",
    edit: "Edit",
    delete: "Delete",
    download: "Download",
    detail: "Details",
    back: "Back",
    cancel: "Cancel",
    confirm: "Confirm",
    close: "Close",
    save: "Save",
    more: "More",
    taskOffline: "Offline scripts",
    taskRealtime: "Real-time scripts",
    success: "Succeeded",
    failure: "Failed",
    running: "Running",
    notRun: "Not run",
    noEngine: "No engine assigned",
    docs: "Documents",
    dataConfig: "Data and configuration",
    scriptsCode: "Scripts and code",
    archivesImages: "Archives and images",
    copied: "Storage path copied",
    copyManually: "Copy manually: ",
    projectRequired: "Select a project first",
    detailLoadFailed: "Could not load resource details",
    resourceList: "Resource files",
    udfFunctions: "UDF functions",
    pickFileType: "Select a file type",
    batchEnable: "Enable selected",
    batchDisable: "Disable selected",
    batchDelete: "Delete selected",
    selectedCount: "{count} selected",
    copyPath: "Copy storage path",
    editResource: "Edit resource",
    deleteResource: "Delete resource",
    emptyResources: "No matching resources",
    invalidFileType: "Enter a valid file type",
    disableHasRefs: "Resources referenced by tasks cannot be disabled. Remove the references first.",
    newResource: "Add resource",
    formHelp: "Manage scripts, dependencies, configuration and other files for data development. After creating a resource, you can copy its current version's storage path from the list.",
    enterName: "Enter a resource name",
    pickResourceType: "Select a resource type",
    jarUsage: "JAR usage",
    taskJar: "Task JAR",
    functionJar: "Function JAR",
    detectedType: "Detected: {type}",
    autoDetect: "The file type is detected after selection. You can also enter it manually.",
    useDetected: "Use detected type",
    projectEngine: "Spark (current project engine)",
    anyEngineHelp: "Any engine can use this resource if its task environment supports it.",
    engineHelp: "This resource belongs to the selected engine and must meet its runtime requirements.",
    upload: "Upload file",
    dropFile: "Click or drop a file here to upload",
    currentVersionTag: "Current version V{version}",
    fileSelected: "Selected",
    replaceFile: "Replace file",
    removeFile: "Remove file",
    changeNote: "Change notes",
    changeNotePlaceholder: "Optional. Saved with the new version when the file changes.",
    pickOwner: "Select an owner",
    contact: "Contact",
    autoContact: "Filled in after selecting the owner",
    description: "Description",
    descriptionPlaceholder: "Describe the purpose, applicable tasks and how to use the resource",
    jarHelp: "Java archive for task dependencies and function packages.",
    fileHelp: "Use for configuration files, scripts, business dictionaries, archives and similar files.",
    resourceTypeHelp: "Select a resource type so the file format can be validated.",
    jarFiles: "Accepts .jar files",
    anyFileFormat: "Accepts any file format and detects the type automatically",
    resourceTypeFirst: "Select a resource type first",
    versionHelp: "Replacing a file with changed content creates a new version and keeps previous versions.",
    uploadLimit: "Each resource contains one file, up to 500 MB.",
    selectRequired: "Select a value",
    fileTypeLength: "Enter a valid file type of up to 20 characters",
    selectFileType: "Select a file type",
    characterUnit: " characters",
    dropFileLead: "Drag a file here or ",
    selectUpload: "click to upload",
    resourceInfo: "Resource information",
    operationCheckFailed: "Could not check which resources can be changed. Refresh and try again.",
    operationResultFailed: "Could not verify the result. Refresh to check the resources.",
    noEligibleDelete: "None of the selected resources can be deleted. Disable them and remove their task references first.",
    jarOnly: "The JAR type only accepts .jar files",
    fileTooLarge: "File size cannot exceed 500 MB",
    fileRequired: "Upload a resource file",
    saved: "Resource saved",
    created: "Resource created with version 1.0.0",
    fileTypeDialog: "Select file type",
    fileTypeInput: "Enter a file type",
    fileTypeSearch: "Search file types",
    fileTypeCategories: "File type categories",
    customType: "Use custom type “{type}”",
    emptyTypes: "No matching file types",
    typeCount: "{count} file types",
    clear: "Clear",
    fileTypePlaceholder: "Automatically detected after file selection. Select or enter a type.",
    versionNo: "Version",
    current: "Current",
    uploading: "Uploading",
    fileName: "File name",
    fileSize: "File size",
    fileSource: "File source",
    local: "Local",
    operator: "Operator",
    versionCreated: "Version created at",
    emptyVersions: "No versions yet",
    taskStatusLabel: "Task status: ",
    taskEnabled: "Task enabled",
    taskDisabled: "Task disabled",
    scheduleStatusLabel: "Schedule status: ",
    scheduleOnline: "Schedule online",
    scheduleOffline: "Schedule offline",
    taskDetail: "Task details",
    referencedResources: "Referenced resources",
    name: "Name",
    referencedVersion: "Referenced version",
    currentResource: "Current resource",
    emptyReferences: "No referenced resources",
    basic: "Basic information",
    versions: "Versions and changes",
    taskInfo: "Task information",
    lastRun: "Last run information",
    runControl: "Run controls",
    strategySchedule: "Strategy and schedule",
    parallel: "Parallel",
    serialWait: "Serial wait",
    serialDiscard: "Serial discard",
    serialPriority: "Serial priority",
    currentVersion: "Current version",
    localUpload: "Local upload",
    ownerContact: "Owner contact",
    taskName: "Task name",
    taskType: "Task type",
    taskStatus: "Task status",
    executionStatus: "Execution status",
    executionPolicy: "Execution strategy",
    executionPlan: "Execution schedule",
    taskDescription: "Task description",
    pickDate: "Select a date",
    emptyMatchingTasks: "No matching tasks",
    emptyTaskRefs: "No references from {type}",
    minutesSeconds: "{minutes}m {seconds}s",
    seconds: "{seconds}s",
    functionName: "Function name",
    engine: "Engine",
    functionType: "Function type",
    resourceId: "Resource ID",
    versionId: "Version ID",
    className: "Implementation class name",
    example: "Usage example",
    remark: "Remarks",
    function: "Function",
    scalar: "Scalar function",
    table: "Table function",
    aggregate: "Aggregate function",
    class: "Implementation class",
    enterRequired: "Enter a value",
    validId: "Enter a valid ID",
    saveSuccess: "Saved",
    deleteSuccess: "Deleted",
    statusLabel: "Status of {name}",
    namedTarget: "resource “{name}”",
    enableQuestion: "Enable {target}?",
    disableQuestion: "Disable {target}?",
    enableResource: "Enable resources",
    disableResource: "Disable resources",
    enabledCount: "Enabled {count} items",
    disabledCount: "Disabled {count} items",
    noEligibleStatus: "None of the selected resources are eligible for this action.",
    batchStatusQuestion: "Apply “{action}” to the {count} eligible records?",
    statusSkipped: "The other {count} records will keep their current status.",
    confirmStatus: "Confirm ({action})",
    statusFailed: "Could not update any selected resources. Refresh the list and try again.",
    statusPartial: "{action} completed. Updated {count} records, failed to update {failed}.",
    confirmDelete: "Confirm deletion",
    singleDeleteQuestion: "Delete resource “{name}” and its version history? This action cannot be undone.",
    batchDeleteQuestion: "Delete the {count} eligible records?",
    deleteRetained: "The {count} ineligible records will be kept. This does not affect the deletion.",
    batchDeleteSuccess: "Successfully deleted {count} records.",
    deletePartial: "Deletion completed. Deleted {count} records, failed to delete {failed}.",
    batchDeleteFailed: "No selected records were deleted. Check the records and try again.",
    deleteFailed: "The resource was not deleted. Check its status and task references, then try again.",
    addFunction: "Add function",
    editFunction: "Edit function",
    deleteFunction: "Delete function",
  },
  common: {
    dataAssetCatName: 'Data Asset Category Name',
    dataAssetCatNamePlaceholder: 'Please enter data asset category name',
    dataDocCatName: 'Data Document Name',
    cleanCatName: 'Clean Rule Category Name',
    cleanCatNamePlaceholder: 'Please enter clean rule category name',
    dataElemCatName: 'Data Element Category Name',
    dataElemCatNamePlaceholder: 'Please enter data element category name',
    documentCatName: 'Standard Category Name',
    modelCatName: 'Logical Model Category Name',
    modelCatNamePlaceholder: 'Please enter logical model category name',
    qualityCatName: 'Data Quality Category Name',
    qualityCatNamePlaceholder: 'Please enter data quality category name',
    tagCatName: 'Tag Management Category Name',
    tagCatNamePlaceholder: 'Please enter tag management category name',
    parentCat: 'Parent Category',
    parentCatRequired: 'Parent category is required',
    categoryName: 'Category Name',
    sortOrder: 'Sort Order',
    upperCat: 'Upper Category',
    ruleName: 'Rule Name',
    ruleNameRequired: 'Rule name is required',
    ruleType: 'Rule Type',
    ruleTypeRequired: 'Rule type is required',
    ruleLevel: 'Rule Level',
    ruleLevelRequired: 'Rule level is required',
    useCase: 'Use Case',
    example: 'Example',
    projectName: 'Project Name',
    projectNamePlaceholder: 'Please enter project name',
    projectNameRequired: 'Project name is required',
    manager: 'Manager',
    managerRequired: 'Manager is required',
    contactWay: 'Contact',
    systemName: 'System Name',
    systemType: 'System Type',
    responsiblePerson: 'Responsible Person',
    contactPerson: 'Contact Person',
    tagName: 'Tag Name',
    tagNameRequired: 'Tag name is required',
    nearSynonyms: 'Near Synonyms',
    synonyms: 'Synonyms',
    themeName: 'Theme Name',
    themeNameRequired: 'Theme name is required',
    icon: 'Icon',
    creator: 'Creator',
    createTime: 'Created Time',
    status: 'Status',
    remark: 'Remark',
    description: 'Description',
    code: 'Code',
    codeRequired: 'Code is required',
    operation: 'Operation',
    query: 'Search',
    reset: 'Reset',
    add: 'Add',
    update: 'Edit',
    delete: 'Delete',
    detail: 'Detail',
    addSuccess: 'Added successfully',
    updateSuccess: 'Updated successfully',
    deleteSuccess: 'Deleted successfully',
    noData: 'No data',
    pleaseEnter: 'Please enter',
    pleaseSelect: 'Please select',
    confirmDelete: 'Confirm Delete',
    deleteTip: 'Are you sure to delete the selected data?',
    disable: 'Disable',
    enable: 'Enable',
    dataDoc: 'Data Document',
    importResult: 'Import Result',
    pleaseEnterName: 'Please enter name',
    pleaseSelectParent: 'Please select parent',
    pleaseSelectManager: 'Please select manager',
    catCode: 'Category Code',
    assetCount: 'Asset Count',
    assetInfo: 'Asset Info',
    detailInfo: 'Detail Info',
    extendAlias: 'Extended Info Alias',
    nearSynonymsTip: 'Separate multiple items with commas',
    synonymsTip: 'Separate multiple items with commas',
    codePlaceholder: 'Please enter code',
    ruleTypePlaceholder: 'Please select rule type',
    useCasePlaceholder: 'Please enter use case',
    examplePlaceholder: 'Please enter example',
    qualityDimPlaceholder: 'Please select quality dimension',
    namePlaceholder: 'Please enter name',
    sortOrderPlaceholder: 'Please enter sort order',
    statusPlaceholder: 'Please enter status',
    catCodePlaceholder: 'Please enter category code',
    assetCountPlaceholder: 'Please enter asset count',
    extendAliasPlaceholder: 'Please enter extended info alias',
    nearSynonymsPlaceholder: 'Please enter near synonyms',
    synonymsPlaceholder: 'Please enter synonyms',
    parentCatPlaceholder: 'Please select parent',
    tagCatPlaceholder: 'Please select tag management category',
    cleanRuleCatPlaceholder: 'Please enter audit rule category',
    ruleNamePlaceholder: 'Please enter rule name',
    tagManagementCategory: 'Tag Management Category',
    assetCountTip: 'Total data assets currently associated with this tag',
    statusTip: 'Enabled status means the tag can be used for tagging data assets; once disabled, it cannot be used, but existing tags are retained.',
    createdByPlaceholder: 'Please enter creator',
    confirmStatusChange: 'Are you sure to "{status}" the tag "{name}"?',
    confirmDeleteTag: 'Are you sure to delete the tag with code "{ids}"?',
    tagCatRequired: 'Tag management category is required',
    addTag: 'Add Tag',
    editTag: 'Edit Tag',
    tagDetail: 'Tag Detail',
    ruleCategoryPlaceholder: 'Please enter audit rule category',
    confirmDeleteCat: 'Are you sure to delete the {titleBase} with code "{id}"?',
    deleteConfirmCount: '{canDeleteCount} can be deleted, {cannotDeleteCount} cannot be deleted. Delete the deletable ones?',
    addTitle: 'Add {title}',
    editTitle: 'Edit {title}',
    detailTitle: '{title} Detail',
    importTitle: '{title} Import',
    confirmStatusChangeGeneric: 'Are you sure to "{status}" "{name}" {type}?',
    statusSuccess: '{status} successful',
    contactWayPlaceholder: 'Please enter contact information'
  },
  assetCat: {
    table: {
      name: 'Data Asset Category Name',
      sortOrder: 'Sort Order'
    },
    validations: {
      nameRequired: 'Data asset category name is required',
      parentIdRequired: 'Parent category is required'
    },
    messages: {
      confirmDelete: 'Are you sure to delete the data asset category with code "{name}"?'
    },
    title: {
      add: 'Add Data Asset Category',
      edit: 'Edit Data Asset Category'
    }
  },
  attDocCat: {
    table: {
      name: 'Document Category Name',
      sortOrder: 'Sort Order'
    },
    title: {
      add: 'Add Data Document Category',
      edit: 'Edit Data Document Category'
    },
    messages: {
      confirmDelete: 'Are you sure to delete the data document with code "{name}"?'
    }
  },
  auditRule: {
    listHint: 'Audit rules detect data quality issues such as missing required values, invalid date formats, and duplicate primary keys.',
    table: {
      code: 'Code',
      name: 'Rule Name',
      type: 'Rule Type',
      qualityDim: 'Quality Dimension',
      useCase: 'Use Case',
      example: 'Example'
    },
    texts: {
      name: 'Rule Name',
      qualityDim: 'Quality Dimension',
      scenario: 'Use Case',
      example: 'Example'
    },
    form:{
      codePlaceholder: 'Please enter code',
      descriptionPlaceholder: 'Please enter description'
    },
    qualityDimRequired: 'Quality dimension is required',
    title: {
      add: 'Add Audit Rule',
      edit: 'Edit Audit Rule',
      detail: 'Audit Rule Detail'
    },
    importTitle: 'Audit Rule Import',
    deleteConfirm: 'Are you sure to delete the audit rule with code "{ids}"?',
    treeRootName: 'Quality Dimension'
  },
  cleanCat: {
    table: {
      name: 'Clean Category Name',
      sortOrder: 'Sort Order'
    },
    texts: {
      name: 'Category Name',
      parentId: 'Parent ID',
      sortOrder: 'Category Sort',
      hierarchyCode: 'Hierarchy Code'
    },
    title: {
      add: 'Add Clean Rule Category',
      edit: 'Edit Clean Rule Category',
      detail: 'Clean Rule Category Detail'
    },
    importTitle: 'Clean Rule Category Import',
    messages: {
      confirmDelete: 'Are you sure to delete the clean rule category with code "{ids}"?'
    }
  },
  cleanRule: {
    listHint: 'Cleaning rules correct and standardize data by filling missing values, unifying date formats, or removing duplicates by primary key.',
    table: {
      code: 'Code',
      name: 'Rule Name',
      type: 'Rule Type',
      useCase: 'Use Case',
      example: 'Example'
    },
    texts: {
      name: 'Rule Name',
      type: 'Rule Type',
      level: 'Rule Level'
    },
    title: {
      add: 'Add Clean Rule',
      edit: 'Edit Clean Rule',
      detail: 'Clean Rule Detail'
    },
    importTitle: 'Clean Rule Import',
    deleteConfirm: 'Are you sure to delete the item with code "{ids}"?',
    cleanRuleCategory: 'Clean Rule Category'
  },
  dataElemCat: {
    table: {
      name: 'Data Element Category Name',
      sortOrder: 'Sort Order'
    },
    title: {
      add: 'Add Data Element Category',
      edit: 'Edit Data Element Category'
    },
    messages: {
      confirmDelete: 'Are you sure to delete the data element category with code "{name}"?'
    }
  },
  documentCat: {
    table: {
      name: 'Standard Info Category Name',
      sortOrder: 'Sort Order'
    },
    title: {
      add: 'Add Standard Info Category',
      edit: 'Edit Standard Info Category'
    },
    messages: {
      confirmDelete: 'Are you sure to delete the standard info category with code "{ids}"?'
    }
  },
  modelCat: {
    table: {
      name: 'Model Category Name',
      sortOrder: 'Sort Order'
    },
    title: {
      add: 'Add Logical Model Category',
      edit: 'Edit Logical Model Category'
    },
    messages: {
      confirmDelete: 'Are you sure to delete the logical model category with code "{name}"?'
    }
  },
  project: {
    table: {
      name: 'Project Name',
      manager: 'Project Manager'
    },
    texts: {
      name: 'Project Name',
      description: 'Project Description',
      manager: 'Manager',
      contact: 'Contact'
    },
    title: {
      add: 'Add Project',
      edit: 'Edit Project',
      detail: 'Project Detail'
    },
    importTitle: 'Project Import',
    message: {
      confirmDelete: 'Are you sure to delete the project with code "{ids}"?'
    }
  },
  qualityCat: {
    table: {
      name: 'Quality Category Name',
      sortOrder: 'Sort Order'
    },
    title: {
      add: 'Add Data Quality Category',
      edit: 'Edit Data Quality Category'
    },
    messages: {
      confirmDelete: 'Are you sure to delete the data quality category with code "{name}"?'
    }
  },
  tag: {
    table: {
      name: 'Tag Name',
      catName: 'Category Name',
      nearSynonyms: 'Near Synonym Tags',
      synonyms: 'Synonym Tags'
    },
    detail: {
      catName: 'Category Name',
      nearSynonyms: 'Near Synonym Tags',
      synonyms: 'Synonym Tags'
    },
    title: {
      add: 'Add Tag Management',
      edit: 'Edit Tag Management',
      detail: 'Tag Management Detail'
    },
    message: {
      deleteConfirm: 'Are you sure to delete the item with "{ids}"?',
      batchDeleteConfirm: 'Are you sure to batch delete selected items?'
    }
  },
  tagCat: {
    table: {
      name: 'Tag Management Category Name'
    }
  },
  theme: {
    table: {
      name: 'Theme Name',
      icon: 'Icon',
      sortOrder: 'Sort Order'
    },
    texts: {
      name: 'Theme Name',
      icon: 'Icon',
      sortOrder: 'Sort Order'
    },
    title: {
      add: 'Add Theme',
      edit: 'Edit Theme',
      detail: 'Theme Detail'
    },
    importTitle: 'Theme Import',
    deleteConfirm: 'Are you sure to delete the theme with code "{ids}"?',
    themeWord: 'Theme'
  },
  sourceSystem: {
    table: {
      name: 'System Name',
      type: 'System Type',
      responsiblePerson: 'Responsible Person',
      contactPerson: 'Contact Person',
      sortOrder: 'Sort Order'
    },
    form: {
      name: 'System Name',
      type: 'System Type',
      responsiblePerson: 'Responsible Person',
      contactPerson: 'Contact Person',
      sortOrder: 'Sort Order',
      namePlaceholder: 'Please enter system name',
      typePlaceholder: 'Please select system type',
      responsiblePersonPlaceholder: 'Please select responsible person',
      contactPersonPlaceholder: 'Please select contact person',
      enable: 'Enable',
      disable: 'Disable'
    },
    title: {
      add: 'Add Source System',
      edit: 'Edit Source System',
      detail: 'Source System Detail'
    },
    message: {
      nameRequired: 'System name is required',
      typeRequired: 'System type is required',
      confirmStatus: 'Are you sure to "{status}" "{name}" source system?',
      statusSuccess: '{status}" successful',
      deleteConfirm: '{deletable} records can be deleted and {undeletable} cannot be deleted. Delete the eligible records?'
    },
    textareaLimit: '500 characters'
  }
}
