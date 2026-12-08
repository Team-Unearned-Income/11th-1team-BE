package org.example.knockin.global.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.example.knockin.agreement.repository.AgreementLogRepository;
import org.example.knockin.agreement.repository.AgreementRepository;
import org.example.knockin.agreement.repository.AgreementTypeRepository;
import org.example.knockin.agreement.seed.AgreementSeedDataListener;
import org.example.knockin.global.event.InitializeSeedDataEvent;
import org.example.knockin.global.seed.SeedDataEvents;
import org.example.knockin.global.seed.SeedDataInitializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.EventListener;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@DataJpaTest(properties = "spring.jpa.show-sql=false")
@ActiveProfiles("test")
@Import({QueryDslConfig.class, SeedDataInitializer.class, AgreementSeedDataListener.class,
        SeedDataRollbackIntegrationTest.FailingLifeSeedStep.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class SeedDataRollbackIntegrationTest {
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private AgreementRepository agreementRepository;
    @Autowired
    private AgreementTypeRepository agreementTypeRepository;
    @Autowired
    private AgreementLogRepository agreementLogRepository;

    @Test
    void rollsBackEarlierSeedWritesWhenALaterListenerFails() {
        assertThat(agreementRepository.count()).isZero();

        assertThatThrownBy(() -> new InitializeSeedDataEvent().publish(eventPublisher))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Simulated lifestyle seed failure");

        assertThat(agreementRepository.count()).isZero();
        assertThat(agreementTypeRepository.count()).isZero();
        assertThat(agreementLogRepository.count()).isZero();
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class FailingLifeSeedStep {
        @EventListener
        void handle(SeedDataEvents.CreateLifePatterns event) {
            throw new IllegalStateException("Simulated lifestyle seed failure");
        }
    }
}
