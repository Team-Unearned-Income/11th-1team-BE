package org.example.knockin.meta.dto;

import org.example.knockin.meta.event.FileDetailsQueryEvent;

public record FileDetailDto(Long id, String savedFileName, Boolean deleted) implements FileDetailsQueryEvent.Info {}
