package org.example.knockin.agreement.seed;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.agreement.entity.Agreement;
import org.example.knockin.agreement.entity.AgreementLog;
import org.example.knockin.agreement.entity.AgreementType;
import org.example.knockin.agreement.entity.MemberAgreement;
import org.example.knockin.agreement.repository.AgreementLogRepository;
import org.example.knockin.agreement.repository.AgreementRepository;
import org.example.knockin.agreement.repository.AgreementTypeRepository;
import org.example.knockin.agreement.repository.MemberAgreementRepository;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class AgreementSeedDataListener {

    private final AgreementRepository agreementRepository;
    private final AgreementLogRepository agreementLogRepository;
    private final AgreementTypeRepository agreementTypeRepository;
    private final MemberAgreementRepository memberAgreementRepository;

    @EventListener
    public void handle(SeedDataEvents.CreateAgreements event) {
        if (agreementRepository.count() > 0) {
            event.complete(Optional.empty());
            return;
        }

        AgreementType agreementType1 = AgreementType.builder().name("서비스 이용약관").build();
        AgreementType agreementType2 = AgreementType.builder().name("개인정보 처리방침").build();
        agreementTypeRepository.saveAll(List.of(agreementType1, agreementType2));

        Agreement termsOfService1 = Agreement.builder().title("서비스 이용약관").contents("상세 내용...").isDeleted(false).isRequired(true).type(agreementType1).build();
        Agreement termsOfService2 = Agreement.builder().title("서비스 이용약관").contents("상세 내용... 수정1").isDeleted(false).isRequired(true).type(agreementType1).build();
        Agreement termsOfService3 = Agreement.builder().title("서비스 이용약관").contents("상세 내용... 수정2").isDeleted(false).isRequired(true).type(agreementType1).build();
        Agreement privacyPolicy = Agreement.builder().title("개인정보 처리방침").contents("상세 내용...").isDeleted(false).isRequired(true).type(agreementType2).build();
        agreementRepository.saveAll(List.of(termsOfService1, termsOfService2, termsOfService3, privacyPolicy));

        AgreementLog termsLog1 = AgreementLog.builder().agreement(termsOfService1).isCurrent(true).build();
        AgreementLog termsLog2 = AgreementLog.builder().agreement(termsOfService2).isCurrent(false).build();
        AgreementLog termsLog3 = AgreementLog.builder().agreement(termsOfService3).isCurrent(false).build();
        AgreementLog privacyLog = AgreementLog.builder().agreement(privacyPolicy).isCurrent(true).build();
        agreementLogRepository.saveAll(List.of(termsLog1, termsLog2, termsLog3, privacyLog));

        event.complete(Optional.of(new SeedDataEvents.AgreementIds(termsLog1.getId(), privacyLog.getId())));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateMemberAgreements event) {
        SeedDataEvents.Members members = event.getMembers();
        SeedDataEvents.AgreementIds agreements = event.getAgreements();

        AgreementLog termsLog1 = agreementLogRepository.getReferenceById(agreements.termsLogId());
        AgreementLog privacyLog = agreementLogRepository.getReferenceById(agreements.privacyLogId());

        memberAgreementRepository.saveAll(List.of(
                MemberAgreement.builder().memberId(members.firstUserId()).agreementLog(termsLog1).isAgreed(true).build(),
                MemberAgreement.builder().memberId(members.firstUserId()).agreementLog(privacyLog).isAgreed(true).build(),
                MemberAgreement.builder().memberId(members.secondUserId()).agreementLog(termsLog1).isAgreed(true).build(),
                MemberAgreement.builder().memberId(members.secondUserId()).agreementLog(privacyLog).isAgreed(true).build()
        ));

        event.complete(true);
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadAgreements event) {
        List<Long> memberIds = event.getMemberIds();

        int recordCount = memberIds.size();

        List<AgreementType> agreementTypes = new ArrayList<>(recordCount);
        List<Agreement> agreements = new ArrayList<>(recordCount);
        List<AgreementLog> agreementLogs = new ArrayList<>(recordCount);
        List<MemberAgreement> memberAgreements = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            AgreementType agreementType = AgreementType.builder()
                    .name("부하테스트 약관 유형 " + (i + 1))
                    .isDeleted(false)
                    .build();
            agreementTypes.add(agreementType);
            Agreement agreement = Agreement.builder()
                    .type(agreementType)
                    .title("부하테스트 약관 " + (i + 1))
                    .contents("nGrinder 부하 테스트용 약관 데이터입니다. " + (i + 1))
                    .isDeleted(false)
                    .isRequired(true)
                    .build();
            agreements.add(agreement);
            agreementLogs.add(AgreementLog.builder().agreement(agreement).isCurrent(true).build());
            memberAgreements.add(MemberAgreement.builder().memberId(memberIds.get(i)).agreementLog(agreementLogs.get(i)).isAgreed(true).build());
        }

        agreementTypeRepository.saveAll(agreementTypes);
        agreementRepository.saveAll(agreements);
        agreementLogRepository.saveAll(agreementLogs);

        memberAgreementRepository.saveAll(memberAgreements);

        event.complete(true);
    }
}
