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
  <svg
    class="developer-effect"
    :data-kind="kind"
    viewBox="0 0 1376 1143"
    role="img"
    lang="zh-CN"
    :aria-label="story.first + ' ' + story.second"
    :opacity="fade(t, .052, .936)"
  >
    <BuildingArtwork :prefix="prefix" />

    <!-- 屏幕沿原图的吊索角度倾斜，五个故事共用一块显示区域。 -->
    <g transform="matrix(1 .126 0 1 513 313)">
      <path
        d="M15 6L319 2Q331 3 331 22V132Q331 154 313 152L23 150Q5 150 5 132V23Q5 9 15 6"
        :fill="paint('plate')"
      />
      <g :opacity="fade(t, .09, .89)" :transform="position(shake, shake * .65)">
        <g transform="translate(19 27)">
          <g :transform="faceMotion">
            <rect x="2" y="1" width="89" height="99" rx="10" fill="#aaa" />
            <rect width="88" height="98" rx="10" :fill="paint('badge')" stroke="white" stroke-opacity=".45" stroke-width="1.5" />
            <g transform="translate(12 17)" fill="none" stroke-linejoin="round" stroke-linecap="round">
              <use :href="icon" color="#aaa" y="2" stroke="#aaa" stroke-width="6" />
              <use :href="icon" color="white" stroke="white" stroke-width="5.4" />
            </g>
          </g>
        </g>
        <g class="mono" font-weight="600">
          <text x="129" :y="kind === 'home' ? 70 : 65" :font-size="story.size" fill="#808080">{{ primary }}</text>
          <text v-if="secondary" x="129" y="111" :font-size="kind === 'home' ? 27 : 32" fill="#929292">{{ secondary }}</text>
        </g>
        <g v-if="kind === 'nudge'" transform="translate(147 98)">
          <use
            v-for="i in 5" :key="i" :href="art('star')"
            :transform="starPosition(i - 1)"
            :fill="i <= count && !drained ? '#898989' : '#ccc'"
          />
        </g>
        <g v-if="kind === 'kilo'" stroke-width="7" stroke-linecap="round">
          <path d="M137 101H302" stroke="#ccc" />
          <path d="M137 101H302" stroke="#969696" pathLength="1" :stroke-dasharray="power / 10 + ' 1'" />
        </g>
      </g>
    </g>

    <g v-if="kind === 'nudge'">
      <use
        v-if="count >= 4" :href="art('stress')"
        :opacity="1 - ease(last ? .48 : .7, last ? .67 : .83)"
        :transform="position(537 + rattle, 325 + 2 * Math.sin(36 * t), .91 + .12 * Math.sin(28 * t), -16)"
      />
      <!-- 铃铛和齿轮同心，连点时不必追着动画移动。 -->
      <g transform="translate(1017 740) scale(.87)">
        <ellipse
          v-if="last" cy="-37" :rx="46 + 155 * shock" :ry="17 + 84 * shock"
          fill="none" stroke="#bbb" stroke-width="5" :opacity=".52 * fade(shock, .13, .33)"
        />
        <use :href="art('foot')" transform="scale(.98 .76)" />
        <use :href="art('bellMetal')" :transform="bellMotion" />
        <use :href="art('buttonCap')" :transform="capMotion" />
        <path
          d="M-61-39Q-70-66-45-86M61-39Q70-66 45-86M-78-44Q-87-70-62-96M78-44Q87-70 62-96"
          fill="none" stroke="#bcbcbc" stroke-width="4.6" stroke-linecap="round"
          :opacity="chime" :transform="'scale(' + (1 + strike * .088) + ')'"
        />
        <g v-if="last">
          <use v-for="i in 12" :key="'piece' + i" :href="art('module')" v-bind="debris(i - 1)" />
          <use v-for="i in 8" :key="'puff' + i" :href="art('puff')" v-bind="steam(i - 1)" />
          <use v-for="i in 5" :key="'zap' + i" :href="art('zap')" v-bind="spark(i - 1)" />
        </g>
      </g>
      <!-- 临时杯子也落在原咖啡区内，点杯子即可换成常驻的那杯。 -->
      <g v-if="last && !hasCoffee" :opacity="recover" :transform="position(1232, 593 + 12 * (1 - recover), .5)">
        <use :href="art('foot')" transform="scale(.82 .76)" />
        <use :href="art('espresso')" />
        <path
          d="M-13-79C-23-92 1-105-11-121M8-80C0-94 27-106 13-134"
          stroke="#bbb" stroke-width="4.7" fill="none" stroke-linecap="round"
          :transform="position(4 * Math.sin(18 * t), -14 * Math.sin(12 * t))"
        />
      </g>
    </g>

    <g v-else-if="kind === 'hello'">
      <g :opacity="globe" :transform="position(361, 419 + 10 * (1 - globe), 1.04)">
        <use :href="art('foot')" transform="scale(.62 .65)" />
        <use :href="art('earth')" />
      </g>
      <g transform="matrix(1 .142 0 1 1048 471)" :opacity="ease(.428, .51)">
        <rect width="187" height="81" rx="6" :fill="paint('glass')" />
        <text x="93" y="51" fill="#828282" font-size="33" font-weight="600" class="mono" text-anchor="middle">Hi, Dev!</text>
      </g>
    </g>

    <g v-else-if="kind === 'local'">
      <g :opacity="laptop" :transform="position(354, 423 + 17 * (1 - laptop), .88)">
        <use :href="art('foot')" transform="translate(-6 -13) skewY(7.7) scale(1.41 1.3)" />
        <use :href="art('laptop')" />
      </g>
      <g transform="matrix(1 .14 0 1 1048 472)" :opacity="ease(.416, .53)">
        <rect width="187" height="82" rx="6" :fill="paint('glass')" />
        <path d="M26 52C8 47 14 27 27 29C30 12 58 13 60 32C76 32 74 52 61 52Z" :fill="paint('badge')" />
        <path d="M30 60L28 66M43 60L41 66M55 60L53 66" stroke="#aaa" stroke-width="4.5" stroke-linecap="round" />
        <text x="79" y="57" font-size="49" class="mono" fill="#7c7c7c" font-weight="600">500</text>
      </g>
      <use
        :href="art('module')" :opacity="fade(packet, .14, .84)"
        :transform="position(354 + 783 * packet, 347 + 168 * packet - 226 * arc(packet), .46, 10 * Math.sin(t * 16))"
      />
    </g>

    <g v-else-if="kind === 'home'">
      <g transform="matrix(1 .14 0 1 1048 472)" :opacity="lightsOut">
        <rect width="187" height="82" rx="6" :fill="paint('badge')" />
        <path d="M102 13A27 27 0 1 0 119 57A27 27 0 0 1 102 13" fill="#f8f8f8" />
        <use :href="art('shine')" transform="translate(123 26) scale(.53)" fill="#eee" />
      </g>
      <path d="M904 190L937 191L929 229L895 227ZM945 195H958L957 227L939 230Z" fill="#fafafa" :opacity="1 - lightsOut" />
    </g>

    <g v-else-if="kind === 'kilo'">
      <use v-for="i in 8" :key="i" :href="art('module')" v-bind="block(i - 1)" />
      <g fill="#adadad" :transform="position(0, -68 * ease(.342, .84))" :opacity="ease(.35, .49) - ease(.672, .83)">
        <use :href="art('shine')" x="273" y="309" />
        <use :href="art('shine')" transform="translate(420 222) scale(.76)" />
        <use :href="art('shine')" transform="translate(463 355) scale(.78)" />
        <use :href="art('shine')" transform="translate(310 250) scale(.46)" />
      </g>
    </g>

    <g text-anchor="middle">
      <rect x="75" y="989" width="1226" height="154" fill="white" />
      <text x="688" y="1036" font-size="35" font-weight="500" fill="#777" :opacity="ease(.042, .099) - ease(.873, .935)">
        {{ story.first }}
      </text>
      <text
        x="688" :y="1097 + 6 * (1 - reply)" font-size="33" fill="#828282"
        :class="{ mono: kind === 'home' }" :opacity="reply * (1 - ease(.879, 1))"
      >{{ story.second }}</text>
    </g>
  </svg>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, useId } from "vue";
