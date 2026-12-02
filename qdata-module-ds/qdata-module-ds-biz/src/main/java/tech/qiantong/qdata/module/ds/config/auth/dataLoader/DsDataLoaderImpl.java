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

package tech.qiantong.qdata.module.ds.config.auth.dataLoader;

import cn.dev33.satoken.oauth2.consts.GrantType;
import cn.dev33.satoken.oauth2.data.loader.SaOAuth2DataLoader;
import cn.dev33.satoken.oauth2.data.model.loader.SaClientModel;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.IdUtil;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.module.att.api.client.ClientApi;
import tech.qiantong.qdata.module.att.api.client.dto.AttClientRespDTO;

import javax.annotation.Resource;

/**
 * Sa-Token OAuth2 custom data loader.
 * @author Ming
 */
@Component
public class DsDataLoaderImpl implements SaOAuth2DataLoader {

    @Resource
    private ClientApi clientApi;

    /**
     * Gets client information by clientId.
     * @param clientId application ID
     * @return the client application model
     */
    @Override
    public SaClientModel getClientModel(String clientId) {
        AttClientRespDTO client = clientApi.getClient(Convert.toLong(clientId));

        if (client != null) {
            return new SaClientModel()
                    // client id
                    .setClientId(client.getId().toString())
                    // Client secret.
                    .setClientSecret(client.getSecret())
                    // All authorized URLs.
                    .addAllowRedirectUris("*")
                    // All granted permissions.
                    .addContractScopes("openid", "userid", "userinfo")
                    // All allowed grant types.
                    .addAllowGrantTypes(
                            GrantType.authorization_code,
                            GrantType.implicit,
                            GrantType.refresh_token,
                            GrantType.password,
                            GrantType.client_credentials
                    );
        } else {
            return null;
        }
    }

    /**
     * Gets the openid by clientId and loginId.
     * @param clientId application ID
     * @param loginId account ID
     * @return openid
     */
    @Override
    public String getOpenid(String clientId, Object loginId) {
        // TODO: currently generated randomly.
        return IdUtil.fastSimpleUUID();
    }

}
