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

/**
 * guideTipConfig usage instructions
 *
 * guideTipConfig is a configuration object that uniformly manages page prompt information and is used to display various prompt boxes on the front end.
 * By configuring different prompt IDs, you can flexibly control prompt content, style, and interactive behavior.
 *
 * Configuration object structure:
 *
export const guideTipConfig = {
    '提示ID': {
        title: '提示框标题，可包含 HTML',       // 提示框标题，显示在头部
        content: '提示内容，可包含 HTML 或自定义标签，不设置则不显示相应内容', // 支持 <span>、<a> 标签及自定义属性（如 data-func、data-link）
        type: '提示类型',         // 提示类型，用于样式区分，可选值：'remind'（提醒）、'warning'（警告）、'danger'（危险），其中'danger'类型的不可设置“不再展示”
        version: '配置版本号'     // 当前配置的版本号，用于管理和更新
    }
}
 *
 * 字段说明：
 *
 * title      string  提示框标题，显示在头部
 * content    string  提示内容，可包含纯文本或 HTML 标签，如 <span>、<a>
 * type       string  提示类型，用于样式区分，可选值：'remind'、'warning'、'danger'
 * version    string  当前配置版本号，用于管理和更新
 *
 * 示例：
export const guideTipConfig = {
    'cat/AttQualityCat.list': {
        title: 'Warm reminder! ',
        content: `
            This is under data assets
            <span class="clickable" data-func="routeTo" data-link="/da/dataQuality/dataQualityTasks">Data Quality Tasks</span>
            directory, visit
            <a href="http://example.com" target="_blank">Help Center</a> Learn more
        `,
        type: 'warning',
        version: '1.0'
    },
    'cat/AttAssetCat.detail': {
        title: 'Attention! ',
        content: 'Directory of data quality tasks under data assets',
        type: 'remind',
        version: '1.0'
    }
}
 *
 * Things to note:
 * 1. Unique prompt ID: The key of each prompt must be unique.
 * 2. HTML tag safety: Only use safe tags (such as <span>, <a>) and bind corresponding event logic.
 * 3. Version management: When updating content, version should be added to facilitate tracking and management.
 * 4. Style distinction: When the type is 'remind', it is a reminder style, and when it is 'warning', it is a warning style.
 * 5. Content length: If the content is too long, it can be divided into sections or new lines to ensure the display effect.
 */

// Define document base path
const DOCS_BASE_URL = 'https://pro-docs.qdata.tech';

// 帮助中心联动使用 Markdown 源路径定位文章，避免依赖部署域名和 URL 编码。
// 旧目录或尚无对应 Markdown 的提示不配置此项，页面上不展示无效入口。
export const guideTipHelpDocs = Object.freeze({
    'da/daDatasource.list': { sourcePath: '4、模块功能讲解/1、基础管理/1、数据连接.md' },
    'att/attAuditRule.list': { sourcePath: '4、模块功能讲解/1、基础管理/3、稽查规则.md' },
    'att/attCleanRule.list': { sourcePath: '4、模块功能讲解/1、基础管理/4、清洗规则.md' },
    'att/attProject.list': { sourcePath: '4、模块功能讲解/1、基础管理/5、项目管理.md' },
    'dm/dataLayer.list': { sourcePath: '4、模块功能讲解/2、数据建模/1、数仓分层.md' },
    'dp/dpModel.list': { sourcePath: '4、模块功能讲解/2、数据建模/5、逻辑模型/1、创建模型.md' },
    'dp/dpDocument': { sourcePath: '4、模块功能讲解/2、数据建模/6、数据标准/1、标准检索.md' },
    'dp/dpDataElem.list': { sourcePath: '4、模块功能讲解/2、数据建模/7、标准数据元.md' },
    'dpp/dppDatasource.list': { sourcePath: '4、模块功能讲解/3、数据研发/1、数据连接.md' },
    'dpp/tasker/dppEtlTask.list': { sourcePath: '4、模块功能讲解/3、数据研发/2、数据集成.md' },
    'dpp/tasker/synchronizeTask.list': { sourcePath: '4、模块功能讲解/3、数据研发/3、整库同步.md' },
    'dpp/tasker/dpptaskerddv.list': { sourcePath: '4、模块功能讲解/3、数据研发/4、数据开发.md' },
    'dpp/tasks.list': { sourcePath: '4、模块功能讲解/3、数据研发/5、作业管理.md' },
    'dpp/etltaskinstance/dppEtlTaskInstance.list': { sourcePath: '4、模块功能讲解/3、数据研发/6、运维管理/1、数据集成实例.md' },
    'dpp/dpp/attTaskCat': { sourcePath: '4、模块功能讲解/3、数据研发/6、运维管理/1、数据集成实例.md' },
    'dpp/dpp/attJobCat.list': { sourcePath: '4、模块功能讲解/3、数据研发/6、运维管理/4、作业管理实例.md' },
    'dpp/dpp/AttProjectUserRel.list': { sourcePath: '4、模块功能讲解/3、数据研发/7、项目基础管理/4、成员角色管理/2、项目角色.md' },
    'mc/task/structured': { sourcePath: '4、模块功能讲解/4、数据治理/1、元数据/1、采集任务.md' },
    'meta/unreleased/structured/table': { sourcePath: '4、模块功能讲解/4、数据治理/1、元数据/3、最新元数据.md' },
    'da/dataQuality/dataQualityTasks.list': { sourcePath: '4、模块功能讲解/4、数据治理/3、数据质量/1、质量任务.md' },
    'da/daAsset.list': { sourcePath: '4、模块功能讲解/5、数据资产/2、我的资产.md' },
    '/da/assetMartApply.list': { sourcePath: '4、模块功能讲解/5、数据资产/2、我的资产.md' },
    '/da/assetMartAudit.list': { sourcePath: '4、模块功能讲解/5、数据资产/3、审批工单.md' },
    'da/executeSqlQuery': { sourcePath: '4、模块功能讲解/5、数据资产/4、数据查询.md' },
    'att/attTag.list': { sourcePath: '4、模块功能讲解/5、数据资产/5、资产治理/2、资产标签.md' },
    'ds/dsApi.list': { sourcePath: '4、模块功能讲解/6、数据服务/1、API 管理.md' },
    'att/client.list': { sourcePath: '4、模块功能讲解/6、数据服务/4、应用管理.md' },
});

