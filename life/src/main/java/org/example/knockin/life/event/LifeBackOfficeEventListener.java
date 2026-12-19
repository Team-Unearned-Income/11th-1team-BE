package org.example.knockin.life.event;

import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.LifeBackOfficeService;
import org.example.knockin.meta.event.FileUploadEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LifeBackOfficeEventListener {
    private final LifeBackOfficeService service;

    @EventListener
    public void handle(LifeBackOfficeEvents.SaveLifeStylePattern event) {
        event.complete(service.saveLifeStylePattern(event.getRequest(), event.getFile()));
    }

    @EventListener
    public void handle(LifeBackOfficeEvents.FindLifeStylePatternList event) {
        event.complete(service.findLifeStylePatternList(event.getPageable()));
    }

    @EventListener
    public void handle(LifeBackOfficeEvents.FindLifeStylePattern event) {
        event.complete(service.findLifeStylePattern(event.getPatternId()));
    }

    @EventListener
    public void handle(LifeBackOfficeEvents.ModifyLifeStylePattern event) {
        event.complete(service.modifyLifeStylePattern(event.getRequest(), event.getPatternId(), event.getFile()));
    }

    @EventListener
    public void handle(LifeBackOfficeEvents.DeleteLifeStylePattern event) {
        event.complete(service.deleteLifeStylePattern(event.getPatternId()));
    }
}
