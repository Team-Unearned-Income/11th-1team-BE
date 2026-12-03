package org.example.knockin.meta.event;

import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;
import lombok.Getter;
import org.example.knockin.global.event.SynchronousQueryEvent;

@Getter
@RequiredArgsConstructor
public class ProfileImageSaveEvent extends SynchronousQueryEvent<Long> {
    private final MultipartFile file;
}
