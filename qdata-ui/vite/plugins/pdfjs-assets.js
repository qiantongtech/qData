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
 * Serves pdf.js runtime assets (CJK cMaps, standard fonts, image-decoder wasm)
 * from node_modules under /pdfjs/, in dev and in the build output, so Chinese
 * PDFs render without reaching a CDN (deployments are often offline).
 */
import fs from 'fs';
import path from 'path';
import { createRequire } from 'module';

const require = createRequire(import.meta.url);
const PUBLIC_PREFIX = 'pdfjs';
const ASSET_DIRS = ['cmaps', 'standard_fonts', 'wasm'];
const MIME = { '.bcmap': 'application/octet-stream', '.wasm': 'application/wasm', '.pfb': 'application/octet-stream', '.ttf': 'font/ttf' };

function pdfjsRoot() {
    return path.dirname(require.resolve('pdfjs-dist/package.json'));
}

export default function createPdfjsAssets() {
    let root;
    return {
        name: 'qdata-pdfjs-assets',
        configResolved() {
            root = pdfjsRoot();
        },
        configureServer(server) {
            server.middlewares.use(`/${PUBLIC_PREFIX}/`, (req, res, next) => {
                const rel = decodeURIComponent((req.url || '').split('?')[0]).replace(/^\/+/, '');
                const [dir] = rel.split('/');
                const file = path.join(root, rel);
                // Only the asset folders, and no path traversal out of them.
                if (!ASSET_DIRS.includes(dir) || !file.startsWith(path.join(root, dir) + path.sep) || !fs.existsSync(file)) {
                    return next();
                }
                res.setHeader('Content-Type', MIME[path.extname(file)] || 'application/octet-stream');
                fs.createReadStream(file).pipe(res);
            });
        },
        generateBundle() {
            for (const dir of ASSET_DIRS) {
                const abs = path.join(root, dir);
                if (!fs.existsSync(abs)) continue;
                for (const name of fs.readdirSync(abs)) {
                    const file = path.join(abs, name);
                    if (!fs.statSync(file).isFile()) continue;
                    this.emitFile({ type: 'asset', fileName: `${PUBLIC_PREFIX}/${dir}/${name}`, source: fs.readFileSync(file) });
                }
            }
        }
    };
}
