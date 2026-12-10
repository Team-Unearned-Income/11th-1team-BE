package org.example.knockin.room.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.event.FileDetailsQueryEvent;
import org.example.knockin.room.event.RoomExtraOptionsQueryEvent;
import org.example.knockin.room.event.RoomTypeCatalogQueryEvent;
import org.example.knockin.room.repository.RoomMetadataRepository;
import org.example.knockin.room.repository.row.RoomMetadataRow;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardRoomMetadataQueryService {
    private final RoomMetadataRepository repository;
    private final ApplicationEventPublisher eventPublisher;

    public Map<Long, RoomTypeCatalogQueryEvent.Info> findTypeCatalog() {
        List<RoomMetadataRow> rows = repository.findTypeCatalog();
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(rows.stream().map(RoomMetadataRow::fileId).toList());
        return rows.stream().map(row -> new RoomTypeCatalogQueryEvent.Info(
                        row.id(), row.name(), activeFileName(files, row.fileId())))
                .collect(Collectors.toUnmodifiableMap(RoomTypeCatalogQueryEvent.Info::id, row -> row));
    }

    public List<RoomExtraOptionsQueryEvent.Info> findOptions(List<Long> optionIds) {
        if (optionIds.isEmpty()) return List.of();
        List<RoomMetadataRow> rows = repository.findOptions(optionIds);
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(rows.stream().map(RoomMetadataRow::fileId).toList());
        return rows.stream().map(row -> new RoomExtraOptionsQueryEvent.Info(
                row.id(), row.name(), activeFileName(files, row.fileId()), row.deleted())).toList();
    }

    private Map<Long, FileDetailsQueryEvent.Info> findFiles(List<Long> fileIds) {
        List<Long> ids = fileIds.stream().filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? Map.of() : new FileDetailsQueryEvent(ids).publish(eventPublisher);
    }

    private String activeFileName(Map<Long, FileDetailsQueryEvent.Info> files, Long fileId) {
        FileDetailsQueryEvent.Info file = fileId == null ? null : files.get(fileId);
        return file != null && Boolean.FALSE.equals(file.deleted()) ? file.savedFileName() : null;
    }
}
