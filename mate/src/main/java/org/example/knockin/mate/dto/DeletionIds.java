package org.example.knockin.mate.dto;

import java.util.List;

public record DeletionIds(List<Long> matchingRequestIds, List<Long> calendarIds) {
}
