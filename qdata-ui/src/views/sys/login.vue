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
    <!-- Last logged in user login page login page style 2 -->
    <div class="app-container login-two sys-info sys-info-wrap" ref="app-container">
        <div class="left-content">
            <div class="swiper left-swiper">
                <div class="swiper-wrapper">
                    <el-carousel arrow="never" autoplay indicator-position="none" class="login-carousel">
                        <el-carousel-item v-for="item in loginimglist" :key="item.id">
                            <LoginRibbonPoster v-if="item.animated" />
                            <div v-else class="swiper-slide" :style="getBackgroundStyle(item)"></div>
                        </el-carousel-item>
                    </el-carousel>
                </div>
                <div class="swiper-pagination"></div>
            </div>
        </div>
        <div class="right-content">
            <div class="logo">
              <img :src="logo" decoding="async" fetchpriority="high" />
              <div ref="target" :class="['language', langOpen ? 'language-open' : 'language-close']"
                   @click="langOpen = !langOpen"
              >
                <img class="language-icon" src="@/assets/modules/sys/icons/login/icon-language.svg" alt="" />
                <div class="language-name">{{ currentLocaleName }}</div>
                <el-icon class="language-switch">
                  <ArrowRight />
                </el-icon>

                <div class="language-list">
                  <div
                    v-for="item in localeMap"
                    :key="item.lang"
                    @click.stop="handleLangClick(item.lang)"
                    class="lang-item"
                  >{{ item.name }}</div>
                </div>
              </div>
            </div>
          <div>
                <div class="greeting">
                    <div class="entry-period">{{ td('login.greeting.greetingHello') }}，{{ greeting }}！</div>
                    <div class="entry-greeting">{{ td('login.greeting.greetingMessage') }}</div>
                </div>
                <div class="login-panel">
                    <el-form ref="loginRef" :model="loginForm" :rules="loginRules">
                        <p class="titles">{{ td('login.title') }}</p>
                        <div class="titles-bar"></div>
                        <el-form-item prop="username">
                            <el-input
                              v-model="loginForm.username"
                              type="text"
                              auto-complete="off"
                              :placeholder="td('login.username')"
                            >
                                <template #prefix>
                                    <i class="iconfont">&#xebc0;</i>
                                </template>
                            </el-input>
                        </el-form-item>
                        <el-form-item prop="password">
                            <el-input
                              v-model="loginForm.password"
                              type="password"
                              auto-complete="off"
                              :placeholder="td('login.password')"
                              @keyup.enter="handleLogin"
                            >
                                <template #prefix>
                                    <i class="iconfont">&#xeb8d;</i>
                                </template>
                            </el-input>
                        </el-form-item>
                        <el-form-item prop="code" v-if="captchaEnabled">
                            <el-input
                              v-model="loginForm.code"
                              auto-complete="off"
                              :placeholder="td('login.code')"
                              class="code-class"
                              @keyup.enter="handleLogin"
                            >
                                <template #prefix>
                                    <i class="iconfont">&#xeb9e;</i>
                                </template>
                            </el-input>
                            <div class="login-code">
                                <img :src="codeUrl" @click="getCode" class="login-code-img" />
                            </div>
                        </el-form-item>

                        <el-form-item style="width: 100%">
                            <el-button
                              :loading="loading"
                              type="primary"
                              @click.prevent="handleLogin"
                              style="width: 100%"
                            >
                                <span v-if="!loading">{{ td('login.loginBtn') }}</span>
                                <span v-else>{{ td('login.logining') }}</span>
                            </el-button>
                        </el-form-item>

                        <div class="form-actions">
                            <el-checkbox v-model="loginForm.rememberMe">{{ td('login.remember') }}</el-checkbox>
                            <el-text type="primary" @click="dialogVisible = true">{{ td('login.forgetPassword') }}</el-text>
                        </div>
                    </el-form>
                </div>
            </div>
            <div>
                <div class="description">
                    <div class="contact" style="float: left">
                        <img src="@/assets/modules/sys/images/login/form-phone.png" />
                        <div>
                            <p>{{ td('login.info.phoneContact') }}</p>
                            <p>
                                {{
                                    contentDetail && contentDetail.contactNumber
                                        ? contentDetail.contactNumber
                                        : '400-660-8208'
                                }}
                            </p>
                        </div>
                    </div>
                    <div class="contact" style="margin-left: 24px">
                        <img src="@/assets/modules/sys/images/login/form-email.png" />
                        <div>
                            <p>{{ td('login.info.emailContact') }}</p>
                            <p>
                                {{
                                    contentDetail && contentDetail.email
                                        ? contentDetail.email
                                        : 'sales@qiantong.tech'
                                }}
                            </p>
                        </div>
                    </div>
                </div>
                <div class="chrome-wrap">
                    <img src="@/assets/modules/sys/images/login/img-goge-icon.png" style="height: 20px" />
                    <span style="color: #888; font-size: 12px; line-height: 0; margin-left: 10px">{{ td('login.info.chromeHint') }}</span>
                    <span style="color: #ee2223; font-size: 12px; line-height: 0">Chrome</span>
                    <span style="color: #888; font-size: 12px; line-height: 0">{{ td('login.info.chromeHint2') }}</span>
                    <a href="https://www.google.cn/chrome/" target="_blank">
                        <div style="
                                margin-left: 15px;
                                display: flex;
                                flex-direction: column;
                                align-items: center;
                            "
                        >
                            <img id="window_img" src="@/assets/modules/sys/icons/login/icon-window.svg"
                                style="height: 25px"
                            />
                            <span style="
                                    color: #888;
                                    font-size: 12px;
                                    line-height: 0;
                                    margin-top: 7px;
                                "
                            >Window</span>
                        </div>
                    </a>
                    <a href="https://www.google.cn/chrome/" target="_blank">
                        <div style="
                                margin-left: 15px;
                                display: flex;
                                flex-direction: column;
                                align-items: center;
                            "
                        >
                            <img id="mac_img" src="@/assets/modules/sys/icons/login/icon-mac.svg" style="height: 25px" />
                            <span style="
                                    color: #888;
                                    font-size: 12px;
                                    line-height: 0;
                                    margin-top: 7px;
                                "
                            >Mac</span>
                        </div>
                    </a>
                </div>
                <div class="bottom-info">
                    <div class="copy-right" style="cursor: pointer;">
                        <a href="https://qiantong.tech/" target="_blank">
                            Copyright© {{ new Date().getFullYear() }}
                            <span style="color: var(--qt-login-primary)">{{ td('login.info.companyName') }}</span>
                            {{ td('login.info.copyrightOwner') }}
                        </a>
                    </div>

                    <div class="record" @click="goKtPage()">
                        <img src="https://www.asktempo.com/statics/images/an.png" alt="" />
                        <!--            Su ICP No. 2022008519-1-->
                        &nbsp;&nbsp;
                        {{
                            contentDetail && contentDetail.recordNumber
                                ? contentDetail.recordNumber
                                : '苏ICP备2022008519号-3'
                        }}
                    </div>
                </div>
            </div>
        </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="td('login.forgetPassword')"
      class="fp-form-dialog"
      width="650px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
        <el-form
          :model="fpForm"
          label-width="auto"
          :label-position="labelPosition"
          style="padding: 10px 60px 0"
        >
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item :label="td('login.username')" :label-position="labelPosition">
                        <el-input v-model="fpForm.name" :placeholder="td('login.usernameInputPlaceholder')" />
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item :label="td('login.code')" :label-position="labelPosition">
                        <div class="wrapper">
                            <el-input v-model="fpForm.code" :placeholder="td('login.codePlaceholder')" />
                            <el-button
                              type="primary"
                              :disabled="codeFlag"
                              @click="handleFPCodeClick"
                              style="margin-left: 10px"
                            >{{ codeFlag ? `${codeTime}s` : td('login.getCode') }}</el-button>
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item :label="td('login.newPassword')" :label-position="labelPosition">
                        <el-input v-model="fpForm.password" :placeholder="td('login.newPasswordPlaceholder')" />
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item :label="td('login.confirmPassword')" :label-position="labelPosition">
                        <el-input v-model="fpForm.password2" :placeholder="td('login.confirmPasswordPlaceholder')" />
                    </el-form-item>
                </el-col>
            </el-row>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button type="primary" @click="dialogVisible = false"> {{ td('login.resetPassword') }} </el-button>
            </div>
        </template>
    </el-dialog>
    <!-- </div> -->
