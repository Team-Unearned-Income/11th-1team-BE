package org.example.knockin.util.dto;

public record ScaleRange(int min, int max) {
    public int maxGap() {
        return max - min;
    }
}
