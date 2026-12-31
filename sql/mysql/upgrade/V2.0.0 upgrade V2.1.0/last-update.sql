-- 资源管理升级脚本，在 qData 基础库初始化完成后执行。

-- 创建资源管理表。
CREATE TABLE IF NOT EXISTS att_resource (
    id BIGINT AUTO_INCREMENT NOT NULL PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(128) NOT NULL COMMENT '资源名称',
    resource_type VARCHAR(16) NOT NULL COMMENT '资源类型，例如 FILE（普通文件）、JAR（Java 归档）',
    usage_type VARCHAR(16) COMMENT 'JAR 用途，TASK_JAR 为任务包，UDF_JAR 为函数包',
    engine_type VARCHAR(16) NOT NULL COMMENT '计算引擎，SPARK、FLINK 或 NONE（无归属引擎）',
    scope VARCHAR(16) NOT NULL COMMENT '资源范围，PUBLIC 为公共资源，PROJECT 为项目资源',
    project_id BIGINT COMMENT '所属项目ID，公共资源为空',
    project_code VARCHAR(32) COMMENT '所属项目编码',
    project_key BIGINT DEFAULT 0 NOT NULL COMMENT '资源范围键，公共资源为 0，项目资源为项目ID',
    name_archive_id BIGINT DEFAULT 0 NOT NULL COMMENT '名称归档标识，未删除时为 0，删除时记录资源ID',
    current_version_id BIGINT COMMENT '当前资源版本ID',
    owner_id BIGINT NOT NULL COMMENT '资源责任人ID',
    description VARCHAR(256) COMMENT '资源描述',
    valid_flag CHAR(1) DEFAULT '1' NOT NULL COMMENT '启用状态，1启用，0禁用',
    del_flag CHAR(1) DEFAULT '0' NOT NULL COMMENT '逻辑删除标志，0未删除，1已删除',
    creator_id BIGINT COMMENT '创建人ID',
    create_by VARCHAR(64) COMMENT '创建人名称',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater_id BIGINT COMMENT '更新人ID',
    update_by VARCHAR(64) COMMENT '更新人名称',
    update_time TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(512) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源管理表';

-- 创建资源文件版本表。
CREATE TABLE IF NOT EXISTS att_resource_version (
    id BIGINT AUTO_INCREMENT NOT NULL PRIMARY KEY COMMENT '主键ID',
    resource_id BIGINT NOT NULL COMMENT '所属资源ID',
    version_no INT NOT NULL COMMENT '资源内的版本序号',
    file_name VARCHAR(255) NOT NULL COMMENT '上传时的原始文件名',
    file_type VARCHAR(20) COMMENT '自动识别或用户填写的文件类型',
    file_source VARCHAR(16) DEFAULT 'LOCAL' NOT NULL COMMENT '文件来源，LOCAL 表示本地上传',
    storage_path VARCHAR(128) NOT NULL COMMENT '资源文件的实际存储路径',
    file_size BIGINT NOT NULL COMMENT '文件大小，单位为字节',
    sha256 VARCHAR(64) NOT NULL COMMENT '文件内容的 SHA-256 摘要',
    main_class VARCHAR(255) COMMENT '从任务 JAR 中识别出的入口类',
    status VARCHAR(16) NOT NULL COMMENT '版本状态，UPLOADING 为上传中，READY 为就绪，FAILED 为失败',
    change_note VARCHAR(512) COMMENT '版本变更说明',
    valid_flag CHAR(1) DEFAULT '1' NOT NULL COMMENT '版本有效标志，1有效，0无效',
    del_flag CHAR(1) DEFAULT '0' NOT NULL COMMENT '逻辑删除标志，0未删除，1已删除',
    creator_id BIGINT COMMENT '创建人ID',
    create_by VARCHAR(64) COMMENT '创建人名称',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater_id BIGINT COMMENT '更新人ID',
    update_by VARCHAR(64) COMMENT '更新人名称',
    update_time TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(512) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源文件版本表';

-- 创建资源自定义函数表。
CREATE TABLE IF NOT EXISTS att_resource_function (
    id BIGINT AUTO_INCREMENT NOT NULL PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(64) NOT NULL COMMENT '函数名称',
    engine_type VARCHAR(16) NOT NULL COMMENT '函数所属计算引擎',
    class_name VARCHAR(255) NOT NULL COMMENT '函数实现类的全限定名',
    function_type VARCHAR(16) NOT NULL COMMENT '函数类型，SCALAR 为标量函数，TABLE 为表函数，AGGREGATE 为聚合函数',
    resource_id BIGINT NOT NULL COMMENT '函数所属资源ID',
    version_id BIGINT NOT NULL COMMENT '函数使用的资源版本ID',
    usage_example VARCHAR(1024) COMMENT '函数调用示例',
    valid_flag CHAR(1) DEFAULT '1' NOT NULL COMMENT '启用状态，1启用，0禁用',
    del_flag CHAR(1) DEFAULT '0' NOT NULL COMMENT '逻辑删除标志，0未删除，1已删除',
    creator_id BIGINT COMMENT '创建人ID',
    create_by VARCHAR(64) COMMENT '创建人名称',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater_id BIGINT COMMENT '更新人ID',
    update_by VARCHAR(64) COMMENT '更新人名称',
    update_time TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(512) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源自定义函数表';

-- 创建任务资源引用表。
CREATE TABLE IF NOT EXISTS att_resource_ref (
    id BIGINT AUTO_INCREMENT NOT NULL PRIMARY KEY COMMENT '主键ID',
    task_id BIGINT NOT NULL COMMENT '引用资源的任务ID',
    project_id BIGINT NOT NULL COMMENT '任务所属项目ID',
    ref_type VARCHAR(16) NOT NULL COMMENT '引用类型，MAIN_JAR 为主包，DEPEND_JAR 为依赖包，FUNCTION 为函数',
    resource_id BIGINT NOT NULL COMMENT '被引用的资源ID',
    version_id BIGINT NOT NULL COMMENT '被引用的资源版本ID',
    function_id BIGINT COMMENT '被引用的函数ID，仅函数引用时使用',
    valid_flag CHAR(1) DEFAULT '1' NOT NULL COMMENT '引用有效标志，1有效，0无效',
    del_flag CHAR(1) DEFAULT '0' NOT NULL COMMENT '逻辑删除标志，0未删除，1已删除',
    creator_id BIGINT COMMENT '创建人ID',
    create_by VARCHAR(64) COMMENT '创建人名称',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater_id BIGINT COMMENT '更新人ID',
    update_by VARCHAR(64) COMMENT '更新人名称',
    update_time TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(512) COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务资源引用表';
