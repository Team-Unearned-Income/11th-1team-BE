package org.example.knockin.mate.dto;

import org.example.knockin.mate.entity.RoommateRequiredStatus;
import org.example.knockin.mate.event.ChatRoommateStatusesQueryEvent;

public record ChatRoommateStatusDto(
        RoommateRequiredStatus status,
        boolean roommate
) implements ChatRoommateStatusesQueryEvent.Status {}
