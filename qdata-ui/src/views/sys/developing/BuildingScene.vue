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
  <div
    ref="scene"
    class="building-scene"
    :style="{ '--building-image': `url('${buildingImage}')` }"
    tabindex="-1"
  >
    <img
      class="building-image"
      :src="buildingImage"
      width="1376"
      height="1143"
      :alt="td('sys.developing.underDevelopment')"
    />

    <div v-if="lifting" class="lift" aria-hidden="true">
      <div class="lift-background"></div>
      <div class="lift-panel" @animationend="active = null"></div>
    </div>
    <BuildingEffect
      v-else-if="active"
      :key="active.id"
      :kind="active.kind"
      :count="active.count"
      :secret="active.secret"
      :has-coffee="coffeeCount > 0"
      @finish="active = null"
    />
    <button
      type="button"
      class="scene-hit crane-hit"
      lang="zh-CN"
      aria-label="提起吊挂面板"
      :aria-disabled="lifting"
      @click="!lifting && play('crane')"
    ></button>

    <div class="site-cat" :class="{ 'is-peeking': catPeeking }" aria-hidden="true">
      <span class="cat-tail"></span>
      <span class="cat-body"></span>
      <span class="cat-head"><i></i><i></i><b></b></span>
      <span class="cat-helmet"></span>
    </div>
    <button
      type="button"
      class="scene-hit cone-hit"
      lang="zh-CN"
      aria-label="看看路锥后面"
      :aria-pressed="catPeeking"
      @click="catPeeking = !catPeeking"
    ></button>

    <button
      type="button"
      class="scene-hit bug-hit"
      :style="bugPositions[Math.min(bugStep, bugPositions.length - 1)]"
      lang="zh-CN"
      :aria-label="bugCaught ? '小虫已抓住' : '抓住积木旁的小虫'"
      :aria-disabled="bugCaught"
      @click="catchBug"
    >
      <span class="site-bug" aria-hidden="true"></span>
    </button>

    <div v-if="coffeeCount" :key="coffeeCount" class="site-coffee" aria-hidden="true">
      <span class="coffee-steam"></span>
      <span class="coffee-steam"></span>
      <span class="coffee-cup"></span>
      <span class="coffee-saucer"></span>
    </div>
    <button
      type="button"
      class="scene-hit coffee-hit"
      lang="zh-CN"
      aria-label="放一杯咖啡"
      @click="coffeeCount++"
    ></button>

    <div v-if="meteorCount" :key="meteorCount" class="meteor-shower" aria-hidden="true">
      <span>✧ 101</span>
      <span>011</span>
      <span>✦ 110</span>
    </div>
    <button
      type="button"
      class="scene-hit meteor-hit"
      lang="zh-CN"
      aria-label="触发数据流星"
      @click="meteorCount++"
    ></button>

    <span v-if="stamped" class="visit-stamp" aria-hidden="true">到访</span>
    <button
      type="button"
      class="scene-hit sign-hit"
      lang="zh-CN"
      aria-label="在施工路牌上盖章"
      :aria-pressed="stamped"
      @click="stamped = true"
    ></button>

    <button
      v-for="(label, kind) in surprises"
      :key="kind"
      class="scene-hit"
      :class="kind + '-hit'"
      type="button"
      lang="zh-CN"
      :aria-label="label"
      @click="play(kind)"
    ></button>
  </div>
</template>

<script setup>
import { computed, onActivated, onBeforeUnmount, onDeactivated, onMounted, ref, shallowRef } from "vue";
import buildingImage from "@/assets/common/images/error/illust-building.png";
import useDefaultLang from "@/composables/useDefaultLang";
import BuildingEffect from "./BuildingEffect.vue";

const { td } = useDefaultLang();
const scene = ref(null);
const surprises = {
  nudge: "功能催更",
  hello: "你好世界",
  local: "本地正常",
  home: "准点下班",
  kilo: "1024",
};

// 吊车和五个新彩蛋共用吊屏，切换时只替换吊屏上的动画。
const active = shallowRef(null);
const lifting = computed(() => active.value?.kind === "crane");
let playId = 0;
let knocks = 0;
let sequence = "";