</template>

<script setup>
import { ref, computed } from 'vue';

import useDefaultLang from "@/composables/useDefaultLang";
import { getCodeImg } from '@/api/system/login';

import Cookies from 'js-cookie';

import { encrypt, decrypt } from '@/utils/jsencrypt';
import useUserStore from '@/store/system/user.js';
import useLocaleStore from '@/store/system/locale.js';
import { useLocale } from '@/composables/useLocale';
import LoginRibbonPoster from './components/LoginRibbonPoster.vue';
import { useTimeGreeting } from '@/composables/useTimeGreeting';
import { getContent } from '@/api/system/system/content';
import defaultLogo from '@/assets/modules/sys/images/login/logo-qdata.png';

const { td } = useDefaultLang();
const { changeLocale } = useLocale();
const { greeting } = useTimeGreeting();
const userStore = useUserStore();
const localeStore = useLocaleStore();
const dialogVisible = ref(false);
const { proxy } = getCurrentInstance();
const loading = ref(false);
const codeUrl = ref('');

const langOpen = ref(false);
const localeMap = computed(() => localeStore.getLocaleMap);
const currentLocaleName = computed(() => {
  const lang = localeStore.getCurrentLocale.lang;
  return localeMap.value.find((v) => v.lang === lang)?.name || lang;
});

