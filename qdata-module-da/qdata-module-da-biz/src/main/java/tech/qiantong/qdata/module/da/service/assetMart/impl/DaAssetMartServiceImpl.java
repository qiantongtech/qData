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

package tech.qiantong.qdata.module.da.service.assetMart.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.da.controller.admin.asset.vo.DaAssetRespVO;
import tech.qiantong.qdata.module.da.controller.admin.asset.vo.DaAssetSaveReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetDownLoadFile;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartSaveReqVO;
import tech.qiantong.qdata.module.da.dal.dataobject.asset.DaAssetDO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMart.DaAssetMartDO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartApply.DaAssetmartApplyDO;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartCat.AttAssetMartCatDO;
import tech.qiantong.qdata.module.da.dal.mapper.assetMart.DaAssetMartMapper;
import tech.qiantong.qdata.module.da.dal.mapper.assetMartApply.DaAssetmartApplyMapper;
import tech.qiantong.qdata.module.da.dal.mapper.assetMartCat.AttAssetMartCatMapper;
import tech.qiantong.qdata.module.da.service.asset.IDaAssetService;
import tech.qiantong.qdata.module.da.service.assetMart.IDaAssetMartService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;
import java.util.stream.Collectors;
/**
 * 数据资产集市Service业务层处理
 *
 * @author qdata
 * @date 2026-05-18
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DaAssetMartServiceImpl  extends ServiceImpl<DaAssetMartMapper,DaAssetMartDO> implements IDaAssetMartService {
    @Resource
    private DaAssetMartMapper daAssetMartMapper;

    @Resource
    private IDaAssetService assetService;

    @Resource
    private IDaDatasourceApiService ddaDatasourceApiService;

    @Resource
    private DataSourceFactory dataSourceFactory;

    @Resource
    private DaAssetmartApplyMapper applyMapper;

    @Resource
    private AttAssetMartCatMapper assetMartCatMapper;

    @Override
    public PageResult<DaAssetMartDO> getDaAssetMartPage(DaAssetMartPageReqVO pageReqVO) {
        PageResult<DaAssetMartDO> DaAssetMartDO = daAssetMartMapper.selectPage(pageReqVO);
        //循环DaAssetMartDO 通过assetId查询资产信息
        List<DaAssetMartDO> daAssetMartDOList = DaAssetMartDO.getRows();
        for (DaAssetMartDO daAssetMartDO : daAssetMartDOList) {
            // 从资产表中查询资产信息
            DaAssetRespVO daAssetDO = assetService.getDaAssetById(daAssetMartDO.getAssetId());
            if (daAssetDO != null && StringUtils.isNotBlank(daAssetDO.getTags()) ) {
                    JSONArray tags = JSONArray.parse(daAssetDO.getTags());
                    daAssetDO.setTagIds(
                            tags.stream()
                                    .map(tag -> ((JSONObject) tag).getString("tagId"))
                                    .collect(Collectors.toList())
                    );
                    daAssetDO.setTagNames(
                            tags.stream()
                                    .map(tag -> ((JSONObject) tag).getString("tagName"))
                                    .collect(Collectors.toList())
                    );
            }
            daAssetMartDO.setAssetRespVO(daAssetDO );
        }
        return DaAssetMartDO;
    }

    @Override
    public Long createDaAssetMart(DaAssetMartSaveReqVO createReqVO) {
        DaAssetMartDO dictType = BeanUtils.toBean(createReqVO, DaAssetMartDO.class);

        DaAssetSaveReqVO daAssetSaveReqVO = new DaAssetSaveReqVO();
        daAssetSaveReqVO.setId( dictType.getAssetId() );
        daAssetSaveReqVO.setStatus("2");
        //更新资产状态
        assetService.updateDaAsset(daAssetSaveReqVO);
        //保存集市发布信息
        daAssetMartMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDaAssetMart(DaAssetMartSaveReqVO updateReqVO) {
        // 相关校验

        // 更新数据资产集市
        DaAssetMartDO updateObj = BeanUtils.toBean(updateReqVO, DaAssetMartDO.class);
        return daAssetMartMapper.updateById(updateObj);
    }
    @Override
    public int removeDaAssetMart(Collection<Long> idList) {
        ArrayList<Long> ids = new ArrayList<>();
        //循环资产id 更新资产状态为 1
        for (Long id : idList) {
            DaAssetSaveReqVO daAssetSaveReqVO = new DaAssetSaveReqVO();
            daAssetSaveReqVO.setId(id);
            daAssetSaveReqVO.setStatus("1");
            //更新资产状态
            assetService.updateDaAsset(daAssetSaveReqVO);
            //通过资产id查询集市发布信息
            DaAssetMartDO daAssetMartDO = daAssetMartMapper.selectOne(new LambdaQueryWrapper<DaAssetMartDO>().eq(DaAssetMartDO::getAssetId,id));
            daAssetMartDO.setStatus("5");
            ids.add(daAssetMartDO.getId());
        }

        // 批量删除数据资产集市
        return daAssetMartMapper.deleteBatchIds(ids);
    }

    @Override
    public DaAssetMartDO getDaAssetMartById(Long id) {
        DaAssetMartDO daAssetMartDO = daAssetMartMapper.selectById(id);
        // 从资产集市中查询资产类目信息
        daAssetMartDO.setCatName( assetMartCatMapper.selectById(daAssetMartDO.getCatCode()).getName());
        return daAssetMartDO;
    }

    @Override
    public DaAssetMartDO getDaAssetMartById(Long id,Long userId,Long applyId) {
        // 从资产集市中查询资产信息
        DaAssetMartDO daAssetMartDO = daAssetMartMapper.selectById(id);
        // 从资产集市中查询资产类目信息
        AttAssetMartCatDO catDO= assetMartCatMapper.selectOne(new LambdaQueryWrapper<AttAssetMartCatDO>()
                .eq(AttAssetMartCatDO::getCode, daAssetMartDO.getCatCode()));
        daAssetMartDO.setCatName( catDO!=null?catDO.getName():"" );
        //通过 assetId 查询资产信息
        DaAssetRespVO daAssetDO = assetService.getDaAssetById(daAssetMartDO.getAssetId());
        daAssetMartDO.setAssetRespVO(daAssetDO );
        // 通过 资产集市id和用户id查询状态
        DaAssetmartApplyDO applyDO = null;
        if(applyId!=0){
            applyDO = applyMapper.selectById( applyId );
        }else{
            applyDO = applyMapper.selectOne(new LambdaQueryWrapper<DaAssetmartApplyDO>()
                    .eq(DaAssetmartApplyDO::getAssetMartId, id)
                    .eq(DaAssetmartApplyDO::getApplyPersonId, userId)
                    .orderByDesc(DaAssetmartApplyDO::getCreateTime)
                    .last( "limit 1"));
        }
        if(applyDO == null){
            daAssetMartDO.setStatus("1"); //集市状态--备用
            daAssetMartDO.setApplyStatus("1");//申请人状态
        }else{
            //长期有效
             if("1".equals(applyDO.getApplyType())){
                daAssetMartDO.setStatus(applyDO.getStatus());
                daAssetMartDO.setApplyStatus(applyDO.getStatus());
             }else{
                 Date now = new Date();
                 // 获取当前系统时间，判断当前时间是否在applyDO.getStarttime(), applyDO.getEndtime() 范围内
                 if (!now.before(applyDO.getStarttime())&& !now.after(applyDO.getEndtime()) ) {
                     daAssetMartDO.setStatus(applyDO.getStatus());
                     daAssetMartDO.setApplyStatus(applyDO.getStatus());
                 } else {
                     //如果不在时间范围内，且状态为3，更新状态为1
                     if( "3".equals(applyDO.getStatus())){
                         DaAssetmartApplyDO pdo = new DaAssetmartApplyDO();
                         pdo.setId( applyDO.getId() );
                         pdo.setStatus("6");
                         applyMapper.updateById( pdo);
                         daAssetMartDO.setStatus("6");
                         daAssetMartDO.setApplyStatus("6");
                     }else{
                         daAssetMartDO.setStatus(applyDO.getStatus());
                         daAssetMartDO.setApplyStatus(applyDO.getStatus());
                     }
                 }

             }

        }
        return daAssetMartDO;
    }

    @Override
    public List<DaAssetMartDO> getDaAssetMartList() {
        return daAssetMartMapper.selectList();
    }

    @Override
    public Map<Long, DaAssetMartDO> getDaAssetMartMap() {
        List<DaAssetMartDO> daAssetMartList = daAssetMartMapper.selectList();
        return daAssetMartList.stream()
                .collect(Collectors.toMap(
                        DaAssetMartDO::getId,
                        daAssetMartDO -> daAssetMartDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入数据资产集市数据
         *
         * @param importExcelList 数据资产集市数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDaAssetMart(List<DaAssetMartRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DaAssetMartRespVO respVO : importExcelList) {
                try {
                    DaAssetMartDO daAssetMartDO = BeanUtils.toBean(respVO, DaAssetMartDO.class);
                    Long daAssetMartId = respVO.getId();
                    if (isUpdateSupport) {
                        if (daAssetMartId != null) {
                            DaAssetMartDO existingDaAssetMart = daAssetMartMapper.selectById(daAssetMartId);
                            if (existingDaAssetMart != null) {
                                daAssetMartMapper.updateById(daAssetMartDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + daAssetMartId + " 的数据资产集市记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + daAssetMartId + " 的数据资产集市记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DaAssetMartDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", daAssetMartId);
                        DaAssetMartDO existingDaAssetMart = daAssetMartMapper.selectOne(queryWrapper);
                        if (existingDaAssetMart == null) {
                            daAssetMartMapper.insert(daAssetMartDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + daAssetMartId + " 的数据资产集市记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + daAssetMartId + " 的数据资产集市记录已存在。");
                        }
                    }
                } catch (Exception e) {
                    failureNum++;
                    String errorMsg = "数据导入失败，错误信息：" + e.getMessage();
                    failureMessages.add(errorMsg);
                    log.error(errorMsg, e);
                }
            }
            StringBuilder resultMsg = new StringBuilder();
            if (failureNum > 0) {
                resultMsg.append("很抱歉，导入失败！共 ").append(failureNum).append(" 条数据格式不正确，错误如下：");
                resultMsg.append("<br/>").append(String.join("<br/>", failureMessages));
                throw new ServiceException(resultMsg.toString());
            } else {
                resultMsg.append("恭喜您，数据已全部导入成功！共 ").append(successNum).append(" 条。");
            }
            return resultMsg.toString();
        }

    @Override
    public void assetFileDownload(DaAssetDownLoadFile file, Long userId, HttpServletResponse response) {
        cn.hutool.json.JSONObject jsonObject = new cn.hutool.json.JSONObject();
        jsonObject.put("id", file.getAssetId());
        jsonObject.put("pageNum", 1);
        jsonObject.put("pageSize", 10000);//文件列表导出，最多导出10000条
        Map<String, Object> columnData = assetService.getColumnData(jsonObject);
        List<Map<String, Object>> dataMaskingList = assetService.dataMasking(Long.valueOf(jsonObject.getStr("id")), (List<Map<String, Object>>) columnData.get("tableData"));

        if (columnData == null || columnData.get("tableData") == null) {
            throw new ServiceException("资产数据不存在！");
        }
        // 获取预览数据
        List<Map<String, Object>> tableData = dataMaskingList;
        List<Map<String, Object>> columns = (List<Map<String, Object>>) columnData.get("columns");
        // 根据资产发布类型导出文件
        if ("1".equals(file.getFileType())) {
            // 导出Excel
            exportExcel(response, tableData, columns, file.getAssetName());
        } else if ("2".equals(file.getFileType())) {
            // 导出CSV
            exportCSV(response, tableData, columns, file.getAssetName());
        }

    }

    @Override
    public JSONObject countByStatus(Long userId, DaAssetMartPageReqVO daAssetMart) {
        //通过 userid 查询所有数据集市申请记录
        List<DaAssetmartApplyDO> applyList = applyMapper.selectAllByDaAssetMart(userId, daAssetMart);
        //循环applyList判断status状态不同数量 存入JSONObject
        JSONObject count = new JSONObject();
        count.put("total", applyList.size());
        count.put("notAuthorized", applyList.stream().filter(apply -> apply.getStatus().equals("1")).count());
        count.put("pending", applyList.stream().filter(apply -> apply.getStatus().equals("2")).count());
        count.put("passed", applyList.stream().filter(apply -> apply.getStatus().equals("3")).count());
        count.put("rejected", applyList.stream().filter(apply -> apply.getStatus().equals("4")).count());
        count.put("down", applyList.stream().filter(apply -> apply.getStatus().equals("5")).count());
        count.put("refused", applyList.stream().filter(apply -> apply.getStatus().equals("6")).count());
        return count;
    }

    private void exportExcel(HttpServletResponse response, List<Map<String, Object>> tableData, List<Map<String, Object>> columns, String fileName) {
        try {
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            // 创建工作表
            Sheet sheet = workbook.createSheet(fileName);

            // 创建表头
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < columns.size(); i++) {
                Map<String, Object> column = columns.get(i);
                String field = (String) column.get("field");
                String cn = (String) column.get("cn");
                String columnName = cn != null && !cn.isEmpty() ? cn : field;
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columnName);
            }

            // 填充数据
            for (int i = 0; i < tableData.size(); i++) {
                Map<String, Object> rowData = tableData.get(i);
                Row dataRow = sheet.createRow(i + 1);
                for (int j = 0; j < columns.size(); j++) {
                    Map<String, Object> column = columns.get(j);
                    String field = (String) column.get("field");
                    Object value = rowData.get(field);
                    Cell cell = dataRow.createCell(j);
                    if (value != null) {
                        cell.setCellValue(value.toString());
                    } else {
                        cell.setCellValue("");
                    }
                }
            }

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            // 对文件名进行URL编码以支持中文
            String encodedFileName = java.net.URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename=\"" + encodedFileName + ".xlsx\"");

            // 输出文件
            OutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            outputStream.flush();
            outputStream.close();
            workbook.close();
        } catch (IOException e) {
            log.error("导出Excel失败: {}", e.getMessage(), e);
        }
    }
    private void exportCSV(HttpServletResponse response, List<Map<String, Object>> tableData, List<Map<String, Object>> columns, String fileName) {
        try {
            // 设置响应头
            response.setContentType("text/csv;charset=utf-8");

            // 对文件名进行URL编码以支持中文
            String encodedFileName = java.net.URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename=\"" + encodedFileName + ".csv\"");

            // 构建CSV内容
            StringBuilder csvContent = new StringBuilder();

            // 写入表头
            List<String> headers = new ArrayList<>();
            for (Map<String, Object> column : columns) {
                String field = (String) column.get("field");
                String cn = (String) column.get("cn");
                String columnName = cn != null && !cn.isEmpty() ? cn : field;
                headers.add(columnName);
            }
            csvContent.append(String.join(",", headers)).append("\n");
            // 写入数据
            for (Map<String, Object> row : tableData) {
                List<String> values = new ArrayList<>();
                for (Map<String, Object> column : columns) {
                    String field = (String) column.get("field");
                    Object value = row.get(field);
                    values.add(value != null ? value.toString() : "");
                }
                csvContent.append(String.join(",", values)).append("\n");
            }

            // 写入响应
            response.getWriter().write(csvContent.toString());
            response.getWriter().flush();
        } catch (IOException e) {
            log.error("导出CSV失败: {}", e.getMessage(), e);
        }
    }

    public Long getCountByCatCode(String catCode) {
        return daAssetMartMapper.selectCount(Wrappers.lambdaQuery(DaAssetMartDO.class)
                .likeRight(DaAssetMartDO::getCatCode, catCode));
    }

    @Override
    public Integer removeDaAssetMart(Long id) {
        //将资产发布状态还原
        DaAssetSaveReqVO daAssetSaveReqVO = new DaAssetSaveReqVO();
        daAssetSaveReqVO.setId(id);
        daAssetSaveReqVO.setStatus("1");
        //更新资产状态
        assetService.updateDaAsset(daAssetSaveReqVO);
        //通过资产id查询集市发布信息
        DaAssetMartDO daAssetMartDO = daAssetMartMapper.selectOne(new LambdaQueryWrapper<DaAssetMartDO>().eq(DaAssetMartDO::getAssetId,id).eq(DaAssetMartDO::getStatus,1));
        DaAssetMartSaveReqVO ds= new DaAssetMartSaveReqVO();
        ds.setId(daAssetMartDO.getId() );
        ds.setStatus("5");
        //通过集市id查询所有发布信息
        List<DaAssetmartApplyDO> daAssetApplyDOList = applyMapper.selectList(new LambdaQueryWrapper<DaAssetmartApplyDO>().eq(DaAssetmartApplyDO::getAssetMartId,daAssetMartDO.getId()));
        if(daAssetApplyDOList!=null&&daAssetApplyDOList.size()>0){
            //循环daAssetApplyDOList，将发布状态设置为5
            for (DaAssetmartApplyDO daAssetApplyDO : daAssetApplyDOList) {
                DaAssetmartApplyDO applyDO = new DaAssetmartApplyDO();
                applyDO.setId( daAssetApplyDO.getId() );
                applyDO.setStatus("5");
                applyMapper.updateById(applyDO);
            }
        }
        //更新集市发布信息
        return  this.updateDaAssetMart(ds);
    }

    public void countAssetMarkNum(){
        List<DaAssetDO> daAssetList = assetService.selectAllList();
        //循环每个模型通过sourceId查询数据库连接
        for (DaAssetDO da : daAssetList) {
            DaDatasourceRespDTO daDatasourceDO = ddaDatasourceApiService.getDatasourceById(da.getDatasourceId());
            if (daDatasourceDO != null) {
                DbQueryProperty dbQueryProperty = new DbQueryProperty(daDatasourceDO.getDatasourceType(), daDatasourceDO.getIp(), daDatasourceDO.getPort(), daDatasourceDO.getDatasourceConfig());
                DbQuery dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
                //测试链接
                if (dbQuery.valid()) {
                    int total = dbQuery.countNew(da.getTableName(), dbQueryProperty, "");
                    //数量变化
                    if(total != da.getDataCount()){
                        //只更新dataCount字段，mdmModelDO中其他字段不动
                        DaAssetDO md = new DaAssetDO();
                        md.setId(da.getId());
                        md.setDataCount(Long.valueOf(total));
                        assetService.updateById(md);
                    }
                }
                dbQuery.close();
            }
        }
    }

}
