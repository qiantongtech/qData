#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
根据 Apache SeaTunnel v3.0.0 标签的官方文档与源码，生成配置生成器使用的插件能力元数据。

输入：
  1. v3.0.0 标签源码目录（只读，用于读取 docs/en 和连接器源码）；
  2. 由 PluginRuleExtractor 从官方插件 jar 提取的规则目录 seatunnel-3.0.0-plugin-rules.json。

输出（写入第三个参数指定的目录）：
  seatunnel-3.0.0-plugin-capabilities.json

内容：
  - 每个 Source/Sink/Transform 对应的官方文档页面、Key Features 勾选项、文档参数表中的参数名；
  - 文档已声明但 optionRule() 未声明的参数（官方实现与文档的差异，生成器据此放行并标注）；
  - optionRule() 已声明但文档参数表未记载的参数（官方 --check 认可，仅文档缺失，供查阅）；
  - Source 在 BATCH/STREAMING 下的可用性：依据官方 Source#getBoundedness() 实现
    （BATCH 作业中无界 Source 会被官方 FactoryUtil#ensureJobModeMatch 拒绝），
    与配置相关的模式写明需要满足的参数条件；
  - 多表读取、多表写入能力（写入区分官方 SupportMultiTableSink 与引擎按表回退两种方式）。

不修改源码目录，不访问网络。用法：
  python3 -I tools/build_seatunnel_metadata.py <seatunnel-v3.0.0-src> \
      src/main/resources/seatunnel/seatunnel-3.0.0-plugin-rules.json src/main/resources/seatunnel