const captchaEnabled = ref(true);
const codeFlag = ref(false);
const loginForm = ref({
    username: 'qData',
    password: 'qData123',
    rememberMe: false,
    code: '',
    uuid: ''
});
const fpForm = ref({
    username: '',
    password: '',
    password2: '',
    code: ''
});
// Configured carousel images replace the built-in poster once they have loaded.
const loginimglist = ref([{ id: 1, animated: true }]);

const getBackgroundStyle = (item) => {
    return {
        background: `url(${item.image}) center center / cover no-repeat`,
    };
};

const loginRules = computed(() => ({
    username: [{ required: true, trigger: 'blur', message: td('login.usernameRequired') }],
    password: [{ required: true, trigger: 'blur', message: td('login.passwordRequired') }],
    code: [{ required: true, trigger: 'change', message: td('login.codeRequired') }]
}));

const logo = ref(defaultLogo);
const contentDetail = ref(null);

const preloadImage = (src) => new Promise((resolve, reject) => {
    const image = new Image();
    image.onload = () => resolve(src);
    image.onerror = reject;
    image.src = src;
});

onMounted(() => {
    fetchContent();
});
const fetchContent = async () => {
    try {
        const res = await getContent(1);
        if (res.code == 200) {
            const data = res.data;
            contentDetail.value = data;
            const sysLogo = data.loginLogo;
            if (sysLogo) {
                preloadImage(sysLogo)
                    .then(() => {
                        logo.value = sysLogo;
                    })
                    .catch(() => {});
            }
            const carouselImageList = data.carouselImage ? data.carouselImage.split(',') : [];
            const carouselImgList = carouselImageList
                .filter(Boolean)
                .map((image, index) => ({ id: index + 1, image }));
            if (carouselImgList.length > 0) {
                // Keep the default scene visible until every remote slide can be painted.
                await Promise.all(carouselImgList.map((item) => preloadImage(item.image)));
                loginimglist.value = carouselImgList;
            }
        }
    } catch {
        // The bundled logo and scene are already visible, so failed configuration is non-blocking.
    }
};

// Switch language: update store + load language pack + refresh page
async function handleLangClick(lang) {
  langOpen.value = false;
  if (lang === localeStore.getCurrentLocale.lang) return;
  localeStore.setCurrentLocale({ lang });
  await changeLocale(lang);
  window.location.reload();
}

