package org.example.knockin.meta.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.meta.service.impl.ChatFileService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ChatFileEventListener {
    private final ChatFileService service;

    @EventListener
    public void handle(ChatImageUploadEvent event) {
        event.complete(service.saveChatImage(event.getFile()));
    }

    @EventListener
    public void handle(ChatImageFileQueryEvent event) {
        event.complete(service.findChatImageId(event.getSavedFileName()));
    }

    @EventListener
    public void handle(FileNamesQueryEvent event) {
        event.complete(service.findFileNames(event.getFileIds()));
    }
}
