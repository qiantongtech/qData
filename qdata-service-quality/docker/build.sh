#!/bin/bash
# This file is part of qData.
#
# Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
#
# Use, reproduction, modification, and distribution of this file are
# subject to the terms of the LICENSE file in the project root directory.
#
# For both commercial and non-commercial use, you must comply with the
# requirements in LICENSE to retain the qData logo, copyright notices,
# license notices, and attribution information. Any removal, concealment,
# obscuring, replacement, or modification of such marks or notices requires
# a separate commercial license obtained in advance from
# Jiangsu Qiantong Technology Co., Ltd.
#
# When reproducing, modifying, or distributing this file or derivative
# source code, you must retain this file header notice in its entirety.
#
# This notice is a summary of the license terms. The LICENSE file governs
# the specific rights and obligations.
#
# Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html

# Create builder (key step)
docker buildx create \
  --name qdata-builder \
  --driver docker-container \
  --use

# Start builder (load QEMU, etc.)
docker buildx inspect --bootstrap

# Build AMD64 (x86_64) version
cd /mnt/c/Users/Ming/Desktop/qData/qdata-service-quality-ce # Change the path to your own path

docker buildx build \
  --platform linux/amd64 \
  --no-cache \
  -t crpi-kf13onfj0v8f6jax.cn-shanghai.personal.cr.aliyuncs.com/qiantongkeji/qdata-service-quality-ce:1.6.10 \
  --file=docker/Dockerfile \
  --load \
  /mnt/c/Users/Ming/Desktop/qData/qdata-service-quality-ce # Change the context path to your own path

# Build ARM64 (adapted to Kunpeng, Feiteng, Raspberry Pi and other ARM servers)
docker buildx build \
  --platform linux/arm64 \
  --no-cache \
  -t crpi-kf13onfj0v8f6jax.cn-shanghai.personal.cr.aliyuncs.com/qiantongkeji/qdata-service-quality-ce:1.6.10 \
  --file=docker/Dockerfile \
  --load \
  /mnt/c/Users/Ming/Desktop/qData/qdata-service-quality-ce # Change the context path to your own path

# Check if ARM64 is supported
docker inspect crpi-kf13onfj0v8f6jax.cn-shanghai.personal.cr.aliyuncs.com/qiantongkeji/qdata-service-quality-ce:1.6.10 --format '{{.Architecture}}'

# Delete the previously built builder (optional but recommended, keep it clean)
docker buildx rm qdata-builder

# Start new container
docker run -d \
  --name qdata-service-quality-ce \
  -p 8083:8083 \
  crpi-kf13onfj0v8f6jax.cn-shanghai.personal.cr.aliyuncs.com/qiantongkeji/qdata-service-quality-ce:1.6.10
