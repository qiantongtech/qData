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

package tech.qiantong.qdata.module.dpp.utils.ds.component.other;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ShellComponentTest {

    @Test
    public void passesLiteralArgumentsAndBizdateToBash() throws Exception {
        Assumptions.assumeTrue(Files.isExecutable(Paths.get("/bin/bash")));
        List<String> arguments = Arrays.asList("has spaces", "O'Reilly", "${literal}", "", "last\n", "$(exit 77)", "中文");
        Map<String, Object> params = new HashMap<>();
        params.put("arguments", arguments);
        params.put("rawScript", "#!/bin/bash\r\nprintf '<%s>\\n' \"$bizdate\" \"$@\"\r\n");

        Map<String, Object> compiled = new ShellComponent().parse(params);

        assertEquals(Collections.emptyList(), compiled.get("resourceList"));
        assertEquals(Collections.emptyList(), compiled.get("localParams"));
        Path script = Files.createTempFile("qdata-shell-test", ".sh");
        Path output = Files.createTempFile("qdata-shell-test", ".log");
        Process process = null;
        try {
            String rendered = compiled.get("rawScript").toString().replace("${system.biz.date}", "20261229");
            Files.write(script, rendered.getBytes(StandardCharsets.UTF_8));
            process = new ProcessBuilder("/bin/bash", script.toString())
                    .redirectErrorStream(true).redirectOutput(output.toFile()).start();
            assertTrue(process.waitFor(10, TimeUnit.SECONDS));
            assertEquals(0, process.exitValue());
            assertEquals("<20261229>\n<has spaces>\n<O'Reilly>\n"
                    + "<${literal}>\n<>\n<last\n>\n<$(exit 77)>\n<中文>\n",
                    new String(Files.readAllBytes(output), StandardCharsets.UTF_8));
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
            Files.deleteIfExists(script);
            Files.deleteIfExists(output);
        }
    }

    @Test
    public void forwardsInputAndOutputParameterDeclarations() {
        List<Map<String, String>> parameters = Arrays.asList(
                Collections.singletonMap("direct", "IN"), Collections.singletonMap("direct", "OUT"));
        Map<String, Object> config = new HashMap<>();
        config.put("rawScript", "echo ok");
        config.put("localParams", parameters);
        assertEquals(parameters, new ShellComponent().parse(config).get("localParams"));
    }
}
