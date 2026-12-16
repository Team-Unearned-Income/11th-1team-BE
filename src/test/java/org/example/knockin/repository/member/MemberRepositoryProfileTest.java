package org.example.knockin.repository.member;

import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import org.example.knockin.global.config.QueryDslConfig;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.meta.entity.Region;
import org.example.knockin.meta.event.RegionFullNameQueryEvent;
import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.example.knockin.room.repository.RoomProfileRepository;
import org.example.knockin.room.repository.OfferRoomTypeRepository;
import org.example.knockin.room.repository.RoomSeekerProfileRegionRepository;
import org.example.knockin.room.repository.SeekerRoomTypeRepository;
import org.example.knockin.room.service.impl.MemberRoomProfileQueryService;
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
@Import(QueryDslConfig.class)
class MemberRepositoryProfileTest {

    @Autowired
    private RoomProfileRepository roomProfileRepository;

    @Autowired
    private OfferRoomTypeRepository offerRoomTypeRepository;

    @Autowired
    private SeekerRoomTypeRepository seekerRoomTypeRepository;

    @Autowired
    private RoomSeekerProfileRegionRepository roomSeekerProfileRegionRepository;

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

        MemberRoomProfileQueryService service = new MemberRoomProfileQueryService(roomProfileRepository,
                offerRoomTypeRepository, seekerRoomTypeRepository, roomSeekerProfileRegionRepository, event -> {
                    if (event instanceof RegionHierarchyQueryEvent query) {
                        query.complete(java.util.Map.of(neighborhood.getId(), new RegionHierarchyQueryEvent.Info() {
                            @Override public Long id() { return neighborhood.getId(); }
                            @Override public String name() { return "역삼동"; }
                            @Override public String parentName() { return "강남구"; }
                            @Override public String grandParentName() { return "서울"; }
                        }));
                    }
                });
        assertThat(service.findByMemberId(1L).orElseThrow().regions()).singleElement().satisfies(region -> {
            assertThat(region.id()).isEqualTo(neighborhood.getId());
            assertThat(region.fullName()).isEqualTo("서울 강남구 역삼동");
        });
    }
}
