# Shell 脚本开发

在「数据开发 → 离线开发」中新建 Shell 脚本。编辑页可保存、执行 Bash 语法检查、格式化和调试。首次保存会在任务所属的 DolphinScheduler 项目中创建同名工作流，后续保存更新该工作流。修改已上线的任务前先关闭调度并下线任务。上线任务即可手动运行，启用调度后按 Cron 自动执行。

新建进入编辑器后即可调试。调试使用编辑器里的当前脚本和配置，提交 DolphinScheduler 临时工作流，正式工作流仍以最近一次保存为准。

## 部署配置

格式化在浏览器中完成，所需的 WebAssembly 文件随前端一起部署。qData 后端使用 Bash 做语法检查。

Shell 默认使用 DolphinScheduler 的 `default` Worker Group。调试默认在任务所属项目创建临时工作流，并使用正式任务的 Worker Group。给 qData 的调度服务账号开通相应项目权限。Worker 需要 Bash 和 `base64`。

需要指定 Worker Group、环境或调试项目时，可以在 qData 服务中填入 DolphinScheduler 上的配置。下列值是配置示例。

```yaml
qdata:
  shell:
    worker-group: shell-prod
    environment-code: -1
    environments:
      analytics: 123456789
    debug:
      project-code: 234567890
      worker-group: shell-debug
      environment-code: -1
```

## 参数

- `$bizdate` 取 DolphinScheduler 的 `system.biz.date`。例如计划在 12 月 30 日凌晨跑一批前一天的数据时，业务日期为 `20261229`。
- 「命令行参数」按顺序传给 `$1`、`$2` 等位置参数。空值、空格、引号及换行按原值传入。
- 「自定义参数」提供调度默认值，手动运行可在弹窗中覆盖。「节点参数」支持 IN 和 OUT。配置 `region` 为输入时，脚本用 `${region}` 引用。配置 `result` 为输出时可用 `echo '${setValue(result=ok)}'` 将值交给调度器。Shell 子流程的输出同时声明在工作流上，供有依赖关系的下游节点读取。

任务详情提供代码、配置、版本记录、实例和基础信息。版本对比展示代码和配置差异。运行实例记录触发方式、执行版本、状态、耗时和运行次数。调试记录可从编辑页查看，调试工作流由服务定时清理。
