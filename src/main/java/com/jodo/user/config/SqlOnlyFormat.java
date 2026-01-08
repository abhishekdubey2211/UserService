package com.jodo.user.config;

import com.p6spy.engine.spy.appender.MessageFormattingStrategy;

public class SqlOnlyFormat implements MessageFormattingStrategy {
    @Override
    public String formatMessage(int connectionId, String now, long elapsed, String category, String prepared, String sql, String url) {
        if (sql == null || sql.trim().isEmpty()) return "";
        System.out.println(sql.trim() + ";");  // Direct to console with no Spring log decoration
        return "";
    }
}