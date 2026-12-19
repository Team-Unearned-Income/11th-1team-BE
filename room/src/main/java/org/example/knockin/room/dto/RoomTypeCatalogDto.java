package org.example.knockin.room.dto;

import org.example.knockin.room.event.RoomTypeCatalogQueryEvent;

public record RoomTypeCatalogDto(Long id, String name, String imageUrl) implements RoomTypeCatalogQueryEvent.Info {}
