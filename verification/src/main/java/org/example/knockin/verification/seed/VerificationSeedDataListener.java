package org.example.knockin.verification.seed;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.seed.SeedDataEvents;
import org.example.knockin.verification.entity.ApproveType;
import org.example.knockin.verification.entity.Authentication;
import org.example.knockin.verification.entity.AuthenticationApprove;
import org.example.knockin.verification.entity.AuthenticationType;
import org.example.knockin.verification.repository.AuthenticationApproveRepository;
import org.example.knockin.verification.repository.AuthenticationRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class VerificationSeedDataListener {

    private final AuthenticationRepository authenticationRepository;
    private final AuthenticationApproveRepository authenticationApproveRepository;

    @EventListener
    public void handle(SeedDataEvents.CreateVerifications event) {
        var members = event.getMembers();

        Authentication authUser1 = Authentication.builder()
                .memberId(members.firstUserId())
                .type(AuthenticationType.STUDENT)
                .email("user1@univ.ac.kr")
                .code("123456")
                .isAccepted(true)
                .build();
        Authentication authUser2 = Authentication.builder()
                .memberId(members.secondUserId())
                .type(AuthenticationType.COMPANY)
                .email("user2@company.com")
                .code("654321")
                .isAccepted(true)
                .build();
        authenticationRepository.saveAll(List.of(authUser1, authUser2));

        AuthenticationApprove approveUser1 = AuthenticationApprove.builder()
                .authentication(authUser1)
                .status(ApproveType.ACCEPTED)
                .build();
        AuthenticationApprove approveUser2 = AuthenticationApprove.builder()
                .authentication(authUser2)
                .status(ApproveType.ACCEPTED)
                .build();
        authenticationApproveRepository.saveAll(List.of(approveUser1, approveUser2));

        event.complete(true);
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadVerifications event) {
        var memberIds = event.getMemberIds();

        int recordCount = memberIds.size();

        List<Authentication> authentications = new ArrayList<>(recordCount);
        List<AuthenticationApprove> authenticationApproves = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            Authentication authentication = Authentication.builder()
                    .memberId(memberIds.get(i)).type(AuthenticationType.STUDENT)
                    .email("loadtest" + (i + 1) + "@univ.ac.kr")
                    .code(String.format("%06d", (i + 1) % 1_000_000)).isAccepted(true).build();
            authentications.add(authentication);
            authenticationApproves.add(AuthenticationApprove.builder()
                    .authentication(authentication).status(ApproveType.ACCEPTED).build());
        }

        authenticationRepository.saveAll(authentications);
        authenticationApproveRepository.saveAll(authenticationApproves);

        event.complete(true);
    }
}
