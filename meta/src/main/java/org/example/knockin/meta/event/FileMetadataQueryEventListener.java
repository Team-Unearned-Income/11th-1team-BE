package org.example.knockin.meta.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.service.impl.FileMetadataQueryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FileMetadataQueryEventListener {
    private final FileMetadataQueryService service;

    @EventListener
    public void handle(FileSavedNamesQueryEvent event) {
        event.complete(service.findSavedNames(event.getFileIds(), event.isIncludeDeleted()));
    }
}
