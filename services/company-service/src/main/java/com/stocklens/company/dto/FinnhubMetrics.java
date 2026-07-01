package com.stocklens.company.dto;

import java.util.Map;

public record FinnhubMetrics(Map<String, Object> metric) {

    public double get(String key) {
        if (metric == null) {
            return 0.0;
        }
        Object value = metric.get(key);
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return 0.0;
    }
}
