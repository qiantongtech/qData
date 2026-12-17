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
  task: {
    structured: {
      deleteSelected: '選択項目を削除',
      taskInfo: 'タスク情報',
      collectionSource: '収集元',
      taskScheduleStatus: 'タスク / スケジュール状態',
      scheduleAndLastRun: 'スケジュール / 最終実行日時',
      collectionInfo: '収集情報',
      tableCountValue: '収集テーブル数：{count}',
      durationValue: '所要時間：{seconds} 秒',
      taskName: 'タスク名',
      taskNamePlaceholder: 'タスク名を入力してください',
      sourceSystem: 'ソースシステム',
      sourceSystemPlaceholder: 'ソースシステムを選択してください',
      datasourceName: 'データ接続名',
      datasourceNamePlaceholder: 'データ接続名を選択してください',
      dbType: 'データベースタイプ',
      dbTypePlaceholder: 'データベースタイプを入力してください',
      ip: 'IPアドレス',
      ipPlaceholder: 'IPアドレスを入力してください',
      port: 'ポート番号',
      portPlaceholder: 'ポート番号を入力してください',
      username: 'アカウント',
      usernamePlaceholder: 'アカウントを入力してください',
      cronExpression: 'スケジュール周期',
      cronExpressionPlaceholder: 'スケジュール周期を設定してください',
      cronConfig: '設定',
      cronGenerator: 'Cron式ジェネレーター',
      cronTip: 'Cron式に対応、例：0 0 * * * は毎日0時に実行',
      leader: '責任者',
      leaderPlaceholder: '責任者を選択してください',
      leaderPhone: '責任者電話番号',
      leaderPhonePlaceholder: '責任者電話番号を入力してください',
      leaderInfo: '責任者の連絡先電話番号。責任者に自動で表示されます',
      contactPhoneInfo: '作業のメンテナンス責任者。異常のフォローアップおよび追跡に使用されます',
      collectionMode: '収集モード',
      collectionScope: '収集範囲',
      selectSourceDb: 'ソースDB',
      selectSelectedDb: '選択済みソースDB',
      inputDbName: '物理データベース名を入力してください',
      description: '説明',
      descriptionPlaceholder: '説明を入力してください',
      remark: '備考',
      remarkPlaceholder: '備考を入力してください',
      sourceSystemDescription: '収集タスクが属するソースシステムを指定し、分類管理に使用します',
      taskNameDescription: '収集タスクを検索・識別するための一意の識別子',
      datasourceDescription: 'メタデータを収集するデータベース接続を選択します',
      dbTypeDescription: 'データベースタイプ。選択したデータソースから自動入力されます',
      ipDescription: 'データベースサーバーのアドレス。選択したデータソースから自動入力されます',
      portDescription: 'データベースサービスのポート。選択したデータソースから自動入力されます',
      usernameDescription: 'データベース接続アカウント。選択したデータソースから自動入力されます',
      leaderDescription: 'タスクの保守、異常対応、追跡を担当する責任者',
      leaderPhoneDescription: '責任者の電話番号。責任者の選択時に自動入力されます',
      collectionModeDescription: 'タスクがメタデータを収集する方法を定義します',
      schedulerDescription: '計画に従って収集タスクを起動するスケジューラを選択します',
      cronExpressionDescription: 'タスクが自動収集を実行する日時と頻度を定義します',
      collectionScopeDescription: 'すべてのデータベースまたは指定したデータベースのみを収集します',
      descriptionDescription: 'タスクの目的、収集内容、業務用途を記録します',
      remarkDescription: 'その他の補足情報を記録します',
      sourceSystemName: 'ソースシステム',
      taskStatus: 'タスクステータス',
      schedulerStatus: 'スケジュール状態',
      personCharge: '責任者',
      lastExecuteTime: '最終実行時間',
      nextExecuteTime: '次回実行時間',
      publish: '公開',
      cancelPublish: '公開取消',
      online: 'オンライン',
      offline: 'オフライン',
      addTask: '収集タスク新規追加',
      editTask: 'タスク編集',
      collectInstance: '収集インスタンス',
      executeOnce: '一度実行',
      executeSuccess: '実行成功',
      collectInstanceTab: '収集インスタンス',
      baseInfoTab: '基本情報',
      taskId: 'タスクID',
      confirmDelete: '番号{id}のデータ項目を削除してもよろしいですか？',
      confirmDeleteSelected: '{count}件削除可能、{notDeleteCount}件削除不可。削除可能な部分を削除しますか？',
      confirmPublish: 'タスク{name}を{action}してもよろしいですか？',
      confirmScheduler: '{name}のスケジュールタスクを{action}してもよろしいですか？',
      publishSuccess: '{name}{action}タスク成功！',
      schedulerSuccess: '{name}{action}スケジュールタスク成功！',
      sourceSystemRequired: 'ソースシステムを選択してください',
      taskNameRequired: 'タスク名を入力してください',
      taskNameLength: '長さは2〜20文字の間で指定してください',
      datasourceRequired: 'データ接続名を選択してください',
      dbTypeRequired: 'データベースタイプを入力してください',
      ipRequired: 'データベースIPを入力してください',
      portRequired: 'データベースポートを入力してください',
      usernameRequired: 'データベースユーザー名を入力してください',
      cronRequired: 'スケジュール周期を設定してください',
      collectionModeRequired: '収集モードを選択してください',
      collectionScopeRequired: '収集範囲を選択してください',
      selectedDbRequired: 'ソースデータベースを選択してください',
      viewLog: 'ログ表示',
      downloadLog: 'ログダウンロード',
      collectTableCount: '収集テーブル数',
      collectStatus: '収集ステータス',
      collectDuration: '収集所要時間(s)',
      collectTimeRange: '収集期間',
      changeCount: '変更数',
      runStatus: '実行ステータス',
      failCause: '失敗原因',
      add: '追加',
      delete: '削除',
      change: '変更',
      fail: '失敗'
    }
  },
  instance: {
    structured: {
      taskName: 'タスク名',
      taskNamePlaceholder: 'タスク名を入力してください',
      sourceSystem: 'ソースシステム',
      collectTableCount: '収集テーブル数',
      collectStatus: '収集ステータス',
      collectDuration: '収集所要時間(s)',
      collectDateRange: '収集期間',
      viewLog: 'ログ表示',
      logDetail: 'ログ詳細',
      downloadLog: 'ログダウンロード',
      logFileName: '{name}_{id}_ログ.log',
      tableCount: '収集テーブル数',
      tableCountDetail: '合計 {total}（成功 {success}、失敗 {fail}）',
      changeCount: '変更数',
      changeCountDetail: '新規 {add}、削除 {del}、変更 {update}',
      failCause: '失敗原因',
      id: '番号'
    }
  }
}