import BuildingArtwork from "./BuildingArtwork.vue";

const { kind, count, secret, hasCoffee } = defineProps({
  kind: { type: String, required: true },
  count: { type: Number, required: true },
  secret: Boolean,
  hasCoffee: Boolean,
});
const emit = defineEmits(["finish"]);
const prefix = "building-" + useId() + "-";
const art = name => "#" + prefix + name;
const paint = name => "url(" + art(name) + ")";

// 每次点击创建一个独立短片。进度 0 到 1，离开页面或切换彩蛋时立即销毁。
const duration = 4920;
const t = ref(kind === "nudge" ? .105 : 0);
let frame;
let timer;
onMounted(() => {
  if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
    t.value = .58;
    timer = window.setTimeout(() => emit("finish"), duration);
    return;
  }
  const start = performance.now() - t.value * duration;
  function step(now) {
    t.value = Math.max(0, (now - start) / duration);
    if (t.value >= 1) emit("finish");
    else frame = requestAnimationFrame(step);
  }
  frame = requestAnimationFrame(step);
});
onBeforeUnmount(() => {
  cancelAnimationFrame(frame);
  window.clearTimeout(timer);
});

const clamp = x => Math.min(1, Math.max(0, x));
function ease(start, end, time = t.value) {
  const p = clamp((time - start) / (end - start));
  return p * p * (3 - 2 * p);
}
const fade = (time, up, down) => ease(0, up, time) - ease(down, 1, time);
const arc = p => Math.sin(p * Math.PI);
const pulse = (start, end) => arc(ease(start, end));
function position(x, y, scale = 1, turn = 0) {
  return `translate(${x} ${y}) rotate(${turn}) scale(${scale})`;
}

