package org.example.knockin.meta.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.meta.entity.FileType;
import org.springframework.web.multipart.MultipartFile;

@Getter
@RequiredArgsConstructor
public final class FileUploadEvent extends SynchronousQueryEvent<Long> {
    private final MultipartFile file;
    private final FileType fileType;
}
