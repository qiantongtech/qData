@rem This file is part of qData.
@rem
@rem Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
@rem
@rem Use, reproduction, modification, and distribution of this file are
@rem subject to the terms of the LICENSE file in the project root directory.
@rem
@rem For both commercial and non-commercial use, you must comply with the
@rem requirements in LICENSE to retain the qData logo, copyright notices,
@rem license notices, and attribution information. Any removal, concealment,
@rem obscuring, replacement, or modification of such marks or notices requires
@rem a separate commercial license obtained in advance from
@rem Jiangsu Qiantong Technology Co., Ltd.
@rem
@rem When reproducing, modifying, or distributing this file or derivative
@rem source code, you must retain this file header notice in its entirety.
@rem
@rem This notice is a summary of the license terms. The LICENSE file governs
@rem the specific rights and obligations.
@rem
@rem Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html

docker buildx build --platform linux/amd64,linux/arm64 --no-cache --provenance=false --sbom=false --push -t crpi-kf13onfj0v8f6jax.cn-shanghai.personal.cr.aliyuncs.com/qiantongkeji/qdata-service-ai-ce:1.6.11 .
