package org.example.knockin.member.seed;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.seed.SeedDataEvents;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.entity.BasicInformationFile;
import org.example.knockin.member.entity.Block;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberInterest;
import org.example.knockin.member.entity.MemberPrivacy;
import org.example.knockin.member.entity.MemberPrivacyType;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.member.entity.State;
import org.example.knockin.member.repository.BasicInformationFileRepository;
import org.example.knockin.member.repository.BasicInformationRepository;
import org.example.knockin.member.repository.BlockRepository;
import org.example.knockin.member.repository.MemberInterestRepository;
import org.example.knockin.member.repository.MemberPrivacyRepository;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.StateRepository;
import org.example.knockin.verification.entity.LoginProviderType;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class MemberSeedDataListener {

    private final MemberRepository memberRepository;
    private final BasicInformationRepository basicInformationRepository;
    private final MemberPrivacyRepository memberPrivacyRepository;
    private final StateRepository stateRepository;
    private final BlockRepository blockRepository;
    private final MemberInterestRepository memberInterestRepository;
    private final BasicInformationFileRepository basicInformationFileRepository;

    @EventListener
    public void handle(SeedDataEvents.CreateMembers event) {
        var profileFileId = event.getProfileFileId();

        Member adminMember = Member.builder()
                .providerType(LoginProviderType.KAKAO)
                .providerId("admin_provider_123")
                .role(MemberRole.ADMIN)
                .isDelete(false)
                .build();
        Member user1 = Member.builder()
                .providerType(LoginProviderType.KAKAO)
                .providerId("user1_provider_456")
                .role(MemberRole.USER)
                .isDelete(false)
                .build();
        Member user2 = Member.builder()
                .providerType(LoginProviderType.APPLE)
                .providerId("user2_provider_789")
                .role(MemberRole.USER)
                .isDelete(false)
                .build();
        Member user3 = Member.builder()
                .providerType(LoginProviderType.APPLE)
                .providerId("user2_provider_886")
                .role(MemberRole.USER)
                .isDelete(false)
                .build();
        memberRepository.saveAll(List.of(adminMember, user1, user2, user3));

        stateRepository.saveAll(List.of(
                State.builder().member(adminMember).states(MemberState.ACTIVE).build(),
                State.builder().member(user1).states(MemberState.ACTIVE).build(),
                State.builder().member(user2).states(MemberState.ACTIVE).build()
        ));

        memberPrivacyRepository.saveAll(List.of(
                MemberPrivacy.builder().member(user1).type(MemberPrivacyType.PUBLIC).build(),
                MemberPrivacy.builder().member(user2).type(MemberPrivacyType.PUBLIC).build()
        ));

        BasicInformation adminInfo = BasicInformation.builder()
                .member(adminMember)
                .name("관리자")
                .birth(LocalDate.of(1990, 1, 1))
                .gender(Gender.MALE)
                .email("admin@knockin.com")
                .build();
        BasicInformation user1Info = BasicInformation.builder()
                .member(user1)
                .name("김노크")
                .birth(LocalDate.of(2000, 5, 15))
                .gender(Gender.FEMALE)
                .email("user1@univ.ac.kr")
                .build();
        BasicInformation user2Info = BasicInformation.builder()
                .member(user2)
                .name("이인인")
                .birth(LocalDate.of(1998, 8, 20))
                .gender(Gender.MALE)
                .email("user2@company.com")
                .build();
        basicInformationRepository.saveAll(List.of(adminInfo, user1Info, user2Info));

        memberInterestRepository.save(MemberInterest.builder().sender(user1).receiver(user2).isDeleted(false).build());
        blockRepository.save(Block.builder().blocker(user1).blocked(user2).isDeleted(false).build());

        basicInformationFileRepository.save(BasicInformationFile.builder().basicInformation(user1Info).fileId(profileFileId).build());

        event.complete(new SeedDataEvents.Members(adminMember.getId(), user1.getId(), user2.getId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadMembers event) {
        var recordCount = event.getRecordCount();
        var supportMemberId = event.getSupportMemberId();
        var profileFileId = event.getProfileFileId();

        List<Member> members = new ArrayList<>(recordCount);
        for (int i = 1; i <= recordCount; i++) {
            members.add(Member.builder()
                    .providerType(i % 2 == 0 ? LoginProviderType.KAKAO : LoginProviderType.APPLE)
                    .providerId("load_test_user_" + i)
                    .role(MemberRole.USER)
                    .isDelete(false)
                    .build());
        }
        memberRepository.saveAll(members);

        List<State> states = new ArrayList<>(recordCount);
        List<BasicInformation> basicInformation = new ArrayList<>(recordCount);
        List<MemberPrivacy> memberPrivacies = new ArrayList<>(recordCount);

        List<MemberInterest> interests = new ArrayList<>(recordCount);
        List<Block> blocks = new ArrayList<>(recordCount);

        List<BasicInformationFile> basicInformationFiles = new ArrayList<>(recordCount);

        Member supportMember = memberRepository.getReferenceById(supportMemberId);

        for (int i = 0; i < recordCount; i++) {
            Member member = members.get(i);
            states.add(State.builder().member(member).states(MemberState.ACTIVE).build());
            basicInformation.add(BasicInformation.builder()
                    .member(member)
                    .name("테스터" + ((i + 1) % 100000))
                    .birth(LocalDate.of(1990 + i % 20, i % 12 + 1, i % 28 + 1))
                    .gender(i % 2 == 0 ? Gender.MALE : Gender.FEMALE)
                    .email("loadtest" + (i + 1) + "@example.com")
                    .build());
            memberPrivacies.add(MemberPrivacy.builder().member(member).type(MemberPrivacyType.PUBLIC).build());
            interests.add(MemberInterest.builder().sender(member).receiver(supportMember).isDeleted(false).build());
            blocks.add(Block.builder().blocker(member).blocked(supportMember).isDeleted(false).build());
            basicInformationFiles.add(BasicInformationFile.builder().basicInformation(basicInformation.get(i)).fileId(profileFileId).build());
        }

        stateRepository.saveAll(states);
        basicInformationRepository.saveAll(basicInformation);
        memberPrivacyRepository.saveAll(memberPrivacies);

        List<Member> extraSeekerMembers = new ArrayList<>(recordCount);
        List<State> extraSeekerStates = new ArrayList<>(recordCount);
        List<BasicInformation> extraSeekerInformation = new ArrayList<>(recordCount);
        List<MemberPrivacy> extraSeekerPrivacy = new ArrayList<>(recordCount);
        for (int i = 1; i <= recordCount; i++) {
            Member seekerMember = Member.builder()
                    .providerType(i % 2 == 0 ? LoginProviderType.KAKAO : LoginProviderType.APPLE)
                    .providerId("load_test_seeker_" + i)
                    .role(MemberRole.USER)
                    .isDelete(false)
                    .build();
            extraSeekerMembers.add(seekerMember);
            extraSeekerStates.add(State.builder().member(seekerMember).states(MemberState.ACTIVE).build());
            extraSeekerPrivacy.add(MemberPrivacy.builder().member(seekerMember).type(MemberPrivacyType.PUBLIC).build());
            extraSeekerInformation.add(BasicInformation.builder().member(seekerMember)
                    .name("방찾기" + i).birth(LocalDate.of(1990 + i % 20, i % 12 + 1, i % 28 + 1))
                    .gender(i % 2 == 0 ? Gender.MALE : Gender.FEMALE)
                    .email("loadseeker" + i + "@example.com").build());
        }
        memberRepository.saveAll(extraSeekerMembers);
        stateRepository.saveAll(extraSeekerStates);
        memberPrivacyRepository.saveAll(extraSeekerPrivacy);
        basicInformationRepository.saveAll(extraSeekerInformation);

        memberInterestRepository.saveAll(interests);
        blockRepository.saveAll(blocks);

        basicInformationFileRepository.saveAll(basicInformationFiles);

        event.complete(new SeedDataEvents.LoadMembers(members.stream().map(Member::getId).toList(), extraSeekerMembers.stream().map(Member::getId).toList()));
    }
}
