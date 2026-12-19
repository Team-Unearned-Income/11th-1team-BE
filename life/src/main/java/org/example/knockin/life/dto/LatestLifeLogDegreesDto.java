package org.example.knockin.life.dto;

import org.example.knockin.life.event.LatestLifeLogDegreesQueryEvent;

public record LatestLifeLogDegreesDto(
        Long lifestyle,
        Long preference,
        Long weight
) implements LatestLifeLogDegreesQueryEvent.Degrees {}