function play(kind, secret = false) {
  if (kind === "nudge") knocks = (knocks % 5) + 1;
  active.value = { id: ++playId, kind, count: knocks, secret };
}

function resetSequence() {
  sequence = "";
}

// 无需先点插画。同页有多张插画时，优先响应焦点所在的那张，默认选第一张可见的。
function onPageKey(event) {
  const { target, key } = event;
  if (
    event.defaultPrevented || event.isComposing || event.repeat ||
    event.altKey || event.ctrlKey || event.metaKey || event.shiftKey ||
    !/^\d$/.test(key) || target.isContentEditable ||
    target.closest?.('input, textarea, select, [role="textbox"], [role="searchbox"], [role="combobox"], [role="spinbutton"]')
  ) {
    resetSequence();
    return;
  }

  const current = target.closest?.(".building-scene") ??
    Array.from(document.querySelectorAll(".building-scene")).find(
      el => el.getClientRects().length && getComputedStyle(el).visibility === "visible"
    );
  if (current !== scene.value) return resetSequence();

  sequence = (sequence + key).slice(-4);
  if (sequence === "1024") {
    resetSequence();
    play("kilo", true);
  }
}

function listenForCode() {
  window.addEventListener("keydown", onPageKey);
  window.addEventListener("focusin", resetSequence);
  window.addEventListener("blur", resetSequence);
}

function stopListening() {
  window.removeEventListener("keydown", onPageKey);
  window.removeEventListener("focusin", resetSequence);
  window.removeEventListener("blur", resetSequence);
  resetSequence();
}

onMounted(listenForCode);
onActivated(listenForCode);
onBeforeUnmount(stopListening);
onDeactivated(() => {
  stopListening();
  active.value = null;
});

const catPeeking = ref(false);
const coffeeCount = ref(0);
const meteorCount = ref(0);
const stamped = ref(false);
const bugStep = ref(0);
const bugPositions = [
  { left: "19%", top: "49.75%" },
  { left: "28.5%", top: "47%" },
  { left: "33%", top: "50%" },
];
const bugCaught = computed(() => bugStep.value === bugPositions.length);

function catchBug() {
  if (!bugCaught.value) bugStep.value++;
}
</script>

<style scoped>
.building-scene {
  position: relative;
  isolation: isolate;
  container-type: inline-size;
  filter: grayscale(1);
}

.building-image {
  display: block;
  width: 100%;
  height: auto;
}

.scene-hit {
  position: absolute;
  z-index: 1;
  display: grid;
  place-items: center;
  padding: 0;
  transform: translate(-50%, -50%);
  border: 0;
  border-radius: var(--qt-radius-medium);
  background: transparent;
  cursor: pointer;
  touch-action: manipulation;
}

