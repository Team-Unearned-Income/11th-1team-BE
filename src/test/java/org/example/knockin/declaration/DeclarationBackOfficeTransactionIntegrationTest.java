package org.example.knockin.declaration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.NoSuchElementException;
import java.util.UUID;
import org.example.knockin.declaration.dto.BoReportSuspendedDto;
import org.example.knockin.declaration.entity.DeclarationType;
import org.example.knockin.declaration.entity.MemberDeclaration;
import org.example.knockin.declaration.repository.MemberDeclarationRepository;
import org.example.knockin.declaration.service.impl.DeclarationBackOfficeService;
import org.example.knockin.global.util.ReportType;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.member.entity.State;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.StateRepository;
import org.example.knockin.support.IsolatedExternalServices;
import org.example.knockin.verification.entity.LoginProviderType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@IsolatedExternalServices
@SpringBootTest(properties = "seed.load-test.records-per-entity=0")
@ActiveProfiles("test")
class DeclarationBackOfficeTransactionIntegrationTest {

    @Autowired private DeclarationBackOfficeService service;
    @Autowired private MemberDeclarationRepository declarations;
    @Autowired private MemberRepository members;
    @Autowired private StateRepository states;
    @Autowired private PlatformTransactionManager transactionManager;

    @Test
    void rollsBackReportWhenSuspensionEventFails() {
        MemberDeclaration declaration = declaration(-1L);

        assertThatThrownBy(() -> service.reportSuspended(request(declaration.getId())))
                .isInstanceOf(NoSuchElementException.class);

        assertThat(declarations.findById(declaration.getId()).orElseThrow().getDeclarationType())
                .isEqualTo(DeclarationType.PENDING);
    }

    @Test
    void commitsReportAndSuspensionFromDirectServiceCall() {
        State state = activeState();
        MemberDeclaration declaration = declaration(state.getMember().getId());

        service.reportSuspended(request(declaration.getId()));

        assertThat(declarations.findById(declaration.getId()).orElseThrow().getDeclarationType())
                .isEqualTo(DeclarationType.SUSPENDED);
        State suspended = states.findById(state.getId()).orElseThrow();
        assertThat(suspended.getStates()).isEqualTo(MemberState.INACTIVE);
        assertThat(suspended.getRejectReason()).isEqualTo("suspension reason");
    }

    @Test
    void rollsBackReportAndSuspensionWithCallerTransaction() {
        State state = activeState();
        MemberDeclaration declaration = declaration(state.getMember().getId());

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            service.reportSuspended(request(declaration.getId()));
            status.setRollbackOnly();
        });

        assertThat(declarations.findById(declaration.getId()).orElseThrow().getDeclarationType())
                .isEqualTo(DeclarationType.PENDING);
        assertThat(states.findById(state.getId()).orElseThrow().getStates()).isEqualTo(MemberState.ACTIVE);
    }

    private State activeState() {
        Member member = members.save(Member.builder().providerId(UUID.randomUUID().toString())
                .providerType(LoginProviderType.KAKAO).role(MemberRole.ADMIN).build());
        return states.save(State.builder().member(member).states(MemberState.ACTIVE).build());
    }

    private MemberDeclaration declaration(Long reportedId) {
        return declarations.save(MemberDeclaration.builder().reportedId(reportedId).reporterId(1L)
                .reason("original report").declarationType(DeclarationType.PENDING).build());
    }

    private BoReportSuspendedDto.Request request(Long id) {
        return new BoReportSuspendedDto.Request(id, ReportType.MEMBER, "suspension reason");
    }
}
