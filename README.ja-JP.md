![qData オープンソースデータプラットフォーム](images/ja-JP/banner.png)
<p align="center">
  <img src="https://img.shields.io/badge/JDK-8%20%7C%20AI%2017-brightgreen.svg" alt="JDK">
 <img src="https://img.shields.io/badge/Spring%20Boot-2.5.15-blue.svg" alt="Spring Boot">
 <img src="https://img.shields.io/badge/Vue-3.4.31-blue.svg" alt="Vue">
 <img src="https://img.shields.io/badge/license-Apache--2.0-green"/>
 <img src="https://img.shields.io/badge/qData-v2.0.0-blue.svg"/>

 <img src="https://gitee.com/qiantongtech/qData/badge/star.svg"/>
 <img src="https://img.shields.io/github/stars/qiantongtech/qData?label=Github%20Stars"/>
 <img src="https://atomgit.com/qiantongtech/qData/star/badge.svg"/>
</p>

<p align="center">
  <a href="README.zh-CN.md">📖简体中文</a> | <a href="README.md">📖English</a> | 📖日本語
</p>

## プラットフォーム概要

**軽量で使いやすく、必要な機能を一通り備えた AI ネイティブなデータ基盤です。個人でも手軽に始められ、企業の本番環境にも導入できます。**

qData は、企業のデータチームや個人開発者向けのオープンソースのデータ基盤です。**データ連携、データパイプライン開発、データモデリング、データガバナンス、データカタログ、API 公開、AI による分析**を一つの環境で行えます。データの取り込みから加工、整理、管理、共有までを支援します。

個人での開発や技術検証から、企業のデータプロジェクト、日々の開発、本番運用まで利用できます。個人のデータ処理や、企業での業務へのデータ活用を支援します。

✨✨✨**ドキュメント**✨✨✨ <a href="https://docs.qdata.tech/ja/qData/" target="_blank">https://docs.qdata.tech/ja/qData/</a>

✨✨✨**オープンソース版デモ**✨✨✨ <a href="https://demo.qdata.tech" target="_blank">https://demo.qdata.tech</a>（ユーザー名 `qData`、パスワード `qData123`）

✨✨✨**プロフェッショナル版デモ**✨✨✨ <a href="https://pro-demo.qdata.tech" target="_blank">https://pro-demo.qdata.tech</a> · [デモ用アカウントのお申し込み](https://docs.qdata.tech/ja/business/policy.html)

> qData が役に立ったら、リポジトリに **スター ⭐️** を付けていただけると、継続開発の励みになります。🚀

