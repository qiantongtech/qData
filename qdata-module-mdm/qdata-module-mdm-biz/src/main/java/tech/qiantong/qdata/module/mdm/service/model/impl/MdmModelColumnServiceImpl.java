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

package tech.qiantong.qdata.module.mdm.service.model.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.*;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.database.utils.DatabaseUtil;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.module.dp.dal.dataobject.dataElem.DpDataElemCodeDO;
import tech.qiantong.qdata.module.dp.dal.dataobject.dataElem.DpDataElemDO;
import tech.qiantong.qdata.module.dp.dal.mapper.dataElem.DpDataElemCodeMapper;
import tech.qiantong.qdata.module.dp.dal.mapper.dataElem.DpDataElemMapper;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnSaveReqVO;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelColumnDO;
import tech.qiantong.qdata.module.mdm.dal.mapper.model.MdmModelColumnMapper;
import tech.qiantong.qdata.module.mdm.enums.MdmCodeFlagEnum;
import tech.qiantong.qdata.module.mdm.enums.MdmCodeGenTypeEnum;
import tech.qiantong.qdata.module.mdm.enums.MdmColumnTypeEnum;
import tech.qiantong.qdata.module.mdm.enums.MdmPresetFlagEnum;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelColumnService;
import tech.qiantong.qdata.module.mdm.utils.MdmCodeGenerator;