function getCookie() {
    const username = Cookies.get('username');
    const password = Cookies.get('password');
    const rememberMe = Cookies.get('rememberMe');
    loginForm.value = {
        username: username === undefined ? loginForm.value.username : username,
        password: password === undefined ? loginForm.value.password : decrypt(password),
        rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
    };
}
getCookie();

function getCode() {
    getCodeImg().then((res) => {
        captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled;
        if (captchaEnabled.value) {
            codeUrl.value = 'data:image/gif;base64,' + res.img;
            loginForm.value.uuid = res.uuid;
        }
    });
}
getCode();

function handleLogin() {
    localStorage.setItem('username', loginForm.value.username);
    proxy.$refs.loginRef.validate((valid) => {
        if (valid) {
            loading.value = true;
            // Check the Require to remember password setting and set it in cookies to remember username and password.
            if (loginForm.value.rememberMe) {
                Cookies.set('username', loginForm.value.username, { expires: 30 });
                Cookies.set('password', encrypt(loginForm.value.password), { expires: 30 });
                Cookies.set('rememberMe', loginForm.value.rememberMe, { expires: 30 });
            } else {
                // Otherwise remove
                Cookies.remove('username');
                Cookies.remove('password');
                Cookies.remove('rememberMe');
            }
            // Call the login method of action
            userStore
                .login(loginForm.value)
                .then(() => {
                    window.location.href = '/index';
                })
                .catch(() => {
                    loading.value = false;
                    // Get verification code again
                    if (captchaEnabled.value) {
                        getCode();
                    }
                });
        }
    });
}
const timeValue = 3;
const codeTime = ref(timeValue);
function handleFPCodeClick() {
    if (codeFlag.value) return;
    codeFlag.value = !codeFlag.value;
    setInterval(() => {
        if (codeTime.value > 1) {
            codeTime.value--;
        } else {
            clearInterval();
            codeTime.value = timeValue;
            codeFlag.value = false;
        }
    }, 1000);
}
//Click on the registration number to adjust the Ministry of Industry and Information Technology
function goKtPage() {
    // Open link in new window
    window.open('https://beian.miit.gov.cn/#/Integrated/index', '_blank'); // Open link in new window
}
</script>

<style lang="scss">
.el-carousel__button {
    background-color: var(--qt-login-primary);
}

.fp-form-dialog {
    .wrapper {
        width: 100%;
        display: flex;
        justify-content: space-between;
        align-items: center;

        .el-button {
            width: 102px;
            min-width: 102px;
        }
    }

    .el-dialog__body {
        height: 316px !important;
    }

    .el-button {
        background: var(--qt-login-primary);
        border-radius: var(--qt-radius-small) var(--qt-radius-small) var(--qt-radius-small) var(--qt-radius-small);
        border: 1px solid var(--qt-login-primary);
    }
}
</style>

