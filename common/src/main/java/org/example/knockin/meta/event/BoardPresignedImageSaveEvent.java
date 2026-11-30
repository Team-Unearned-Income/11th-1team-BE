package org.example.knockin.meta.event;

import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
public class BoardPresignedImageSaveEvent extends SynchronousQueryEvent<Long> {

    private final String fileKey;
    private final String originalFilename;
    private final Long memberId;

    public BoardPresignedImageSaveEvent(String fileKey, String originalFilename, Long memberId) {
        this.fileKey = fileKey;
        this.originalFilename = originalFilename;
        this.memberId = memberId;
    }
}
