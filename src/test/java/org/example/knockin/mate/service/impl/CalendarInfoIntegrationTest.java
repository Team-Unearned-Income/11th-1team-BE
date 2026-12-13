package org.example.knockin.mate.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.example.knockin.mate.dto.CalendarInfoDto;
import org.example.knockin.mate.dto.CalendarSaveCategoryDto;
import org.example.knockin.mate.entity.MyRoommate;
import org.example.knockin.mate.entity.RoommateCalendarColor;
import org.example.knockin.mate.entity.RoommateMatchingRequired;
import org.example.knockin.mate.entity.RoommateRequiredStatus;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.support.IsolatedExternalServices;
import org.example.knockin.verification.entity.LoginProviderType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@IsolatedExternalServices
@SpringBootTest(properties = "seed.load-test.records-per-entity=0")
@ActiveProfiles("test")
@Transactional
class CalendarInfoIntegrationTest {
    @Autowired private EntityManager entityManager;
    @Autowired private MyRoomMateServiceImpl roommateService;

    @Test
    void returnsBothMembersWithLatestBasicInformationThroughRealEventListener() {
        Member requester = persistMember("calendar-info-requester");
        Member requestee = persistMember("calendar-info-requestee");
        persistBasicInformation(requester, "이전이름");
        persistBasicInformation(requester, "최신이름");
        persistBasicInformation(requestee, "룸메이트");
        Member unrelated = persistMember("calendar-info-unrelated");
        persistBasicInformation(unrelated, "다른회원");

        RoommateMatchingRequired required = RoommateMatchingRequired.builder()
                .requesterId(requester.getId()).requesteeId(requestee.getId())
                .chattingRoomId(910003L).status(RoommateRequiredStatus.ACCEPTED).build();
        entityManager.persist(required);
        MyRoommate roommate = MyRoommate.builder().roommateMatchingRequired(required).build();
        entityManager.persist(roommate);
        RoommateCalendarColor color = RoommateCalendarColor.builder().color("#C0FFEE").build();
        entityManager.persist(color);
        roommateService.createCalendarType(new CalendarSaveCategoryDto.Request("청소", color.getId()), requester.getId());
        entityManager.flush();
        entityManager.clear();

        CalendarInfoDto.Response response = roommateService.findCategoryInfo(roommate.getId());

        assertThat(response.getRoomMates()).hasSize(2);
        assertThat(response.getRoomMates()).anySatisfy(member -> {
            assertThat(member.getMemberId()).isEqualTo(requester.getId().toString());
            assertThat(member.getName()).isEqualTo("최신이름");
        }).anySatisfy(member -> {
            assertThat(member.getMemberId()).isEqualTo(requestee.getId().toString());
            assertThat(member.getName()).isEqualTo("룸메이트");
        });
        assertThat(response.getCategorys()).singleElement().satisfies(category -> {
            assertThat(category.getCategoryId()).isNotNull();
            assertThat(category.getName()).isEqualTo("청소");
            assertThat(category.getColor()).isEqualTo("#C0FFEE");
        });
    }

    private Member persistMember(String providerId) {
        Member member = Member.builder().providerType(LoginProviderType.KAKAO)
                .providerId(providerId).role(MemberRole.USER).name("소셜로그인이름").build();
        entityManager.persist(member);
        return member;
    }

    private void persistBasicInformation(Member member, String name) {
        entityManager.persist(BasicInformation.builder().member(member).name(name)
                .birth(LocalDate.of(2000, 1, 1)).gender(Gender.MALE).build());
    }
}
