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

package tech.qiantong.qdata.module.mc.service.domain.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.BatchDeleteCheck;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.YouBianCodeUtil;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.mc.controller.admin.domain.vo.McDomainPageReqVO;
import tech.qiantong.qdata.module.mc.controller.admin.domain.vo.McDomainSaveReqVO;
import tech.qiantong.qdata.module.mc.dal.dataobject.domain.McDomainDO;
import tech.qiantong.qdata.module.mc.dal.mapper.domain.McDomainMapper;
import tech.qiantong.qdata.module.mc.dal.mapper.metadata.McDbMapper;
import tech.qiantong.qdata.module.mc.service.domain.IMcDomainService;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Business domain Service business layer processing
 *
 * @author qdata
 * @date 2026-02-12
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class McDomainServiceImpl  extends ServiceImpl<McDomainMapper,McDomainDO> implements IMcDomainService {
    @Resource
    private McDomainMapper mcDomainMapper;
    @Resource
    private McDbMapper dbMapper;

    @Override
    public PageResult<McDomainDO> getMcDomainPage(McDomainPageReqVO pageReqVO) {
        return mcDomainMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createMcDomain(McDomainSaveReqVO createReqVO) {
        McDomainDO dictType = BeanUtils.toBean(createReqVO, McDomainDO.class);
        dictType.setCode(createCode(createReqVO.getParentId(), null));
        mcDomainMapper.insert(dictType);
        return dictType.getId();
    }

    public String createCode(Long parentId, String parentCode) {
        String categoryCode = null;
        /*
         * Divided into three situations
         * 1. There is no data in the database. Call YouBianCodeUtil.getNextYouBianCode(null);
         * 2. Add child nodes, no sibling elements YouBianCodeUtil.getSubYouBianCode(parentCode,null);
         * 3. Add child nodes with sibling elements YouBianCodeUtil.getNextYouBianCode(lastCode);
         * */
        //Find similar ones and determine the previous largest code value
        LambdaQueryWrapper<McDomainDO> query = new LambdaQueryWrapper<McDomainDO>()
                .eq(McDomainDO::getParentId, parentId)
                .likeRight(StringUtils.isNotBlank(parentCode), McDomainDO::getCode, parentCode)
                .isNotNull(McDomainDO::getCode)
                .orderByDesc(McDomainDO::getCode);
        List<McDomainDO> list = baseMapper.selectList(query);
        if (list == null || list.size() == 0) {
            if (parentId == 0) {
                //Case 1
                categoryCode = YouBianCodeUtil.getNextYouBianCode(null);
            } else {
                //Case 2
                McDomainDO parent = baseMapper.selectById(parentId);
                categoryCode = YouBianCodeUtil.getSubYouBianCode(parent.getCode(), null);
            }
        } else {
            //Case 3
            categoryCode = YouBianCodeUtil.getNextYouBianCode(list.get(0).getCode());
        }
        return categoryCode;
    }


    @Override
    public int updateMcDomain(McDomainSaveReqVO updateReqVO) {
// //Relevant verification
//
// //Update business domain
//        McDomainDO updateDomainDO = BeanUtils.toBean(updateReqVO, McDomainDO.class);
//        return mcDomainMapper.updateById(updateDomainDO);
        McDomainDO mcDomainDO = mcDomainMapper.selectById(updateReqVO.getId());
        if (mcDomainDO == null) {
            return 0;
        }
        //Determine whether he has chosen himself
        if (mcDomainDO.getId().equals(updateReqVO.getParentId())) {
            throw new ServiceException("mc.error.parent.self", "Cannot select self as parent category");
        }
        // Update business domain management
        McDomainDO updateObj = BeanUtils.toBean(updateReqVO, McDomainDO.class);
        if (Boolean.FALSE.equals(updateReqVO.getValidFlag())) {
            mcDomainMapper.updateValidFlag(mcDomainDO.getCode(), updateReqVO.getValidFlag());
        } else if (Boolean.TRUE.equals(updateReqVO.getValidFlag())) {
            McDomainDO parent = mcDomainMapper.selectById(mcDomainDO.getParentId());
            if (parent != null && Boolean.FALSE.equals(parent.getValidFlag())) {
                throw new ServiceException("mc.error.parent.disabled", "Please enable the parent category first");
            }
        }
        //Modify the judgment of superiors and subordinates
        boolean flag = false;
        if (updateReqVO.getParentId() != null && !mcDomainDO.getParentId().equals(updateReqVO.getParentId())) {
            updateReqVO.setCode(createCode(updateReqVO.getParentId(), null));
            flag = true;
        }

        int i = mcDomainMapper.updateById(updateObj);

        //Determine whether changes have occurred between superiors and subordinates
        if (flag) {
            //Change all subordinates
            changeCodeByPid(updateObj.getId(), updateObj.getCode());
        }

        return i;

    }

    public void changeCodeByPid(Long pid, String parentCode) {
        List<McDomainDO> list = baseMapper.selectList(Wrappers.lambdaQuery(McDomainDO.class)
                .eq(McDomainDO::getParentId, pid)
                .orderByAsc(McDomainDO::getCreateTime));
        if (list != null && !list.isEmpty()) {
            list.forEach(e -> {
                String codeNew = createCode(e.getParentId(), parentCode);
                e.setCode(codeNew);
                baseMapper.updateById(e);
                this.changeCodeByPid(e.getId(), e.getCode());
            });
        }
    }

    @Override
    public int removeMcDomain(Collection<Long> idList) {
        // Delete business domains in batches
       // return mcDomainMapper.deleteBatchIds(idList);
        int count = 0;
        List<McDomainDO> list = baseMapper.selectBatchIds(idList);
        for (McDomainDO one : list) {
//            if (mcTaskApiService.existsByDomainCode(one.getCode())) {
// throw new ServiceException("Referenced by metadata collection and cannot be deleted");
//            }
            if (dbMapper.existsBySourceSystemName(one.getCode())) {
                throw new ServiceException("mc.error.ref.db", "Referenced by database metadata, cannot be deleted");
            }
        }
        for (McDomainDO one : list) {
            count += baseMapper.delete(Wrappers.lambdaQuery(McDomainDO.class)
                    .likeRight(McDomainDO::getCode, one.getCode()));
        }
        return count;
    }

    @Override
    public McDomainDO getMcDomainById(Long id) {
        return mcDomainMapper.selectById(id);
    }

    @Override
    public List<McDomainDO> getMcDomainList(McDomainPageReqVO mcDomain) {
        return mcDomainMapper.selectList(mcDomain);
    }

    @Override
    public Map<Long, McDomainDO> getMcDomainMap() {
        List<McDomainDO> mcDomainList = mcDomainMapper.selectList();
        return mcDomainList.stream()
                .collect(Collectors.toMap(
                        McDomainDO::getId,
                        mcDomainDO -> mcDomainDO,
                        // Keep existing values
                        (existing, replacement) -> existing
                ));
    }

    @Override
    public BatchDeleteCheck<Long> batchDeleteCheck(List<Long> ids) {
        List<McDomainDO> list = baseMapper.selectBatchIds(ids);
        int cannotDeleteCount = 0;
        List<Long> canDeleteIds = new ArrayList<>();
        for (McDomainDO one : list) {
            if (one.getValidFlag()) {
                cannotDeleteCount++;
                continue;
            }
            boolean exists = dbMapper.existsBySourceSystemName(one.getCode());
            if (exists) {
                cannotDeleteCount++;
            } else {
                canDeleteIds.add(one.getId());
            }
        }
        return new BatchDeleteCheck<>(cannotDeleteCount, canDeleteIds);
    }
}