const moods = [
  { first: "收到啦，包在我身上！", second: "偷偷给你的需求往前挪了一格。", cue: "priority++" },
  { first: "在写啦，在写啦。", second: "函数名起好了，括号也配好了。", cue: "coding…" },
  { first: "别急别急，我手都抖了！", second: "刚才一紧张，把分号敲成冒号了。", cue: "CPU 89%" },
  { first: "就差最后一行了！！", second: "别再点了，键盘都要冒烟了……", cue: "CPU 99%" },
  { first: "嘭！心态炸了！", second: "耐心栈溢出，正在用咖啡重启……", cue: "PANIC!" },
];
const last = kind === "nudge" && count === 5;
const story = {
  nudge: { ...moods[count - 1], size: count === 1 ? 30 : 36, delay: last ? .39 : .145 },
  hello: {
    first: "当年那句 Hello, World!",
    second: "过了这么多年，世界终于回信了。",
    badge: "mark1", size: 36, delay: .407,
  },
  local: {
    first: "明明在我电脑上跑得好好的。",
    second: "要不，把我的电脑也部署上去？",
    badge: "mark2", size: 32, delay: .385,
  },
  home: {
    first: "测试全绿，今天的最后一行写给生活。",
    second: 'git commit -m "回家吃饭"',
    badge: "mark3", size: 43, delay: .353,
  },
  kilo: {
    first: secret ? "暗号正确，送你一条特别的祝福。" : "1024，程序员节快乐！",
    second: secret ? "愿你写的每一行，都有人读懂。" : "愿你上线无 Bug，下班有晚霞。",
    badge: "mark4", size: 46, delay: .347,
  },
}[kind];
const reply = computed(() => ease(story.delay, story.delay + .076));
const letters = computed(() => Math.floor(ease(.035, .39) * 12));
const globe = computed(() => ease(.18, .335));
const laptop = computed(() => ease(.027, .18));
const packet = computed(() => ease(.18, .54));
const lightsOut = computed(() => ease(.334, .453));
const power = computed(() => Math.floor(10 * ease(.003, .503)));
const drained = computed(() => last && t.value > .675);
const icon = computed(() => art(story.badge || "mood" + (drained.value ? 6 : count)));
const primary = computed(() => {
  if (kind === "hello") return "Hello,".slice(0, letters.value);
  if (kind === "local") return "localhost";
  if (kind === "home") return t.value < .315 ? "17:59" : "18:00";
  if (kind === "kilo") return 2 ** power.value;
  if (last && t.value < .246) return "CPU 100%";
  return drained.value ? "reboot…" : story.cue;
});
const secondary = computed(() => {
  if (kind === "hello") return "World!".slice(0, Math.max(0, letters.value - 6));
  if (kind === "local") return "200 OK";
  if (kind === "home") return t.value < .26 ? "Testing…" : "✓ passed";
  return "";
});

