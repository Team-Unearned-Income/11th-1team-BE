package org.example.knockin.repository.member;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.example.knockin.global.config.QueryDslConfig;
import org.example.knockin.verification.entity.LoginProviderType;
import org.example.knockin.member.entity.BasicInformationFile;
import org.example.knockin.member.repository.BasicInformationRepository;
import org.example.knockin.meta.entity.File;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.member.repository.MemberCompositeQueryRepository;
import org.example.knockin.member.repository.row.MemberCompositeCandidateRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

@DataJpaTest
@ActiveProfiles("test")
@Import({QueryDslConfig.class, MemberCompositeQueryRepository.class})
@DisplayName("기본 정보 리포지토리")
class BasicInformationRepositoryTest {

    @Autowired
    private BasicInformationRepository basicInformationRepository;

    @Autowired
    private MemberCompositeQueryRepository memberCompositeQueryRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("회원 ID로 해당 회원의 가장 최근 기본 정보를 반환한다")
    void findLatestBasicInformationReturnsLatestRecordForMemberId() {
        Member member = persistMember("latest-basic-info-member");
        Member unrelated = persistMember("latest-basic-info-unrelated");
        LocalDate birth = LocalDate.of(2000, 1, 1);
        persistBasicInformation(member, "이전이름", birth, Gender.MALE);
        BasicInformation latest = persistBasicInformation(member, "최신이름", birth, Gender.MALE);
        persistBasicInformation(unrelated, "다른회원", birth, Gender.FEMALE);

        entityManager.flush();
        entityManager.clear();

        assertThat(basicInformationRepository.findLatestBasicInformation(member.getId()))
                .map(BasicInformation::getId)
                .contains(latest.getId());
    }

    @Test
    @DisplayName("채팅 요청 상세 기본 정보 목록은 회원별 최신 기본 정보와 최신 프로필 이미지를 반환한다")
    void findChattingRoomBasicInfoRowsReturnsLatestBasicInformationAndProfileByMember() {
        // Given
        Member requester = persistMember("requester");
        Member requestee = persistMember("requestee");
        Member unrelated = persistMember("unrelated");

        BasicInformation oldRequesterInfo = persistBasicInformation(requester, "이전요청자", LocalDate.of(1999, 1, 1), Gender.MALE);
        persistBasicInformationFile(oldRequesterInfo, "old-requester.jpg");
        BasicInformation latestRequesterInfo = persistBasicInformation(requester, "최신요청자", LocalDate.of(2000, 2, 2), Gender.FEMALE);
        persistBasicInformationFile(latestRequesterInfo, "requester-profile-1.jpg");
        persistBasicInformationFile(latestRequesterInfo, "requester-profile-2.jpg");

        BasicInformation requesteeInfo = persistBasicInformation(requestee, "피요청자", LocalDate.of(2001, 3, 3), Gender.MALE);
        persistBasicInformationFile(requesteeInfo, "requestee-profile.jpg");
        persistBasicInformation(unrelated, "무관회원", LocalDate.of(2002, 4, 4), Gender.FEMALE);

        entityManager.flush();
        entityManager.clear();

        // When
        List<MemberCompositeCandidateRow> rows = memberCompositeQueryRepository.findChatProfiles(
                List.of(requester.getId(), requestee.getId())
        );

        // Then
        assertThat(rows).hasSize(2);
        assertThat(rows).extracting(MemberCompositeCandidateRow::memberId)
                .containsExactlyInAnyOrder(requester.getId(), requestee.getId());

        MemberCompositeCandidateRow requesterRow = findByMemberId(rows, requester.getId());
        assertThat(requesterRow.name()).isEqualTo("최신요청자");
        assertThat(requesterRow.birth()).isEqualTo(LocalDate.of(2000, 2, 2));
        assertThat(requesterRow.gender()).isEqualTo(Gender.FEMALE);
        assertThat(requesterRow.imageFileId()).isNotNull();

        MemberCompositeCandidateRow requesteeRow = findByMemberId(rows, requestee.getId());
        assertThat(requesteeRow.name()).isEqualTo("피요청자");
        assertThat(requesteeRow.birth()).isEqualTo(LocalDate.of(2001, 3, 3));
        assertThat(requesteeRow.gender()).isEqualTo(Gender.MALE);
        assertThat(requesteeRow.imageFileId()).isNotNull();
    }

