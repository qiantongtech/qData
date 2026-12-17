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

package tech.qiantong.qdata.module.dm.service.dm;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.api.dm.dto.DmThemeDomainRespDTO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainSaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 主题域管理Service接口
 *
 * @author FXB
 * @date 2026-03-24
 */
public interface IDmThemeDomainService extends IService<DmThemeDomainDO> {

    /**
     * 查询主题域可用的数据板块选项。
     *
     * @return 启用的数据板块列表
     */
    List<DmDataSectionDO> getAvailableDataSections();

    /**
     * 获得主题域管理分页列表
     *
     * @param pageReqVO 分页请求
     * @return 主题域管理分页列表
     */
    PageResult<DmThemeDomainDO> getDmThemeDomainPage(DmThemeDomainPageReqVO pageReqVO);

    /**
     * 创建主题域管理
     *
     * @param createReqVO 主题域管理信息
     * @return 主题域管理编号
     */
    Long createDmThemeDomain(DmThemeDomainSaveReqVO createReqVO);

    /**
     * 更新主题域管理
     *
     * @param updateReqVO 主题域管理信息
     */
    int updateDmThemeDomain(DmThemeDomainSaveReqVO updateReqVO);

    /**
     * 删除主题域管理
     *
     * @param idList 主题域管理编号
     */
    int removeDmThemeDomain(Collection<Long> idList);

    /**
     * 获得主题域管理详情
     *
     * @param id 主题域管理编号
     * @return 主题域管理
     */
    DmThemeDomainDO getDmThemeDomainById(Long id);

    /**
     * 获得全部主题域管理列表
     *
     * @return 主题域管理列表
     */
    List<DmThemeDomainDO> getDmThemeDomainList();

    /**
     * 获得全部主题域管理 Map
     *
     * @return 主题域管理 Map
     */
    Map<Long, DmThemeDomainDO> getDmThemeDomainMap();


    /**
     * 导入主题域管理数据
     *
     * @param importExcelList 主题域管理数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    String importDmThemeDomain(List<DmThemeDomainRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 获取主题域管理列表
     *
     * @param reqVO
     * @return
     */
    List<DmThemeDomainDO> getDmThemeDomainList(DmThemeDomainPageReqVO reqVO);

    /**
     * 生成code
     *
     * @param parentId
     * @param parentCode
     * @return
     */
    String createCode(Long parentId, String parentCode);

    /**
     * 更改指定pid下的所有code
     *
     * @param pid
     */
    void changeCodeByPid(Long pid, String parentCode);

    /**
     * 获取所有有效的列表
     * @return
     */
    List<DmThemeDomainRespDTO> listValid();
}
