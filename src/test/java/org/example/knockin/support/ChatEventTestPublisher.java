package org.example.knockin.support;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class ChatEventTestPublisher implements ApplicationEventPublisher, AutoCloseable {
    private final AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();

    public ChatEventTestPublisher(Object... listeners) {
        for (int i = 0; i < listeners.length; i++) {
            context.getBeanFactory().registerSingleton("listener" + i, listeners[i]);
        }
        context.refresh();
    }

    @Override
    public void publishEvent(Object event) {
        context.publishEvent(event);
    }

    @Override
    public void close() {
        context.close();
    }
}
