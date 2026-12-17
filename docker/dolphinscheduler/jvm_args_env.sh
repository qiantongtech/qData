#
# Licensed to the Apache Software Foundation (ASF) under one or more
# contributor license agreements.  See the NOTICE file distributed with
# this work for additional information regarding copyright ownership.
# The ASF licenses this file to You under the Apache License, Version 2.0
# (the "License"); you may not use this file except in compliance with
# the License.  You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
# qData: replaces bin/jvm_args_env.sh of the dolphinscheduler-standalone-server
# image, which pins "-Xms2g -Xmx2g -Xmn1g". The maximum heap stays at 2g; the heap
# starts small, the young generation is sized on demand and SerialGC returns
# unused heap to the OS. Only bin/start.sh reads this file, so task processes
# launched by the worker are not affected. All other lines match the image.

-Xms256m
-Xmx2g
-XX:NewSize=64m
-XX:MaxNewSize=683m
-XX:+UseSerialGC
-XX:MinHeapFreeRatio=10
-XX:MaxHeapFreeRatio=30

-XX:+IgnoreUnrecognizedVMOptions
-XX:+PrintGCDateStamps
-XX:+PrintGCDetails
-Xloggc:gc.log

-XX:+ExitOnOutOfMemoryError
-XX:+HeapDumpOnOutOfMemoryError
-XX:HeapDumpPath=dump.hprof

-Duser.timezone=${SPRING_JACKSON_TIME_ZONE}
