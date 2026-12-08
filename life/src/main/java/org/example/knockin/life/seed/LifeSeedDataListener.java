package org.example.knockin.life.seed;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.seed.SeedDataEvents;
import org.example.knockin.life.entity.LifePattern;
import org.example.knockin.life.entity.LifePatternFile;
import org.example.knockin.life.entity.LifePatternInformation;
import org.example.knockin.life.entity.LifePatternType;
import org.example.knockin.life.entity.MemberLifePattern;
import org.example.knockin.life.entity.MemberLifePatternLog;
import org.example.knockin.life.entity.MemberLifePatternLogDegree;
import org.example.knockin.life.entity.PreferenceCondition;
import org.example.knockin.life.entity.PreferenceConditionLog;
import org.example.knockin.life.entity.PreferenceConditionLogDegree;
import org.example.knockin.life.entity.PreferenceConditionWeight;
import org.example.knockin.life.entity.PreferenceConditionWeightLog;
import org.example.knockin.life.entity.PreferenceConditionWeightLogDegree;
import org.example.knockin.life.repository.LifePatternFileRepository;
import org.example.knockin.life.repository.LifePatternInformationRepository;
import org.example.knockin.life.repository.LifePatternRepository;
import org.example.knockin.life.repository.MemberLifePatternLogDegreeRepository;
import org.example.knockin.life.repository.MemberLifePatternLogRepository;
import org.example.knockin.life.repository.MemberLifePatternRepository;
import org.example.knockin.life.repository.PreferenceConditionLogDegreeRepository;
import org.example.knockin.life.repository.PreferenceConditionLogRepository;
import org.example.knockin.life.repository.PreferenceConditionRepository;
import org.example.knockin.life.repository.PreferenceConditionWeightLogDegreeRepository;
import org.example.knockin.life.repository.PreferenceConditionWeightLogRepository;
import org.example.knockin.life.repository.PreferenceConditionWeightRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class LifeSeedDataListener {

    private final LifePatternRepository lifePatternRepository;
    private final LifePatternInformationRepository lifePatternInformationRepository;
    private final MemberLifePatternRepository memberLifePatternRepository;
    private final PreferenceConditionRepository preferenceConditionRepository;
    private final PreferenceConditionWeightRepository preferenceConditionWeightRepository;
    private final LifePatternFileRepository lifePatternFileRepository;
    private final MemberLifePatternLogRepository memberLifePatternLogRepository;
    private final PreferenceConditionLogRepository preferenceConditionLogRepository;
    private final PreferenceConditionWeightLogRepository preferenceConditionWeightLogRepository;
    private final MemberLifePatternLogDegreeRepository memberLifePatternLogDegreeRepository;
    private final PreferenceConditionLogDegreeRepository preferenceConditionLogDegreeRepository;
    private final PreferenceConditionWeightLogDegreeRepository preferenceConditionWeightLogDegreeRepository;

    @EventListener
    public void handle(SeedDataEvents.CreateLifePatterns event) {
        LifePattern bedtime = LifePattern.builder().name("취침시간").dtype(LifePatternType.SCALE).lifePatternDescription("평소 취침 시간은 어떤 편인가요?").preferenceDescription("평소 취침 시간은 어떤 편인가요?").isDeleted(false).sort(1).build();
        LifePattern cleanlinessSensitivity = LifePattern.builder().name("청결 민감도").dtype(LifePatternType.SCALE).lifePatternDescription("청결에 얼마나 민감하시나요?").preferenceDescription("청결에 얼마나 민감하시나요?").isDeleted(false).sort(2).build();
        LifePattern noiseSensitivity = LifePattern.builder().name("소음 민감도").dtype(LifePatternType.SCALE).lifePatternDescription("소음에 얼마나 민감하시나요?").preferenceDescription("소음에 얼마나 민감하시나요?").isDeleted(false).sort(3).build();
        LifePattern smoking = LifePattern.builder().name("흡연여부").dtype(LifePatternType.SINGLE_CHOICE).lifePatternDescription("흡연을 하시나요?").preferenceDescription("원하는 룸메이트의 흡연여부를 선택해주세요.").isDeleted(false).sort(4).build();
        LifePattern visitorFrequency = LifePattern.builder().name("방문객 빈도").dtype(LifePatternType.SCALE).lifePatternDescription("주로 얼마나 자주 방문객이 오시나요?").preferenceDescription("원하는 룸메이트의 방문객 빈도를 선택해주세요.").isDeleted(false).sort(5).build();
        LifePattern pet = LifePattern.builder().name("반려동물 여부").dtype(LifePatternType.SINGLE_CHOICE).lifePatternDescription("반려동물을 키우고 있나요?").preferenceDescription("원하는 룸메이트의 반려동물 여부를 선택해주세요.").isDeleted(false).sort(6).build();
        LifePattern personalSpaceImportance = LifePattern.builder().name("개인 공간 중요도").dtype(LifePatternType.SCALE).lifePatternDescription("개인 공간을 얼마나 중요하게 생각하시나요?").preferenceDescription("원하는 룸메이트의 개인 공간 중요도를 선택해주세요.").isDeleted(false).sort(7).build();
        LifePattern personalityStyle = LifePattern.builder().name("성격 스타일").dtype(LifePatternType.SCALE).lifePatternDescription("나의 성격은 어떤 편인가요?").preferenceDescription("원하는 룸메이트의 성격을 선택해주세요.").isDeleted(false).sort(8).build();
        lifePatternRepository.saveAll(List.of(
                bedtime,
                visitorFrequency,
                smoking,
                pet,
                cleanlinessSensitivity,
                noiseSensitivity,
                personalSpaceImportance,
                personalityStyle
        ));

        List<LifePatternInformation> lifePatternInformationList = new ArrayList<>();
        lifePatternInformationList.addAll(createLifePatternInformation(bedtime,
                "매우 일찍", "일찍", "보통", "늦게", "매우 늦게"));
        lifePatternInformationList.addAll(createLifePatternInformation(visitorFrequency,
                "거의 안 옴", "가끔", "보통", "자주", "매우 자주"));
        lifePatternInformationList.addAll(createLifePatternInformation(smoking,
                "하지 않아요", "하고 있어요"));
        lifePatternInformationList.addAll(createLifePatternInformation(pet,
                "키우지 않아요", "키우고 있어요"));
        lifePatternInformationList.addAll(createLifePatternInformation(cleanlinessSensitivity,
                "전혀 민감하지 않음", "민감하지 않음", "보통", "민감함", "매우 민감함"));
        lifePatternInformationList.addAll(createLifePatternInformation(noiseSensitivity,
                "전혀 민감하지 않음", "민감하지 않음", "보통", "민감함", "매우 민감함"));
        lifePatternInformationList.addAll(createLifePatternInformation(personalSpaceImportance,
                "전혀 중요하지 않음", "중요하지 않음", "보통", "중요함", "매우 중요함"));
        lifePatternInformationList.addAll(createLifePatternInformation(personalityStyle,
                "매우 내향적", "내향적", "보통", "외향적", "매우 외향적"));
        lifePatternInformationRepository.saveAll(lifePatternInformationList);

        event.complete(new SeedDataEvents.LifePatternIds(bedtime.getId(), cleanlinessSensitivity.getId(), lifePatternInformationList.get(0).getId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateMemberLife event) {
        var members = event.getMembers();
        var patterns = event.getPatterns();
        var fileId = event.getFileId();

        LifePattern bedtime = lifePatternRepository.getReferenceById(patterns.bedtimeId());
        LifePattern cleanlinessSensitivity = lifePatternRepository.getReferenceById(patterns.cleanlinessId());
        LifePatternInformation patternInformation = lifePatternInformationRepository.getReferenceById(patterns.firstChoiceId());

        memberLifePatternRepository.saveAll(List.of(
                MemberLifePattern.builder().memberId(members.firstUserId()).lifePatternInformation(patternInformation).build(),
                MemberLifePattern.builder().memberId(members.secondUserId()).lifePatternInformation(patternInformation).build()
        ));

        preferenceConditionRepository.saveAll(List.of(
                PreferenceCondition.builder().memberId(members.firstUserId()).lifePatternInformation(patternInformation).build(),
                PreferenceCondition.builder().memberId(members.secondUserId()).lifePatternInformation(patternInformation).build()
        ));

        preferenceConditionWeightRepository.saveAll(List.of(
                PreferenceConditionWeight.builder().memberId(members.firstUserId()).lifePattern(bedtime).build(),
                PreferenceConditionWeight.builder().memberId(members.secondUserId()).lifePattern(cleanlinessSensitivity).build()
        ));

        lifePatternFileRepository.save(LifePatternFile.builder().lifePattern(bedtime).fileId(fileId).build());

        PreferenceConditionLogDegree preferenceConditionLogDegree = preferenceConditionLogDegreeRepository.save(
                PreferenceConditionLogDegree.builder().degree(1L).build());
        MemberLifePatternLogDegree memberLifePatternLogDegree = memberLifePatternLogDegreeRepository.save(
                MemberLifePatternLogDegree.builder().degree(1L).build());
        PreferenceConditionWeightLogDegree preferenceConditionWeightLogDegree = preferenceConditionWeightLogDegreeRepository.save(PreferenceConditionWeightLogDegree.builder().degree(1L).build());
        memberLifePatternLogRepository.save(
                MemberLifePatternLog.builder().memberId(members.firstUserId()).lifePatternInformation(patternInformation).memberLifePatternLogDegree(memberLifePatternLogDegree).build());
        preferenceConditionLogRepository.save(
                PreferenceConditionLog.builder().memberId(members.firstUserId()).lifePatternInformation(patternInformation).preferenceConditionLogDegree(preferenceConditionLogDegree).build());
        preferenceConditionWeightLogRepository.save(
                PreferenceConditionWeightLog.builder().memberId(members.firstUserId()).lifePattern(bedtime).preferenceConditionWeightLogDegree(preferenceConditionWeightLogDegree).build());

        event.complete(new SeedDataEvents.LifeDegreeIds(memberLifePatternLogDegree.getId(), preferenceConditionLogDegree.getId(), preferenceConditionWeightLogDegree.getId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadMemberLife event) {
        var memberIds = event.getMemberIds();

        int recordCount = memberIds.size();

        LifePatternInformation patternInformation = lifePatternInformationRepository.findAll().get(0);
        LifePattern lifePattern = lifePatternRepository.findAll().get(0);

        List<MemberLifePattern> memberLifePatterns = new ArrayList<>(recordCount);
        List<PreferenceCondition> preferenceConditions = new ArrayList<>(recordCount);
        List<PreferenceConditionWeight> preferenceWeights = new ArrayList<>(recordCount);
        List<MemberLifePatternLogDegree> memberLogDegrees = new ArrayList<>(recordCount);
        List<PreferenceConditionLogDegree> preferenceLogDegrees = new ArrayList<>(recordCount);
        List<PreferenceConditionWeightLogDegree> weightLogDegrees = new ArrayList<>(recordCount);
        List<MemberLifePatternLog> memberLifePatternLogs = new ArrayList<>(recordCount);
        List<PreferenceConditionLog> preferenceConditionLogs = new ArrayList<>(recordCount);
        List<PreferenceConditionWeightLog> preferenceWeightLogs = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            memberLifePatterns.add(MemberLifePattern.builder().memberId(memberIds.get(i)).lifePatternInformation(patternInformation).build());
            preferenceConditions.add(PreferenceCondition.builder().memberId(memberIds.get(i)).lifePatternInformation(patternInformation).build());
            preferenceWeights.add(PreferenceConditionWeight.builder().memberId(memberIds.get(i)).lifePattern(lifePattern).build());
            MemberLifePatternLogDegree memberDegree = MemberLifePatternLogDegree.builder().degree((long) i + 1).build();
            PreferenceConditionLogDegree preferenceDegree = PreferenceConditionLogDegree.builder().degree((long) i + 1).build();
            PreferenceConditionWeightLogDegree weightDegree = PreferenceConditionWeightLogDegree.builder().degree((long) i + 1).build();
            memberLogDegrees.add(memberDegree);
            preferenceLogDegrees.add(preferenceDegree);
            weightLogDegrees.add(weightDegree);
            memberLifePatternLogs.add(MemberLifePatternLog.builder().memberId(memberIds.get(i))
                    .lifePatternInformation(patternInformation).memberLifePatternLogDegree(memberDegree).build());
            preferenceConditionLogs.add(PreferenceConditionLog.builder().memberId(memberIds.get(i))
                    .lifePatternInformation(patternInformation).preferenceConditionLogDegree(preferenceDegree).build());
            preferenceWeightLogs.add(PreferenceConditionWeightLog.builder().memberId(memberIds.get(i))
                    .lifePattern(lifePattern).preferenceConditionWeightLogDegree(weightDegree).build());
        }

        memberLifePatternRepository.saveAll(memberLifePatterns);
        preferenceConditionRepository.saveAll(preferenceConditions);
        preferenceConditionWeightRepository.saveAll(preferenceWeights);
        memberLifePatternLogDegreeRepository.saveAll(memberLogDegrees);
        preferenceConditionLogDegreeRepository.saveAll(preferenceLogDegrees);
        preferenceConditionWeightLogDegreeRepository.saveAll(weightLogDegrees);
        memberLifePatternLogRepository.saveAll(memberLifePatternLogs);
        preferenceConditionLogRepository.saveAll(preferenceConditionLogs);
        preferenceConditionWeightLogRepository.saveAll(preferenceWeightLogs);

        List<SeedDataEvents.LifeDegreeIds> degreeIds = new ArrayList<>(recordCount);
        for (int i = 0; i < recordCount; i++) {
            degreeIds.add(new SeedDataEvents.LifeDegreeIds(memberLogDegrees.get(i).getId(),
                    preferenceLogDegrees.get(i).getId(), weightLogDegrees.get(i).getId()));
        }

        event.complete(List.copyOf(degreeIds));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadLifePatterns event) {
        var fileIds = event.getFileIds();

        int recordCount = fileIds.size();

        List<LifePattern> lifePatterns = new ArrayList<>(recordCount);
        List<LifePatternInformation> patternInformations = new ArrayList<>(recordCount);

        for (int i = 1; i <= recordCount; i++) {
            LifePattern lifePattern = LifePattern.builder().name("부하테스트 생활패턴 " + i)
                    .dtype(LifePatternType.SCALE)
                    .lifePatternDescription("nGrinder 생활패턴 조회 테스트 데이터")
                    .preferenceDescription("nGrinder 선호조건 조회 테스트 데이터")
                    .isDeleted(false).sort(i + 8).build();
            lifePatterns.add(lifePattern);
            patternInformations.add(LifePatternInformation.builder().lifePattern(lifePattern)
                    .dvalue("1").description("부하 테스트 선택지 " + i).build());
        }

        lifePatternRepository.saveAll(lifePatterns);
        lifePatternInformationRepository.saveAll(patternInformations);

        List<LifePatternFile> lifePatternFiles = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            lifePatternFiles.add(LifePatternFile.builder().lifePattern(lifePatterns.get(i)).fileId(fileIds.get(i)).build());
        }

        lifePatternFileRepository.saveAll(lifePatternFiles);

        event.complete(true);
    }

    private List<LifePatternInformation> createLifePatternInformation(
            LifePattern lifePattern,
            String... descriptions
    ) {
        List<LifePatternInformation> informationList = new ArrayList<>();
        for (int i = 0; i < descriptions.length; i++) {
            informationList.add(LifePatternInformation.builder()
                    .lifePattern(lifePattern)
                    .dvalue(String.valueOf(i + 1))
                    .description(descriptions[i])
                    .build());
        }
        return informationList;
    }
}
