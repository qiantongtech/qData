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

package tech.qiantong.qdata.module.da.controller.admin.datasource;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONObject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.core.FileInfo;
import tech.qiantong.qdata.common.database.utils.AesEncryptUtil;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.att.api.project.dto.AttProjectReqDTO;
import tech.qiantong.qdata.module.att.api.project.dto.AttProjectRespDTO;
import tech.qiantong.qdata.module.da.api.datasource.dto.DatasourceCreaTeTableReqDTO;
import tech.qiantong.qdata.module.da.controller.admin.assetColumn.vo.DaAssetColumnRelRuleVO;
import tech.qiantong.qdata.module.da.controller.admin.datasource.vo.*;
import tech.qiantong.qdata.module.da.convert.datasource.DaDatasourceConvert;
import tech.qiantong.qdata.module.da.dal.dataobject.assetColumn.DaAssetColumnDO;
import tech.qiantong.qdata.module.da.dal.dataobject.datasource.DaDatasourceDO;
import tech.qiantong.qdata.module.da.service.asset.IDaAssetService;
import tech.qiantong.qdata.module.da.service.datasource.IDaDatasourceDiagnosisService;
import tech.qiantong.qdata.module.da.service.datasource.IDaDatasourceService;
import tech.qiantong.qdata.module.da.service.datasource.impl.DaDatasourceServiceImpl;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Datasource Controller
 *
 * @author lhs
 * @date 2025-01-21
 */
@Tag(name = "数据源")
@RestController
@RequestMapping("/da/dataSource")
@Validated
@RequiredArgsConstructor
public class DaDatasourceController extends BaseController {
    private final IDaDatasourceService daDatasourceService;
    private final IDaDatasourceDiagnosisService daDatasourceDiagnosisService;
    private final IDaAssetService daAssetService;

    @Operation(summary = "查询数据源列表")
    @PreAuthorize("@ss.hasPermi('da:dataSource:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DaDatasourceRespVO>> list(DaDatasourcePageReqVO daDatasource) {
        PageResult<DaDatasourceDO> page = daDatasourceService.getDaDatasourcePage(daDatasource);
        return CommonResult.success(BeanUtils.toBean(page, DaDatasourceRespVO.class));
    }

    @Operation(summary = "数据集成中排除Kafka并且是当前项目的数据源列表")
    @PreAuthorize("@ss.hasPermi('da:dataSource:list')")
    @GetMapping("/dppNoKafka/list")
    public AjaxResult dppNoKafkaList(DaDatasourcePageReqVO daDatasource) {
        List<DaDatasourceDO> page = daDatasourceService.getDaDatasourceDppNoKafka(daDatasource);
        return AjaxResult.success(BeanUtils.toBean(page, DaDatasourceRespVO.class));
    }

    @Operation(summary = "数据研发中的查询数据源列表")
    @PreAuthorize("@ss.hasPermi('da:dataSource:list')")
    @GetMapping("/dpp/list")
    public CommonResult<PageResult<DaDatasourceRespVO>> dppList(DaDatasourcePageReqVO daDatasource) {
        PageResult<DaDatasourceDO> page = daDatasourceService.getDaDatasourceDppPage(daDatasource);
        return CommonResult.success(BeanUtils.toBean(page, DaDatasourceRespVO.class));
    }

    @Operation(summary = "查询项目列表，让研发模块添加的数据不可选中")
    @PreAuthorize("@ss.hasPermi('da:dataSource:list')")
    @GetMapping("/noDppAdd/list")
    public CommonResult<PageResult<AttProjectRespDTO>> noDppAddList(AttProjectReqDTO pageReqVO) {
        PageResult<AttProjectRespDTO> page = daDatasourceService.getNoDppAddList(pageReqVO);
        return CommonResult.success(page);
    }

    @Operation(summary = "查询数据资产的数据源连接信息")
    @PreAuthorize("@ss.hasPermi('da:asset:list')")
    @GetMapping("/getDataSourceByAsset")
    public AjaxResult getDataSourceByAsset(DaDatasourceRespVO daAsset) {
        List<DaDatasourceDO> daAssetDOS = daDatasourceService.getDataSourceByAsset(daAsset);
        return AjaxResult.success(daAssetDOS);
    }

    @Operation(summary = "查询数据源列表")
    @PreAuthorize("@ss.hasPermi('da:dataSource:list')")
    @GetMapping("/getDaDatasourceList")
    public CommonResult<List<DaDatasourceRespVO>> getDaDatasourceList(DaDatasourcePageReqVO daDatasource) {
        List<DaDatasourceDO> page = daDatasourceService.getDaDatasourceList(daDatasource);
        return CommonResult.success(BeanUtils.toBean(page, DaDatasourceRespVO.class));
    }

