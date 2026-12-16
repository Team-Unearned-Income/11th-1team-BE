package org.example.knockin.repository.member;

import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import org.example.knockin.global.config.QueryDslConfig;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.readmodel.repository.MemberCompositeQueryRepository;
import org.example.knockin.meta.entity.Region;
import org.example.knockin.room.entity.RoomSeekerProfile;
import org.example.knockin.room.entity.RoomSeekerProfileRegion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({QueryDslConfig.class, MemberCompositeQueryRepository.class})
class MemberRepositoryProfileTest {

    @Autowired
    private MemberCompositeQueryRepository memberCompositeQueryRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("방을 구하는 회원의 희망 지역은 상위 지역명을 포함해 반환한다")
    void findRegionBySeekerReturnsFullRegionName() {
        Region city = Region.builder().name("서울").scope(1).build();
        entityManager.persist(city);
        Region district = Region.builder().name("강남구").scope(2).parent(city).build();
        entityManager.persist(district);
        Region neighborhood = Region.builder().name("역삼동").scope(3).parent(district).build();
        entityManager.persist(neighborhood);

        RoomSeekerProfile seeker = RoomSeekerProfile.builder()
                .memberId(1L)
                .comeableAt(LocalDateTime.of(2026, 8, 1, 9, 0))
                .minDeposit(500)
                .maxDeposit(1_000)
                .minMonthlyRent(30)
                .maxMonthlyRent(50)
                .build();
        entityManager.persist(seeker);
        entityManager.persist(RoomSeekerProfileRegion.builder()
                .roomSeekerProfile(seeker)
                .regionId(neighborhood.getId())
                .build());
        entityManager.flush();
        entityManager.clear();

        assertThat(memberCompositeQueryRepository.findRegionBySeeker(seeker)).singleElement().satisfies(region -> {
            assertThat(region.getRegionId()).isEqualTo(neighborhood.getId());
            assertThat(region.getRegion()).isEqualTo("서울 강남구 역삼동");
        });
    }
}