export const guideTipConfig = {
    // Home page
    'index': {
        title: '<span class="tip-highlight">重要提醒：</span>本系统为演示站点，<u>每日凌晨 02:30 清除所有用户数据</u>，以保障系统整洁与稳定运行。如需体验完整功能，建议申请试用专属测试环境。',
        content: `建议先看视频再试用！60分钟完整演示 qData 专业版全流程操作，助您高效理解系统能力。 👉 观看视频 <strong><a href="https://www.bilibili.com/video/BV1RDbr6nEQU/?share_source=copy_web" target="_blank">《 qData数据中台专业版实操全流程演示（2026年8月版）》</a></strong>`,
        type: 'danger', version: '2.0.0'
        // primary
        // remind
    },

    /* data assets */
    // data connection
    'da/daDatasource.list': {
        title: '数据连接 <span class="tip-unbold">—— 统一管理多源异构数据接入</span>',
        content: `用于配置和管理平台所需的数据源连接，支持关系型数据库、大数据平台、消息队列、文件服务及对象存储等多种类型。作为<u>数据采集</u>、<u>元数据同步</u>和<u>任务执行</u>的基础，保障<u>资产地图</u>等模块的数据可发现与可访问。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/1%E3%80%81%E5%9F%BA%E7%A1%80%E7%AE%A1%E7%90%86/1%E3%80%81%E6%95%B0%E6%8D%AE%E8%BF%9E%E6%8E%A5.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 稽查规则
    'att/attAuditRule.list': {
        title: '稽查规则 <span class="tip-unbold">—— 是保障数据质量的核心手段，基于 <u>标准数据元</u> 的定义（如字段类型、值域等）制定具体的检查逻辑，用于评估数据的质量表现。</span>',
        content: `这些规则配置后，可被绑定到 <u>数据质量任务</u> 中，通过定时调度执行，自动扫描并识别数据异常，形成质量报告，支撑数据问题的发现与治理闭环。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/1%E3%80%81%E5%9F%BA%E7%A1%80%E7%AE%A1%E7%90%86/3%E3%80%81%E7%A8%BD%E6%9F%A5%E8%A7%84%E5%88%99.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 清洗规则
    'att/attCleanRule.list': {
        title: '清洗规则 <span class="tip-unbold">—— 用于定义数据加工过程中的标准化处理逻辑，确保数据在集成过程中实现格式统一、值域规范、逻辑合理。</span>',
        content: `您可基于 <u>标准数据元</u> 的定义创建清洗规则，并在 <u>数据集成任务</u> 中调用，对源端数据进行自动化清洗，保障进入中台的数据质量。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/1%E3%80%81%E5%9F%BA%E7%A1%80%E7%AE%A1%E7%90%86/4%E3%80%81%E6%B8%85%E6%B4%97%E8%A7%84%E5%88%99.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 项目管理
    'att/attProject.list': {
        title: '项目 <span class="tip-unbold">—— 是 <u>数据研发</u> 的工作空间</span>',
        content: `用于按业务线或团队隔离管理数据连接、数据资产、任务和作业等。您只能访问所属项目的内容，请根据权限在对应项目中开展数据研发工作。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/1%E3%80%81%E5%9F%BA%E7%A1%80%E7%AE%A1%E7%90%86/5%E3%80%81%E9%A1%B9%E7%9B%AE%E7%AE%A1%E7%90%86.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

    // 数据建模
    // 数据板块
    'dm/dataSection.list': {
        title: '数据板块 <span class="tip-unbold">—— 统一规划业务边界，组织数据模型建设</span>',
        content: `数据板块用于按照业务范围对主题域、业务实体及数据模型进行统一规划和管理，明确不同板块的数据建设边界，并承载板块级命名规则、负责人等基础配置，为后续逻辑模型设计提供统一的业务组织基础。`,
        type: 'remind', version: '1.0'
    },
    // 主题域
    'dm/themeDomain.list': {
        title: '主题域 <span class="tip-unbold">—— 用于组织同一数据板块内不同业务意义的数据与指标</span>',
        content: `主题域是在数据板块下，按照客户、商品、交易等业务主题对数据进行进一步分类，用于统一组织相关业务实体及数据模型，明确不同主题的数据范围和建设边界，为后续逻辑模型设计提供清晰的业务归属。`,
        type: 'remind', version: '1.0'
    },
    // 概念模型
    'dm/conceptualModel.list': {
        title: '概念模型 <span class="tip-unbold">—— 集中呈现概念模型中的核心实体与关系结构，辅助统一业务认知。</span>',
        content: `页面以拓扑图方式展示各对象、层级对象、业务事件、业务流程之间的关联、继承、包含、响应等关系，便于在建模前完成业务抽象和关系确认。`,
        type: 'remind', version: '1.0'
    },
    'dm/dataLayer.list': {
        title: '数仓分层 <span class="tip-unbold">—— 统一数据模型的建设层级，让不同类型的数据各归其位</span>',
        content: `数仓分层用于统一规划数据从数据接入、明细加工、汇总沉淀到业务应用的建设层级。系统预置 ODS、DIM、DWD、DWS、ADS 5 个层级，不同类型的逻辑模型会归属到对应分层。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/2%E3%80%81%E6%95%B0%E6%8D%AE%E5%BB%BA%E6%A8%A1/1%E3%80%81%E6%95%B0%E4%BB%93%E5%88%86%E5%B1%82.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
 
    // 逻辑模型
    'dp/dpModel.list': {
        title: '逻辑模型 <span class="tip-unbold">—— 可视化设计与规范化的数据建模</span>',
        content: `支持在业务层构建标准化的数据表结构，可从数据库导入或手动设计模型，并关联 <u>标准数据元</u> 实现字段级统一规范。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/2%E3%80%81%E6%95%B0%E6%8D%AE%E5%BB%BA%E6%A8%A1/5%E3%80%81%E9%80%BB%E8%BE%91%E6%A8%A1%E5%9E%8B/1%E3%80%81%E5%88%9B%E5%BB%BA%E6%A8%A1%E5%9E%8B.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 汇总逻辑表
    'dm/summaryLogicTable.list': {
        title: '汇总逻辑表 <span class="tip-unbold">—— 统一沉淀业务分析维度</span>',
        content: `用于定义客户、商品、组织、地区等业务分析维度，统一管理维度属性及数据来源，为事实数据关联、指标统计和多维分析提供一致的维度基础。`,
        type: 'remind', version: '1.0'
    },
    // 业务限定
    'dm/metric/modeling.list': {
        title: '业务限定 <span class="tip-unbold">—— 自动化分层依赖配置整合管理</span>',
        content: `关于业务限定的定义和作用（用于约束原子指标的衍生口径、聚合方式等，作为派生指标和业务分析的依据）。`,
        type: 'remind', version: '1.0'
    },
    // 维度逻辑表
    'dm/model/dimension.list': {
        title: '维度逻辑表 <span class="tip-unbold">—— 统一沉淀业务分析维度</span>',
        content: `用于描述客户、商品、组织、地区等业务对象的属性信息，统一管理维度字段及数据来源，为事实数据关联、指标统计和多维分析提供一致的维度基础。`,
        type: 'remind', version: '1.0'
    },
    // 事实逻辑表
    'dm/model/fact.list': {
        title: '事实逻辑表 <span class="tip-unbold">—— 沉淀业务活动发生的明细事实</span>',
        content: `用于记录订单、支付、退款等业务事件或业务流程产生的明细数据，统一管理业务主键、维度、度量和时间等字段，为汇总统计及指标计算提供明细数据基础。`,
        type: 'remind', version: '1.0'
    },
    // 业务限定
    'dm/metric/bizCondition.list': {
        title: '业务限定 <span class="tip-unbold">—— 统一管理指标口径与业务筛选条件</span>',
        content: `支持基础限定与组合限定配置，统一沉淀业务筛选条件并复用于指标计算。`,
        type: 'remind', version: '1.0'
    },
    // 标准检索
    'dp/dpDocument': {
        title: '标准登记 <span class="tip-unbold">—— 统一纳管多源数据标准</span>',
        content: `集中管理<u>国家标准</u>、<u>行业标准</u>、<u>地方标准</u>、<u>团体标准</u>等各类数据标准文件，支持上传、检索、版本控制与共享应用。通过统一归集与全生命周期管控，确保数据定义有据可依，支撑标准在建模、质量等环节的有效落地。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/2%E3%80%81%E6%95%B0%E6%8D%AE%E5%BB%BA%E6%A8%A1/6%E3%80%81%E6%95%B0%E6%8D%AE%E6%A0%87%E5%87%86/1%E3%80%81%E6%A0%87%E5%87%86%E6%A3%80%E7%B4%A2.html" target="_blank">查看帮助文档</a>

    `,
        type: 'remind', version: '1.0'
    },
    // 标准数据元
    'dp/dpDataElem.list': {
        title: '标准数据元 <span class="tip-unbold">—— 统一字段级数据定义与规范</span>',
        content: `定义字段的名称、类型、长度、格式等标准属性，支持绑定代码表与清洗规则，为建模、<u>数据清洗</u> 和 <u>质量稽查</u> 提供统一依据，提升数据一致性与治理自动化水平。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/2%E3%80%81%E6%95%B0%E6%8D%AE%E5%BB%BA%E6%A8%A1/7%E3%80%81%E6%A0%87%E5%87%86%E6%95%B0%E6%8D%AE%E5%85%83.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 标准代码表
    'dp/dpDataCodeTable.list': {
        title: '标准代码表 <span class="tip-unbold">—— 统一管理标准代码与值域</span>',
        content: `集中维护标准代码及其代码值，为<u>数据建模</u>、<u>数据元定义</u>和<u>数据治理</u>提供统一的值域规范。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/2%E3%80%81%E6%95%B0%E6%8D%AE%E5%BB%BA%E6%A8%A1/8%E3%80%81%E6%A0%87%E5%87%86%E4%BB%A3%E7%A0%81%E8%A1%A8.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

    /* 数据研发 */
    // 项目数据连接
    'dpp/dppDatasource.list': {
        title: '项目数据连接 <span class="tip-unbold">—— 项目内安全可控的数据源管理</span>',
        content: `专为<u>数据研发</u>场景设计，支持在项目内创建或使用管理员授权的数据源，涵盖关系型数据库、大数据平台、消息队列等类型。通过项目级权限隔离，确保成员仅能访问授权数据源，保障任务执行安全与数据边界清晰。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/3%E3%80%81%E6%95%B0%E6%8D%AE%E7%A0%94%E5%8F%91/1%E3%80%81%E6%95%B0%E6%8D%AE%E8%BF%9E%E6%8E%A5.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 数据集成
    'dpp/tasker/dppEtlTask.list': {
        title: '数据集成任务 <span class="tip-unbold">—— 多源数据同步与转换的统一通道</span>',
        content: `通过图形化方式配置ETL流程，支持关系型数据库、大数据平台、Kafka、HDFS等多源数据的接入与写出。提供丰富的转换组件，支持离线批处理与Flink实时流处理，实现数据清洗、转换与入湖入仓的一体化调度。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/3%E3%80%81%E6%95%B0%E6%8D%AE%E7%A0%94%E5%8F%91/2%E3%80%81%E6%95%B0%E6%8D%AE%E9%9B%86%E6%88%90.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
        'dpp/tasker/offlineIntegration.list': {
        title: '离线同步任务 <span class="tip-unbold">—— 多源数据灵活同步</span>',
        content: `支持不同数据源之间的离线数据同步，可配置全量或增量同步策略，灵活设置写入方式与执行周期，支持手动执行和定时调度，满足多种业务场景下的数据同步需求。`,
        type: 'remind', version: '1.0'
    },
    // 实时同步
    'dpp/tasker/realtimeIntegration.list': {
        title: '实时同步任务 <span class="tip-unbold">—— 实时捕获数据变化，持续同步业务数据</span>',
        content: `支持通过 CDC、直连读取等方式实现源端数据库到目标端数据库的全量+增量或仅增量持续同步，数据实时写入目标数据库。提供任务状态、同步速率、运行进度及运行信息的一体化管理，提升系统数据可用性与稳定性。`,
        type: 'remind', version: '1.0'
    },
    // 离线集成
    'dpp/tasker/dppEtlTask.list': {
        title: '离线集成任务 <span class="tip-unbold">—— 定时调度的批量数据同步</span>',
        content: `支持通过图形化方式配置源端到目标端的离线数据同步任务，支持全量/增量拉取、多目标写入模式与灵活的 Cron 调度周期。提供任务状态、调度状态、同步速率、运行指标的一体化管理，支持手动执行、范围补数与运行实例追踪。`,
        type: 'remind', version: '1.0'
    },
    // 整库离线
    'dpp/tasker/synchronizeTask.list': {
        title: '整库离线任务 <span class="tip-unbold">—— 无需逐表配置的整库批量同步</span>',
        content: `支持将源数据库的全部表或指定表按批次同步至目标数据库（如 Doris、MySQL、DM、SQL Server 等），无需逐表配置，可自动建表并同步表结构与数据。支持手动执行与定时调度，提供任务状态、运行实例与同步指标的一体化管理。
        <a href="${DOCS_BASE_URL}/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/3%E3%80%81%E6%95%B0%E6%8D%AE%E7%A0%94%E5%8F%91/3%E3%80%81%E6%95%B4%E5%BA%93%E5%90%8C%E6%AD%A5.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 数据开发
    'dpp/tasker/dpptaskerddv.list': {
        title: '数据开发任务 <span class="tip-unbold">—— 实时与离线数据处理的统一编排</span>',
        content: `支持基于Flink的实时流处理和Spark SQL的离线批处理，提供SQL开发、调试与调度执行能力。覆盖数据同步、计算加工与入湖入仓等场景，实现对多源数据的灵活处理与高效编排。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/3%E3%80%81%E6%95%B0%E6%8D%AE%E7%A0%94%E5%8F%91/4%E3%80%81%E6%95%B0%E6%8D%AE%E5%BC%80%E5%8F%91.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

    // 作业管理
    'dpp/tasks.list': {
        title: '作业管理 <span class="tip-unbold">—— 多任务流程的统一编排与调度</span>',
        content: `通过将数据集成、实时和离线开发任务串联成作业，实现跨任务的依赖控制与流程化调度。支持定时执行、状态监控与日志查看，保障数据处理链路的自动化与稳定运行。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/3%E3%80%81%E6%95%B0%E6%8D%AE%E7%A0%94%E5%8F%91/5%E3%80%81%E4%BD%9C%E4%B8%9A%E7%AE%A1%E7%90%86.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

    // 任务实例
    'dpp/etltaskinstance/dppEtlTaskInstance.list': {
        title: '运维管理 <span class="tip-unbold">—— 调度任务的执行监控与故障处理</span>',
        content: `集中管理作业和数据开发任务的运行实例，支持查看执行日志、任务依赖关系与运行状态。提供实例重跑、日志下载等功能，助力运维人员高效监控调度链路，快速定位并处理执行异常。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/3%E3%80%81%E6%95%B0%E6%8D%AE%E7%A0%94%E5%8F%91/6%E3%80%81%E8%BF%90%E7%BB%B4%E7%AE%A1%E7%90%86/1%E3%80%81%E6%95%B0%E6%8D%AE%E9%9B%86%E6%88%90%E5%AE%9E%E4%BE%8B.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 任务目录
    'dpp/dpp/attTaskCat': {
        title: '任务类目 <span class="tip-unbold">—— 数据研发任务的分类管理体系</span>',
        content: `通过树形类目结构对数据集成等研发任务进行分类管理，支持多级目录配置与任务绑定。便于按业务或部门进行任务归类、快速筛选与统一维护，提升任务管理的条理性和协作效率。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/3%E3%80%81%E6%95%B0%E6%8D%AE%E7%A0%94%E5%8F%91/6%E3%80%81%E8%BF%90%E7%BB%B4%E7%AE%A1%E7%90%86/1%E3%80%81%E6%95%B0%E6%8D%AE%E9%9B%86%E6%88%90%E5%AE%9E%E4%BE%8B.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 作业目录
    'dpp/dpp/attJobCat.list': {
        title: '作业目录 <span class="tip-unbold">—— 作业任务的层级化分类管理</span>',
        content: `通过树形目录结构对作业任务进行统一归类，支持多级目录配置与任务绑定。便于按项目、业务线或流程组织作业，实现快速筛选与高效管理，提升调度任务的可视性与运维效率。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/3%E3%80%81%E6%95%B0%E6%8D%AE%E7%A0%94%E5%8F%91/6%E3%80%81%E8%BF%90%E7%BB%B4%E7%AE%A1%E7%90%86/4%E3%80%81%E4%BD%9C%E4%B8%9A%E7%AE%A1%E7%90%86%E5%AE%9E%E4%BE%8B.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 成员角色管理
    'dpp/dpp/AttProjectUserRel.list': {
        title: '成员与角色管理 <span class="tip-unbold">—— 项目协作的权限基础</span>',
        content: `通过成员管理和角色管理模块，实现项目内人员的添加、角色分配与细粒度权限控制。支持按职责定义角色并绑定权限，确保团队在安全隔离的环境下高效协作。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/3%E3%80%81%E6%95%B0%E6%8D%AE%E7%A0%94%E5%8F%91/7%E3%80%81%E9%A1%B9%E7%9B%AE%E5%9F%BA%E7%A1%80%E7%AE%A1%E7%90%86/4%E3%80%81%E6%88%90%E5%91%98%E8%A7%92%E8%89%B2%E7%AE%A1%E7%90%86/2%E3%80%81%E9%A1%B9%E7%9B%AE%E8%A7%92%E8%89%B2.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

    'dpp/dpp/AttProjectUserRel.add': {
        title: '温馨提示！',
        content: `如需添加新用户，请先前往
        <span class="clickable" data-func="routeTo" data-link="/sys/user">用户管理</span>
        进行添加。`,
        type: 'primary', version: '1.1'
    },
    // 数据治理
    // 采集任务
    'mc/task/structured': {
        title: '采集任务 <span class="tip-unbold">—— 自动发现，统一纳管</span>',
        content: `通过配置采集任务，从指定的数据源中获取库、表、字段等元数据，并按照平台规范进行解析、转换与入库。确保元数据的完整性、时效性与一致性，实现对全域数据资产的动态感知与集中纳管。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/4%E3%80%81%E6%95%B0%E6%8D%AE%E6%B2%BB%E7%90%86/1%E3%80%81%E5%85%83%E6%95%B0%E6%8D%AE/1%E3%80%81%E9%87%87%E9%9B%86%E4%BB%BB%E5%8A%A1.html" target="_blank">查看帮助文档</a>

    `,
        type: 'remind', version: '1.0'
    },
    // 元数据管理(库表)
    'meta/unreleased/structured/table': {
        title: '最新元数据 <span class="tip-unbold">—— 库级资产的核心单元维护载体</span>',
        content: `管理表的结构信息、业务描述，可维护表的归属业务域、发布状态，也可更新采集而来的表级元数据。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/4%E3%80%81%E6%95%B0%E6%8D%AE%E6%B2%BB%E7%90%86/1%E3%80%81%E5%85%83%E6%95%B0%E6%8D%AE/3%E3%80%81%E6%9C%80%E6%96%B0%E5%85%83%E6%95%B0%E6%8D%AE.html" target="_blank">查看帮助文档</a>

    `,
        type: 'remind', version: '1.0'
    },

    // 数据质量任务
    'da/dataQuality/dataQualityTasks.list': {
        title: '数据质量任务 <span class="tip-unbold">—— 多维度数据质量监控与评估</span>',
        content: `通过配置质量评测任务，对指定数据表执行完整性、准确性等多维度规则检查，生成质量报告并追踪问题数据。支持灵活调度与历史回溯，帮助用户及时发现数据异常，支撑数据治理闭环管理。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/4%E3%80%81%E6%95%B0%E6%8D%AE%E6%B2%BB%E7%90%86/3%E3%80%81%E6%95%B0%E6%8D%AE%E8%B4%A8%E9%87%8F/1%E3%80%81%E8%B4%A8%E9%87%8F%E4%BB%BB%E5%8A%A1.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

    //  数据资产
    // 资产地图
    'da/daAsset.list': {
        title: '资产地图 <span class="tip-unbold">—— 全域数据资产的统一管理与全景洞察</span>',
        content: `集中管理结构化数据表等各类数据资产，提供资产概览、血缘关系、质量与清洗信息的全景视图。支持自动发现、手动接入与全生命周期治理，实现数据资产的可视、可管、可控，支撑数据高效发现与协同使用。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/5%E3%80%81%E6%95%B0%E6%8D%AE%E8%B5%84%E4%BA%A7/2%E3%80%81%E6%88%91%E7%9A%84%E8%B5%84%E4%BA%A7.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

    // 我的资产
    '/da/assetMartApply.list': {
        title: ' 已授权资产服务',
        content: `集中管理已授权的数据集市资产，可查看交付形态并进入对应的数据预览、API 文档或文件获取入口。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/5%E3%80%81%E6%95%B0%E6%8D%AE%E8%B5%84%E4%BA%A7/2%E3%80%81%E6%88%91%E7%9A%84%E8%B5%84%E4%BA%A7.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 审批工单
    '/da/assetMartAudit.list': {
        title: '权限申请审批',
        content: `集中查看数据集市资产申请记录；管理员可在此处理待审批工单，业务用户可跟踪申请状态。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/5%E3%80%81%E6%95%B0%E6%8D%AE%E8%B5%84%E4%BA%A7/3%E3%80%81%E5%AE%A1%E6%89%B9%E5%B7%A5%E5%8D%95.html" target="_blank">查看帮助文档</a>

    `,
        type: 'remind', version: '1.0'
    },
    // 数据查询
    'da/executeSqlQuery': {
        title: '数据查询 <span class="tip-unbold">—— 自助式多源数据探索与分析</span>',
        content: `提供可视化SQL查询界面，支持对关系型数据库和大数据平台的便捷访问。集成目录导航、语法补全与结果导出功能，帮助用户快速获取数据，满足分析验证、问题排查等场景需求，提升数据使用效率。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/5%E3%80%81%E6%95%B0%E6%8D%AE%E8%B5%84%E4%BA%A7/4%E3%80%81%E6%95%B0%E6%8D%AE%E6%9F%A5%E8%AF%A2.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 资产标签
    'att/attTag.list': {
        title: '标签 <span class="tip-unbold">—— 是数据中台的统一术语体系</span>',
        content: `用于对 <u>数据资产</u> 进行分类、定义和说明，提升数据的可发现性与业务理解一致性。通过集中管理标签的分类、属性及关联资产，帮助您快速查找、理解并治理数据。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/5%E3%80%81%E6%95%B0%E6%8D%AE%E8%B5%84%E4%BA%A7/5%E3%80%81%E8%B5%84%E4%BA%A7%E6%B2%BB%E7%90%86/2%E3%80%81%E8%B5%84%E4%BA%A7%E6%A0%87%E7%AD%BE.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 敏感等级
    'da/daSensitiveLevel/daSensitiveLevel.list': {
        title: '敏感等级 <span class="tip-unbold">—— 数据分级与安全管控的基础</span>',
        content: `定义数据敏感级别，为字段和资产提供分类依据，并与脱敏规则自动关联。在数据预览、查询和输出等场景中，基于等级实施动态脱敏，保障敏感信息的安全与合规使用。
        <a href="${DOCS_BASE_URL}/user/%E6%95%B0%E6%8D%AE%E8%B5%84%E4%BA%A7/%E6%95%B0%E6%8D%AE%E5%AE%89%E5%85%A8/1%E3%80%81%E6%95%8F%E6%84%9F%E7%AD%89%E7%BA%A7.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

    /* 数据服务 */
    // API管理
    'ds/dsApi.list': {
        title: 'API管理 <span class="tip-unbold">—— 数据服务的统一发布与共享</span>',
        content: `支持通过向导式配置或SQL模式快速创建数据API，提供服务转发、权限控制与地理空间服务支持。便于安全、高效地开放和共享平台数据，满足内外部系统集成与应用调用需求。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/6%E3%80%81%E6%95%B0%E6%8D%AE%E6%9C%8D%E5%8A%A1/1%E3%80%81API%20%E7%AE%A1%E7%90%86.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

    // 主题管理
    'att/attTheme.list': {
        title: '主题 <span class="tip-unbold">—— 是 <u>数据资产</u> 分组维度之一，用于后续对数据资产进行主题化标注和分组管理。</span>',
        content: `建议主题体系在平台初期由数据治理团队统一规划，保持主题颗粒度适中、语义明确，避免频繁调整带来管理混乱。
        <a href="${DOCS_BASE_URL}/user/%E5%9F%BA%E7%A1%80%E7%AE%A1%E7%90%86/2%E3%80%81%E4%B8%BB%E9%A2%98%E7%AE%A1%E7%90%86.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 应用管理
    'att/client.list': {
        title: '应用 <span class="tip-unbold">—— 用于对接第三方系统</span>',
        content: `通过创建应用并生成专属密钥，实现对平台API的安全访问与权限控制。您可在此管理应用信息并获取调用凭证，确保服务间安全、可控地集成。
        <a href="https://pro-docs.qdata.tech/user/4%E3%80%81%E6%A8%A1%E5%9D%97%E5%8A%9F%E8%83%BD%E8%AE%B2%E8%A7%A3/6%E3%80%81%E6%95%B0%E6%8D%AE%E6%9C%8D%E5%8A%A1/4%E3%80%81%E5%BA%94%E7%94%A8%E7%AE%A1%E7%90%86.html" target="_blank">查看帮助文档</a>
    `,

        type: 'remind', version: '1.0'
    },
    // 标准分类管理
    'att/attDocumentCat.list': {
        title: '标准分类管理 <span class="tip-unbold">—— 统一归类与高效管理各类数据标准</span>',
        content: `支持对国家标准、行业标准、地方标准、团队标准等各类上传的数据标准进行分类组织。通过构建清晰的分类体系，便于用户快速查找、引用和维护，支撑数据标准的规范化管理和高效复用。
    `,
        type: 'remind', version: '1.0'
    },
    // Data quality categories
    'cat/attQualityCat.list': {
        title: '数据质量类目是什么？',
        content: `数据质量类目用于对 <u>数据质量任务</u> 进行分类管理，帮助您快速定位和组织任务。
        <a href="${DOCS_BASE_URL}/user/%E5%9F%BA%E7%A1%80%E7%AE%A1%E7%90%86/%E7%B1%BB%E7%9B%AE%E7%AE%A1%E7%90%86/4%E3%80%81%E6%95%B0%E6%8D%AE%E8%B4%A8%E9%87%8F%E7%B1%BB%E7%9B%AE.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },
    // 数据服务类目
    'cat/attApiCat.list': {
        title: '数据服务目录是什么？',
        content: `数据服务目录是 <u>数据服务</u> 模块中 API 服务的逻辑分类与目录化管理视图，实现接口资产的结构化组织、便捷检索和统一呈现。
        <a href="${DOCS_BASE_URL}/user/%E5%9F%BA%E7%A1%80%E7%AE%A1%E7%90%86/%E7%B1%BB%E7%9B%AE%E7%AE%A1%E7%90%86/8%E3%80%81%E6%95%B0%E6%8D%AE%E6%9C%8D%E5%8A%A1%E7%9B%AE%E5%BD%95.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

    /* 数据标准 */
    /* 数据资产 */

    'da/fileResource.list': {
        title: '文件管理 <span class="tip-unbold">—— 集中管理各类文件资源</span>',
        content: `用于管理已连接文件源中的文件和文件夹，支持上传、下载、重命名、删除及新建文件夹。
    `,
        type: 'remind', version: '1.0'
    },
    // 数据发现
    'da/discoverytask.list': {
        title: '数据发现 <span class="tip-unbold">—— 自动化识别与追踪元数据</span>',
        content: `通过配置任务自动探查数据库中的表结构、字段信息及变更情况，支持主流关系型数据库的元数据采集与差异监控。可设置调度策略与告警，实现<u>数据资产</u>的自动发现、变更感知，并支持一键登记为正式资产，提升资产治理效率。
        <a href="${DOCS_BASE_URL}/user/%E6%95%B0%E6%8D%AE%E8%B5%84%E4%BA%A7/2%E3%80%81%E6%95%B0%E6%8D%AE%E5%8F%91%E7%8E%B0.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

    // 原子指标，仅新增独立说明，不改变其他业务引导。
    'dm/metricAtomic.list': {
        title: '原子指标 <span class="tip-unbold">—— 自动化分层校验型数仓管理</span>',
        content: '原子指标用于定义基础统计口径，通过来源逻辑表、计算字段、聚合方式和统计时间字段确定计算定义，作为后续指标建模的基础。',
        type: 'remind', version: '1.0'
    },
    // 派生指标：文案按列表原型保留，外观复用业务限定的 remind 类型。
    'dm/metric/derived.list': {
        title: '派生指标 <span class="tip-unbold">—— 自动化分层校验型数仓管理</span>',
        content: '原子指标用于定义最基础的统计口径，通过聚合方式、度量字段和统计时间字段确定计算规则，可作为派生指标和业务分析的基础。',
        type: 'remind', version: '1.0'
    },
    // 资产审核
    'da/daAssetApply.list': {
        title: '资产审核 <span class="tip-unbold">—— 跨项目数据使用的审批控制</span>',
        content: `管理项目对全局数据资产的使用申请，由资产管理员进行审批。通过后资产方可纳入 <u>项目资产</u> 列表，用于 <u>数据研发任务</u>，确保数据使用合规、权限可控，实现资产共享与安全的平衡。
        <a href="${DOCS_BASE_URL}/user/%E6%95%B0%E6%8D%AE%E8%B5%84%E4%BA%A7/4%E3%80%81%E8%B5%84%E4%BA%A7%E5%AE%A1%E6%A0%B8.html" target="_blank">查看帮助文档</a>
    `,
        type: 'remind', version: '1.0'
    },

}
