package org.example.knockin.room.dto;

import org.example.knockin.room.event.RoomExtraOptionsQueryEvent;

public record RoomExtraOptionDto(
        Long id,
        String name,
        String imageUrl,
        boolean deleted
) implements RoomExtraOptionsQueryEvent.Info {}
