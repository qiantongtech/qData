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

package tech.qiantong.qdata.module.dpp.config;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.Data;
import lombok.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.function.Function;

/** 仅登记项目可用的已部署环境。解释器路径和环境脚本由 DS 管理。 */
@Data
@Component
@ConfigurationProperties(prefix = "dpp.python")
public class PythonEnvironmentConfig {

    private Map<Long, List<Option>> projects = new HashMap<>();

    // 仅明确授权的项目及 Worker 组可试运行，不回退到其他组。
    private Map<Long, List<String>> debugWorkerGroups = new HashMap<>();

    // 文件名相对于 DS 租户资源目录。只允许后台显式分配给项目的文件。
    private Map<Long, List<String>> resources = new HashMap<>();

    // 按 DS 环境编码登记已预装的包，环境快照无需复制完整清单。
    private Map<String, Map<String, String>> packages = new HashMap<>();

    @Value
    public static class RuntimeSettings {
        Option environment;
        List<Map<String, String>> resourceList;
    }

    @Data
    public static class Option {
        // DS 编码在浏览器端按字符串传递，避免长整型丢失精度。
        private String code;
        private String name;
        private String version;
        private String workerGroup = "default";
    }

    public static boolean isResourcePath(String path) {
        if (path == null || !path.matches("[\\p{L}\\p{N}_.-]+(/[\\p{L}\\p{N}_.-]+)*")) {
            return false;
        }
        List<String> parts = Arrays.asList(path.split("/"));
        return !parts.contains("..") && !parts.contains(".");
    }

    @PostConstruct
    public void validate() {
        resources.forEach((projectId, paths) -> {
            Set<String> names = new HashSet<>();
            for (String path : paths) {
                if (!isResourcePath(path) || !names.add(path)) {
                    throw new IllegalArgumentException("Invalid or duplicate Python resource for project " + projectId);
                }
            }
        });
        projects.forEach((projectId, options) -> {
            Set<String> codes = new HashSet<>();
            for (Option option : options) {
                if (option == null || StringUtils.isBlank(option.getName()) || StringUtils.isBlank(option.getWorkerGroup())
                        || option.getVersion() == null || !option.getVersion().matches("[0-9]+\\.[0-9]+(\\.[0-9]+)?")
                        || option.getCode() == null || !option.getCode().matches("[1-9][0-9]*")
                        || Long.parseLong(option.getCode()) <= 0 || !codes.add(option.getCode())) {
                    throw new IllegalArgumentException("Invalid or duplicate Python environment for project " + projectId);
                }
            }
        });
    }

    public List<Option> listByProject(Long projectId) {
        return projects.getOrDefault(projectId, Collections.emptyList());
    }

    public Map<String, Map<String, String>> packagesByProject(Long projectId) {
        Map<String, Map<String, String>> result = new LinkedHashMap<>();
        for (Option option : listByProject(projectId)) {
            if (packages.containsKey(option.getCode())) {
                result.put(option.getCode(), packages.get(option.getCode()));
            }
        }
        return result;
    }

    /** 在保存、上线及手动执行时核实授权，禁止把浏览器提供的存储地址下发到 Worker。 */
    public RuntimeSettings resolveSettings(Long projectId, String draftJson, Function<String, String> lookup) {
        JSONObject draft = JSON.parseObject(draftJson);
        Option environment = resolveEnvironment(projectId, draft);
        Object requirements = draft.get("pythonRequirements");
        if (requirements != null) {
            Map<String, String> installed = environment == null ? Collections.emptyMap()
                    : packages.getOrDefault(environment.getCode(), Collections.emptyMap());
            if (!(requirements instanceof Map) || !installed.entrySet().containsAll(((Map<?, ?>) requirements).entrySet())) {
                throw new ServiceException("dpp.python.dependencyUnavailable", "当前环境不满足脚本依赖，请检查包名和版本");
            }
        }

        List<Map<String, String>> files = new ArrayList<>();
        Object selected = draft.get("pythonResources");
        if (selected != null) {
            List<String> allowed = resources.getOrDefault(projectId, Collections.emptyList());
            if (!(selected instanceof List)) {
                throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
            }
            Set<String> seen = new LinkedHashSet<>();
            for (Object path : (List<?>) selected) {
                if (!(path instanceof String) || !allowed.contains(path) || !seen.add((String) path)) {
                    throw new ServiceException("dpp.python.resourceUnavailable", "资源文件已失效、重复或无权使用，请检查引用");
                }
            }
            for (String path : seen) {
                String fullName = lookup.apply(path);
                if (StringUtils.isBlank(fullName)) {
                    throw new ServiceException("dpp.python.resourceUnavailable", "资源文件已失效、重复或无权使用，请检查引用");
                }
                files.add(Collections.singletonMap("resourceName", fullName));
            }
        }
        return new RuntimeSettings(environment, files);
    }

    /** 旧任务沿用平台默认环境。显式选择的环境失效时禁止静默切换。 */
    private Option resolveEnvironment(Long projectId, JSONObject draft) {
        if (!draft.containsKey("pythonEnvironment")) {
            return null;
        }
        Object selected = draft.get("pythonEnvironment");
        for (Option option : listByProject(projectId)) {
            if (JSONObject.from(option).equals(selected)) {
                return option;
            }
        }
        throw new ServiceException("dpp.python.environmentUnavailable", "Python 执行环境已失效或无权使用，请重新选择并保存");
    }
}