    @Operation(summary = "导出数据源列表")
    @PreAuthorize("@ss.hasPermi('da:dataSource:export')")
    @Log(title = "数据源", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DaDatasourcePageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DaDatasourceDO> list = (List<DaDatasourceDO>) daDatasourceService.getDaDatasourcePage(exportReqVO).getRows();
        ExcelUtil<DaDatasourceRespVO> util = new ExcelUtil<>(DaDatasourceRespVO.class);
        util.exportExcel(response, DaDatasourceConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入数据源列表")
    @PreAuthorize("@ss.hasPermi('da:dataSource:import')")
    @Log(title = "数据源", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DaDatasourceRespVO> util = new ExcelUtil<>(DaDatasourceRespVO.class);
        List<DaDatasourceRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = daDatasourceService.importDaDatasource(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数据源详细信息")
    @PreAuthorize("@ss.hasPermi('da:dataSource:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DaDatasourceRespVO> getInfo(@PathVariable("id") Long id) {
        DaDatasourceDO daDatasourceDO = daDatasourceService.getDaDatasourceById(id);
        return CommonResult.success(BeanUtils.toBean(daDatasourceDO, DaDatasourceRespVO.class));
    }

    @Operation(summary = "新增数据源")
    @PreAuthorize("@ss.hasPermi('da:dataSource:add')")
    @Log(title = "数据源", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DaDatasourceSaveReqVO daDatasource) {
        daDatasource.setCreatorId(getUserId());
        daDatasource.setCreateBy(getNickName());
        daDatasource.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(daDatasourceService.createDaDatasource(daDatasource));
    }

    @Operation(summary = "修改数据源")
    @PreAuthorize("@ss.hasPermi('da:dataSource:edit')")
    @Log(title = "数据源", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DaDatasourceSaveReqVO daDatasource) {
        daDatasource.setUpdatorId(getUserId());
        daDatasource.setUpdateBy(getNickName());
        daDatasource.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(daDatasourceService.updateDaDatasource(daDatasource));
    }

    @Operation(summary = "删除数据源")
    @PreAuthorize("@ss.hasPermi('da:dataSource:remove')")
    @Log(title = "数据源", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(daDatasourceService.removeDaDatasource(Arrays.asList(ids)));
    }

    @Operation(summary = "修改数据源状态")
    @PreAuthorize("@ss.hasPermi('da:dataSource:edit')")
    @GetMapping(value = "/editDatasourceStatus/{id}/{status}")
    public AjaxResult editDatasourceStatus(@PathVariable Long id, @PathVariable Long status) {
        Boolean isOk = daDatasourceService.editDatasourceStatus(id, status);
        if (!isOk) {
            return AjaxResult.error("任务状态修改失败，请联系系统管理员");
        }
        return AjaxResult.success("修改成功");
    }

    @Operation(summary = "删除数据源带类型判断是数据资产还是数据研发")
    @PreAuthorize("@ss.hasPermi('da:dataSource:remove')")
    @Log(title = "数据源", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}/{type}")
    public CommonResult<Integer> removeDppOrDa(@PathVariable("ids") Long[] ids, @PathVariable("type") Long type) {
        return CommonResult.toAjax(daDatasourceService.removeDaDatasourceDppOrDa(Arrays.asList(ids), type));
    }

    @Operation(summary = "测试连接")
    @PreAuthorize("@ss.hasPermi('da:dataSource:remove')")
    @Log(title = "测试连接", businessType = BusinessType.DELETE)
    @GetMapping("/clientsTest/{id}")
    public AjaxResult clientsTest(@PathVariable("id") Long ids) {
        return daDatasourceService.clientsTest(ids);
    }


    @Operation(summary = "测试连接")
    @PreAuthorize("@ss.hasPermi('da:dataSource:remove')")
    @Log(title = "测试连接", businessType = BusinessType.DELETE)
    @PostMapping("/clientsTestStatus")
    public AjaxResult clientsTest(@Valid @RequestBody DaDatasourceSaveReqVO daDatasource) {
        return daDatasourceService.clientsTest(daDatasource);
    }

    @Operation(summary = "数据源测试诊断")
    @PreAuthorize("@ss.hasPermi('da:dataSource:edit')")
    @Log(title = "数据源测试诊断", businessType = BusinessType.OTHER,
            isSaveRequestData = false, isSaveResponseData = false)
    @PostMapping("/diagnose")
    public CommonResult<DaDatasourceDiagnosisRespVO> diagnose(
            @RequestBody DaDatasourceDiagnosisReqVO reqVO) {
        return CommonResult.success(daDatasourceDiagnosisService.diagnose(reqVO));
    }


    @Operation(summary = "获取数据源中的表或可读取对象")
    @PreAuthorize("@ss.hasPermi('da:dataSource:query')")
    @GetMapping(value = "/tableList/{id}")
    public AjaxResult getTableList(@PathVariable("id") Long id,
                                   @RequestParam(required = false) String dbName,
                                   @RequestParam(required = false) String schemaName,
                                   @RequestParam(required = false) String tableName,
                                   @RequestParam(defaultValue = "20") Long limit,
                                   @RequestParam(defaultValue = "false") Boolean includeView,
                                   @RequestParam(defaultValue = "false") Boolean includeColumnCount) {
        List<DbTable> tables = daDatasourceService.getDbTables(id,dbName,schemaName, tableName, limit, includeView,includeColumnCount);
        return success(tables);
    }

    @Operation(summary = "获取 TDengine TMQ Topic")
    @PreAuthorize("@ss.hasPermi('da:dataSource:query')")
    @GetMapping(value = "/tdengineTopics/{id}")
    public AjaxResult getTdengineTopics(@PathVariable("id") Long id,
                                        @RequestParam(required = false) String topicName,
                                        @RequestParam(defaultValue = "20") Long limit) {
        return success(daDatasourceService.getTdengineTopics(id, topicName, limit));
    }

    @Operation(summary = "获取 TDengine Topic 输出字段")
    @PreAuthorize("@ss.hasPermi('da:dataSource:query')")
    @GetMapping(value = "/tdengineTopicColumns/{id}")
    public AjaxResult getTdengineTopicColumns(@PathVariable("id") Long id,
                                              @RequestParam String topicName) {
        return success(daDatasourceService.getTdengineTopicColumns(id, topicName));
    }

    @Operation(summary = "获取数据源里面的目录")
    @PreAuthorize("@ss.hasPermi('da:dataSource:query')")
    @GetMapping(value = "/fileList")
    public AjaxResult getFileList(@RequestParam("datasourceId") Long datasourceId,
                                  @RequestParam(required = false) String path,
                                  @RequestParam(required = false) Boolean directory) {
        List<FileInfo> files = daDatasourceService.getAssetFiles(datasourceId, path,directory);
        return success(files);
    }

    @Operation(summary = "向数据源里上传文件")
    @PreAuthorize("@ss.hasPermi('da:dataSource:edit')")
    @PostMapping(value = "/file")
    public AjaxResult uploadFile(@RequestParam("datasourceId") Long datasourceId,
                                 @RequestParam(required = false) String path,
                                 @RequestParam MultipartFile file) {
        daDatasourceService.uploadFile(datasourceId, path, file);
        return success();
    }

    @Operation(summary = "获取数据源里面的数据表的数据字段")
    @PreAuthorize("@ss.hasPermi('da:dataSource:query')")
    @PostMapping(value = "/columnsList")
    public AjaxResult getColumnsList(@RequestBody JSONObject jsonObject) {
        if (Boolean.TRUE.equals(jsonObject.getBool("includeTableModel"))) {
            return success(daDatasourceService.getWarehouseTableMetadata(jsonObject));
        }
        return success(daDatasourceService.getColumnsList(jsonObject));
    }

    @Operation(summary = "SQL解析")
    @PreAuthorize("@ss.hasPermi('da:dataSource:query')")
    @PostMapping("/sqlParse")
    public AjaxResult sqlParse(@RequestBody JSONObject jsonObject) {
        if (StringUtils.isEmpty(jsonObject.getStr("sourceId"))) {
            return AjaxResult.error("请携带数据源!");
        }
        if (StringUtils.isEmpty(jsonObject.getStr("sql"))) {
            return AjaxResult.error("请输入SQL语句!");
        }
        try {
            jsonObject.set("sql", AesEncryptUtil.desEncrypt(jsonObject.getStr("sql")).trim());
        } catch (Exception e) {
            throw new RuntimeException("SQL语句解密异常，请联系管理员！", e);
        }
        List<DbColumn> dbColumnList = daDatasourceService.sqlParse(jsonObject.getStr("sourceId"), jsonObject.getStr("sql"));
        List<DaAssetColumnDO> daAssetColumnDOList = DaDatasourceServiceImpl.convertDbColumns(dbColumnList);
        return AjaxResult.success(daAssetColumnDOList);
    }


    @Operation(summary = "获取数据源里面的数据表的数据字段")
    @PostMapping(value = "/columnsAsAssetColumnList")
    public CommonResult<List<DaAssetColumnDO>> columnsAsAssetColumnList(@RequestBody @Valid DaDatasourceTableVO param) {
        List<DaAssetColumnDO> columns = daDatasourceService.columnsAsAssetColumnList(param.getId(), param.getTableName());
        if (param.getWithRule() == null) {
            return CommonResult.success(columns);
        }
        if (param.getWithRule() != 2 && param.getWithRule() != 1) {
            return CommonResult.success(columns);
        }
        List<DaAssetColumnRelRuleVO> assetColumnRelRuleVOS = daAssetService.listRelRule(param.getId(), param.getTableName(), param.getWithRule().toString());
        if (assetColumnRelRuleVOS.isEmpty()) {
            return CommonResult.success(columns);
        }
        columns.forEach(i -> i.setCleanRuleList(new ArrayList<>()));
        for (DaAssetColumnRelRuleVO vo : assetColumnRelRuleVOS) {
            for (DaAssetColumnDO column : columns) {
                if (column.getColumnName().equalsIgnoreCase(vo.getAssetColumn().getColumnName())) {
                    column.getCleanRuleList().add(vo.getElemRuleRel());
                    break;
                }
            }
        }
        return CommonResult.success(columns);
    }

    @Operation(summary = "创建任务临时表")
    @PostMapping(value = "/createTaskTempTable")
    public AjaxResult createTaskTempTable(@RequestBody Map<String, Object> map) {
        DatasourceCreaTeTableReqDTO daDatasource = daDatasourceService.createTaskTempTable(map);
        return success(daDatasource);
    }


    @Deprecated
    @Operation(summary = "创建任务临时表(EXCEL)")
    @PostMapping(value = "/createTaskTempTableByExcel")
    public AjaxResult createTaskTempTableByExcel(@RequestBody Map<String, Object> map) {
        DatasourceCreaTeTableReqDTO daDatasource = daDatasourceService.createTaskTempTableByExcel(map);
        return success(daDatasource);
    }

    /**
     * 创建任务临时表(非关系型的)
     *
     * @param type       1:excel 2:kafka 具体看ToTableColumnsUtils.Type 枚举
     * @param taskParams 数据
     * @return
     */
    @Operation(summary = "创建任务临时表(非关系型的)")
    @PostMapping(value = "/createTaskTempTable/{type}")
    public AjaxResult createTaskTempTableByExcel(@PathVariable Integer type, @RequestBody Map<String, Object> taskParams) {
        DatasourceCreaTeTableReqDTO daDatasource = daDatasourceService.createTaskTempTableByType(type, taskParams);
        return success(daDatasource);
    }

    @Operation(summary = "")
    @PreAuthorize("@ss.hasPermi('da:dataQuery:list')")
    @GetMapping(value = "/executeSqlQuery")
    public AjaxResult executeSqlQuery(DaDatasourcePageReqVO daDatasource) {
        SysUser sysUser = SecurityUtils.getLoginUser().getUser();
        return success(daDatasourceService.executeSqlQuery(daDatasource, sysUser.getUserId()));
    }


    @Operation(summary = "")
    @PreAuthorize("@ss.hasPermi('da:dataQuery:list')")
    @GetMapping(value = "/exportSqlQueryResult/export")
    public void exportSqlQueryResult(HttpServletResponse response, DaDatasourcePageReqVO daDatasource) {
        daDatasourceService.exportSqlQueryResult(response, daDatasource);
    }

    @Operation(summary = "根据数据源id、库名、模式名及表名查询数据")
    @GetMapping(value = "/executeQuery")
    public AjaxResult executeQuery(DaDatasourcePageReqVO daDatasource) {
        return success(daDatasourceService.executeQuery(daDatasource));
    }

    @Operation(summary = "根据数据源id、库名、模式名及表名列表查询主键列表")
    @PostMapping(value = "/listQueryPrimaryKeys")
    public CommonResult<List<List<String>>> listQueryPk(@RequestBody DaDatasourcePrimaryKeysListReqVO daDatasourcePkListReqVO) {
        return CommonResult.success(daDatasourceService.listQueryPrimaryKeys(daDatasourcePkListReqVO));
    }

}
