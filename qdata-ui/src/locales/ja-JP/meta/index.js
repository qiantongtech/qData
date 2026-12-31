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
    released: {
        structured: {
            column: {
                impactAnalysis: '影響分析',
                versionManagement: 'バージョンと変更',
                dbName: '所属DB名',
                tableName: '所属テーブル名',
                columnName: 'カラム名',
                columnComment: 'カラムコメント',
                businessDomain: 'ビジネスドメイン',
                dataStandard: 'データ標準',
                dataQuality: 'データ品質',
                columnLength: 'カラム長',
                columnPrecision: 'カラム精度',
                columnScale: 'カラムスケール',
                defaultValue: 'デフォルト値',
                pkFlag: '主キーか',
                fkFlag: '外部キーか',
                nullableFlag: 'NULL許可'
            },
            database: {
                tableList: 'テーブルリスト',
                versionManagement: 'バージョンと変更',
                dbName: 'DB名',
                dbType: 'データベースタイプ',
                tableCount: 'テーブル数',
                version: 'バージョン'
            },
            table: {
                tableInfo: 'テーブル情報',
                columnList: 'カラムリスト',
                versionManagement: 'バージョンと変更',
                tableName: 'テーブル名',
                tableComment: 'テーブルコメント',
                sourceSystem: 'ソースシステム',
                dbName: '所属DB名',
                version: 'バージョン'
            }
        }
    },
    unreleased: {
        structured: {
            table: {
                detail: {
                    baseInfo: '基本情報',
                    columnList: 'カラムリスト',
                    versionManagement: 'バージョンと変更',
                    sourceSystem: 'ソースシステム',
                    dbType: 'データベースタイプ',
                    version: 'バージョン',
                    dbName: '所属DB名',
                    tableComment: 'テーブルコメント',
                    basicInfo: '基本情報',
                    techInfo: '技術情報',
                    businessInfo: 'ビジネス情報',
                    belongingLayer: '所属階層',
                    belongingSystem: '所属システム',
                    datasourceName: 'データソース名',
                    ip: 'IP',
                    port: 'ポート番号',
                    username: 'アカウント',
                    storageType: 'ストレージタイプ',
                    storageSize: 'ストレージサイズ',
                    techLeader: '技術責任者',
                    techLeaderPhone: '技術責任者電話',
                    isMasterTable: '主テーブルか',
                    masterFlag: '主テーブルか',
                    tempFlag: '一時テーブルか',
                    businessLeader: 'ビジネス責任者',
                    businessLeaderPhone: 'ビジネス責任者電話',
                    columnName: 'カラム名',
                    columnComment: 'カラムコメント',
                    dataElem: '標準データ要素',
                    columnType: 'カラムタイプ',
                    columnLength: 'カラム長',
                    columnPrecision: 'カラム精度',
                    columnPrecisionPlaceholder: 'カラム精度を入力してください',
                    columnScale: 'カラム小数位',
                    columnScalePlaceholder: 'カラム小数位を入力してください',
                    businessDefinition: 'ビジネス定義',
                    businessDefinitionPlaceholder: 'ビジネス定義を入力してください',
                    measuringUnit: '計測単位',
                    measuringUnitPlaceholder: '計測単位を入力してください',
                    nullableFlag: '必須か',
                    defaultValue: 'デフォルト値',
                    defaultValuePlaceholder: 'デフォルト値を入力してください',
                    pkFlag: '主キーか',
                    fkFlag: '外部キーか',
                    updateMsg: '変更説明',
                    columnScaleColumn: '小数桁数',
                    fieldDetailTitle: '列メタデータ詳細',
                    editFieldTitle: '列メタデータを編集',
                    fieldUpdateSuccess: '列メタデータを更新しました。',
                    fieldListTip: '列名、コメント、型、長さ、精度、キー制約などの列メタデータを表示します。',
                    fieldsLocked: '公開済みメタデータの列情報とステータスは変更できません。',
                    linkCodeTable: 'コードテーブルを関連付ける',
                    selectCodeTable: 'コードテーブルを選択',
                    codeTable: 'コードテーブル',
                    linkDataElem: 'データ要素を関連付ける',
                    selectDataElem: 'データ要素を選択',
                    dataElement: 'データ要素',
                    viewDataElem: '標準データ要素表示',
                    viewSensitiveLevel: 'セキュリティレベル表示',
                    sensitiveLevelDetail: 'セキュリティレベル詳細',
                    levelName: 'レベル名',
                    replaceRule: '置換ルール',
                    startCharLoc: '開始文字位置',
                    endCharLoc: '終了文字位置',
                    replaceContent: '置換内容',
                    restore: '復元',
                    compareVersion: 'バージョン比較',
                    cancelFinal: '確定解除',
                    cancelFinalConfirm: 'このバージョンの確定を解除しますか？',
                    setFinal: '確定',
                    setFinalConfirm: 'このバージョンを確定しますか？',
                    changeDetail: '変更内容',
                    operatorName: '操作担当者',
                    changeLog: {
                        initial: '初回収集',
                        added: 'カラムを {first} 件追加：{second}',
                        deleted: 'カラムを {first} 件削除：{second}',
                        updated: 'カラムを {first} 件更新：{second}',
                        comment: 'テーブルコメント変更：{first} → {second}',
                        indexes: 'テーブルインデックス変更：{first} → {second}',
                        storage: 'テーブルのストレージサイズ変更：{first} → {second}',
                    },
                    versionTime: 'バージョン作成日時',
                    actions: '操作',
                    baseVersion: '基準バージョン',
                    targetVersion: '比較バージョン',
                    selectVersion: 'バージョンを選択',
                    fieldCount: 'カラム数',
                    allFields: '全カラム',
                    filterFields: 'カラムを検索',
                    versionOrderWarning: '基準バージョンを比較バージョンより新しくすることはできません。選び直してください。',
                    red: '赤色',
                    green: '緑色',
                    yellow: '黄色',
                    deletedField: 'は削除、',
                    addedField: 'は追加、',
                    modifiedField: 'は変更',
                    flagYes: 'はい',
                    flagNo: 'いいえ',
                    versionDetail: 'バージョン詳細',
                    updateType: '変更タイプ',
                    activeVersion: '現在バージョン',
                    createdBy: '作成者',
                    createdTime: '作成日時',
                    createByPlaceholder: '作成者を入力してください',
                    createTimePlaceholder: '作成日時を入力してください',
                    rollback: 'ロールバック',
                },
                handle: {
                    selectDbName: '所属DB名を選択してください',
                    autoGetSourceSystem: 'ソースシステム自動取得',
                    inputTableName: 'テーブル名を入力してください',
                    inputTableComment: 'テーブルコメントを入力してください',
                    selectBelongingLayer: '所属階層を選択してください',
                    inputBelongingSystem: '所属システムを入力してください',
                    datasourceName: 'データ接続名',
                    selectDatasourceName: 'データ接続名を選択してください',
                    inputDbType: 'データベースタイプを入力してください',
                    inputIp: 'IPを入力してください',
                    inputPort: 'ポート番号を入力してください',
                    inputUsername: 'アカウントを入力してください',
                    inputStorageType: 'ストレージタイプを入力してください',
                    selectTechLeader: '技術責任者を選択してください',
                    inputTechLeaderPhone: '技術責任者電話を入力してください',
                    businessLeader: 'ビジネス責任者',
                    selectBusinessLeader: 'ビジネス責任者を選択してください',
                    businessLeaderPhone: 'ビジネス責任者電話',
                    inputBusinessLeaderPhone: 'ビジネス責任者電話を入力してください',
                    isTempTable: '一時テーブルか',
                    saveDraft: '一時保存',
                    backToList: 'リストに戻る',
                    confirmAndExit: '確認して終了',
                    tableMetadataSuccess: 'テーブルメタデータ成功！',
                    draftSuccess: 'テーブルメタデータ一時保存成功！',
                    sourceSystemRequired: 'ソースシステムは必須です',
                    inputUpdateMsg: '変更説明を入力してください'
                },
                list: {
                    confirmBatchDelete: '{canDelete}件削除可能、{cannotDelete}件削除不可。削除可能な部分を削除しますか？',
                    confirmDelete: '番号{id}のデータ項目を削除してもよろしいですか？',
                    confirmStatusChange: '番号{id}のテーブルメタデータを{action}してもよろしいですか？',
                    statusChangeSuccess: '番号{id}のテーブルメタデータ{action}成功!',
                    publish: '公開',
                    unpublish: '公開取消'
                }
            }
        }
    }
}