    @Test
    @DisplayName("채팅방 기본 정보 단건 조회는 회원 ID로 최신 기본 정보와 최신 프로필 이미지를 반환한다")
    void findChattingRoomBasicInfoRowReturnsLatestBasicInformationAndProfileByMemberId() {
        // Given
        Member member = persistMember("single-row-member");
        BasicInformation oldInfo = persistBasicInformation(member, "이전이름", LocalDate.of(1998, 1, 1), Gender.MALE);
        persistBasicInformationFile(oldInfo, "old-profile.jpg");
        BasicInformation latestInfo = persistBasicInformation(member, "최신이름", LocalDate.of(2000, 2, 2), Gender.FEMALE);
        persistBasicInformationFile(latestInfo, "latest-profile-1.jpg");
        persistBasicInformationFile(latestInfo, "latest-profile-2.jpg");

        entityManager.flush();
        entityManager.clear();

        // When
        Optional<MemberCompositeCandidateRow> row = memberCompositeQueryRepository.findChatProfiles(List.of(member.getId())).stream().findFirst();

        // Then
        assertThat(row).isPresent();
        assertThat(row.get().memberId()).isEqualTo(member.getId());
        assertThat(row.get().name()).isEqualTo("최신이름");
        assertThat(row.get().birth()).isEqualTo(LocalDate.of(2000, 2, 2));
        assertThat(row.get().gender()).isEqualTo(Gender.FEMALE);
        assertThat(row.get().imageFileId()).isNotNull();
    }

    @Test
    @DisplayName("채팅방 기본 정보 단건 조회는 기본 정보가 없는 회원 ID이면 빈 값을 반환한다")
    void findChattingRoomBasicInfoRowReturnsEmptyWhenBasicInformationDoesNotExist() {
        // Given
        Member member = persistMember("single-row-empty-member");
        entityManager.flush();
        entityManager.clear();

        // When
        Optional<MemberCompositeCandidateRow> row = memberCompositeQueryRepository.findChatProfiles(List.of(member.getId())).stream().findFirst();

        // Then
        assertThat(row).isEmpty();
    }

    private Member persistMember(String providerId) {
        Member member = Member.builder()
                .providerType(LoginProviderType.KAKAO)
                .providerId(providerId)
                .role(MemberRole.USER)
                .isDelete(false)
                .build();
        entityManager.persist(member);
        return member;
    }

    private BasicInformation persistBasicInformation(Member member, String name, LocalDate birth, Gender gender) {
        BasicInformation basicInformation = BasicInformation.builder()
                .member(member)
                .name(name)
                .birth(birth)
                .gender(gender)
                .email(name + "@example.com")
                .build();
        entityManager.persist(basicInformation);
        return basicInformation;
    }

    private void persistBasicInformationFile(BasicInformation basicInformation, String savedFileName) {
        File file = File.builder()
                .type(FileType.USER_PROFILE_IMAGE)
                .originalFileName(savedFileName)
                .savedFileName(savedFileName)
                .fileExt("jpg")
                .isDeleted(false)
                .build();
        entityManager.persist(file);

        BasicInformationFile basicInformationFile = newBasicInformationFile(basicInformation, file);
        entityManager.persist(basicInformationFile);
    }

    private BasicInformationFile newBasicInformationFile(BasicInformation basicInformation, File file) {
        try {
            Constructor<BasicInformationFile> constructor = BasicInformationFile.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            BasicInformationFile basicInformationFile = constructor.newInstance();
            ReflectionTestUtils.setField(basicInformationFile, "basicInformation", basicInformation);
            ReflectionTestUtils.setField(basicInformationFile, "fileId", file.getId());
            return basicInformationFile;
        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("기본 정보 파일 테스트 엔티티 생성에 실패했습니다.", e);
        }
    }

    private MemberCompositeCandidateRow findByMemberId(List<MemberCompositeCandidateRow> rows, Long memberId) {
        return rows.stream()
                .filter(row -> row.memberId().equals(memberId))
                .findFirst()
                .orElseThrow();
    }
}
