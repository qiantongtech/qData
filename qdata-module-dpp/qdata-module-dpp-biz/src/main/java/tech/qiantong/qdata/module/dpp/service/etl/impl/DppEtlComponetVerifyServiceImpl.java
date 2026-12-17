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

package tech.qiantong.qdata.module.dpp.service.etl.impl;

import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.security.UserGroupInformation;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbObjectType;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.componetVerify.ComponetVerifyReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.componetVerify.ComponetVerifyResult;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.componetVerify.reader.hdfs.HdfsReaderPathReqVO;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlComponetVerifyService;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentFactory;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentItem;
import tech.qiantong.qdata.module.dpp.utils.model.ComponentVerifyErrorData;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

import static org.apache.hadoop.fs.CommonConfigurationKeysPublic.HADOOP_SECURITY_AUTHENTICATION;
import static org.apache.hadoop.security.UserGroupInformation.AuthenticationMethod.KERBEROS;

/**
 * <P>
 * 用途:组件校验service实现类
 * </p>
 *
 * @author: FXB
 * @create: 2026-07-08 15:19
 **/
@Slf4j
@Service
public class DppEtlComponetVerifyServiceImpl implements IDppEtlComponetVerifyService {

    @Resource
    private IDaDatasourceApiService daDatasourceApiService;

    @Resource
    private DataSourceFactory dataSourceFactory;

    @Override
    public ComponetVerifyResult hdfsReaderPath(HdfsReaderPathReqVO req) {
        ComponetVerifyResult result;
        //通过数据源id获取连接信息
        DaDatasourceRespDTO daDatasourceRespDTO = daDatasourceApiService.getDatasourceById(req.getDatasourceId());
        if (daDatasourceRespDTO == null) {
            result = ComponetVerifyResult.error("数据源不存在。");
            return result;
        }

        DbQueryProperty property = new DbQueryProperty(daDatasourceRespDTO.getDatasourceType(), daDatasourceRespDTO.getIp(), daDatasourceRespDTO.getPort(), daDatasourceRespDTO.getDatasourceConfig());
        //文件路径
        String path = req.getPath();
        Configuration conf = new Configuration();
        conf.set("fs.defaultFS", "hdfs://" + property.getHost() + ":" + property.getPort());
        Path targetPath = new Path(path);
        //是否有Kerberos认证，默认false,true
        Boolean haveKerberos = req.getHaveKerberos();
        if (haveKerberos) {
            String kerberosKeytabFilePath = req.getKerberosKeytabFilePath();
            String kerberosPrincipal = req.getKerberosPrincipal();
            if (StringUtils.isNotBlank(kerberosKeytabFilePath) && StringUtils.isNotBlank(kerberosPrincipal)) {
                //设置Kerberos认证
                createKerberosSecureConfiguration(kerberosKeytabFilePath, kerberosPrincipal);
            }
        }
        FileSystem fs = null;
        try {
            fs = FileSystem.get(conf);
            //判断是否存在
            if (fs.exists(targetPath)) {
                result = ComponetVerifyResult.success();
            } else {
                result = ComponetVerifyResult.error("HDFS 文件路径不存在或无读取权限。。");
            }
        } catch (Exception e) {
            result = ComponetVerifyResult.error("HDFS 文件路径不存在或无读取权限。");
        } finally {
            if (fs != null) {
                try {
                    fs.close();
                } catch (Exception e) {

                }
            }
        }
        return result;
    }

