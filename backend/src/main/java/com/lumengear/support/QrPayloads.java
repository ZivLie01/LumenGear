package com.lumengear.support;

public final class QrPayloads {

    public static final String PREFIX = "LUMENGEAR:GEAR:";

    private QrPayloads() {
    }

    public static String of(String token) {
        return PREFIX + token;
    }

    public static String tokenOf(String raw) {
        if (raw == null || raw.isBlank()) {
            throw BusinessException.badRequest("请输入二维码内容");
        }
        String text = raw.trim();
        if (text.startsWith(PREFIX)) {
            text = text.substring(PREFIX.length()).trim();
        }
        if (text.isEmpty() || text.length() > 64) {
            throw BusinessException.badRequest("二维码内容无法识别");
        }
        return text;
    }
}
