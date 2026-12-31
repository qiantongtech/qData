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

export function formatTableVersion(version) {
  return version == null || version === "" ? "-" : `V1.0.${version}`;
}

export function contactColumn(label, nameProp, phoneProp) {
  return {
    label,
    prop: nameProp,
    align: "left",
    width: 120,
    showOverflowTooltip: false,
    list: [
      { prop: nameProp, class: "person-charge-ellipsis" },
      { prop: phoneProp },
    ],
  };
}

export function createTableColumns(td, openDetail, { editable }) {
  const table = "meta.released.structured.table";
  const columns = [
    { label: td("common.texts.number"), prop: "id", sortable: true, width: 72 },
    {
      label: td(`${table}.tableInfo`),
      prop: "tableName",
      align: "left",
      minWidth: 230,
      showOverflowTooltip: false,
      info: {
        title: "tableName",
        desc: "description",
        click: openDetail,
        tag: ({ version, finalVersion }) => formatTableVersion(editable ? version : finalVersion),
      },
    },
    {
      label: td(`${table}.tableComment`),
      prop: "tableComment",
      align: "left",
      minWidth: 160,
    },
    {
      label: td("mc.task.structured.collectionSource"),
      prop: "sourceSystemName",
      slot: "source",
      align: "left",
      minWidth: 175,
      showOverflowTooltip: false,
    },
  ];

  if (editable) {
    columns.unshift({ type: "selection", width: 44 });
    columns.push({
      label: td("common.texts.status"),
      prop: "status",
      slot: "status",
      width: 84,
    });
    columns.push(contactColumn(td("meta.unreleased.structured.table.detail.techLeader"), "techLeaderName", "techLeaderPhone"));
  }

  columns.push(
    contactColumn(
      td(editable ? "meta.unreleased.structured.table.detail.businessLeader" : "mc.task.structured.personCharge"),
      "businessLeaderName",
      "businessLeaderPhone",
    ),
    contactColumn(td("common.texts.updatedBy"), "updateBy", "updatePhoneNumber"),
    contactColumn(td("common.texts.createdBy"), "createBy", "createPhoneNumber"),
    {
      label: td("common.texts.createdTime"),
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      date: true,
      align: "left",
      width: 160,
    },
    { label: td(`${table}.dbName`), prop: "dbName", align: "left", minWidth: 135, hide: true },
    {
      label: td("common.texts.updatedTime"),
      prop: "updateTime",
      sortable: true,
      sortableKey: "update_time",
      date: true,
      align: "left",
      width: 160,
      hide: true,
    },
    {
      label: td("common.texts.operation"),
      slot: "handle",
      fixed: "right",
      width: editable ? 205 : 380,
    },
  );
  return columns;
}
