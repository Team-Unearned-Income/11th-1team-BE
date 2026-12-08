package org.example.knockin.global.config;

import lombok.RequiredArgsConstructor;
import org.example.knockin.global.event.InitializeSeedDataEvent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("!prod")
public class SeedDataConfig implements CommandLineRunner {
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void run(String... args) {
        new InitializeSeedDataEvent().publish(eventPublisher);
    }
}
