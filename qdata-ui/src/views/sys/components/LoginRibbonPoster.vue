<!--
  This file is part of qData.

  Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<template>
  <div class="poster-viewport" :lang="locale" :style="{ '--poster-text-image': `url('${posterText}')` }">
    <div class="poster-layout">
      <header class="poster-heading">
        <div class="heading-art" aria-hidden="true"></div>
        <div class="sr-only">
          <h1>qData {{ t('login.poster.title') }}</h1>
          <p>{{ t('login.poster.tagline') }}</p>
          <p>{{ t('login.poster.intro') }}</p>
        </div>
      </header>

      <div class="poster-stage">
        <svg
          class="login-poster"
          viewBox="0 320 2112 1080"
          aria-hidden="true"
        >
          <image :href="backdrop" x="-600" y="-600" width="3312" height="3152" />

          <defs>
            <path v-for="ribbon in ribbons" :id="id + ribbon.name" :key="ribbon.name" :d="ribbon.path" pathLength="100" />
          </defs>
          <g v-for="ribbon in ribbons" :key="ribbon.name" class="ribbon" :style="{ '--delay': ribbon.delay }">
            <use :href="'#' + id + ribbon.name" class="trail" />
            <use :href="'#' + id + ribbon.name" class="streak" />
            <use :href="'#' + id + ribbon.name" class="tip" />
          </g>

          <g v-for="card in cards" :key="card.name" :transform="`translate(${card.x} ${card.y})`">
            <g class="card" :style="{ '--period': card.period, '--delay': card.delay }">
              <image :href="card.image" :width="card.width" :height="card.height" />
              <g v-if="card.titlePatch && locale !== 'zh-CN'">
                <svg
                  :x="card.titlePatch.x" :y="card.titlePatch.y" width="200" height="80"
                  :viewBox="`0 ${card.titlePatch.row * 80} 200 80`"
                >
                  <image :href="labelBackgrounds" width="200" height="320" />
                </svg>
                <g :transform="card.labelPosition">
                  <text class="card-label" :class="card.name">{{ t('login.poster.' + card.name) }}</text>
                </g>
              </g>
            </g>
          </g>
        </svg>
      </div>

      <ul class="poster-features">
        <li v-for="feature in features" :key="feature.title" :style="{ '--icon-gap': feature.gap }">
          <svg class="feature-icon" :viewBox="feature.iconViewBox" aria-hidden="true">
            <image :href="featureIcons" width="2112" height="195" />
          </svg>
          <div
            class="feature-art" aria-hidden="true"
            :style="{ width: feature.captionWidth + 'px', backgroundPositionX: -feature.captionX + 'px' }"
          ></div>
          <div class="sr-only">
            <strong>{{ t('login.poster.' + feature.title) }}</strong>
            <p>{{ t('login.poster.' + feature.detail) }}</p>
          </div>
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { computed, useId } from 'vue';
import { useI18n } from 'vue-i18n';
import backdrop from '@/assets/modules/sys/images/login/ribbon/backdrop.png';
import chinesePosterText from '@/assets/modules/sys/images/login/ribbon/zh-CN/poster-text.png';
import englishPosterText from '@/assets/modules/sys/images/login/ribbon/en-US/poster-text.png';
import japanesePosterText from '@/assets/modules/sys/images/login/ribbon/ja-JP/poster-text.png';
import featureIcons from '@/assets/modules/sys/images/login/ribbon/feature-icons.png';
import labelBackgrounds from '@/assets/modules/sys/images/login/ribbon/card-label-backgrounds.png';
import workflow from '@/assets/modules/sys/images/login/ribbon/card-task-orchestration.png';
import modeling from '@/assets/modules/sys/images/login/ribbon/card-warehouse-modeling.png';
import sql from '@/assets/modules/sys/images/login/ribbon/card-data-development.png';
import ai from '@/assets/modules/sys/images/login/ribbon/card-ai-native.png';
import qdata from '@/assets/modules/sys/images/login/ribbon/card-qdata.png';

