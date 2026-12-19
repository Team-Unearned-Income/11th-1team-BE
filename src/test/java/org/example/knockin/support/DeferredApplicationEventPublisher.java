package org.example.knockin.support;

import java.util.Objects;
import org.springframework.context.ApplicationEventPublisher;

public final class DeferredApplicationEventPublisher implements ApplicationEventPublisher {
    private ApplicationEventPublisher delegate;

    public void bind(ApplicationEventPublisher delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    @Override
    public void publishEvent(Object event) {
        if (delegate == null) {
            throw new IllegalStateException("Event publisher has not been bound");
        }
        delegate.publishEvent(event);
    }
}
