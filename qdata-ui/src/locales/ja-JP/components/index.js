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
  catEditDialog: {
    parentIdLabel: '親カテゴリ',
    parentIdPlaceholder: '親を選択してください',
    enable: '有効',
    disable: '無効',
    sortOrder: '並び順',
    charLimit: '500文字',
    nameLabel: 'カテゴリ名',
    namePlaceholder: '{nameLabel}を入力してください',
    parentIdRequired: '親カテゴリは空にできません',
    codeRequired: 'コードは空にできません',
    nameRequired: '{nameLabel}は空にできません',
    addTitle: '{nameLabel}を追加',
    modifyTitle: '{nameLabel}を編集',
    editTitle: '編集'
  },
  catPage: {
    nameLabel: 'カテゴリ名',
    titleBase: 'カテゴリ',
    sortOrder: '並び順',
    parentCat: '親カテゴリ',
    enable: '有効',
    disable: '無効',
    confirmEnableDisable: '"{name}"{titleBase}を"{text}"しますか？',
    operationSuccess: '{text}成功',
    addTitle: '{titleBase}を追加',
    modifyTitle: '{titleBase}を変更',
    deleteConfirm: 'ID"{id}"の{titleBase}データ項目を削除してもよろしいですか？',
    batchDeleteConfirm: '削除可能{canDeleteCount}個、削除不可{cannotDeleteCount}個です。削除可能部分を削除しますか？',
    executeSuccess: '実行成功',
    batchDeleteAllConfirm: '削除可能{count}個、削除不可0個です。削除可能部分を削除しますか？'
  },
  crontab: {
    second: '秒',
    minute: '分',
    hour: '時',
    day: '日',
    month: '月',
    week: '週',
    year: '年',
    timeExpression: '時間式',
    cronExpression: 'Cron式',
    secondLevelError: '秒単位のスケジュールは設定できません！'
  },
  crontabSecond: {
    wildcard: '秒、許可されるワイルドカード[, - * /]',
    cycleFrom: '周期開始',
    cycleTo: '-',
    seconds: '秒',
    startFrom: 'から',
    executeEvery: '秒から、',
    executeOnce: '秒ごとに実行',
    specify: '指定'
  },
  deleteConfirmDialog: {
    itemVerificationText: "{name} ID {id} の項目",
    delete: '削除',
    warning: '警告:',
    cannotUndo: '削除は元に戻せません！慎重に操作してください！',
    deletePrompt: 'この操作はID',
    deletePromptSuffix: 'のデータ項目を永久に削除し、関連する関係を解除する可能性があります。',
    confirmInputPrompt: '誤操作を防止するため、以下を入力して確認してください:',
    inputPlaceholder: '{verificationText}を入力して確認してください',
    confirmDelete: '削除を確認',
    inputError: '正しい確認テキストを入力してください: {verificationText}',
    defaultVerifyText: '即時削除'
  },
  deptTree: {
    searchPlaceholder: '部署名を入力してください',
    defaultTitle: 'カテゴリ',
    addChild: '子を追加',
    addSibling: '兄弟を追加',
    edit: '編集',
    deleteConfirm: '"{name}"を削除してもよろしいですか？'
  },
  logDialog: {
    title: 'ログ詳細',
    copySuccess: 'コピー成功！'
  },
  qtWrap: {
    hideSearch: '検索を非表示',
    showSearch: '検索を表示',
    showHideColumns: '列の表示/非表示'
  },
  qtSearchBar: {
    inputPlaceholder: '{label}を入力してください',
    selectPlaceholder: '{label}を選択してください'
  },
  rightToolbar: {
    hideSearch: '検索を非表示',
    showSearch: '検索を表示',
    showHideColumns: '列の表示/非表示',
    show: '表示',
    hide: '非表示',
    dialogTitle: '表示/非表示',
    collapse: '折りたたむ',
    expand: '展開'
  },
  fileUploadbtn: {
    fileFormatError: 'ファイル形式が正しくありません。{fileTypes}形式のファイルをアップロードしてください',
    fileSizeError: 'ファイルサイズは{fileSize}MBを超えることはできません',
    uploadError: 'ファイルアップロードに失敗しました',
    exceedLimit: '最大{limit}個のファイルまでアップロード可能です'
  },
  fileUpload2: {
    fileFormatError: 'ファイル形式が正しくありません。{fileTypes}形式のファイルをアップロードしてください！',
    exceedLimit: 'アップロード可能なファイル数は{limit}個までです！',
    uploadError: 'ファイルアップロードに失敗しました',
    uploading: 'ファイルをアップロード中です、しばらくお待ちください...'
  },
  sqlEditorConfigView: {
    basicConfig: '基本設定',
    taskPriority: 'タスク優先度:',
    taskPriorityPlaceholder: 'タスク優先度を選択してください',
    workerGroup: 'Workerグループ:',
    workerGroupPlaceholder: 'Workerグループを入力してください',
    failRetryTimes: 'リトライ回数:',
    failRetryTimesPlaceholder: 'リトライ回数を入力してください',
    times: '回',
    failRetryInterval: 'リトライ間隔:',
    failRetryIntervalPlaceholder: 'リトライ間隔を入力してください',
    minutes: '分',
    delayTime: '遅延実行時間:',
    delayTimePlaceholder: '遅延実行時間を入力してください',
    jobManagerMemory: 'JobManagerメモリ',
    jobManagerMemoryPlaceholder: 'JobManagerメモリを入力してください',
    taskManagerMemory: 'TaskManagerメモリ',
    taskManagerMemoryPlaceholder: 'TaskManagerメモリを入力してください',
    slot: 'Slot数',
    slotPlaceholder: 'Slot数を入力してください',
    taskManager: 'TaskManager数',
    taskManagerPlaceholder: 'TaskManager数を入力してください',
    parallelism: '並列度',
    parallelismPlaceholder: '並列度を入力してください',
    yarnQueue: 'Yarnキュー',
    yarnQueuePlaceholder: 'Yarnキューを入力してください（任意）',
    driverCores: 'Driverコア数',
    driverCoresPlaceholder: 'Driverコア数を入力してください',
    driverMemory: 'Driverメモリ',
    driverMemoryPlaceholder: 'Driverメモリを入力してください',
    numExecutors: 'Executor数',
    numExecutorsPlaceholder: 'Executor数を入力してください',
    executorMemory: 'Executorメモリ',
    executorMemoryPlaceholder: 'Executorメモリを入力してください',
    executorCores: 'Executorコア数',
    executorCoresPlaceholder: 'Executorコア数を入力してください',
    otherConfig: 'その他設定',
    dataConnectionType: 'データ接続タイプ:',
    datasourceConnection: 'データソース接続:',
    datasourceConnectionPlaceholder: 'データソース接続を選択してください',
    sqlType: 'SQLタイプ:',
    segmentSymbol: 'セグメント実行記号:',
    segmentSymbolPlaceholder: 'セグメント実行記号を入力してください',
    paramsConfig: 'パラメータ設定',
    customParams: 'カスタムパラメータ:',
    paramNamePlaceholder: 'パラメータ名',
    paramTypePlaceholder: 'パラメータタイプを選択してください',
    paramValuePlaceholder: '値',
    addConfigItem: '設定項目を追加',
    nonQuery: '非クエリ',
    storedProcedure: 'ストアドプロシージャ',
    sparkSql: 'SparkSql開発',
    flinkSql: 'FlinkSql開発',
    taskPriorityRequired: 'タスク優先度は空にできません',
    workerGroupRequired: 'Workerグループは空にできません',
    datasourceIdRequired: 'データソース接続は空にできません',
    sqlTypeRequired: 'SQLタイプは空にできません'
  },
  datasource: {
    ossAliyun: 'OSS(アリババクラウド)',
    api: 'APIインターフェース',
    file: 'Excel、CSVファイル',
    flinkBatch: 'Flinkバッチ',
    flinkStream: 'Flinkストリーム'
  },
  crontabResult: {
    lastFiveRunTimes: '直近5回の実行時間',
    calculating: '計算中...',
    noResults: '条件を満たす結果がありません！',
    limitedResults: '過去100年間に{count}件の結果しかありません！'
  },
  markdownView: {
    reference: '引用',
    copy: 'コピー',
    thinking: '考え中...',
    copySuccess: 'コピー成功！'
  },
  filePreview: {
    loading: 'ファイルを読み込み中…',
    retry: '再試行',
    loadFailed: 'ファイルの読み込みに失敗しました：{reason}',
    notFound: 'ファイルが存在しないか、削除されています'
  },
  sqlEditorConsole: {
    fetchLatestData: '最新データを取得',
    checkJob: 'ジョブを確認',
    executeJob: 'ジョブを実行',
    buildConfig: '設定を構築'
  },
  topNav: {
    moreMenus: 'その他メニュー'
  },
  editor: {
    placeholder: '内容を入力してください',
    save: '保存',
    text: 'テキスト',
    heading1: '見出し1',
    heading2: '見出し2',
    heading3: '見出し3',
    heading4: '見出し4',
    heading5: '見出し5',
    heading6: '見出し6',
    standardFont: '標準フォント',
    serifFont: 'セリフフォント',
    monospaceFont: '等幅フォント',
    linkPlaceholder: 'リンクアドレスを入力:',
    videoPlaceholder: '動画アドレスを入力:',
    imageFormatError: '画像形式が無効です！',
    fileSizeError: 'ファイルサイズは{size}MBを超えることはできません！',
    imageUploadFailed: '画像アップロードに失敗しました'
  },
  settings: {
    themeSettings: 'テーマ設定',
    themeColor: 'テーマカラー',
    layoutSettings: 'レイアウト設定',
    tagsView: 'タグビューを有効にする',
    fixedHeader: 'ヘッダーを固定',
    showLogo: 'ロゴを表示',
    dynamicTitle: '動的タイトル',
    saveSettings: '設定を保存',
    resetSettings: '設定をリセット',
    savingLoading: 'ローカルに保存中、しばらくお待ちください...',
    resetLoading: '設定キャッシュをクリアしてリフレッシュ中、しばらくお待ちください...'
  },
  tagsView: {
    refreshPage: 'ページをリフレッシュ',
    closeCurrent: '現在を閉じる',
    closeOthers: '他を閉じる',
    closeLeft: '左側を閉じる',
    closeRight: '右側を閉じる',
    closeAll: 'すべて閉じる'
  },
  cleanRule: {
    numberBoundary: '数値境界値調整',
    decimalFormatter: '小数位数',
    affixEditor: 'フィールド接頭辞/接尾辞の統一',
    enumMap: '列挙値マッピングの標準化',
    combinerFieldUnique: '複合フィールドで重複排除',
    regexReplace: '正規表現置換',
    cleanExpiredData: '有効期限切れレコードのクリーニング',
    longFieldTruncator: '長いフィールドの切り捨て',
    emptyRule: '複合フィールドが空の場合の削除',
    fieldToLower: 'フィールドを小文字に変換',
    dateFormatter: '日付フォーマットの統一',
    trimSpace: 'フィールドの空白を削除',
    placeholder: 'プレースホルダールール'
  }
}
