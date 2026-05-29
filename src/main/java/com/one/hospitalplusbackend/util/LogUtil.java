package com.one.hospitalplusbackend.util;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LogUtil {

    private LogUtil() {
    }

    public static void info(String action, String message) {
        log.info("{} | {}", action, message);
    }

    public static void warn(String action, String message) {
        log.warn("{} | {}", action, message);
    }

    public static void error(String action, String message) {
        log.error("{} | {}", action, message);
    }
}