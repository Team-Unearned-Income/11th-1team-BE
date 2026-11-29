package org.example.knockin.global.event;

import java.util.Objects;
import org.springframework.context.ApplicationEventPublisher;

public abstract class SynchronousQueryEvent<T> {
    private T result;

    public final void complete(T result) {
        this.result = Objects.requireNonNull(result);
    }

    public final T getResult() {
        if (result == null) {
            throw new IllegalStateException(getClass().getSimpleName() + " was not handled synchronously");
        }
        return result;
    }

    public final T publish(ApplicationEventPublisher publisher) {
        publisher.publishEvent(this);
        return getResult();
    }
}