    @Override
    public ComponetVerifyResult datasourceConnect(Long datasourceId) {
        ComponetVerifyResult result;
        //获取数据源信息
        DaDatasourceRespDTO daDatasourceRespDTO = daDatasourceApiService.getDatasourceById(datasourceId);
        if (daDatasourceRespDTO == null) {
            result = ComponetVerifyResult.error("数据源不存在。");
            return result;
        }
        //判断状态是否为未启用
        if (!daDatasourceRespDTO.getValidFlag()) {
            return ComponetVerifyResult.error("该数据源未启用，不能使用。");
        }
        //检查连通性
        DbQueryProperty dbQueryProperty = new DbQueryProperty(daDatasourceRespDTO.getDatasourceType(), daDatasourceRespDTO.getIp(), daDatasourceRespDTO.getPort(), daDatasourceRespDTO.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
        try {
            if (dbQuery.valid()) {
                result = ComponetVerifyResult.success();
            } else {
                result = ComponetVerifyResult.error("该数据源未测试通过，不能使用。");
            }
        } catch (Exception e) {
            result = ComponetVerifyResult.error("该数据源未测试通过，不能使用。");
        } finally {
            dbQuery.close();
        }
        return result;
    }

    @Override
    public ComponetVerifyResult targetTableWritable(Long datasourceId, String tableName) {
        if (datasourceId == null || StringUtils.isBlank(tableName)) {
            return ComponetVerifyResult.success();
        }
        DaDatasourceRespDTO datasource = daDatasourceApiService.getDatasourceById(datasourceId);
        if (datasource == null) {
            return ComponetVerifyResult.error("目标数据源不存在。");
        }

        DbQueryProperty property = new DbQueryProperty(datasource.getDatasourceType(), datasource.getIp(),
                datasource.getPort(), datasource.getDatasourceConfig());
        DbQuery dbQuery = dataSourceFactory.createDbQuery(property);
        try {
            if (!dbQuery.valid()) {
                return ComponetVerifyResult.error("目标数据源未测试通过，不能使用。");
            }
            List<DbTable> objects = dbQuery.getTables(property, true);
            DbTable target = objects.stream()
                    .filter(item -> StringUtils.equalsIgnoreCase(item.getTableName(), tableName))
                    .findFirst()
                    .orElse(null);
            if (target != null && DbObjectType.VIEW.equalsIgnoreCase(target.getTableType())) {
                return ComponetVerifyResult.error(
                        "目标对象 " + tableName + " 为数据库视图，视图不能作为数据写入目标。");
            }
            return ComponetVerifyResult.success();
        } catch (Exception e) {
            log.warn("校验目标数据库对象类型失败，datasourceId={}, tableName={}", datasourceId, tableName, e);
            return ComponetVerifyResult.error("无法校验目标对象类型，请检查目标数据源连接和对象权限。");
        } finally {
            dbQuery.close();
        }
    }


    @Override
    public ComponetVerifyResult<ComponentVerifyErrorData> verify(ComponetVerifyReqVO req) {
        ComponetVerifyResult result;
        String componentType = req.getComponentType();
        TaskComponentTypeEnum taskComponentTypeEnum = TaskComponentTypeEnum.findEnumByType(componentType);
        ComponentItem componentItem = ComponentFactory.getComponentItem(componentType);
        //验证参数
        ComponentVerifyErrorData componentVerifyErrorData = new ComponentVerifyErrorData(taskComponentTypeEnum, req.getName());
        componentItem.verify(componentVerifyErrorData, req.getTaskParams());
        if (ComponentVerifyErrorData.isError(componentVerifyErrorData)) {
            result = ComponetVerifyResult.error("检查不通过！", componentVerifyErrorData);
        } else {
            result = ComponetVerifyResult.success("检查通过！");
        }
        return result;
    }

    /**
     * 创建Kerberos认证
     *
     * @param keytab
     * @param principal
     */
    public static void createKerberosSecureConfiguration(String keytab, String principal) {
        Configuration conf = createKerberosSecurityConfiguration();
        UserGroupInformation.setConfiguration(conf);
        try {
            if (!UserGroupInformation.isSecurityEnabled() || UserGroupInformation.getCurrentUser()
                    .getAuthenticationMethod() != KERBEROS || !UserGroupInformation.isLoginKeytabBased()) {
                UserGroupInformation.loginUserFromKeytab(principal, keytab);
                log.info("Login successfully with keytab: {} and principal: {}", keytab, principal);
            } else {
                log.info("The user has already logged in using keytab and principal, no action required");
            }
        } catch (IOException e) {
            log.error("Failed to get either keytab location or principal name in the jdbc executor", e);
        }
    }

    private static Configuration createKerberosSecurityConfiguration() {
        Configuration conf = new Configuration();
        conf.set(HADOOP_SECURITY_AUTHENTICATION, KERBEROS.toString());
        return conf;
    }


}
