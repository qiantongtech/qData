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

// データモデルモジュール翻訳
export default {
  businessCategory: {
    // ビジネスカテゴリ
    name: 'ビジネスカテゴリ名',
    namePlaceholder: 'ビジネスカテゴリ名を入力してください',
    nameRequired: 'ビジネスカテゴリ名は必須です',
    engName: '英語略称',
    engNamePlaceholder: '英語略称を入力してください',
    engNameRequired: '英語略称は必須です',
    engNamePattern: '英字とアンダースコアのみ使用可能です',
    parentId: '上位ビジネスカテゴリ',
    parentIdPlaceholder: '上位ビジネスカテゴリを選択してください',
    ownerId: '責任者',
    ownerIdPlaceholder: '責任者を選択してください',
    dataDomain: '関連データドメイン',
    dataDomainPlaceholder: 'データドメインを選択してください',
    description: '説明',
    descriptionPlaceholder: '説明を入力してください',
    remark: '備考',
    remarkPlaceholder: '備考を入力してください',
    addTitle: 'ビジネスカテゴリ新規追加',
    editTitle: 'ビジネスカテゴリ編集',
    detailTitle: 'ビジネスカテゴリ詳細',
    confirmDelete: 'ビジネスカテゴリ「{name}」を削除してもよろしいですか？',
    confirmStatusChange: 'ビジネスカテゴリ「{name}」を「{text}」にしてもよろしいですか？',
    enableText: '有効',
    disableText: '無効',
    ownerPhone: '責任者電話番号',
    parentCategory: '上位カテゴリ',
    parentPlaceholder: '上位を選択してください',
    dataDomainIds: '関連データドメイン',
    dataDomainIdsPlaceholder: '関連データドメインを選択してください',
    ownerPhonePlaceholder: '責任者電話番号を入力してください',
    categoryEmpty: '上位カテゴリは必須です',
    dataDomainRequired: '関連データドメインを選択してください',
    englishAbbr: '英語略称',
    upperCategory: '上位ビジネスカテゴリ',
    relatedDataDomain: '関連データドメイン',
    detailInfo: '詳細情報'
  },
  dataDomain: {
    // データドメイン
    name: 'データドメイン名',
    namePlaceholder: 'データドメイン名を入力してください',
    nameRequired: 'データドメイン名は必須です',
    engName: '英語略称',
    engNamePlaceholder: '英語略称を入力してください',
    engNameRequired: '英語略称は必須です',
    engNamePattern: '英字とアンダースコアのみ使用可能です',
    parentId: '上位データドメイン',
    parentIdPlaceholder: '上位データドメインを選択してください',
    ownerId: '責任者',
    ownerIdPlaceholder: '責任者を選択してください',
    ownerPhone: '責任者電話番号',
    ownerPhonePlaceholder: '責任者電話番号を入力してください',
    businessCategoryId: '所属ビジネスカテゴリ',
    businessCategoryIdPlaceholder: '所属ビジネスカテゴリを選択してください',
    description: '説明',
    descriptionPlaceholder: '説明を入力してください',
    remark: '備考',
    remarkPlaceholder: '備考を入力してください',
    addTitle: 'データドメイン新規追加',
    editTitle: 'データドメイン編集',
    detailTitle: 'データドメイン詳細',
    confirmDelete: 'データドメイン番号「{id}」を削除してもよろしいですか？',
    confirmStatusChange: 'データドメイン「{name}」を「{text}」にしてもよろしいですか？',
    enableText: '有効',
    disableText: '無効',
    importTitle: 'データドメインインポート',
    importResult: 'インポート結果',
    ownerRequired: '責任者は必須です',
    englishOnly: '英字のみ入力可能です',
    dataDomain: 'データドメイン',
    updateExistingData: '既存のデータドメインデータを更新しますか',
    confirmDeleteByName: 'データドメイン「{name}」を削除してもよろしいですか？',
  },
  dataLayer: {
    // データウェアハウス階層
    name: 'データ階層名',
    namePlaceholder: 'データ階層名を入力してください',
    nameRequired: 'データ階層名は必須です',
    engName: '英語略称',
    engNamePlaceholder: '英語略称を入力してください',
    engNameRequired: '英語略称は必須です',
    engNamePattern: '英字とアンダースコアのみ使用可能です',
    parentId: '上位データ階層',
    parentIdPlaceholder: '上位データ階層を選択してください',
    description: '説明',
    descriptionPlaceholder: '説明を入力してください',
    remark: '備考',
    remarkPlaceholder: '備考を入力してください',
    addTitle: 'データ階層新規追加',
    editTitle: 'データ階層編集',
    detailTitle: 'データ階層詳細',
    confirmDelete: 'データ階層番号「{id}」を削除してもよろしいですか？',
    confirmStatusChange: 'データ階層「{name}」を「{text}」にしてもよろしいですか？',
    enableText: '有効',
    disableText: '無効',
    layerInfo: '階層情報',
    title: 'データウェアハウス階層',
    prefixName: 'テーブルプレフィックス',
    prefixNamePlaceholder: 'テーブルプレフィックスを入力してください',
    prefixNameRequired: 'テーブルプレフィックスは必須です',
    businessEngName: 'ビジネス英語略称',
    businessEngNamePlaceholder: 'ビジネス英語略称を入力してください',
    businessEngNameRequired: 'ビジネス英語略称は必須です',
    ownerUserId: '責任者',
    ownerUserIdPlaceholder: '責任者を選択してください',
    ownerUserIdRequired: '責任者は必須です',
    ownerUserPhoneNumber: '責任者電話番号',
    ownerUserPhoneNumberPlaceholder: '責任者電話番号を入力してください',
    specificationDetail: '仕様詳細',
    addSpecification: '仕様追加',
    editSpecification: '仕様編集',
    confirmDeleteSpecification: '仕様番号「{id}」を削除してもよろしいですか？',
    confirmStatusChangeSpecification: '仕様「{id}」を「{text}」にしてもよろしいですか？',
    pleaseSelectLayer: 'まず左側のデータ階層を選択してください',
    operationDataLayer: '操作データ層',
    englishOnly: '英字のみ入力可能です',
    businessDefinition: 'ビジネス定義',
    namingStandard: '命名コア標準',
    tablePrefixFixed: 'テーブル名プレフィックスは固定：'
  },
  themeDomain: {
    // テーマドメイン
    name: 'テーマドメイン名',
    namePlaceholder: 'テーマドメイン名を入力してください',
    nameRequired: 'テーマドメイン名は必須です',
    engName: '英語略称',
    engNamePlaceholder: '英語略称を入力してください',
    engNameRequired: '英語略称は必須です',
    engNamePattern: '英字とアンダースコアのみ使用可能です',
    parentId: '上位テーマドメイン',
    parentIdPlaceholder: '上位テーマドメインを選択してください',
    parentIdRequired: '上位テーマドメインは必須です',
    ownerId: '責任者',
    ownerIdPlaceholder: '責任者を選択してください',
    ownerRequired: '責任者は必須です',
    ownerPhone: '責任者電話番号',
    ownerPhonePlaceholder: '責任者電話番号を入力してください',
    dataLayerId: 'データ階層',
    dataLayerIdPlaceholder: 'データ階層を選択してください',
    dataLayerIdRequired: 'データ階層は必須です',
    description: '説明',
    descriptionPlaceholder: '説明を入力してください',
    remark: '備考',
    remarkPlaceholder: '備考を入力してください',
    addTitle: 'テーマドメイン新規追加',
    editTitle: 'テーマドメイン編集',
    detailTitle: 'テーマドメイン詳細',
    confirmDelete: 'テーマドメイン「{name}」を削除してもよろしいですか？',
    confirmStatusChange: 'テーマドメイン「{name}」を「{text}」にしてもよろしいですか？',
    enableText: '有効',
    disableText: '無効',
    englishOnly: '英字のみ入力可能です'
  },
  common: {
    query: '検索',
    reset: 'リセット',
    add: '新規追加',
    edit: '編集',
    delete: '削除',
    details: '詳細',
    confirm: '確認',
    cancel: 'キャンセル',
    enable: '有効',
    disable: '無効'
  },
  dm: {
    tag:'数据分类',
    subTable: '${subTable.functionName}',
    title: {
      add: '数据分类追加',
      edit: '数据分类編集',
      detail: '数据分类詳細',
      import: '数据分类インポート'
    },
    placeholder: {
      catId: '类目idを入力してください',
      catCode: '类目编码を入力してください',
      name: '分类名称を入力してください',
      shortName: '分类名称缩写名を入力してください',
      dataLevelId: '数据分级を入力してください',
      priority: '任务优先级を入力してください',
      description: '描述を入力してください',
      validFlag: '是否有效を入力してください',
      createTime: '创建时间を選択してください',
      remark: '备注を入力してください',
    },
    column: {
      id: 'ID',
      catId: '类目id',
      catCode: '类目编码',
      name: '分类名称',
      shortName: '分类名称缩写名',
      dataLevelId: '数据分级',
      priority: '任务优先级',
      description: '描述',
      validFlag: '是否有效',
      delFlag: '删除标志',
      createBy: '创建人',
      creatorId: '创建人id',
      createTime: '创建时间',
      updateBy: '更新人',
      updaterId: '更新人id',
      updateTime: '更新时间',
      remark: '备注',
    },
    validations: {
    },
    message: {
      confirmDelete: '番号_idsを削除しますか？',
      selectRecord: '最初に削除する${subTable.functionName}データを選択してください'
    }
  }

}
