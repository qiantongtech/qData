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
 * Store public methods for some node operations
 */
import { DataUri, Shape } from '@antv/x6';
import { History } from '@antv/x6-plugin-history';
import { Export } from '@antv/x6-plugin-export';
import { Selection } from '@antv/x6-plugin-selection';

import '@/styles/common/global.scss'

import { cuPort } from '@/utils/graph';
import useUserStore from "@/store/system/user";

const userStore = useUserStore();
import {
  getNodeUniqueKey,
} from "@/api/dpp/task/index.js";
import sxPng from '@/assets/common/images/img-sx.png';
import xxPng from '@/assets/common/images/img-xx.png';

/**
 * Plug-in usage
 */
export const usePlugins = graph => {
  graph
    .use(
      new History({
        enabled: true
      })
    )
    .use(
      new Selection({
        enabled: true,
        rubberband: true,
        showNodeSelectionBox: true
      })
    )
    .use(new Export());
};
/**
 * Canvas scaling
 * @param {*} graph
 * @returns
 */
export const getCanvasScale = graph => {
  const scaleValue = graph.zoom();
  let result = parseFloat(scaleValue * 100).toFixed(0);
  return result;
};

/**
 * Show connection stubs on nodes
 * @param {*} ports
 * @param {*} show
 */
export const showPorts = (ports, show) => {
  for (let i = 0, len = ports.length; i < len; i = i + 1) {
    ports[i].style.visibility = show ? 'visible' : 'hidden';
  }
};
/**
 * Canvas clear
 */
export const handleRmNodes = graph => {
  graph.clearCells();
};

/**
 * Use graph.fromJSON to restore the data flow graph canvas processed by transNodeData
 */
export const renderGraph = (graph, savedData, width) => {
  graph.clearCells();
  savedData.locations.forEach((location) => {
    const nodeData = savedData.taskDefinitionList.find(item => item.code == location.taskCode);
    if (nodeData) {
      const node = graph.addNode({
        id: location.taskCode, // Use saved ID
        shape: 'cu-data-node',
        x: location.x,
        y: location.y,
        width: width || 320,
        height: 122,
        data: nodeData,
        ports: {
          ...cuPort,
          items: [
            { group: 'top', id: 'port-top' },
            { group: 'bottom', id: 'port-bottom' },
          ]
        }
      });
    }
  });

  // restore edge
  savedData.taskRelationJson.forEach((relation) => {
    if (relation.postNodeCode) {
      if (relation.preNodeCode != 0) {
        graph.addEdge({
          source: {
            cell: relation.preNodeCode,
            port: 'port-bottom',
          },
          target: {
            cell: relation.postNodeCode,
            port: 'port-top',
          },
          data: {
            sourceId: relation.preNodeCode,
            targetId: relation.postNodeCode
          },
          router: {
            name: 'manhattan',
            args: { padding: 10, avoid: true }
          },
          connector: {
            name: 'rounded',
            args: { radius: 8 }
          },
          attrs: {
            line: {
              stroke: '#C4D4E7',  // edge color
              strokeWidth: 1,
              targetMarker: { name: 'classic', size: 6, fill: '#C4D4E7', stroke: '#C4D4E7' },
            }
          },
        });
      }
    }
  });
};
export const fetchNodeUniqueKey = async () => {
  try {
    const response = await getNodeUniqueKey({
      projectCode: userStore.projectCode || "133545087166112",
      projectId: userStore.projectId,
    });
    if (response.code == '200') {
      return response.data;
    }
    return null; // If there is no data, return null
  } catch (error) {
    console.error("Error fetching node unique key:", error);
    return null; // Returns null on error
  }
};

let sxBase64 = '';
let xxBase64 = '';
function convertToBase64(src) {
  return new Promise((resolve, reject) => {
    DataUri.imageToDataUri(src, (err, dataUri) => {
      if (err) reject(err);
      else resolve(dataUri);
    });
  });
}
Promise.all([convertToBase64(sxPng), convertToBase64(xxPng)])
  .then(([sxDataUri, xxDataUri]) => {
    sxBase64 = sxDataUri;
    xxBase64 = xxDataUri;
  });