// 1024 的八个积木依次落到两层，每层四块。
function block(i) {
  const p = ease(i * .038, .173 + i * .038);
  const dx = [6, -39, 39, -6][i % 4] * .8;
  const dy = ([-10, 0, 1, 11][i % 4] - Math.floor(i / 4) * 42) * .8;
  const x = 357 + dx * p + 41 * (1 - p);
  const y = 388 + dy * p - 86 * arc(p);
  return { transform: position(x, y, .28 + .51 * p, 25 * arc(p)), opacity: p };
}

// 催更从点头到手抖，最后一次铃盖弹起，星星跳动，再靠咖啡重启。
const peak = computed(() => last ? pulse(.238, .413) : 0);
const shake = computed(() => last ? 6 * pulse(.235, .336) * Math.sin(t.value * 173) : 0);
const rattle = computed(() => {
  const strength = [0, 0, .65, 2, 3.7, 5.6][count];
  return strength * Math.sin(t.value * (51 + count * 11)) * (1 - ease(.22, last ? .41 : .68));
});
const faceMotion = computed(() => {
  if (kind !== "nudge") return null;
  const nod = [0, 4, 3, 1, 0, 0][count] * pulse(.105, .264);
  return position(44 + rattle.value, 49 + nod, 1 + peak.value * .115, rattle.value - peak.value * 7)
    + " translate(-44 -49)";
});
function starPosition(i) {
  const scale = .86 + (i === count - 1 ? .2 * pulse(.109, .225) : 0);
  const bounce = last ? -13 * pulse(.241 + i * .012, .495 + i * .012) : 0;
  return position(36 * i, bounce, scale, peak.value * (i - 2) * 12);
}

const strike = computed(() => pulse(.108, .206) + .63 * pulse(.238, .319));
const shock = computed(() => clamp((t.value - .224) / .18));
const recover = computed(() => ease(.556, .69));
const chime = computed(() => {
  const ringing = 1 - ease(.17 + count * .044, .35 + count * .065);
  const beat = .52 + .42 * Math.sin((52 + count * 7) * t.value);
  return ringing * beat * (last ? 1 - ease(.205, .262) : 1);
});
const bellMotion = computed(() => {
  const lift = last ? pulse(.228, .619) : 0;
  return position(rattle.value, -67 * lift, 1, .96 * rattle.value - 15 * lift)
    + ` scale(1 ${.991 - .049 * strike.value})`;
});
const capMotion = computed(() => {
  const p = last ? clamp((t.value - .23) / .49) : 0;
  const x = rattle.value + 83 * arc(p);
  const y = 10 * strike.value - 190 * 4 * p * (1 - p);
  return `translate(${x} ${y}) rotate(${360 * p} 0 -80)`;
});

// 碎片沿抛物线飞出，蒸汽向上散开，短闪光向外展开。坐标相对齿轮中心。
function debris(i) {
  const p = clamp((t.value - .232 - (i % 4) * .013) / (.335 + (i % 5) * .037));
  const x = (i % 2 ? -1 : 1) * (114 + (i * 103) % 135) * p;
  const y = -49 - 4 * (89 + (i * 47) % 133) * p * (1 - p) + 45 * p;
  return {
    transform: position(x, y, .2 + .055 * (i % 4), p * (i % 2 ? 276 : -267)),
    opacity: fade(p, .057, .67),
  };
}
function steam(i) {
  const p = clamp((t.value - .243 - (i % 4) * .022) / .404);
  const angle = Math.PI * i / 7;
  const x = -2 + (26 + 87 * p) * Math.cos(angle);
  const y = -44 - 102 * p - (21 + 69 * p) * Math.sin(angle);
  return {
    transform: position(x, y, .53 + .7 * p + (i % 3) * .16, p * 28 - 11),
    opacity: .89 * fade(p, .145, .46),
  };
}
function spark(i) {
  const angle = (i - 2) * .69;
  const p = clamp((t.value - .237 - .009 * i) / .339);
  const radius = 66 + 143 * ease(0, 1, p);
  return {
    transform: position(radius * Math.sin(angle), -61 - radius * Math.cos(angle), .64 + .39 * arc(p), angle * 55),
    opacity: fade(p, .061, .53),
  };
}
</script>

<style scoped>
.developer-effect {
  position: absolute;
  inset: 0;
  display: block;
  width: 100%;
  height: 100%;
  pointer-events: none;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
}

.mono {
  font-family: "SFMono-Regular", Menlo, Consolas, monospace;
}
</style>
