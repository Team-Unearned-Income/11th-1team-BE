package org.example.knockin.global.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.example.knockin.member.event.MemberBlockQueryEvent;
import org.junit.jupiter.api.Test;

class SynchronousQueryEventTest {
    @Test
    void missingListenerFailsInsteadOfSilentlyAllowingAnOperation() {
        var event = new MemberBlockQueryEvent(1L, 2L);
        assertThatThrownBy(() -> event.publish(ignored -> {}))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("MemberBlockQueryEvent was not handled synchronously");
    }

    @Test
    void synchronousFalseResultIsACompletedResponse() {
        var event = new MemberBlockQueryEvent(1L, 2L);
        assertThat(event.publish(request -> ((MemberBlockQueryEvent) request).complete(false))).isFalse();
    }

    @Test
    void listenerFailurePropagatesToTheCaller() {
        var event = new MemberBlockQueryEvent(1L, 2L);
        var failure = new IllegalArgumentException("lookup failed");
        assertThatThrownBy(() -> event.publish(ignored -> { throw failure; })).isSameAs(failure);
    }
}
