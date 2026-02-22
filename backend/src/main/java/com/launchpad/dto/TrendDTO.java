package com.launchpad.dto;

import java.util.List;
import java.util.Map;

public class TrendDTO {

    private List<String> labels;
    private List<Long> values;

    public TrendDTO() {}

    public TrendDTO(List<String> labels, List<Long> values) {
        this.labels = labels;
        this.values = values;
    }

    public static TrendDTO fromPairs(List<Object[]> pairs) {
        List<String> labels = pairs.stream()
            .map(p -> p[0].toString())
            .toList();
        List<Long> values = pairs.stream()
            .map(p -> (Long) p[1])
            .toList();
        return new TrendDTO(labels, values);
    }

    public List<String> getLabels() { return labels; }
    public void setLabels(List<String> labels) { this.labels = labels; }

    public List<Long> getValues() { return values; }
    public void setValues(List<Long> values) { this.values = values; }
}
