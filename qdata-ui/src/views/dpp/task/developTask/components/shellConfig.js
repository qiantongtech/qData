export function shellConfig(data, fallbackCron = "") {
  const config = JSON.parse(JSON.stringify(data || {}));
  return {
    rawScript: config.rawScript || "",
    arguments: config.arguments || [],
    globalParams: config.globalParams || [],
    localParams: config.localParams || [],
    crontab: config.crontab || fallbackCron,
    timeout: config.timeout ?? 10,
    failRetryTimes: config.failRetryTimes ?? 0,
    failRetryInterval: config.failRetryInterval ?? 1,
    environment: config.environment || "default",
    timezoneId: config.timezoneId || "Asia/Shanghai",
    scheduleStart: config.scheduleStart || null,
    scheduleEnd: config.scheduleEnd || null,
    failureStrategy: config.failureStrategy || "CONTINUE",
    executionType: config.executionType || "SERIAL_WAIT",
  };
}