const { t, locale } = useI18n({ useScope: 'global' });
const posterTextByLocale = { 'zh-CN': chinesePosterText, 'en-US': englishPosterText, 'ja-JP': japanesePosterText };
const posterText = computed(() => posterTextByLocale[locale.value] ?? chinesePosterText);
const id = useId();
// Coordinates use the original poster's 2112 × 1952 artboard.
const ribbons = [
  {
    name: 'upper', delay: '-0.6s',
    path: 'M960 889 C868 801 920 687 1097 561 S1555 319 1731 322 C1881 322 1982 398 1982 496 C1982 600 1897 657 1790 696 S1457 794 1232 892'
  },
  {
    name: 'middle', delay: '-2s',
    path: 'M1500 586 C1248 576 1057 642 829 741 S553 773 390 789 C297 806 233 872 235 945 C235 1025 303 1085 375 1128 C494 1201 656 1220 890 1193 S1453 1125 1444 1062 C1443 1024 1362 998 1260 987'
  },
  {
    name: 'front', delay: '-3.4s',
    path: 'M1250 984 C1394 1008 1580 1058 1640 1082 C1721 1105 1765 1144 1720 1165 C1667 1191 1461 1173 1230 1206 C1018 1236 873 1326 789 1494'
  }
];

// Each card includes its Chinese lettering. The small patches back the translated SVG labels.
const cards = [
  {
    name: 'sql', image: sql, x: 1331, y: 408, width: 460, height: 328,
    titlePatch: { x: 87, y: 105, row: 0 }, labelPosition: 'translate(94 145) skewY(-6)',
    period: '9.6s', delay: '-1.8s'
  },
  {
    name: 'workflow', image: workflow, x: 387, y: 606, width: 450, height: 277,
    titlePatch: { x: 95, y: 28, row: 1 }, labelPosition: 'translate(98 65) skewY(6)',
    period: '4.8s', delay: '-0.8s'
  },
  {
    name: 'modeling', image: modeling, x: 371, y: 945, width: 403, height: 326,
    titlePatch: { x: 97, y: 27, row: 2 }, labelPosition: 'translate(104 68) skewY(4)',
    period: '4.8s', delay: '-3s'
  },
  {
    name: 'ai', image: ai, x: 1499, y: 764, width: 467, height: 319,
    titlePatch: { x: 127, y: 49, row: 3 }, labelPosition: 'translate(134 111) skewY(-6)',
    period: '9.6s', delay: '-5s'
  },
  {
    name: 'qdata', image: qdata, x: 892, y: 753, width: 442, height: 320,
    period: '9.6s', delay: '-3.2s'
  }
];

// Offsets are CSS pixels in the 600 × 195 localized text sheet, exported at 2x.
const features = [
  { iconViewBox: '133 20 172 166', captionX: 0, captionWidth: 141, gap: 29, title: 'easy', detail: 'easyDetail' },
  { iconViewBox: '789 20 172 166', captionX: 144, captionWidth: 140, gap: 28, title: 'build', detail: 'buildDetail' },
  { iconViewBox: '1430 20 172 166', captionX: 287, captionWidth: 168, gap: 22, title: 'aiNative', detail: 'aiDetail' }
];
</script>