/**
 * Custom html node
 */
export const useHtmlNode = (node) => {
  Shape.HTML.register({
    shape: 'cu-data-node',
    width: 180,
    height: 60,
    html(cell) {
      const { name: nodeName, createPerson, icon, length, releaseState, taskParams = {} } = cell.getData();

      const htmlContainer = document.createElement('div');
      htmlContainer.setAttribute('class', 'cu-html-container');
      htmlContainer.style.position = 'relative'; // Absolute positioning reference

      const htmlTop = document.createElement('img');
      htmlTop.setAttribute('class', 'cu-html-top');

      let iconSrc = taskParams.icon || icon;

      // Process the icon, if it is base64, use it directly, otherwise convert to base64
      if (iconSrc && iconSrc.startsWith('data:image')) {
        htmlTop.src = iconSrc;
      } else if (iconSrc) {
        DataUri.imageToDataUri(iconSrc, (nu, url) => {
          htmlTop.src = url;
          // Update taskParams.icon
          cell.setData({
            ...cell.getData(),
            taskParams: { ...taskParams, icon: url },
          });
        });
      }

      const htmlText = document.createElement('div');
      htmlText.setAttribute('class', 'cu-html-text');

      if (taskParams.falg) {
        const tagImage = document.createElement('img');
        tagImage.setAttribute('class', 'cu-html-tag-image');
        const isOffline = releaseState == '-2' || releaseState == '0';

        // Directly use the base64 icon converted in advance to ensure that the image is displayed when exporting
        tagImage.src = isOffline ? xxBase64 : sxBase64;
        tagImage.style.position = 'absolute';
        tagImage.style.right = '-3px';
        tagImage.style.top = '0px';

        htmlText.appendChild(tagImage);
      }

      const htmlTitle = document.createElement('div');
      htmlTitle.setAttribute('class', 'cu-html-title');
      htmlTitle.innerText = nodeName;

      htmlText.appendChild(htmlTitle);
      htmlContainer.appendChild(htmlTop);
      htmlContainer.appendChild(htmlText);

      return htmlContainer;
    },
  });
};

/**
 * Update online and offline status
 */
export const updateNodeImage = (cell, releaseState) => {
  const currentData = cell.getData();
  const newData = {
    ...currentData,
    releaseState,
    taskParams: {
      ...currentData.taskParams,
      imagePath: releaseState == '-2' || releaseState == '0' ? xxPng : sxPng,
    },
  };
  cell.setData(newData);
};

export const waitForAllImagesLoaded = (container) => {
  const images = container.querySelectorAll('img')
  const promises = []

  images.forEach((img) => {
    if (img.complete && img.naturalHeight !== 0) {
      return
    }
    promises.push(
      new Promise((resolve) => {
        img.onload = resolve
        img.onerror = resolve
      })
    )
  })

  return Promise.all(promises)
}

export const exportGraphAsPNG = async (
  graph,
  {
    fileName = "流程图",
    width = 1920,
    height = 1080,
    padding = 20,
    quality = 1,
    stylesheet,
  } = {}
) => {
  if (!graph) {
    console.warn("exportGraphAsPNG: graph instance not found");
    return;
  }
  const container = graph.container;
  await waitForAllImagesLoaded(container);
  const defaultStylesheet = `
.cu-html-container {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: flex-start;
  background: white;
  border: 1px solid #ddd;
  border-radius: 2px;
  padding: 8px;
  height: 33px !important;
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
  overflow: hidden;
}

.cu-html-top {
  width: 30px;
  height: 30px;
  margin-right: 10px;
}

.cu-html-text {
  display: flex;
  flex-direction: row;
  align-items: center;
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.cu-html-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
}

.cu-html-tag {
  position: absolute;
  top: 0px;
  right: 5px;
  width: 50px;
  height: 20px;
  line-height: 20px;
  text-align: center;
  font-size: 12px;
  font-weight: bold;
  color: white;
  transform: skewX(-20deg);
  border-radius: 4px;
}
`;

  await graph.exportPNG(fileName, {
    width,
    height,
    padding,
    quality,
    copyStyles: true,
    stylesheet: stylesheet || defaultStylesheet,
  });
};