/**
 * 实体模型-字段Service业务层处理
 *
 * @author FXB
 * @date 2026-05-22
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MdmModelColumnServiceImpl extends ServiceImpl<MdmModelColumnMapper, MdmModelColumnDO> implements IMdmModelColumnService {
    private static final String DATA_ELEM_DISABLED = "0";
    private static final String DATA_ELEM_ENABLED = "1";

    @Resource
    private MdmModelColumnMapper mdmModelColumnMapper;

    @Resource
    private DpDataElemMapper dpDataElemMapper;

    @Resource
    private DpDataElemCodeMapper dpDataElemCodeMapper;

    @Override
    public PageResult<MdmModelColumnDO> getMdmModelColumnPage(MdmModelColumnPageReqVO pageReqVO) {
        return mdmModelColumnMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createMdmModelColumn(MdmModelColumnSaveReqVO createReqVO) {
        normalizeDataElemBinding(createReqVO);
        MdmModelColumnDO dictType = BeanUtils.toBean(createReqVO, MdmModelColumnDO.class);
        validateColumnConfiguration(dictType);
        mdmModelColumnMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateMdmModelColumn(MdmModelColumnSaveReqVO updateReqVO) {
        boolean bindingSpecified = normalizeDataElemBinding(updateReqVO);
        MdmModelColumnDO updateObj = BeanUtils.toBean(updateReqVO, MdmModelColumnDO.class);
        MdmModelColumnDO current = mdmModelColumnMapper.selectById(updateObj.getId());
        if (current == null) {
            return 0;
        }
        BeanUtil.copyProperties(updateObj, current, CopyOptions.create().setIgnoreNullValue(true));
        if (bindingSpecified) {
            current.setDataElemId(updateObj.getDataElemId());
            current.setDefaultValue(updateObj.getDefaultValue());
        }
        validateColumnConfiguration(current);
        int updated = mdmModelColumnMapper.updateById(updateObj);
        if (updated > 0 && bindingSpecified) {
            int bindingUpdated = mdmModelColumnMapper.updateDataElemBindingById(
                    updateObj.getId(),
                    updateObj.getDataElemFlag(),
                    updateObj.getDataElemId(),
                    updateObj.getDefaultValue());
            if (bindingUpdated != updated) {
                throw new ServiceException("标准数据元关联更新失败");
            }
        }
        return updated;
    }

    @Override
    public void validateColumnConfiguration(MdmModelColumnDO column) {
        validateNumericDefault(column);
        if (MdmPresetFlagEnum.isYes(column.getPresetFlag())) {
            return;
        }
        String field = "字段[" + StringUtils.defaultIfBlank(column.getCnName(), column.getEngName()) + "]";
        Long dataElemId = column.getDataElemId();
        boolean dataElemEnabled = DATA_ELEM_ENABLED.equals(column.getDataElemFlag())
                || (column.getDataElemFlag() == null && dataElemId != null);
        boolean codeEnabled = MdmCodeFlagEnum.isYes(column.getCodeFlag());
        if (dataElemEnabled && codeEnabled) {
            throw new ServiceException(field + "的标准数据元和编码规则只能启用一个，请关闭其中一项。");
        }
        Long length = column.getColumnLength();
        if (dataElemEnabled) {
            if (dataElemId == null) {
                throw new ServiceException(field + "启用标准数据元时，必须选择标准数据元。");
            }
            int minimumLength = dpDataElemCodeMapper.selectList(Wrappers.lambdaQuery(DpDataElemCodeDO.class)
                            .select(DpDataElemCodeDO::getCodeValue)
                            .eq(DpDataElemCodeDO::getDataElemId, dataElemId.toString()))
                    .stream()
                    .mapToInt(code -> Math.max(1, StringUtils.length(code.getCodeValue())))
                    .max()
                    .orElse(1);
            if (length == null || length < minimumLength) {
                throw new ServiceException(field + "的字典值需要至少 " + minimumLength + " 个字符，请增大属性长度。");
            }
        }
        if (codeEnabled && MdmCodeGenTypeEnum.isAuto(column.getCodeGenType())) {
            String type = StringUtils.trim(column.getColumnType());
            if (!MdmColumnTypeEnum.isStringType(type)) {
                throw new ServiceException(field + "的自动编码需要保存到文本字段，请修改数据类型。");
            }
            int minimumLength = MdmCodeGenerator.getMinimumCodeLength(column);
            if (length == null ? !"TEXT".equalsIgnoreCase(type) : length < minimumLength) {
                throw new ServiceException(field + "的编码需要至少 " + minimumLength + " 个字符，请增大属性长度或缩短编码规则。");
            }
        }
    }

    private void validateNumericDefault(MdmModelColumnDO column) {
        String type = StringUtils.trimToEmpty(column.getColumnType()).toUpperCase(Locale.ROOT);
        String value = StringUtils.trimToNull(column.getDefaultValue());
        if (value == null || "NULL".equalsIgnoreCase(value)
                || (!MdmColumnTypeEnum.isNumberType(type) && !"INT".equals(type))) {
            return;
        }
        String literal = DatabaseUtil.unwrapSqlStringLiteral(value);
        if (DatabaseUtil.isSqlNumericLiteral(literal)) {
            try {
                switch (type) {
                    case "TINYINT":
                        Byte.parseByte(literal);
                        break;
                    case "INT":
                    case "INTEGER":
                        Integer.parseInt(literal);
                        break;
                    case "BIGINT":
                        Long.parseLong(literal);
                        break;
                    default:
                        break;
                }
                return;
            } catch (NumberFormatException ignored) {
                // The value is not an integer within the field's range.
            }
        }
        String field = StringUtils.defaultIfBlank(column.getEngName(), column.getCnName());
        throw new ServiceException("字段[" + field + "]的默认值不符合 " + type + " 类型，请修改或清空默认值。");
    }

    @Override
    public int removeMdmModelColumn(Collection<Long> idList) {
        // 批量删除实体模型-字段
        return mdmModelColumnMapper.deleteBatchIds(idList);
    }

    @Override
    public MdmModelColumnDO getMdmModelColumnById(Long id) {
        return mdmModelColumnMapper.selectById(id);
    }

    @Override
    public List<MdmModelColumnDO> getMdmModelColumnList() {
        return mdmModelColumnMapper.selectList();
    }

    @Override
    public Map<Long, MdmModelColumnDO> getMdmModelColumnMap() {
        List<MdmModelColumnDO> mdmModelColumnList = mdmModelColumnMapper.selectList();
        return mdmModelColumnList.stream()
                .collect(Collectors.toMap(
                        MdmModelColumnDO::getId,
                        mdmModelColumnDO -> mdmModelColumnDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


    /**
     * 导入实体模型-字段数据
     *
     * @param importExcelList 实体模型-字段数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importMdmModelColumn(List<MdmModelColumnRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (MdmModelColumnRespVO respVO : importExcelList) {
            try {
                MdmModelColumnDO mdmModelColumnDO = BeanUtils.toBean(respVO, MdmModelColumnDO.class);
                Long mdmModelColumnId = respVO.getId();
                if (isUpdateSupport) {
                    if (mdmModelColumnId != null) {
                        MdmModelColumnDO existingMdmModelColumn = mdmModelColumnMapper.selectById(mdmModelColumnId);
                        if (existingMdmModelColumn != null) {
                            mdmModelColumnMapper.updateById(mdmModelColumnDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + mdmModelColumnId + " 的实体模型-字段记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + mdmModelColumnId + " 的实体模型-字段记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<MdmModelColumnDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", mdmModelColumnId);
                    MdmModelColumnDO existingMdmModelColumn = mdmModelColumnMapper.selectOne(queryWrapper);
                    if (existingMdmModelColumn == null) {
                        mdmModelColumnMapper.insert(mdmModelColumnDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + mdmModelColumnId + " 的实体模型-字段记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + mdmModelColumnId + " 的实体模型-字段记录已存在。");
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
    public List<MdmModelColumnDO> listByModelId(Long modelId) {
        return mdmModelColumnMapper.selectListByModelId(modelId);
    }

    @Override
    public List<MdmModelColumnDO> listByModelIdAndPresetFlag(Long modelId, String presetFlag) {

        List<MdmModelColumnDO> mdmModelColumnDOS = mdmModelColumnMapper.selectList(new LambdaQueryWrapper<MdmModelColumnDO>()
                .eq(MdmModelColumnDO::getModelId, modelId).eq(MdmModelColumnDO::getPresetFlag, presetFlag));
        //根据字段对象的dataElemId查询数据元素对象
        if(mdmModelColumnDOS!=null && mdmModelColumnDOS.size()>0){
            for (MdmModelColumnDO mdmModelColumnDO : mdmModelColumnDOS) {
                //判断字段对象的dataElemId是否存在数据元素对象
                if(mdmModelColumnDO.getDataElemId()!=null){
                    DpDataElemDO dpDataElemDO = dpDataElemMapper.selectById(mdmModelColumnDO.getDataElemId());
                    mdmModelColumnDO.setDataElemId(dpDataElemDO.getId());
                    mdmModelColumnDO.setDataElemName(dpDataElemDO.getName());
                    mdmModelColumnDO.setDataElemCode(dpDataElemDO.getCode());
                    mdmModelColumnDO.setDataElemEngName(dpDataElemDO.getEngName());
                }

            }
        }

        return mdmModelColumnDOS;

    }

    @Override
    public PageResult<MdmModelColumnDO> listColumnAndDataElem(MdmModelColumnPageReqVO mdmModelColumn) {
        return mdmModelColumnMapper.selectDataElemPage(mdmModelColumn);
    }

    @Override
    public Integer removeDataElem(List<Long> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        int updated = 0;
        for (Long id : list) {
            updated += mdmModelColumnMapper.updateDataElemBindingById(
                    id, DATA_ELEM_DISABLED, null, null);
        }
        return updated;
    }

    /**
     * 校验并规范标准数据元关联。
     *
     * @return 是否显式指定了标准数据元状态；未指定时保持旧接口的更新行为
     */
    private boolean normalizeDataElemBinding(MdmModelColumnSaveReqVO reqVO) {
        String dataElemFlag = reqVO.getDataElemFlag();
        if (dataElemFlag == null) {
            return false;
        }
        if (DATA_ELEM_ENABLED.equals(dataElemFlag)) {
            if (reqVO.getDataElemId() == null) {
                throw new ServiceException("启用标准数据元时必须选择标准数据元");
            }
            return true;
        }
        if (DATA_ELEM_DISABLED.equals(dataElemFlag)) {
            reqVO.setDataElemId(null);
            return true;
        }
        throw new ServiceException("标准数据元状态只能为0或1");
    }

    @Override
    public MdmModelColumnDO getColumnAndDataElemById(Long id) {
      //根据字段id查询字段对象
        MdmModelColumnDO mdmModelColumnDO = mdmModelColumnMapper.selectById(id);
        //根据字段对象的dataElemId查询数据元素对象
        DpDataElemDO dpDataElemDO = dpDataElemMapper.selectById(mdmModelColumnDO.getDataElemId());
        mdmModelColumnDO.setDataElemId(dpDataElemDO.getId());
        mdmModelColumnDO.setDataElemName(dpDataElemDO.getName());
        mdmModelColumnDO.setDataElemCode(dpDataElemDO.getCode());
        mdmModelColumnDO.setDataElemEngName(dpDataElemDO.getEngName());
        return mdmModelColumnDO;
    }

}