<style scoped>
.poster-viewport {
  position: relative;
  display: grid;
  grid-template: minmax(0, 1fr) / minmax(0, 1fr);
  place-items: center;
  height: 100%;
  overflow: hidden;
  background: linear-gradient(145deg, #ecf2fd, #c9e1fc 52%, #e4eefc);
  color: #102647;
  font-family: system-ui, "PingFang SC", "Microsoft YaHei", sans-serif;
}
.poster-layout {
  /* The illustration and all lettering share the same fixed CSS-pixel scale. */
  --art-width: 928px;
  --unit: calc(var(--art-width) / 2112);
  position: relative;
  display: grid;
  grid-template: minmax(0, 1fr) / minmax(0, 1fr);
  width: clamp(680px, 100%, var(--art-width));
  height: min(100%, calc(1952 * var(--unit)));
  white-space: nowrap;
}
.poster-heading {
  position: absolute;
  z-index: 1;
  top: 8.5%;
  left: 5.49%;
}
.heading-art, .feature-art {
  background-image: var(--poster-text-image);
  background-repeat: no-repeat;
  background-size: 600px 195px;
}
.heading-art { width: 600px; height: 137px; }
.feature-art { flex: none; height: 55px; background-position-y: -140px; }

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  margin: -1px;
  padding: 0;
  overflow: hidden;
  clip-path: inset(50%);
}
.poster-stage { position: absolute; inset: 0; }
.login-poster {
  position: absolute;
  /* The centre of the SVG viewBox is at y=860 in the 1952px reference. */
  top: 44.06%;
  left: clamp(calc(50% - 49px), calc(100% - 408px), 50%);
  transform: translate(-50%, -50%);
  width: var(--art-width);
  display: block;
  height: auto;
  max-width: none;
  overflow: visible;
  fill: #102647;
}
.card-label { font-size: 32px; font-weight: 600; }
.card-label.ai { font-size: 43px; font-weight: var(--qt-font-weight-bold); }
.card-label.sql { font: 26px ui-monospace, monospace; fill: white; }

.poster-features {
  position: absolute;
  z-index: 1;
  bottom: 5.94%;
  justify-self: unsafe center;
  display: grid;
  /* Keep the two gutters from the design even when the poster edges are clipped. */
  grid-template-columns: max-content calc(133 * var(--unit)) max-content calc(122 * var(--unit)) max-content;
  align-items: center;
  width: max-content;
  margin: 0;
  padding: 0;
  list-style: none;
}
.poster-features li {
  grid-row: 1;
  display: flex;
  align-items: center;
  gap: calc(var(--icon-gap) * var(--unit));
}
.poster-features li:nth-child(1) { grid-column: 1; }
.poster-features li:nth-child(2) { grid-column: 3; }
.poster-features li:nth-child(3) { grid-column: 5; }
.poster-features::before, .poster-features::after {
  content: '';
  grid-row: 1;
  justify-self: center;
  width: 1px;
  height: calc(138 * var(--unit));
  background: #c7d8ec;
}
.poster-features::before { grid-column: 2; }
.poster-features::after { grid-column: 4; }
.feature-icon {
  flex: none;
  width: calc(172 * var(--unit));
  height: calc(166 * var(--unit));
}
.ribbon {
  fill: none;
  stroke-linecap: round;
  --period: 4.8s;
}
.ribbon use {
  /* End every dash at the same point so the soft trail follows the bright tip. */
  animation: follow-ribbon var(--period) linear var(--delay) infinite;
}
.trail { stroke-dasharray: 8 122; --start: 8px; --end: -102px; stroke: #a2f2ff; stroke-width: 14; stroke-opacity: .32; }
.streak { stroke-dasharray: 4.5 125.5; --start: 4.5px; --end: -105.5px; stroke: #dcffff; stroke-width: 6; stroke-opacity: .85; }
.tip { stroke-dasharray: .65 129.35; --start: .65px; --end: -109.35px; stroke: white; stroke-width: 5; filter: drop-shadow(0 0 5px #a5fbff); }

.card {
  transform-box: fill-box;
  transform-origin: center;
  animation: float-card var(--period) ease-in-out var(--delay) infinite;
}
@keyframes follow-ribbon {
  from { stroke-dashoffset: var(--start); opacity: 0; }
  4%, 88% { opacity: 1; }
  to { stroke-dashoffset: var(--end); opacity: 0; }
}
@keyframes float-card {
  0%, 100% { transform: translate(-1px, 2px); }
  50% { transform: translate(1px, -10px); }
}
@media (prefers-reduced-motion: reduce) {
  .ribbon { display: none; }
  .card { animation: none; }
}
</style>