<style scoped lang="scss">
.language {
  position: relative;
  display: flex;
  align-items: center;
  font-family: PingFang SC;
  color: #666666;
  cursor: pointer;
  user-select: none;
  font-weight: 600;
  margin-left: auto;
  margin-right: 4%;

  .language-icon {
    display: block;
    width: 16px;
    height: 16px;
    margin-right: 6px;
  }

  .language-name {
    font-size: 15px;
    margin-right: var(--qt-space-2);
  }

  :deep(.language-switch) {
    display: block;
    transition: all var(--qt-motion-duration) ease-in-out;
  }

  .language-list {
    display: none;
    background: var(--qt-surface-background);
    box-shadow: 0px 5px 10px 0px rgba(51, 51, 51, 0.2);
    border-radius: 8px;
    padding: var(--qt-space-2) 0 9px;
    position: absolute;
    top: calc(100% + 10px);
    right: 0;
    font-weight: var(--qt-font-weight-medium);

    .lang-item {
      width: 100%;
      height: 31px;
      font-weight: var(--qt-font-weight-regular);
      font-size: 15px;
      color: var(--qt-text-primary);
      line-height: 31px;
      padding: 0 27px;
      white-space: nowrap;

      &:hover {
        font-weight: var(--qt-font-weight-medium);
        color: var(--login-primary-color);
        background-color: rgba($color: #eff6fe, $alpha: 0.5);
      }
    }
  }

  &.language-open {
    :deep(.language-switch) {
      transform: rotate(90deg);
    }

    .language-list {
      display: block;
    }
  }
}

.login-two {
    height: 100%;
    width: 100%;
    min-width: 0;
    overflow: auto;
    display: flex;

        :deep(.el-carousel__container) {
            height: 100%;
        }

    .form-actions {
        display: flex;
        align-items: center;
        justify-content: space-between;
        cursor: pointer;
    }

    :deep(.el-form-item__content) {
        justify-content: space-between;
    }

    :deep(.el-input--medium .el-input__inner) {
        height: 40px;
        line-height: 40px;
        padding-left: 35px;
        border-radius: var(--qt-radius-medium);
        border: 1px solid #e6e6e6;
    }

    :deep(.el-input__icon.input-icon.svg-icon) {
        height: 45px;
        width: 14px;
        margin-left: 5px;
    }

    :deep(.el-form-item__error) {
        color: #ff4949;
        font-size: 12px;
        line-height: 1;
        // padding-top: 9px;
        position: absolute;
        top: 100%;
        left: 0;
    }

    :deep(.el-checkbox) {
        padding: 0 !important;
    }

    .login-code-img {
        height: 100%;
        width: 102px;
    }

    .login-code {
        width: 104px;
        height: 34px;
        float: right;
    }

    :deep(.el-form-item) {
        margin-bottom: 24px;
    }

    :deep(.el-input__prefix) {
        top: 1px !important;
        left: 15px !important;
    }

    .left-content {
        width: 55%;
        min-height: 750px;

        .contents {
            position: absolute;
            margin: 6% 0px 0px 13%;
            letter-spacing: 0em;
            font-family: 'sharp';

            .title {
                font-size: 53px;
                margin-bottom: -5px;
                color: #000000;
            }

            .en-title {
                font-size: 19px;
                margin-bottom: 70px;
                color: #000000;
            }

            .digest {
                font-size: 28px;
                color: #000000;
            }

            .content {
                width: 78%;
                font-size: 18px;
                line-height: 40px;
                color: #000000;
            }
        }

        .left-swiper {
            width: 100%;
            height: 100%;

            .swiper-wrapper,
            .login-carousel,
            .swiper-slide {
                width: 100%;
                height: 100%;
            }

            :deep(.el-carousel__container),
            :deep(.el-carousel__item) {
                height: 100%;
            }

            .swiper-imagesize {
                width: 100%;
                height: 100%;
                // object-fit: cover;
            }

            :deep(.swiper-pagination-bullets .swiper-pagination-bullet) {
                width: 36px;
                height: 4px;
                background: rgba(0, 0, 0, 0.5);
                border-radius: 3px;
                margin-bottom: 30px;
                //opacity: 0.5;
            }
        }
    }

    .iconfont {
        font-size: 17px !important;
    }

    .right-content {
        width: 45%;
        min-height: 750px;
        background: var(--qt-surface-background);
        position: relative;
        padding: 30px 0 var(--qt-space-5) 0;
        display: flex;
        flex-direction: column;
        justify-content: space-between;

        .logo {
            //width: 100px;
            height: 33px;
            margin-left: 20%;
            display: flex;

            img {
                // width: 100%;
                height: 100%;
            }
        }

        .greeting {
            margin-left: 20%;

            .entry-period {
                font-size: 25px;
                font-weight: var(--qt-font-weight-regular);
                margin-bottom: 6px;
                color: rgba(57, 63, 79, 1);
            }

            .entry-greeting {
                font-size: 12px;
                font-weight: var(--qt-font-weight-regular);
                color: #888;
            }
        }

        .login-panel {
            margin-left: 20%;
            box-sizing: border-box;
            margin-top: 30px;
            width: 400px;
            height: 400px;
            box-shadow: -22px -22px 44px 0px rgba(255, 255, 255, 1),
                22px 22px 44px 0px rgba(217, 217, 217, 1);
            border-radius: 8px;
            padding: 0 38px;
            position: relative;
            overflow: hidden;

            :deep(.el-form-item) {
                margin-bottom: var(--qt-space-5);
            }

            .titles {
                text-align: center;
                line-height: 65px;
                height: 65px;
                border-bottom: 1px solid rgba(0, 0, 0, 0.1);
                font-size: 18px;
                font-weight: var(--qt-font-weight-bold);
                color: var(--qt-text-primary);
                margin-bottom: 30px;
            }

            .titles-bar {
                width: 65px;
                height: 2px;
                background: var(--qt-login-primary);
                top: 66px;
                position: absolute;
                left: 50%;
                transform: translateX(-50%);
            }

            .code-class {
                width: 63%;
            }
        }

        :deep(.el-button--medium) {
            padding: var(--qt-space-3) var(--qt-space-5);
            // margin-top: 10px;
        }

        .description {
            margin-top: 30px;
            margin-left: 15%;

            .contact {
                font-size: var(--qt-font-size-base);
                color: #666666;
                display: flex;
                align-items: center;
                height: 42px;
                line-height: 42px;
                width: 173px;

                img {
                    width: 32px;
                    height: 32px;
                    margin-right: var(--qt-space-4);
                }

                p {
                    height: 20px;
                    line-height: 20px;
                    font-size: 16px;
                    // font-weight: 500px;
                    color: #000000;
                    margin: 0;
                }

                p:first-child {
                    font-weight: 500px;
                    font-size: var(--qt-font-size-base);
                    color: #6d6d6d;
                }
            }
        }

        .chrome-wrap {
            display: flex;
            margin-left: 15%;
            align-items: center;
            margin-top: var(--qt-space-2);
        }

        .bottom-info {
            margin-top: var(--qt-space-5);
            margin-left: 15%;
            height: 17px;
            font-size: 12px;
            font-weight: 400px;
            left: 0px;
            color: #6d6d6d;
            line-height: 17px;
            display: flex;
            align-items: center;

            .record {
                cursor: pointer;
                margin-left: var(--qt-space-5);
                display: flex;
                align-items: center;
            }
        }
    }
}

</style>

<style lang="scss" scoped>
@media screen and (max-width: 1299px) {
    .login-two {
        .left-content { flex: 1; min-width: 0; }

        .right-content {
            width: max(45%, 375px);
            padding-inline: clamp(var(--qt-space-5), 3vw, 38px);

            .logo, .greeting, .login-panel {
                margin-left: 0;
            }

            .login-panel { width: min(100%, 400px); }
        }
    }
}

@media screen and (max-width: 768px) {
    .login-two {
        min-width: 300px;

        .left-content {
            display: none;
        }

        .right-content {
            width: 100%;
            min-height: 300px;
            justify-content: flex-start;
            align-items: center;
            padding: var(--qt-space-5) 14px var(--qt-space-5) 14px;

            .logo {
                margin-left: 0;
                text-align: center;
            }

            .greeting {
                margin-left: 0;
                margin-top: var(--qt-space-5);
                text-align: center;

                .entry-period {
                    font-size: 16px;
                }
            }

            .login-panel {
                margin-left: 0;
                margin-top: var(--qt-space-5);
                width: auto;
                height: 360px;
                padding: 0 var(--qt-space-5);
                box-shadow: 5px 5px 10px 2px #eee;

                .titles {
                    margin: 0 0 var(--qt-space-5) 0;
                }

                .titles-bar {
                    top: 48px;
                }

                .code-class {
                    width: 55%;
                }
            }

            .description {
                width: 100%;
                margin-left: 0;
                margin-top: 10px;

                .contact {
                    width: 48%;

                    img {
                        width: 28px;
                        height: 28px;
                        margin-right: var(--qt-space-3);
                    }

                    p {
                        font-size: 12px;
                    }
                }
            }

            .chrome-wrap {
                margin-left: 0;
                display: none;
            }

            .bottom-info {
                margin-left: 0;
                margin-top: 10px;
                flex-direction: column;
            }
        }
    }
}

.app-container {
    padding: 0px;
    margin: 0px;
    background-color: var(--qt-surface-background);
    min-height: 100%;
}
</style>