.scene-hit:focus-visible {
  outline: 2px solid var(--qt-primary, #2666fb);
  outline-offset: 2px;
}

.scene-hit[aria-disabled="true"] {
  cursor: default;
}

/* The hit areas follow the original image and leave space between neighboring controls. */
.crane-hit { left: 57%; top: 13.5%; width: 28%; height: 10%; }
.cone-hit { left: 14.2%; top: 63.5%; width: 9.8%; height: 10%; }
.bug-hit { width: 9%; height: 8%; }
.coffee-hit { left: 89.2%; top: 53.5%; width: 10%; height: 11%; }
.meteor-hit { left: 27.5%; top: 23.5%; width: 10%; height: 10%; }
.sign-hit { left: 24.8%; top: 60.2%; width: 10.8%; height: 11%; }

/* 新增区域分别落在齿轮、吊屏、代码窗、驾驶室和饼图积木上。 */
.nudge-hit { left: 74%; top: 62%; width: 10%; height: 11%; }
.hello-hit { left: 50%; top: 36%; width: 24.5%; height: 14.5%; }
.local-hit { left: 82.4%; top: 42.2%; width: 15%; height: 10.8%; }
.home-hit { left: 68.5%; top: 22.35%; width: 9%; height: 7.2%; }
.kilo-hit { left: 25%; top: 37%; width: 14%; height: 11%; }

.lift,
.lift-background,
.lift-panel,
.meteor-shower {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.lift {
  /* Isolate the load and sling from the illustration without altering the image. */
  --panel-shape: polygon(37% 27.6%, 40.3% 27.4%, 48.4% 22.1%, 49.5% 22.1%, 59.4% 29.4%, 62% 30.2%, 62.8% 31.7%, 62.9% 43.7%, 61.7% 44.8%, 37.4% 41.3%, 37% 40%);
}

.lift-background {
  clip-path: var(--panel-shape);
  background: #fdfdfd;
}

.lift-panel {
  clip-path: var(--panel-shape);
  background: var(--building-image) center / 100% 100% no-repeat;
  transform-origin: 48.8% 22.1%;
  animation: lift-panel 1240ms ease-in-out both;
}

@keyframes lift-panel {
  0%, 100% { transform: none; }
  44% { transform: translateY(-2.2%) rotate(-.85deg); }
  65% { transform: translateY(-1.8%) rotate(.38deg); }
}

.site-cat {
  position: absolute;
  left: 27.5%;
  top: 58.5%;
  width: 72px;
  height: 64px;
  scale: .54;
  opacity: 0;
  transform: translate(-12px, 6px);
  transform-origin: left top;
  transition: opacity 220ms ease-out, transform 360ms cubic-bezier(.23, 1, .32, 1);
  pointer-events: none;
}

.site-cat.is-peeking {
  opacity: 1;
  transform: none;
}

.cat-body {
  position: absolute;
  inset: 26px 14px 0 16px;
  border-radius: 25px 25px 16px 16px;
  background: #aeb9cc;
  box-shadow: 2px 4px 10px #8495b15c;
}

.cat-tail {
  position: absolute;
  right: 0;
  bottom: 4px;
  width: 22px;
  height: 20px;
  border-right: 6px solid #aeb9cc;
  border-bottom: 6px solid #aeb9cc;
  border-radius: 0 10px 14px 0;
  transform-origin: left bottom;
}

.is-peeking .cat-tail {
  animation: flick-tail 390ms ease-in-out 2 alternate;
}

@keyframes flick-tail {
  to { transform: rotate(-28deg); }
}

.cat-head {
  position: absolute;
  top: 13px;
  left: 6px;
  width: 47px;
  height: 35px;
  border-radius: 13px 13px 16px 16px;
  background: #bbc5d6;
}

.cat-head::before, .cat-head::after {
  position: absolute;
  z-index: -1;
  top: -5px;
  width: 15px;
  height: 17px;
  border-radius: 4px 9px 6px 6px;
  transform: rotate(-17deg);
  background: #b4bfd0;
  content: "";
}

.cat-head::after {
  right: 0;
  transform: scaleX(-1) rotate(-17deg);
}

.cat-head i, .cat-head b {
  position: absolute;
  border-radius: 50%;
}

.cat-head i {
  top: 15px;
  left: 11px;
  width: 5px;
  height: 6px;
  background: #526379;
}

.cat-head i:nth-child(2) { left: 30px; }

.cat-head b {
  top: 22px;
  left: 21px;
  width: 5px;
  height: 3px;
  background: #8c96a8;
}

.cat-helmet {
  position: absolute;
  top: 3px;
  left: 11px;
  width: 35px;
  height: 13px;
  border-bottom: 4px solid #cbbb94;
  border-radius: 14px 14px 4px 4px;
  transform: rotate(-7deg);
  background: #e3d3ad;
}

.bug-hit {
  transition: left 190ms cubic-bezier(.23, 1, .32, 1), top 190ms cubic-bezier(.23, 1, .32, 1);
}

.site-bug {
  position: relative;
  width: 7px;
  height: 9px;
  border-radius: 50%;
  color: #677c99;
  transform: rotate(24deg);
  background: currentColor;
  box-shadow: 1px 2px 2px #65799040;
  transition: opacity 170ms ease-out;
}

.site-bug::before, .site-bug::after {
  position: absolute;
  content: "";
}

.site-bug::before {
  top: -2px;
  left: 1.5px;
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: currentColor;
}

.site-bug::after {
  inset: 2px -2px;
  background: repeating-linear-gradient(to bottom, currentColor 0 1px, transparent 1px 3px);
}

.bug-hit[aria-disabled="true"] .site-bug {
  opacity: 0;
}

.site-coffee {
  position: absolute;
  top: 46%;
  left: 87.5%;
  width: 64px;
  height: 53px;
  scale: .33;
  transform-origin: left top;
  pointer-events: none;
}

.coffee-cup {
  position: absolute;
  z-index: 1;
  bottom: 5px;
  left: 9px;
  width: 46px;
  height: 29px;
  border: 2px solid #9daabd;
  border-radius: 4px 4px 16px 16px;
  background: linear-gradient(110deg, #f5f8fc, #cbd4e3);
}

.coffee-cup::before, .coffee-cup::after {
  position: absolute;
  content: "";
}

.coffee-cup::before {
  inset: -3px 1px auto;
  height: 10px;
  border: 2px solid #e1e5ec;
  border-radius: 50%;
  background: #9d8072;
}

.coffee-cup::after {
  top: 4px;
  left: 100%;
  width: 14px;
  height: 14px;
  border: 3px solid #aab6c8;
  border-left: 0;
  border-radius: 0 50% 50% 0;
}

.coffee-saucer {
  position: absolute;
  bottom: 0;
  width: 64px;
  height: 11px;
  border-radius: 50%;
  background: #bcc7d8;
  box-shadow: 0 3px 8px #6b7a8e52;
}

.coffee-steam {
  position: absolute;
  top: 2px;
  left: 24px;
  width: 8px;
  height: 17px;
  border-left: 2px solid #a5a5ab;
  border-radius: 50%;
  animation: rise-steam 680ms ease-out 2 both;
}

.coffee-steam:nth-child(2) {
  top: 0;
  left: 36px;
  animation-delay: 130ms;
}

@keyframes rise-steam {
  0% { opacity: 0; transform: translateY(4px); }
  55% { opacity: .81; }
  100% { opacity: 0; transform: translateY(-9px); }
}

.meteor-shower span {
  position: absolute;
  top: 22%;
  left: 27%;
  color: #7d9ac3;
  font: 600 10px/1 ui-monospace, monospace;
  white-space: nowrap;
  animation: pass-meteor 680ms ease-out both;
}

.meteor-shower span:nth-child(2) { top: 19%; left: 30%; animation-delay: 75ms; }
.meteor-shower span:nth-child(3) { top: 21%; left: 34%; animation-delay: 150ms; }

@keyframes pass-meteor {
  0% { opacity: 0; transform: rotate(-15deg); }
  24% { opacity: .86; }
  100% { opacity: 0; transform: translate(35px, 10px) rotate(-15deg); }
}

.visit-stamp {
  position: absolute;
  top: 61%;
  left: 24.5%;
  display: grid;
  place-items: center;
  width: 5.4%;
  height: 3.4%;
  border: 1px solid #557095bd;
  border-radius: 1px;
  color: #49638c;
  background: #f0f4fa6b;
  font-size: clamp(5px, 1.45cqw, 8px);
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  transform: rotate(10deg);
  pointer-events: none;
}

@container (max-width: 420px) {
  .site-cat { scale: .45; }
  .site-coffee { scale: .28; }
}

@container (max-width: 330px) {
  .site-cat { scale: .36; }
  .site-coffee { scale: .22; }
}

@media (prefers-reduced-motion: reduce) {
  .site-cat, .bug-hit, .site-bug { transition: none; }
  .is-peeking .cat-tail { animation: none; }
  .coffee-steam, .lift-background { display: none; }
  .lift-panel { animation: panel-glimmer 500ms ease-out; }
  .meteor-shower span { animation-name: meteor-glimmer; }

  @keyframes panel-glimmer {
    45% { filter: brightness(1.08); }
  }

  @keyframes meteor-glimmer {
    0%, 100% { opacity: 0; }
    30%, 70% { opacity: .86; }
  }
}
</style>