"""
import json
import os
import re
import sys

SRC, RULES, OUT_DIR = sys.argv[1], sys.argv[2], sys.argv[3]
DOCS = os.path.join(SRC, 'docs', 'en')
CONNECTORS = os.path.join(SRC, 'seatunnel-connectors-v2')

# ------------------------------------------------------------------ Source 运行模式（源码依据）
# 取值：BOTH 随作业模式（BATCH 有界、STREAMING 无界）；BATCH_ONLY 恒为有界或 STREAMING 下抛错；
# STREAMING_ONLY 恒为无界或 BATCH 下抛错；其余为与配置相关的条件。
BOUNDEDNESS = {}
EVIDENCE = {}


def mode(names, value, evidence):
    for n in names.split():
        BOUNDEDNESS[n] = value
        EVIDENCE[n] = evidence


mode('AmazonDocumentDB AmazonDynamoDB AmazonSqs AzureCosmosDB Cassandra Clickhouse Databend Doris '
     'Easysearch Elasticsearch FacebookAds Firebase GoogleAds GoogleBigtable GoogleSheets Hbase Hive '
     'HugeGraph InfluxDB IoTDB IoTDBv2 Jdbc Kudu Maxcompute Milvus MongoDB Neo4j Python Qdrant Redis '
     'Salesforce StarRocks TDengine TikTokAds Typesense',
     'BATCH_ONLY', 'Source#getBoundedness() returns Boundedness.BOUNDED')
mode('BosFile CosFile ObsFile OssJindoFile SftpFile', 'BATCH_ONLY',
     'BaseFileSource#getBoundedness() returns BOUNDED; factory declares no discovery_mode')
mode('Airtable Gitlab Jira Stripe', 'BATCH_ONLY',
     'Source#getBoundedness() throws UnsupportedOperationException outside BATCH')
mode('PostHog', 'BATCH_ONLY', 'PostHogSource#getBoundedness() only supports batch mode')
mode('FakeSource Fluss GraphQL Iceberg Kafka OpenMldb Paimon Prometheus Rocketmq Sls Socket Tablestore '
     'Web3j SNMP', 'BOTH', 'Source#getBoundedness() follows JobMode (BATCH -> BOUNDED, STREAMING -> UNBOUNDED)')
mode('Http Github Klaviyo Lemlist Linear MyHours Notion OneSignal Persistiq Shopify Zendesk', 'BOTH',
     'HttpSource#getBoundedness() follows JobMode; STREAMING polls with poll_interval_millis '
     '(docs/en/connectors/source/Http.md); binary format is BATCH only')
mode('AzureQueueStorage GooglePubSub MQTT RabbitMQ', 'STREAMING_ONLY',
     'Source#getBoundedness() throws when job mode is not STREAMING')
mode('EdgeSocket TiDB-CDC Vitess-CDC', 'STREAMING_ONLY', 'Source#getBoundedness() returns Boundedness.UNBOUNDED')

CDC_INCREMENTAL = 'DB2-CDC MongoDB-CDC MySQL-CDC Opengauss-CDC Oracle-CDC Postgres-CDC SqlServer-CDC'.split()
for n in CDC_INCREMENTAL:
    BOUNDEDNESS[n] = {
        # IncrementalSource#getBoundedness(): stop.mode == NEVER && startup.mode != SNAPSHOT_ONLY -> UNBOUNDED
        'BATCH': {'anyOf': [{'key': 'stop.mode', 'notIn': ['NEVER'], 'default': 'NEVER'},
                            {'key': 'startup.mode', 'in': ['snapshot-only'], 'default': None}]},
        'STREAMING': {'allOf': [{'key': 'stop.mode', 'in': ['NEVER'], 'default': 'NEVER'},
                                {'key': 'startup.mode', 'notIn': ['snapshot-only'], 'default': None}]},
    }
    EVIDENCE[n] = ('connector-cdc-base IncrementalSource#getBoundedness(): UNBOUNDED only when '
                   'stop.mode=NEVER and startup.mode!=snapshot-only; bounded read documented in '
                   'docs/en/connectors/source/MySQL-CDC.md (stop.mode = "specific")')
for n in 'FtpFile GcsFile HdfsFile LocalFile OssFile S3File'.split():
    BOUNDEDNESS[n] = {
        'BATCH': {'allOf': [{'key': 'discovery_mode', 'notIn': ['CONTINUOUS'], 'default': 'ONCE'}]},
        'STREAMING': {'allOf': [{'key': 'discovery_mode', 'in': ['CONTINUOUS'], 'default': 'ONCE'}]},
    }
    EVIDENCE[n] = ('BaseMultipleTableFileSource#getBoundedness(): UNBOUNDED only when '
                   'discovery_mode=CONTINUOUS (docs: discovery_mode, scan_interval)')
BOUNDEDNESS['Pulsar'] = {
    'BATCH': {'allOf': [{'key': 'cursor.stop.mode', 'notIn': ['NEVER'], 'default': 'NEVER'}]},
    'STREAMING': {'allOf': [{'key': 'cursor.stop.mode', 'in': ['NEVER'], 'default': 'NEVER'}]},
}
EVIDENCE['Pulsar'] = 'PulsarSource#getBoundedness(): UNBOUNDED when any stop cursor is NeverStopCursor'

# 多表写入：Sink 类实现 SupportMultiTableSink 时官方合并为 MultiTableSink；否则
# MultipleTableJobConfigParser 回退为按表创建 Sink（"rollback to sink template"），两者均为官方行为。
NATIVE_MULTI_SINK = set(
    'Airtable AmazonDynamoDB Assert BigQuery Clickhouse Console DataHub DeepLake Doris Druid '
    'Elasticsearch EmailSink Feishu Fluss FtpFile GcsFile GoogleBigtable GraphQL Hbase HdfsFile Hive '
    'Http Hudi HugeGraph Iceberg InfluxDB Jdbc Kudu Lance LocalFile Maxcompute MongoDB OssFile '
    'OssJindoFile Paimon Prometheus Pulsar Qdrant Redis S3File SftpFile StarRocks TDengine Typesense '
    'WeChat Zendesk'.split())

# 多表读取依据的参数键。
MULTI_TABLE_KEYS = {'table_list', 'tables_configs', 'table-names', 'table-pattern', 'index_list',
                    'database-names'}

FEATURE_ALIASES = {
    'batch': 'batch', 'stream': 'stream', 'stream processing': 'stream', 'cdc': 'cdc',
    'exactly-once': 'exactly-once', 'exactly once': 'exactly-once',
    'support multiple table read': 'multiTableRead', 'support multiple table reading': 'multiTableRead',
    'multiple table source': 'multiTableRead', 'support multiple table write': 'multiTableWrite',
    'support multiple table sink': 'multiTableWrite', 'multiple table sink': 'multiTableWrite',
    'column projection': 'column-projection', 'parallelism': 'parallelism',
}
DOC_NAME_FIX = {('sink', 'ClickhouseFile.md'): 'ClickhouseFile', ('sink', 'LocalFile.md'): 'LocalFile',
                ('sink', 'ObsFile.md'): 'ObsFile', ('sink', 'Rabbitmq.md'): 'RabbitMQ',
                ('sink', 'S3-Redshift.md'): 'S3Redshift', ('sink', 'SftpFile.md'): 'SftpFile'}
KEY_RE = re.compile(r'^[A-Za-z_][\w.\-]*$')


def doc_pages(kind, names):
    """读取 docs/en/<kind> 页面，返回 {插件名小写: [页面信息]}。"""
    base = os.path.join(DOCS, 'connectors', kind) if kind != 'transform' else os.path.join(DOCS, 'transforms')
    result = {}
    for fn in sorted(os.listdir(base)):
        if not fn.endswith('.md'):
            continue
        text = open(os.path.join(base, fn), encoding='utf-8').read()
        plugin = DOC_NAME_FIX.get((kind, fn))
        if plugin is None:
            block = 'transform' if kind == 'transform' else kind
            found = []
            for m in re.finditer(r'(?ms)^\s*%s\s*\{\s*\n(.*?)^\}' % block, text):
                found += re.findall(r'^\s{2,4}([A-Za-z][\w-]*)\s*\{', m.group(1), re.M)
            known = [n for n in found if n.lower() in names]
            if not known:
                continue
            plugin = max(set(known), key=known.count)
        features = {}
        for m in re.finditer(r'^- \[([ xX])\] \[?([^\]\n(]+)', text, re.M):
            key = FEATURE_ALIASES.get(m.group(2).strip().lower())
            if key:
                features[key] = m.group(1).lower() == 'x'
        options = []
        in_option_table = False
        for line in text.splitlines():
            if not line.startswith('|'):
                in_option_table = False
                continue
            cells = [c.strip().lower() for c in line.strip().strip('|').split('|')]
            if not in_option_table:
                # 只解析参数表：表头同时包含类型列以及必填或默认值列。
                if any(c in ('type', 'data type') for c in cells) and any(
                        c in ('required', 'default', 'default value', 'is required') for c in cells):
                    in_option_table = True
                continue
            if set(cells[0]) <= set('-: '):
                continue
            cell = line.split('|')[1].strip().strip('`').strip()
            cell = re.sub(r'\[([^\]]+)\]\([^)]*\)', r'\1', cell).strip('`').strip()
            if KEY_RE.match(cell):
                options.append(cell)
        result.setdefault(plugin.lower(), []).append(
            {'page': 'docs/en/' + os.path.relpath(os.path.join(base, fn), DOCS).replace(os.sep, '/'),
             'features': features, 'options': sorted(set(options))})
    return result


def rule_keys(rule):
    keys = set()
    for o in rule['optional']:
        keys.add(o['key'])
        keys.update(o.get('fallbackKeys', []))
    for q in rule['required']:
        for o in q['options']:
            keys.add(o['key'])
            keys.update(o.get('fallbackKeys', []))
    for cr in rule['conditionRules']:
        keys |= rule_keys(cr['rule'])
    for c in rule['valueConstraints']:
        while c:
            keys.add(c['option']['key'])
            c = c.get('next')
    return keys


def collect_declared(rule, keys):
    """optionRule 中声明的参数正式键（不含备用键）。"""
    for o in rule['optional']:
        keys.add(o['key'])
    for q in rule['required']:
        for o in q['options']:
            keys.add(o['key'])
    for cr in rule['conditionRules']:
        collect_declared(cr['rule'], keys)


# 官方 ConfigValidator 的公共键及其子键，文档表中的这些名称不属于插件差异。
COMMON_KEYS = {'plugin_name', 'plugin_input', 'plugin_output', 'source_table_name', 'result_table_name',
               'parallelism', 'schema', 'catalog', 'dag-parsing.mode', 'metadata.datasource_id',
               'common-options'}


def main():
    catalog = json.load(open(RULES, encoding='utf-8'))
    out = {'seatunnelVersion': catalog['seatunnelVersion'],
           'source': 'Apache SeaTunnel v3.0.0 tag: docs/en and connector source code', 'plugins': []}
    names = {}
    for p in catalog['plugins']:
        names.setdefault(p['type'], set()).add(p['name'].lower())
    pages = {k: doc_pages(k, names.get(k, set())) for k in ('source', 'sink', 'transform')}
    for p in catalog['plugins']:
        kind, name = p['type'], p['name']
        docs = pages[kind].get(name.lower(), [])
        keys = rule_keys(p['rule'])
        documented = sorted(set(k for d in docs for k in d['options']))
        undeclared = [k for k in documented
                      if k not in keys and k not in COMMON_KEYS and not any(k.startswith(c + '.') for c in keys | COMMON_KEYS)]
        features = {}
        for d in docs:
            for k, v in d['features'].items():
                features[k] = features.get(k, False) or v
        declared = set()
        collect_declared(p['rule'], declared)
        not_documented = sorted(k for k in declared if docs and k not in documented
                                and not any(k.startswith(d + '.') for d in documented))
        item = {'type': kind, 'name': name, 'docs': [d['page'] for d in docs], 'features': features,
                'documentedOptionsNotInRule': undeclared, 'ruleOptionsNotDocumented': not_documented}
        if kind == 'source':
            b = BOUNDEDNESS.get(name)
            if b is None:
                raise SystemExit('No boundedness evidence for source ' + name)
            if b == 'BOTH':
                item['modes'] = {'BATCH': True, 'STREAMING': True}
            elif b == 'BATCH_ONLY':
                item['modes'] = {'BATCH': True, 'STREAMING': False}
            elif b == 'STREAMING_ONLY':
                item['modes'] = {'BATCH': False, 'STREAMING': True}
            else:
                item['modes'] = b
            item['modeEvidence'] = EVIDENCE[name]
            mt_keys = sorted((keys | set(documented)) & MULTI_TABLE_KEYS)
            item['multiTableRead'] = bool(mt_keys) or features.get('multiTableRead', False)
            item['multiTableEvidence'] = mt_keys or (['docs: support multiple table read'] if item['multiTableRead'] else [])
        elif kind == 'sink':
            item['multiTableWrite'] = 'native' if name in NATIVE_MULTI_SINK else 'per-table'
        out['plugins'].append(item)
    path = os.path.join(OUT_DIR, 'seatunnel-3.0.0-plugin-capabilities.json')
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(out, f, ensure_ascii=False, indent=2)
        f.write('\n')
    print('written', path)


if __name__ == '__main__':
    main()
