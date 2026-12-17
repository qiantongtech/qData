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
  common: {
    dataAssetCatName: 'データ資産カテゴリ名',
    dataAssetCatNamePlaceholder: 'データ資産カテゴリ名を入力してください',
    dataDocCatName: 'データドキュメント名',
    cleanCatName: 'クレンジングルールカテゴリ名',
    cleanCatNamePlaceholder: 'クレンジングルールカテゴリ名を入力してください',
    dataElemCatName: 'データ要素カテゴリ名',
    dataElemCatNamePlaceholder: 'データ要素カテゴリ名を入力してください',
    documentCatName: '標準カテゴリ名',
    modelCatName: '論理モデルカテゴリ名',
    modelCatNamePlaceholder: '論理モデルカテゴリ名を入力してください',
    qualityCatName: 'データ品質カテゴリ名',
    qualityCatNamePlaceholder: 'データ品質カテゴリ名を入力してください',
    tagCatName: 'タグ管理カテゴリ名',
    tagCatNamePlaceholder: 'タグ管理カテゴリ名を入力してください',
    parentCat: '上位カテゴリ',
    parentCatRequired: '上位カテゴリは必須です',
    categoryName: 'カテゴリ名',
    sortOrder: '並び順',
    upperCat: '上位カテゴリ',
    ruleName: 'ルール名',
    ruleNameRequired: 'ルール名は必須です',
    ruleType: 'ルールタイプ',
    ruleTypeRequired: 'ルールタイプは必須です',
    ruleLevel: 'ルールレベル',
    ruleLevelRequired: 'ルールレベルは必須です',
    useCase: 'ユースケース',
    example: '例',
    projectName: 'プロジェクト名',
    projectNamePlaceholder: 'プロジェクト名を入力してください',
    projectNameRequired: 'プロジェクト名は必須です',
    manager: '担当者',
    managerRequired: '担当者は必須です',
    contactWay: '連絡先',
    systemName: 'システム名',
    systemType: 'システムタイプ',
    responsiblePerson: '責任者',
    contactPerson: '連絡窓口',
    tagName: 'タグ名',
    tagNameRequired: 'タグ名は必須です',
    nearSynonyms: '類義語',
    synonyms: '同義語',
    themeName: 'テーマ名',
    themeNameRequired: 'テーマ名は必須です',
    icon: 'アイコン',
    creator: '作成者',
    createTime: '作成日時',
    status: 'ステータス',
    remark: '備考',
    description: '説明',
    code: '番号',
    codeRequired: '番号は必須です',
    operation: '操作',
    query: '検索',
    reset: 'リセット',
    add: '新規追加',
    update: '編集',
    delete: '削除',
    detail: '詳細',
    addSuccess: '追加成功',
    updateSuccess: '更新成功',
    deleteSuccess: '削除成功',
    noData: 'データなし',
    pleaseEnter: '入力してください',
    pleaseSelect: '選択してください',
    confirmDelete: '削除確認',
    deleteTip: '選択したデータを削除してもよろしいですか？',
    disable: '無効',
    enable: '有効',
    dataDoc: 'データドキュメント',
    importResult: 'インポート結果',
    pleaseEnterName: '名前を入力してください',
    pleaseSelectParent: '上位を選択してください',
    pleaseSelectManager: '担当者を選択してください',
    catCode: 'カテゴリコード',
    assetCount: '資産数',
    assetInfo: '資産情報',
    detailInfo: '詳細情報',
    extendAlias: '拡張情報エイリアス',
    nearSynonymsTip: '複数の場合はカンマで区切ってください',
    synonymsTip: '複数の場合はカンマで区切ってください',
    codePlaceholder: '番号を入力してください',
    ruleTypePlaceholder: 'ルールタイプを選択してください',
    useCasePlaceholder: 'ユースケースを入力してください',
    examplePlaceholder: '例を入力してください',
    qualityDimPlaceholder: '品質ディメンションを選択してください',
    namePlaceholder: '名前を入力してください',
    sortOrderPlaceholder: '並び順を入力してください',
    statusPlaceholder: 'ステータスを入力してください',
    catCodePlaceholder: 'カテゴリコードを入力してください',
    assetCountPlaceholder: '資産数を入力してください',
    extendAliasPlaceholder: '拡張情報エイリアスを入力してください',
    nearSynonymsPlaceholder: '類義語を入力してください',
    synonymsPlaceholder: '同義語を入力してください',
    parentCatPlaceholder: '上位を選択してください',
    tagCatPlaceholder: 'タグ管理カテゴリを選択してください',
    cleanRuleCatPlaceholder: '監査ルールカテゴリを入力してください',
    ruleNamePlaceholder: 'ルール名を入力してください',
    tagManagementCategory: 'タグ管理カテゴリ',
    assetCountTip: '現在このタグに関連付けられているデータ資産の総数',
    statusTip: '有効状態はタグがデータ資産のタグ付けに使用できることを示します。無効にすると使用できなくなりますが、既存のタグは保持されます。',
    createdByPlaceholder: '作成者を入力してください',
    confirmStatusChange: 'タグ「{name}」を「{status}」にしてもよろしいですか？',
    confirmDeleteTag: '番号「{ids}」のタグを削除してもよろしいですか？',
    tagCatRequired: 'タグ管理カテゴリは必須です',
    addTag: 'タグ追加',
    editTag: 'タグ編集',
    tagDetail: 'タグ詳細',
    ruleCategoryPlaceholder: '監査ルールカテゴリを入力してください',
    confirmDeleteCat: '{titleBase}番号「{id}」を削除してもよろしいですか？',
    deleteConfirmCount: '{canDeleteCount}件削除可能、{cannotDeleteCount}件削除不可。削除可能なものを削除しますか？',
    addTitle: '{title}追加',
    editTitle: '{title}編集',
    detailTitle: '{title}詳細',
    importTitle: '{title}インポート',
    confirmStatusChangeGeneric: '「{name}」{type}を「{status}」にしてもよろしいですか？',
    statusSuccess: '{status}成功',
    contactWayPlaceholder: '連絡先を入力してください'
  },
  assetCat: {
    table: {
      name: 'データ資産カテゴリ名',
      sortOrder: '並び順'
    },
    validations: {
      nameRequired: 'データ資産カテゴリ名は必須です',
      parentIdRequired: '上位カテゴリは必須です'
    },
    messages: {
      confirmDelete: 'データ資産カテゴリ番号「{name}」を削除してもよろしいですか？'
    },
    title: {
      add: 'データ資産カテゴリ追加',
      edit: 'データ資産カテゴリ編集'
    }
  },
  attDocCat: {
    table: {
      name: 'ドキュメントカテゴリ名',
      sortOrder: '並び順'
    },
    title: {
      add: 'データドキュメントカテゴリ追加',
      edit: 'データドキュメントカテゴリ編集'
    },
    messages: {
      confirmDelete: 'データドキュメント番号「{name}」を削除してもよろしいですか？'
    }
  },
  auditRule: {
    listHint: '監査ルールは、必須項目の欠落、日付形式の誤り、主キーの重複など、データ品質の問題を検出します。',
    table: {
      code: '番号',
      name: 'ルール名',
      type: 'ルールタイプ',
      qualityDim: '品質ディメンション',
      useCase: 'ユースケース',
      example: '例'
    },
    texts: {
      name: 'ルール名',
      qualityDim: '品質ディメンション',
      scenario: 'ユースケース',
      example: '例'
    },
    form:{
      codePlaceholder: '番号を入力してください',
      descriptionPlaceholder: '説明を入力してください'
    },
    qualityDimRequired: '品質ディメンションは必須です',
    title: {
      add: '監査ルール追加',
      edit: '監査ルール編集',
      detail: '監査ルール詳細'
    },
    importTitle: '監査ルールインポート',
    deleteConfirm: '監査ルール番号「{ids}」を削除してもよろしいですか？',
    treeRootName: '品質ディメンション'
  },
  cleanCat: {
    table: {
      name: 'クレンジングカテゴリ名',
      sortOrder: '並び順'
    },
    texts: {
      name: 'カテゴリ名',
      parentId: '関連上位ID',
      sortOrder: 'カテゴリ並び順',
      hierarchyCode: '階層コード'
    },
    title: {
      add: 'クレンジングルールカテゴリ追加',
      edit: 'クレンジングルールカテゴリ編集',
      detail: 'クレンジングルールカテゴリ詳細'
    },
    importTitle: 'クレンジングルールカテゴリインポート',
    messages: {
      confirmDelete: 'クレンジングルールカテゴリ番号「{ids}」を削除してもよろしいですか？'
    }
  },
  cleanRule: {
    listHint: 'クレンジングルールは、欠損値の補完、日付形式の統一、主キーに基づく重複の排除などにより、データを修正・標準化します。',
    table: {
      code: '番号',
      name: 'ルール名',
      type: 'ルールタイプ',
      useCase: 'ユースケース',
      example: '例'
    },
    texts: {
      name: 'ルール名',
      type: 'ルールタイプ',
      level: 'ルールレベル'
    },
    title: {
      add: 'クレンジングルール追加',
      edit: 'クレンジングルール編集',
      detail: 'クレンジングルール詳細'
    },
    importTitle: 'クレンジングルールインポート',
    deleteConfirm: '番号「{ids}」を削除してもよろしいですか？',
    cleanRuleCategory: 'クレンジングルールカテゴリ'
  },
  dataElemCat: {
    table: {
      name: 'データ要素カテゴリ名',
      sortOrder: '並び順'
    },
    title: {
      add: 'データ要素カテゴリ追加',
      edit: 'データ要素カテゴリ編集'
    },
    messages: {
      confirmDelete: 'データ要素カテゴリ番号「{name}」を削除してもよろしいですか？'
    }
  },
  documentCat: {
    table: {
      name: '標準情報カテゴリ名',
      sortOrder: '並び順'
    },
    title: {
      add: '標準情報カテゴリ追加',
      edit: '標準情報カテゴリ編集'
    },
    messages: {
      confirmDelete: '標準情報カテゴリ番号「{ids}」を削除してもよろしいですか？'
    }
  },
  modelCat: {
    table: {
      name: 'モデルカテゴリ名',
      sortOrder: '並び順'
    },
    title: {
      add: '論理モデルカテゴリ追加',
      edit: '論理モデルカテゴリ編集'
    },
    messages: {
      confirmDelete: '論理モデルカテゴリ番号「{name}」を削除してもよろしいですか？'
    }
  },
  project: {
    table: {
      name: 'プロジェクト名',
      manager: 'プロジェクト担当者'
    },
    texts: {
      name: 'プロジェクト名',
      description: 'プロジェクト説明',
      manager: '担当者',
      contact: '連絡先'
    },
    title: {
      add: 'プロジェクト追加',
      edit: 'プロジェクト編集',
      detail: 'プロジェクト詳細'
    },
    importTitle: 'プロジェクトインポート',
    message: {
      confirmDelete: 'プロジェクト番号「{ids}」を削除してもよろしいですか？'
    }
  },
  qualityCat: {
    table: {
      name: '品質カテゴリ名',
      sortOrder: '並び順'
    },
    title: {
      add: 'データ品質カテゴリ追加',
      edit: 'データ品質カテゴリ編集'
    },
    messages: {
      confirmDelete: 'データ品質カテゴリ番号「{name}」を削除してもよろしいですか？'
    }
  },
  tag: {
    table: {
      name: 'タグ名',
      catName: 'カテゴリ名',
      nearSynonyms: '類義タグ',
      synonyms: '同義タグ'
    },
    detail: {
      catName: 'カテゴリ名',
      nearSynonyms: '類義タグ',
      synonyms: '同義タグ'
    },
    title: {
      add: 'タグ管理追加',
      edit: 'タグ管理編集',
      detail: 'タグ管理詳細'
    },
    message: {
      deleteConfirm: '「{ids}」を削除してもよろしいですか？',
      batchDeleteConfirm: '選択したデータをバッチ削除してもよろしいですか？'
    }
  },
  tagCat: {
    table: {
      name: 'タグ管理カテゴリ名'
    }
  },
  theme: {
    table: {
      name: 'テーマ名',
      icon: 'アイコン',
      sortOrder: '並び順'
    },
    texts: {
      name: 'テーマ名',
      icon: 'アイコン',
      sortOrder: '並び順'
    },
    title: {
      add: 'テーマ追加',
      edit: 'テーマ編集',
      detail: 'テーマ詳細'
    },
    importTitle: 'テーマインポート',
    deleteConfirm: 'テーマ番号「{ids}」を削除してもよろしいですか？',
    themeWord: 'テーマ'
  },
  sourceSystem: {
    table: {
      name: 'システム名',
      type: 'システムタイプ',
      responsiblePerson: '責任者',
      contactPerson: '連絡窓口',
      sortOrder: '並び順'
    },
    form: {
      name: 'システム名',
      type: 'システムタイプ',
      responsiblePerson: '責任者',
      contactPerson: '連絡窓口',
      sortOrder: '並び順',
      namePlaceholder: 'システム名を入力してください',
      typePlaceholder: 'システムタイプを選択してください',
      responsiblePersonPlaceholder: '責任者を選択してください',
      contactPersonPlaceholder: '連絡窓口を選択してください',
      enable: '有効',
      disable: '無効'
    },
    title: {
      add: 'ソースシステム追加',
      edit: 'ソースシステム編集',
      detail: 'ソースシステム詳細'
    },
    message: {
      nameRequired: 'システム名は必須です',
      typeRequired: 'システムタイプは必須です',
      confirmStatus: '「{name}」ソースシステムを「{status}」にしてもよろしいですか？',
      statusSuccess: '{status}」成功',
      deleteConfirm: '削除可能：{deletable}件、削除不可：{undeletable}件。削除可能なデータを削除しますか？'
    },
    textareaLimit: '500文字'
  }
}
