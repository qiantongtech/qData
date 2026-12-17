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
  <defs>
    <!-- 吊屏、积木和金属配件共用的材质 -->
    <linearGradient :id="prefix + 'plate'" x1=".46" y1=".08" x2=".53" y2="1">
      <stop stop-color="#efefef" />
      <stop offset=".5" stop-color="#ebebeb" />
      <stop offset="1" stop-color="#eeeeee" />
    </linearGradient>
    <linearGradient :id="prefix + 'badge'" x1=".2" y1="0" x2=".81" y2="1">
      <stop stop-color="#cecece" />
      <stop offset=".45" stop-color="#bcbcbc" />
      <stop offset="1" stop-color="#a3a3a3" />
    </linearGradient>
    <linearGradient :id="prefix + 'porcelain'" x1=".18" y1="0" x2=".73" y2="1">
      <stop stop-color="#fff" />
      <stop offset=".37" stop-color="#eee" />
      <stop offset=".81" stop-color="#cecece" />
      <stop offset="1" stop-color="#a9a9a9" />
    </linearGradient>
    <linearGradient :id="prefix + 'chrome'">
      <stop stop-color="#bcbcbc" />
      <stop offset=".1" stop-color="#e4e4e4" />
      <stop offset=".35" stop-color="#fafafa" />
      <stop offset=".56" stop-color="#e6e6e6" />
      <stop offset=".9" stop-color="#aaa" />
      <stop offset="1" stop-color="#c1c1c1" />
    </linearGradient>
    <linearGradient :id="prefix + 'edge'" x1=".25" y1=".04" x2=".67" y2="1">
      <stop stop-color="#ccc" />
      <stop offset=".3" stop-color="#aaa" />
      <stop offset="1" stop-color="#d4d4d4" />
    </linearGradient>
    <linearGradient :id="prefix + 'glass'" x1="0" y1=".2" x2=".8" y2="1">
      <stop stop-color="#fbfbfb" />
      <stop offset="1" stop-color="#e0e0e0" />
    </linearGradient>
    <radialGradient :id="prefix + 'contact'">
      <stop stop-color="#555" stop-opacity=".5" />
      <stop offset=".4" stop-color="#666" stop-opacity=".23" />
      <stop offset="1" stop-color="#666" stop-opacity="0" />
    </radialGradient>

    <!-- 吊屏图标 -->
    <path :id="prefix + 'star'" d="M0-16L5-5 17-4 8 4 10 16 0 11-10 16-8 4-17-4-5-5Z" />
    <path :id="prefix + 'shine'" d="M0-18Q2-2 16 0Q2 2 0 18Q-2 2-16 0Q-2-2 0-18Z" />
    <g :id="prefix + 'mark1'">
      <circle cx="32" cy="32" r="24" />
      <ellipse cx="32" cy="32" rx="11" ry="24" />
      <path d="M9 32H55" />
    </g>
    <g :id="prefix + 'mark2'">
      <rect x="10" y="12" width="44" height="33" rx="4" />
      <path d="M5 52H59M23 28L30 35L42 22" />
    </g>
    <g :id="prefix + 'mark3'">
      <circle cx="32" cy="32" r="24" />
      <path d="M32 17V32L43 38" />
    </g>
    <g :id="prefix + 'mark4'">
      <path d="M26 26H10V10H26ZM54 26H38V10H54ZM26 54H10V38H26ZM54 54H38V38H54Z" />
    </g>

    <!-- 催更时的表情和提示 -->
    <g :id="prefix + 'mood1'">
      <path d="M5 26Q14 9 23 26M41 26Q50 9 59 26M16 39Q32 61 48 39" />
    </g>
    <g :id="prefix + 'mood2'">
      <path d="M13 17V29M51 17V29M16 42Q32 52 48 42" stroke-width="7.4" />
      <path d="M58 1Q67 13 59 14Q52 14 58 1" fill="currentColor" stroke="none" />
    </g>
    <g :id="prefix + 'mood3'">
      <path d="M3 17L20 10M43 10L56 15M13 24V31M46 24V31M15 49Q29 35 43 49" />
      <path d="M59 22C41 47 74 47 59 22Z" fill="currentColor" stroke="none" />
    </g>
    <g :id="prefix + 'mood4'">
      <path d="M3 10L24 23M61 10L40 23M16 22V28M48 22V28M9 48L18 40L27 47L36 40L46 47L55 41" />
    </g>
    <g :id="prefix + 'mood5'">
      <path d="M1 8L21 21L1 27M63 8L43 21L63 27" />
      <path d="M15 53Q18 36 32 36Q46 36 49 53Z" stroke-width="6" />
    </g>
    <g :id="prefix + 'mood6'">
      <path d="M4 14L22 31M22 14L4 31M42 14L60 31M60 14L42 31M19 48Q25 41 31 48T45 48" />
    </g>
    <radialGradient :id="prefix + 'vaporFill'" cx=".32" cy=".27" r=".78">
      <stop stop-color="#fff" />
      <stop offset=".44" stop-color="#f0f0f0" />
      <stop offset=".82" stop-color="#d6d6d6" />
      <stop offset="1" stop-color="#c6c6c6" />
    </radialGradient>
    <g :id="prefix + 'puff'">
      <circle r="25" :fill="urlFor('vaporFill')" />
      <circle cx="-16" cy="5" r="16" :fill="urlFor('vaporFill')" />
      <circle cx="17" cy="4" r="14" :fill="urlFor('vaporFill')" />
    </g>
    <path :id="prefix + 'zap'" d="M-5-26L-14 2L-2 1L-6 26L14-9L2-7L12-26Z" :fill="urlFor('edge')" />
    <g :id="prefix + 'stress'" stroke="#929292" stroke-width="5.6" stroke-linecap="round" fill="none">
      <path d="M-18-5Q-5-5-5-18 M5-18Q5-5 18-5M-18 5Q-5 5-5 18M5 18Q5 5 18 5" />
    </g>

    <!-- 桌铃、咖啡和积木 -->
    <g :id="prefix + 'foot'">
      <ellipse cx="14" cy="-2" rx="83" ry="17" :fill="urlFor('contact')" opacity=".73" />
      <ellipse cx="1" cy="-3" rx="57" ry="10" :fill="urlFor('contact')" opacity=".83" />
    </g>
    <g :id="prefix + 'bellMetal'">
      <ellipse cx="0" cy="-13" rx="52" ry="12" :fill="urlFor('edge')" />
      <path d="M-53-24V-14C-53 6 53 6 53-14V-24Z" :fill="urlFor('chrome')" stroke="#b9b9b9" stroke-width="1" />
      <ellipse cy="-24" rx="53" ry="11" :fill="urlFor('porcelain')" stroke="#fdfdfd" stroke-width="1.2" />
      <path
        d="M-45-29C-44-87 44-87 45-29C43-13-43-13-45-29"
        :fill="urlFor('chrome')"
        stroke="#c4c4c4"
        stroke-width="1.4"
      />
      <path d="M-42-32C-26-25 18-23 43-32" fill="none" stroke="#fff" stroke-width="2.1" opacity=".72" />
      <ellipse cy="-70" rx="15" ry="4" :fill="urlFor('contact')" />
    </g>
    <g :id="prefix + 'buttonCap'">
      <rect x="-5" y="-86" width="10" height="16" rx="2" :fill="urlFor('chrome')" />
      <rect x="-15" y="-91" width="30" height="10" rx="5" :fill="urlFor('edge')" />
      <ellipse cy="-90" rx="14" ry="3.5" :fill="urlFor('porcelain')" stroke="#bababa" stroke-width="1" />
    </g>
    <g :id="prefix + 'espresso'">
      <path d="M27-59C67-63 52-18 27-22" fill="none" stroke="#b8b8b8" stroke-width="12" />
      <path d="M28-62C65-65 50-22 29-24" fill="none" stroke="#efefef" stroke-width="6" />
      <path
        d="M-33-66L-28-13C-26 3 26 3 28-13L34-66Z"
        :fill="urlFor('chrome')"
        stroke="#cdcdcd"
        stroke-width="1.4"
      />
      <ellipse cy="-66" rx="34" ry="8.5" fill="#f7f7f7" stroke="#b4b4b4" stroke-width="1.2" />
      <ellipse cy="-65" rx="29" ry="5.5" fill="#9e9e9e" />
      <path d="M-24-63Q0-69 23-63" stroke="#c7c7c7" stroke-width="2" fill="none" />
    </g>
    <g :id="prefix + 'module'">
      <path d="M-37-23L7-31L39-22L-5-12Z" :fill="urlFor('glass')" stroke="#ddd" stroke-width="1" />
      <path d="M-37-23L-5-12V29L-37 18Z" :fill="urlFor('porcelain')" />
      <path d="M-5-12L39-22V18L-5 29Z" :fill="urlFor('edge')" />
      <path d="M-36-23L-5-12L39-22M-5-12V28" stroke="#fff" stroke-width="1.7" fill="none" />
    </g>

    <!-- 地球仪和笔记本电脑共用的材质 -->
    <linearGradient :id="prefix + 'deskMetal'" x1=".05" y1=".1" x2=".92" y2=".9">
      <stop stop-color="#fff" />
      <stop offset=".35" stop-color="#ededed" />
      <stop offset=".88" stop-color="#bdbdbd" />
      <stop offset="1" stop-color="#ababab" />
    </linearGradient>
    <linearGradient :id="prefix + 'deskEdge'">
      <stop stop-color="#bdbdbd" />
      <stop offset=".15" stop-color="#f8f8f8" />
      <stop offset=".4" stop-color="#e7e7e7" />
      <stop offset=".8" stop-color="#ababab" />
      <stop offset="1" stop-color="#bebebe" />
    </linearGradient>
    <radialGradient :id="prefix + 'deskOcclusion'">
      <stop stop-color="#858585" stop-opacity=".65" />
      <stop offset="1" stop-color="#858585" stop-opacity="0" />
    </radialGradient>

    <!-- 地球仪 -->
    <radialGradient :id="prefix + 'deskSea'" cx=".28" cy=".24" r=".81">
      <stop stop-color="#ededed" />
      <stop offset=".38" stop-color="#dadada" />
      <stop offset=".79" stop-color="#bcbcbc" />
      <stop offset=".947" stop-color="#a6a6a6" />
      <stop offset="1" stop-color="#bcbcbc" />
    </radialGradient>
    <radialGradient :id="prefix + 'deskIvory'" cx="-21" cy="-108" r="88" gradientUnits="userSpaceOnUse">
      <stop stop-color="#fff" />
      <stop offset=".48" stop-color="#f4f4f4" />
      <stop offset=".79" stop-color="#ddd" />
      <stop offset="1" stop-color="#bcbcbc" />
    </radialGradient>
    <clipPath :id="prefix + 'deskHorizon'">
      <circle cx="4" cy="-77" r="50.8" />
    </clipPath>
    <path
      :id="prefix + 'deskLand'"
      d="M-35-84l9-10 6-1 6 3 7 1 5 5 5-1 7 11 6-1-4 8-5 4 1 7-5 4-5 11-8 1-6-10 1-7-5-5 1-7-10 1-7-5Z
         M-29-98l4-5 5 1 5-4-2-4 9-2 1-5 8-2 4 3 7-4 9-3 17 8 12 13 5 13-4 4-3 7-3-3-1-5-4-1 2 9-3 7-5-7-1-8-6 3-1 4-5 5-3-9-8-3-5-6-2 4 7 5-3 4-6-1-3-8-5-5-5 2-2-5-4-1 1 5-3-2-1-5-6 1-5 4Z
         M-31-107l3-4 3 5-2 2-4-1Z
         M10-55l3-4-1 7-3 3Z
         M38-68l5 2 4 3-5-1Z
         M33-50l6-8 7 1-6 9-9 5Z"
    />
    <path :id="prefix + 'deskRing'" d="M-19-130.8A58.5 58.5 0 0 0 27-23.2" />
    <g :id="prefix + 'earth'">
      <path d="M-29-11V-6.8C-28 2 26 2.4 29-6.6V-11Z" :fill="urlFor('deskEdge')" />
      <ellipse cy="-10.7" rx="29" ry="7.2" :fill="urlFor('deskMetal')" stroke="#eee" stroke-width=".8" />
      <ellipse cx="3" cy="-11" rx="19" ry="5.5" :fill="urlFor('deskOcclusion')" />
      <path d="M-6-22.5L-7-14Q-7-12-11-11C-9-8 9-8 11-11Q7-12 7-14L6-22.5Z" :fill="urlFor('deskEdge')" />
      <ellipse cy="-20" rx="7.3" ry="2" fill="#9b9b9b" />
      <g transform="rotate(-23 4 -77)">
        <rect x=".8" y="-138.3" width="6.4" height="122" rx="2" :fill="urlFor('deskEdge')" />
        <ellipse cx="4" cy="-129" rx="6.3" ry="2.7" :fill="urlFor('deskMetal')" />
        <ellipse cx="4" cy="-25" rx="6.3" ry="3.3" :fill="urlFor('deskEdge')" />
      </g>
      <circle cx="4" cy="-77" r="51" :fill="urlFor('deskSea')" />
      <g :clip-path="urlFor('deskHorizon')">
        <g transform="rotate(-23 4 -77)" fill="none" stroke="#fafafa" stroke-width=".95" opacity=".49">
          <ellipse cx="4" cy="-78" rx="24" ry="52" />
          <ellipse cx="4" cy="-78" rx="44" ry="52" />
          <path
            d="M4-129V-25M-47-79Q3-62 55-79M-44-96Q1-78 54-96M-34-111Q1-97 42-111M-46-60Q5-42 52-60M-32-40Q3-30 42-40"
          />
        </g>
        <g :id="prefix + 'earthTurn'" class="earth-turn">
          <use :href="'#' + prefix + 'deskLand'" x="1.6" y="2.1" fill="#858585" opacity=".32" />
          <use :href="'#' + prefix + 'deskLand'" x=".9" y="1.1" fill="#acacac" />
          <use
            :href="'#' + prefix + 'deskLand'"
            :fill="urlFor('deskIvory')"
            stroke="#fff"
            stroke-opacity=".44"
            stroke-width=".7"
            stroke-linejoin="round"
          />
        </g>
      </g>
      <g fill="none" stroke-linecap="round">
        <use :href="'#' + prefix + 'deskRing'" x="2.4" y="1.4" stroke="#a2a2a2" stroke-width="7" />
        <use :href="'#' + prefix + 'deskRing'" :stroke="urlFor('deskMetal')" stroke-width="6.5" />
        <use :href="'#' + prefix + 'deskRing'" x="-1.3" y="-.8" stroke="#fff" stroke-width="1.3" opacity=".8" />
      </g>
    </g>

    <!-- 笔记本电脑 -->
    <linearGradient :id="prefix + 'deskLCD'" x1=".2" y1="0" x2=".84" y2="1">
      <stop stop-color="#e3e3e3" />
      <stop offset=".5" stop-color="#d2d2d2" />
      <stop offset="1" stop-color="#bcbcbc" />
    </linearGradient>
    <linearGradient :id="prefix + 'deskDeck'" x1="0" y1="0" x2=".13" y2="1">
      <stop stop-color="#aaa" />
      <stop offset=".12" stop-color="#d8d8d8" />
      <stop offset=".51" stop-color="#ededed" />
      <stop offset="1" stop-color="#f9f9f9" />
    </linearGradient>
    <pattern :id="prefix + 'deskKeys'" width="8.3" height="6.3" patternUnits="userSpaceOnUse">
      <rect x=".4" y=".6" width="7.3" height="5.6" rx=".8" fill="#a5a5a5" />
      <rect x=".4" y=".1" width="7.3" height="5.3" rx=".8" fill="#efefef" />
    </pattern>
    <g :id="prefix + 'laptop'">
      <g transform="matrix(1 .136 -.085 1 -45 -104)">
        <rect x="3" width="124" height="67.5" rx="5" :fill="urlFor('deskMetal')" />
        <rect width="124" height="67.5" rx="5" fill="#eee" stroke="#f9f9f9" stroke-width=".9" />
        <rect x="4" y="4" width="116" height="59" rx="2.6" fill="#adadad" />
        <rect x="4.9" y="5" width="115.2" height="58.4" rx="2.6" :fill="urlFor('deskLCD')" />
        <path d="M7 5H80L34 63H5V7Z" fill="#fff" opacity=".13" />
        <circle cx="62" cy="2.2" r="1.05" fill="#acacac" />
        <circle cx="62" cy="34" r="21.5" fill="#acacac" opacity=".32" />
        <circle cx="62" cy="33" r="21.5" fill="#b8b8b8" stroke="#e9e9e9" stroke-width=".8" />
        <path
          d="M51 33L59 41 73 25"
          fill="none"
          stroke="#fafafa"
          stroke-width="5.5"
          stroke-linecap="round"
          stroke-linejoin="round"
        />
        <path d="M3 66H121" stroke="#a6a6a6" stroke-width="2.5" />
      </g>
      <path
        d="M-82-22.5L43-5 77-19V-15Q77-13 72-11L48-1Q44 1 37-.2L-77-16Q-82-16.8-82-22.5Z"
        :fill="urlFor('deskEdge')"
      />
      <path d="M43-5L77-19V-15Q77-13 72-11L48-1Q46-.1 43 0Z" fill="#aaa" />
      <g transform="matrix(1 .136 -.78 .35 -50.7 -36.5)">
        <rect width="127" height="40" rx="3" :fill="urlFor('deskDeck')" />
        <rect x="6" y="3" width="115" height="24" rx="2" fill="#aaa" />
        <rect x="6.5" y="4" width="114.5" height="23" rx="2" :fill="urlFor('deskKeys')" />
        <rect x="44" y="20" width="39" height="5.2" rx="1.4" fill="#ededed" stroke="#bcbcbc" stroke-width="1" />
        <rect x="45" y="28.5" width="36" height="10" rx="1.4" fill="#ededed" stroke="#bbb" stroke-width=".9" />
        <path d="M2 40H125" stroke="white" stroke-width="1.8" />
      </g>
      <path d="M-33-15.8L-29-13L-11-10.5L-7-12.2Z" fill="#b7b7b7" />
      <path d="M62-10.3L69-13" stroke="#858585" stroke-width="1.7" stroke-linecap="round" />
    </g>
  </defs>
</template>

<script setup>
const props = defineProps({
  prefix: { type: String, required: true },
});

function urlFor(name) {
  return `url(#${props.prefix}${name})`;
}
</script>

<style scoped>
@media (prefers-reduced-motion: no-preference) {
  .earth-turn {
    animation: earth-turn 4.92s ease-in-out both;
  }
}

@keyframes earth-turn {
  0%,
  14% {
    transform: translateX(-21px);
  }

  83%,
  100% {
    transform: translateX(22px);
  }
}
</style>