qData は Apache License 2.0 に qData 固有の追加条件を加えて提供されます。詳しくは [LICENSE](LICENSE) と[商用利用の案内](#license-and-services)をご覧ください。


## 主な特長

### 1 台から始め、必要に応じて拡張

軽量構成の目安は、**サーバー 1 台、CPU 4 コア、メモリ 8 GiB**です。qData 1 インスタンス、SeaTunnel Zeta 1 ノード、DolphinScheduler Standalone と基本サービスをまとめて導入できます。事前に分散処理クラスタを構築する必要がなく、導入や運用の負担を抑えられます。

### データ同期から本番運用までの ETL パイプライン開発

**データ同期、スクリプト開発、ワークフロー管理、スケジューリング、運用**を一つの環境で行えます。テーブル単位またはデータベース全体をバッチ転送・リアルタイム同期でき、**RDS SQL、Doris SQL、シェルスクリプト**で処理を記述できます。テンプレートの再利用、依存関係の設定、実行監視、失敗時の再実行により、ジョブを効率よく開発し、安定して運用できます。

### 業務領域の整理からモデル公開までのデータウェアハウス設計

業務領域とデータウェアハウス（DWH）のレイヤーを整理し、論理データモデルと業務指標を定義して公開できます。モデル、指標、データ標準をまとめて管理することで、データ構造と業務上の定義をそろえ、モデルを再利用しやすくします。

### データ活用の全工程を支える AI ネイティブ機能

自然言語での対話、AI による生成や分析を通じて、**パイプライン開発、ジョブ設定、運用、データ分析**を支援します。データについて自然言語で質問すると、**SQL（Text-to-SQL）、グラフ、分析結果の要約**が生成され、データを調べて理解するのに役立ちます。

### データの取り込みから業務利用まで

データ処理、ガバナンス、データカタログ、API による共有を一つの環境で扱えます。プロジェクトごとの作業領域、メンバーのロール、システム管理機能を備えており、チームでデータの取り込みから加工、管理、利用まで進められます。

### 計算、スケジューリング、ストレージを個別に拡張

モジュール構成により、アプリケーションの複数インスタンスでの運用、データ同期エンジンの分散処理、スケジューラーのクラスタ化に対応しています。個人での開発から企業の本番運用まで、処理量に合わせて計算、スケジューリング、ストレージの各リソースを個別に拡張できます。

### 複数インスタンスとクラスタ構成による高可用性

qData を複数インスタンスで稼働させ、SeaTunnel Zeta と DolphinScheduler をクラスタ構成にできます。単一障害点のリスクを抑えるため、負荷分散、データベースの冗長化、バックアップを組み合わせて運用できます。ジョブの監視、実行ログ、失敗時の再試行で本番運用を支えます。

## クイックスタート

### オンラインデモを試す

[qData オープンソース版のデモ](https://demo.qdata.tech)を開くと、インストールせずに製品を試せます。

**ユーザー名 `qData`　パスワード `qData123`**

まずパイプライン開発とデータモデリングを試し、その後でデータカタログ、データ API、自然言語による問い合わせを確認すると、データの準備から利用までの流れが分かります。

### インストール方法を選ぶ

| 導入方法 | 適した用途 | 必要なリソース |
| --- | --- | --- |
| [Docker Compose でワンクリック導入](https://docs.qdata.tech/ja/qData/quick/deploy.html) | お試し、技術検証 | [軽量構成の要件](#導入構成の比較図) |
| [Docker Compose で手動導入](https://docs.qdata.tech/ja/qData/deploy/docker-compose-deployment.html) | コンポーネントや起動モードの選択 | 起動モードによって異なる |
| [ソースコードから起動](https://docs.qdata.tech/ja/qData/deploy/build-from-source.html) | 開発、デバッグ、機能拡張 | [開発環境の要件](https://docs.qdata.tech/ja/qData/deploy/build-from-source.html) |
| [各サービスを個別に導入](https://docs.qdata.tech/ja/qData/deploy/manual-deployment/) | 企業の本番運用、独自構成 | [企業向けの推奨構成](https://docs.qdata.tech/ja/qData/deploy/server-resource-specifications.html) |

動作要件、インストール手順、各コンポーネントの設定、よくある質問は[導入ガイド](https://docs.qdata.tech/ja/qData/deploy/deploy-open-source.html)をご覧ください。

## 製品の機能構成

![qData オープンソース版の機能構成図](images/ja-JP/product-architecture.png)

## 画面イメージ

![ログイン画面](images/ja-JP/system/1-login.png)

![ホーム画面](images/ja-JP/system/2-home.png)

![データ連携](images/ja-JP/system/22-data-integration.png)

![データ連携タスクの作成](images/ja-JP/system/23-add-data-integration-task.png)

![パイプライン開発](images/ja-JP/system/12-data-development.png)

![パイプラインタスクの作成](images/ja-JP/system/24-add-data-development-task.png)

![メタデータ収集](images/ja-JP/system/20-data-collection.png)

![メタデータ収集タスクの作成](images/ja-JP/system/21-add-collection-task.png)

![データカタログ](images/ja-JP/system/10-asset-management.png)

![品質チェックの実行結果](images/ja-JP/system/9-quality-execution-analysis.png)

![データ API の設定](images/ja-JP/system/13-configure-api.png)

![AI によるデータ分析の会話画面](images/ja-JP/system/5-ai-data-qa-conversation.png)

## 機能概要

| 主な機能                       | 特長 |
|----------------------------| --- |
| **25 種類以上の異種データソース**       | 広く利用されているデータベース、中国で開発されたデータベース、データウェアハウス、メッセージキュー、ファイルストレージに対応し、異なるシステム間でデータを連携できます。 |
| **幅広い用途に対応するデータ連携**        | バッチ同期、リアルタイムの変更データキャプチャ（CDC）、データベース全体の同期に対応します。全件・差分の転送や、異なるデータベース間での移行が可能です。 |
| **データ開発から本番運用まで一元化**       | ETL、SQL 開発、DAG ワークフロー、cron スケジューリング、ジョブ運用を一つのプラットフォームに統合します。 |
| **企業向け DWH モデリング**         | ODS、DIM、DWD、DWS、ADS の 5 層構成に対応します。論理データモデル、指標体系、データ標準を組み合わせ、一貫性のある DWH を構築できます。 |
| **全工程をカバーするデータガバナンス**      | メタデータ管理、データ標準、品質チェック、データリネージを統合し、データの発見から品質管理まで一貫して対応します。 |
| **データ資産の活用と API 公開**       | データ資産のカタログ化、高度な検索、SQL クエリ、API サービスとしての公開を一元化します。 |
| **AI エージェントによるデータ開発・分析支援** | AI エージェントとアシスタントがデータ開発を支援します。自然言語でのデータへの問い合わせ、SQL の自動生成、グラフによる分析、データからの知見の抽出が可能です。 |

機能の詳細、対応するデータソース、エディションごとの提供範囲は[機能比較表](https://docs.qdata.tech/ja/qData/pro/features.html)をご覧ください。

## 小規模構成から本番運用まで

qData の標準構成では、大規模なクラスタを構築せずにデータ処理の開発と管理を始められます。業務の拡大に合わせてアプリケーション、計算、スケジューリング、ストレージの各リソースを増やし、段階的に企業向けの本番環境を構築できます。

### 導入構成の比較図

![左はサーバー 1 台の軽量構成、右は複数インスタンス、分散処理、ストレージの冗長化を組み合わせた構成](images/ja-JP/deployment-architecture.png)

### コンポーネント別の構成比較

| コンポーネント | 標準の軽量構成 | 企業向けの拡張構成 |
| --- | --- | --- |
| **qData** | 単一インスタンス | 複数インスタンス |
| **SeaTunnel Zeta** | 単一ノード | 分散クラスタ |
| **DolphinScheduler** | Standalone | クラスタ |
| **MySQL / Dameng 8（DM8）** | 単一インスタンス | 高可用性構成 |
| **Redis** | 単一インスタンス | 高可用性構成 |
| **ZooKeeper** | 個別の導入は不要 | クラスタの要件に応じて導入 |
| **Spark / Flink** | 必要に応じて連携 | 必要に応じて拡張 |

## 開発と拡張

qData はフロントエンドとバックエンドを分離したモジュール構成を採用しています。コードを把握しやすく、業務システムとの連携や機能拡張が行えます。

| レイヤー | 主な技術 |
| --- | --- |
| バックエンド | Spring Boot、Spring Security、MyBatis-Plus |
| フロントエンド | Vue 3、Element Plus、Vite |
| 標準の同期・スケジューリング | SeaTunnel Zeta、DolphinScheduler |
| アプリケーションの DB・キャッシュ | MySQL または DM8（Dameng 8）、Redis |
| 追加できる処理エンジン | Flink、Spark など、必要に応じて連携 |

はじめに、業務用スクリプトの追加、タスクテンプレートの再利用、クレンジングや品質チェックのルールの拡張などを行えます。業務モジュールやデータソース用コネクターのカスタマイズも可能です。開発環境の準備と起動手順は[ソースコードからの起動ガイド](https://docs.qdata.tech/ja/qData/deploy/build-from-source.html)をご覧ください。

## 千桐科技のその他のオープンソースプロジェクト

- [qData-mdm](https://github.com/qiantongtech/qData-mdm) - コード体系の統一とシステム間のデータ共有を支えるオープンソースのマスターデータ管理プラットフォーム
- [qOntology](https://github.com/qiantongtech/qOntology) - 業務データの意味をモデル化するためのオープンソースのオントロジーエンジニアリングプラットフォーム
- [qKnow](https://github.com/qiantongtech/qKnow) - 知識を活用する AI エージェントを構築するためのオープンソースプラットフォーム
- [qModel](https://github.com/qiantongtech/qModel) - 既存のアルゴリズムを API として公開できるオープンソースのモデル管理プラットフォーム

<a id="license-and-services"></a>

## ライセンスと商用サービス

qData は **Apache License 2.0 に qData 固有の追加条件を加えて**提供され、商用利用が可能です。[LICENSE](LICENSE) に従い、所定のロゴ、著作権表示、ライセンス表示、クレジット表記を保持してください。

所定のロゴや表示の削除・変更、ホワイトラベル化、OEM 提供、リブランディングを行う場合は、別途商用ライセンスを取得してください。ブランドのカスタマイズ、プロフェッショナル版、技術サービスについては[商用利用の案内](https://docs.qdata.tech/ja/business/policy.html)をご覧ください。

## ミッションとビジョン

**開発者や企業が、データ活用に必要な機能を無理のない費用で使えるようにすること。**

テクノロジーを扱いやすくし、データへの信頼を高め、アプリケーションを実際の業務で使えるようにすることが大切だと考えています。qData は、オープンソースで開発者の知見を集め、AI でデータ処理の負担を減らし、個人のアイデアを形にしたり、企業が日々の業務にデータを活用したりできる環境を提供します。

コミュニティとともに、長く使い続けられ、必要に応じて拡張できるデータ基盤を育てます。より多くの人が自分でデータを扱い、それを新しい取り組みにつなげられるようにすることが目標です。
