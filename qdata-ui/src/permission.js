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

import router, { resetRouter } from "./router";

import { ElMessage } from "element-plus";
import NProgress from "nprogress";

import "nprogress/nprogress.css";

import { getToken } from "@/utils/auth";
import { isHttp } from "@/utils/validate";
import { isRelogin } from "@/utils/request";
import useUserStore from "@/store/system/user";
import useSettingsStore from "@/store/system/settings";
import usePermissionStore from "@/store/system/permission";
import { i18n } from '@/plugins/vueI18n'

NProgress.configure({ showSpinner: false });

// Authentication mode
const authType = import.meta.env.VITE_APP_AUTH_TYPE;
// Application ID
const clientId = import.meta.env.VITE_APP_CLIENTID;
// Server address
const serverUrl = import.meta.env.VITE_APP_SERVER_URL;
// Current APP address
const appUrl = import.meta.env.VITE_APP_THIS_APP_URL;

const whiteList = ["/login", "/register", "/sso/login", "/sso",];

router.beforeEach((to, from, next) => {
  NProgress.start();

  if (getToken()) {
    const title = i18n.global.te(`router.${to.meta.lang}`)?i18n.global.t(`router.${to.meta.lang}`):to.meta.title;
    to.meta.title && useSettingsStore().setTitle(title);

    if (to.path === "/login") {
      next({ path: "/" });
      NProgress.done();
    } else if (whiteList.indexOf(to.path) !== -1) {
      next();
    } else {
      if (useUserStore().roles.length === 0) {
        isRelogin.show = true;
        useUserStore()
          .getInfo()
          .then(() => {
            isRelogin.show = false;
            usePermissionStore()
              .generateRoutes()
              .then((accessRoutes) => {
                accessRoutes.forEach((route) => {
                  if (!isHttp(route.path)) {
                    router.addRoute(route);
                  }
                });
                next({ ...to, replace: true });
              });
          })
          .catch((err) => {
            useUserStore()
              .logOut()
              .then(() => {
                ElMessage.error(err);
                next({ path: "/" });
              });
          });
      } else {
        next();
      }
    }
  } else {
    if (whiteList.indexOf(to.path) !== -1) {
      next();
    } else {
      if (authType !== "sso") {
        next(`/login?redirect=${to.fullPath}`);
      } else {
        if (to.path.indexOf("/login") !== -1) {
          next(`/login?redirect=${to.fullPath}`);
        } else {
          window.location.href =
            serverUrl +
            "/oauth2/authorize?" +
            "response_type=code" +
            "&client_id=" + clientId +
            "&redirect_uri=" + appUrl + "/sso" +
            "&state=" + to.fullPath;
        }
      }
      NProgress.done();
    }
  }
});

router.afterEach(() => {
  NProgress.done();
});
