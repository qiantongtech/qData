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

// open-file-viewer plugin set used by QtFilePreview.
import {
    archivePlugin,
    audioPlugin,
    imagePlugin,
    ofdPlugin,
    officePlugin,
    pdfPlugin,
    textPlugin,
    videoPlugin
} from '@open-file-viewer/core';
import workerSrc from 'pdfjs-dist/build/pdf.worker.min.mjs?url';
import legacyWorkerSrc from 'pdfjs-dist/legacy/build/pdf.worker.min.mjs?url';

// Served by vite/plugins/pdfjs-assets.js; needed for CJK text in PDFs without embedded fonts.
const PDFJS_ASSETS = `${import.meta.env.BASE_URL}pdfjs/`;

const pdfOptions = {
    workerSrc,
    legacyWorkerSrc,
    cMapUrl: `${PDFJS_ASSETS}cmaps/`,
    cMapPacked: true,
    standardFontDataUrl: `${PDFJS_ASSETS}standard_fonts/`,
    wasmUrl: `${PDFJS_ASSETS}wasm/`
};

let plugins;

/** Plugins are matched in order: office before text so csv/tsv open as a sheet. */
export function getPreviewPlugins() {
    if (!plugins) {
        plugins = [
            imagePlugin(),
            pdfPlugin(pdfOptions),
            officePlugin({ pdf: pdfOptions }),
            ofdPlugin(),
            archivePlugin(),
            videoPlugin(),
            audioPlugin(),
            textPlugin()
        ];
    }
    return plugins;
}
