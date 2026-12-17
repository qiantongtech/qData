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

package tech.qiantong.qdata.common.core.classLoader;

import javax.tools.FileObject;
import javax.tools.ForwardingJavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.JavaFileObject.Kind;
import javax.tools.StandardJavaFileManager;
import java.io.IOException;

/**
 * <P>
 * 用途:
 * </p>
 *
 * @author: FXB
 * @create: 2025-10-11 18:01
 **/
public class DefaultClassFileManager extends ForwardingJavaFileManager {
    private DefaultJavaClassObject jclassObject;
    private boolean creatClass;

    public DefaultJavaClassObject getJavaClassObject() {
        return this.jclassObject;
    }

    public DefaultClassFileManager(StandardJavaFileManager standardManager, boolean creatClass) {
        super(standardManager);
        this.creatClass = creatClass;
    }

    public JavaFileObject getJavaFileForOutput(Location location, String className, Kind kind, FileObject sibling) throws IOException {
        this.jclassObject = new DefaultJavaClassObject(className, kind);
        return (JavaFileObject)(this.creatClass ? super.fileManager.getJavaFileForOutput(location, className, kind, sibling) : this.jclassObject);
    }
}
