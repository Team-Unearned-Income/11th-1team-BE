package org.example.knockin.room.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.example.knockin.room.entity.QOfferRoomType.offerRoomType;
import static org.example.knockin.room.entity.QSeekerRoomType.seekerRoomType;
import static org.example.knockin.room.entity.QRoomSeekerProfileRegion.roomSeekerProfileRegion;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import org.example.knockin.meta.event.FileDetailsQueryEvent;
import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.example.knockin.room.event.BoardRoomMetadataQueryEventListener;
import org.example.knockin.room.event.RoomTypeCatalogQueryEvent;
import org.example.knockin.room.event.RoomExtraOptionsQueryEvent;
import org.example.knockin.room.repository.impl.RoomTypeRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.example.knockin.meta.entity.File;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.meta.entity.Region;
import org.example.knockin.room.entity.OfferRoomType;
import org.example.knockin.room.entity.RoomExtraOption;
import org.example.knockin.room.entity.RoomExtraOptionFile;
import org.example.knockin.room.entity.RoomOfferProfile;
import org.example.knockin.room.entity.RoomProfile;
import org.example.knockin.room.entity.RoomSeekerProfile;
import org.example.knockin.room.entity.RoomSeekerProfileRegion;
import org.example.knockin.room.entity.RoomType;
import org.example.knockin.room.entity.RoomTypeFile;
import org.example.knockin.room.entity.SeekerRoomType;
import org.example.knockin.room.repository.row.MatchingOfferProfileRow;
import org.example.knockin.room.repository.row.MatchingSeekerRegionRow;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.example.knockin.meta.event.RoomMetadataQueryEventListener;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = RoomProfileRepositoryTest.JpaTestConfiguration.class)
@Import({org.example.knockin.room.service.impl.RoomExtraOptionServiceImpl.class, org.example.knockin.room.service.impl.RoomTypeServiceImpl.class, org.example.knockin.room.service.impl.RoomSeekerProfileServiceImpl.class, org.example.knockin.room.service.impl.RoomOfferProfileServiceImpl.class, RoomMetadataQueryEventListener.class, org.example.knockin.meta.service.impl.RoomMetadataQueryService.class, org.example.knockin.meta.repository.RoomMetadataQueryRepository.class, BoardRoomMetadataQueryEventListener.class, org.example.knockin.room.service.impl.BoardRoomMetadataQueryService.class, org.example.knockin.room.repository.RoomMetadataRepository.class})
class RoomProfileRepositoryTest {
    @Autowired private org.example.knockin.room.service.impl.RoomOfferProfileServiceImpl offerService;
    @Autowired private org.example.knockin.room.service.impl.RoomSeekerProfileServiceImpl seekerService;
    @Autowired private org.example.knockin.room.service.impl.RoomTypeServiceImpl typeService;
    @Autowired private org.example.knockin.room.service.impl.RoomExtraOptionServiceImpl optionService;
    @Autowired private EntityManager entityManager;
    @Autowired private JPAQueryFactory queryFactory;
    @Autowired private RoomProfileRepository profileRepository;
    @Autowired private RoomOfferProfileRepository offerRepository;
    @Autowired private RoomSeekerProfileRepository seekerRepository;
    @Autowired private RoomTypeRepository typeRepository;
    @Autowired private RoomExtraOptionRepository optionRepository;
    @Autowired private ApplicationEventPublisher eventPublisher;
    @Autowired private MetadataQueries queries;

    @BeforeEach
    void resetQueries() {
        queries.files.clear();
        queries.regions.clear();
    }

    @Test
    void queriesProfilesAndRegionHierarchyByExternalIds() {
        Region city = persist(Region.builder().name("서울").scope(1).build());
        Region district = persist(Region.builder().name("강남구").scope(2).parent(city).build());
        Region region = persist(Region.builder().name("역삼동").scope(3).parent(district).build());
        RoomType type = persist(RoomType.builder().name("원룸").build());
        RoomOfferProfile offer = persistOffer(10L, region.getId(), type);
        RoomSeekerProfile seeker = persistSeeker(20L, region.getId(), type);
        entityManager.flush();
        entityManager.clear();

        assertThat(profileRepository.findByMemberId(10L)).extracting(RoomProfile::getId)
                .containsExactly(offer.getId());
        assertThat(profileRepository.isExsitRoomProfile(10L)).isTrue();
        assertThat(profileRepository.isExsitRoomProfile(999L)).isFalse();
        assertThat(offerService.findAllOfferProfileByMemberIdIn(List.of(10L)))
                .extracting(MatchingOfferProfileRow::memberId, MatchingOfferProfileRow::regionName,
                        MatchingOfferProfileRow::parentRegionName, MatchingOfferProfileRow::grandParentRegionName,
                        MatchingOfferProfileRow::roomTypeName)
                .containsExactly(tuple(10L, "역삼동", "강남구", "서울", "원룸"));
        assertThat(seekerRepository.findAllSeekerProfileByMemberIdIn(List.of(20L)))
                .singleElement().satisfies(row -> {
                    assertThat(row.memberId()).isEqualTo(seeker.getMemberId());
                    assertThat(row.minDeposit()).isEqualTo(100);
                    assertThat(row.maxMonthlyRent()).isEqualTo(80);
                });
        assertThat(seekerService.findAllSeekerRegionByMemberIdIn(List.of(20L)))
                .extracting(MatchingSeekerRegionRow::memberId, MatchingSeekerRegionRow::regionName,
                        MatchingSeekerRegionRow::parentRegionName, MatchingSeekerRegionRow::grandParentRegionName)
                .containsExactly(tuple(20L, "역삼동", "강남구", "서울"));
        assertThat(seekerRepository.findAllSeekerRoomTypeByMemberIdIn(List.of(20L)))
                .singleElement().satisfies(row -> assertThat(row.roomTypeName()).isEqualTo("원룸"));
        assertThat(offerService.findAllOfferProfileByMemberIdIn(List.of(20L))).isEmpty();
        assertThat(seekerService.findAllSeekerRegionByMemberIdIn(List.of(10L))).isEmpty();
    }

    @Test
    void joinsImagesByFileIdAndKeepsItemsWithoutImages() {
        File image = persist(File.builder().type(FileType.ETC).originalFileName("room.png")
                .savedFileName("saved-room.png").fileExt("png").build());
        RoomType withImage = persist(RoomType.builder().name("원룸").build());
        RoomType withoutImage = persist(RoomType.builder().name("투룸").build());
        RoomExtraOption option = persist(RoomExtraOption.builder().name("풀옵션").build());
        persist(RoomTypeFile.builder().roomType(withImage).fileId(image.getId()).build());
        persist(RoomExtraOptionFile.builder().roomExtraOption(option).fileId(image.getId()).build());
        entityManager.flush();
        entityManager.clear();

        assertThat(typeService.findAllByIsDeleted(false)).extracting("id", "image")
                .containsExactlyInAnyOrder(tuple(withImage.getId(), "saved-room.png"),
                        tuple(withoutImage.getId(), null));
        assertThat(optionService.findAllByIsDeleted(false)).extracting("id", "image")
                .containsExactly(tuple(option.getId(), "saved-room.png"));
        assertThat(new RoomTypeCatalogQueryEvent().publish(eventPublisher).get(withImage.getId()).imageUrl())
                .isEqualTo("saved-room.png");
        assertThat(new RoomExtraOptionsQueryEvent(List.of(option.getId())).publish(eventPublisher))
                .extracting(RoomExtraOptionsQueryEvent.Info::imageUrl).containsExactly("saved-room.png");
    }

    @Test
    void deletesOnlyTargetMembersProfilesAndTheirChildren() {
        Region region = persist(Region.builder().name("서울").scope(1).build());
        RoomType type = persist(RoomType.builder().name("원룸").build());
        RoomOfferProfile removedOffer = persistOffer(10L, region.getId(), type);
        RoomSeekerProfile removedSeeker = persistSeeker(20L, region.getId(), type);
        RoomOfferProfile retainedOffer = persistOffer(30L, region.getId(), type);
        RoomSeekerProfile retainedSeeker = persistSeeker(40L, region.getId(), type);
        entityManager.flush();

        profileRepository.deleteForMembers(List.of());
        assertThat(profileRepository.count()).isEqualTo(4);
        profileRepository.deleteForMembers(List.of(10L, 20L));
        entityManager.clear();

        assertThat(profileRepository.findAll()).extracting(RoomProfile::getId)
                .containsExactlyInAnyOrder(retainedOffer.getId(), retainedSeeker.getId());
        assertThat(entityManager.find(RoomOfferProfile.class, removedOffer.getId())).isNull();
        assertThat(entityManager.find(RoomSeekerProfile.class, removedSeeker.getId())).isNull();
        assertThat(queryFactory.selectFrom(offerRoomType).fetch())
                .extracting(row -> row.getRoomOfferProfile().getId()).containsExactly(retainedOffer.getId());
        assertThat(queryFactory.selectFrom(seekerRoomType).fetch())
                .extracting(row -> row.getRoomSeekerProfile().getId()).containsExactly(retainedSeeker.getId());
        assertThat(queryFactory.selectFrom(roomSeekerProfileRegion).fetch())
                .extracting(row -> row.getRoomSeekerProfile().getId()).containsExactly(retainedSeeker.getId());
        assertThat(entityManager.find(Region.class, region.getId())).isNotNull();
        assertThat(typeRepository.findById(type.getId())).isPresent();
    }

    @Test
    void batchesRegionQueriesAndPreservesMissingRegionAndParentSemantics() {
        Region city = persist(Region.builder().name("서울").scope(1).build());
        Region district = persist(Region.builder().name("강남구").scope(2).parent(city).build());
        RoomType firstType = persist(RoomType.builder().name("원룸").build());
        RoomType latestType = persist(RoomType.builder().name("투룸").build());
        RoomOfferProfile first = persistOffer(10L, district.getId(), firstType);
        persist(OfferRoomType.builder().roomOfferProfile(first).roomType(latestType).build());
        persistOffer(20L, district.getId(), firstType);
        persistOffer(30L, -1L, firstType);
        RoomSeekerProfile seeker = persistSeeker(40L, city.getId(), firstType);
        persist(RoomSeekerProfileRegion.builder().roomSeekerProfile(seeker).regionId(district.getId()).build());
        persist(RoomSeekerProfileRegion.builder().roomSeekerProfile(seeker).regionId(-1L).build());
        entityManager.flush();
        entityManager.clear();

        assertThat(offerService.findAllOfferProfileByMemberIdIn(List.of(10L, 20L, 30L)))
                .extracting(MatchingOfferProfileRow::memberId, MatchingOfferProfileRow::regionName,
                        MatchingOfferProfileRow::parentRegionName, MatchingOfferProfileRow::grandParentRegionName,
                        MatchingOfferProfileRow::roomTypeName)
                .containsExactlyInAnyOrder(tuple(10L, "강남구", "서울", null, "투룸"),
                        tuple(20L, "강남구", "서울", null, "원룸"));
        assertThat(queries.regions).hasSize(1);
        assertThat(queries.regions.getFirst().getRegionIds()).containsExactlyInAnyOrder(district.getId(), -1L);

        queries.regions.clear();
        assertThat(seekerService.findAllSeekerRegionByMemberIdIn(List.of(40L)))
                .extracting(MatchingSeekerRegionRow::regionName, MatchingSeekerRegionRow::parentRegionName,
                        MatchingSeekerRegionRow::grandParentRegionName)
                .containsExactlyInAnyOrder(tuple("서울", null, null), tuple("강남구", "서울", null));
        assertThat(queries.regions).hasSize(1);
        assertThat(queries.regions.getFirst().getRegionIds())
                .containsExactlyInAnyOrder(city.getId(), district.getId(), -1L);
    }

    @Test
    void preservesImageLinkRowsButUsesOnlyLatestActiveImageForBoardMetadata() {
        File oldImage = persistImage("old.png", false);
        File deletedImage = persistImage("deleted.png", true);
        RoomType type = persist(RoomType.builder().name("원룸").build());
        RoomType missingFileType = persist(RoomType.builder().name("투룸").build());
        RoomType noImageType = persist(RoomType.builder().name("아파트").build());
        RoomExtraOption option = persist(RoomExtraOption.builder().name("냉장고").build());
        RoomExtraOption noImageOption = persist(RoomExtraOption.builder().name("세탁기").build());
        persist(RoomTypeFile.builder().roomType(type).fileId(oldImage.getId()).build());
        persist(RoomTypeFile.builder().roomType(type).fileId(deletedImage.getId()).build());
        persist(RoomTypeFile.builder().roomType(missingFileType).fileId(-1L).build());
        persist(RoomExtraOptionFile.builder().roomExtraOption(option).fileId(oldImage.getId()).build());
        persist(RoomExtraOptionFile.builder().roomExtraOption(option).fileId(deletedImage.getId()).build());
        entityManager.flush();
        entityManager.clear();

        assertThat(typeService.findAllByIsDeleted(false)).extracting("id", "image")
                .containsExactlyInAnyOrder(tuple(type.getId(), "old.png"), tuple(type.getId(), "deleted.png"),
                        tuple(missingFileType.getId(), null), tuple(noImageType.getId(), null));
        assertThat(queries.files).hasSize(1);
        assertThat(queries.files.getFirst().getFileIds())
                .containsExactlyInAnyOrder(oldImage.getId(), deletedImage.getId(), -1L);
        queries.files.clear();
        assertThat(optionService.findAllByIsDeleted(false)).extracting("id", "image")
                .containsExactlyInAnyOrder(tuple(option.getId(), "old.png"), tuple(option.getId(), "deleted.png"),
                        tuple(noImageOption.getId(), null));
        assertThat(queries.files).hasSize(1);

        queries.files.clear();
        var catalog = new RoomTypeCatalogQueryEvent().publish(eventPublisher);
        assertThat(catalog.get(type.getId()).imageUrl()).isNull();
        assertThat(catalog.get(missingFileType.getId()).imageUrl()).isNull();
        assertThat(catalog.get(noImageType.getId()).imageUrl()).isNull();
        assertThat(queries.files).hasSize(1);
        assertThat(queries.files.getFirst().getFileIds()).containsExactlyInAnyOrder(deletedImage.getId(), -1L);
        var options = new RoomExtraOptionsQueryEvent(List.of(option.getId(), noImageOption.getId())).publish(eventPublisher);
        assertThat(options).extracting(RoomExtraOptionsQueryEvent.Info::id, RoomExtraOptionsQueryEvent.Info::imageUrl)
                .containsExactlyInAnyOrder(tuple(option.getId(), null), tuple(noImageOption.getId(), null));
    }

    @Test
    void skipsMetadataQueriesForEmptyInputsAndItemsWithoutImageLinks() {
        RoomType type = persist(RoomType.builder().name("원룸").build());
        RoomExtraOption option = persist(RoomExtraOption.builder().name("냉장고").build());
        entityManager.flush();

        assertThat(typeService.findAllByIsDeleted(false)).extracting("id", "image")
                .containsExactly(tuple(type.getId(), null));
        assertThat(optionService.findAllByIsDeleted(false)).extracting("id", "image")
                .containsExactly(tuple(option.getId(), null));
        assertThat(offerService.findAllOfferProfileByMemberIdIn(List.of())).isEmpty();
        assertThat(seekerService.findAllSeekerRegionByMemberIdIn(List.of())).isEmpty();
        assertThat(offerService.findAllOfferProfileByMemberIdIn(List.of(999L))).isEmpty();
        assertThat(queries.files).isEmpty();
        assertThat(queries.regions).isEmpty();
    }

    @Test
    void failsWhenFileMetadataListenerIsMissingOrThrows() {
        File image = persistImage("room.png", false);
        RoomType type = persist(RoomType.builder().name("원룸").build());
        persist(RoomTypeFile.builder().roomType(type).fileId(image.getId()).build());
        entityManager.flush();
        var missingListener = new org.example.knockin.room.service.impl.RoomTypeServiceImpl(event -> {}, typeRepository, null, null, null);
        assertThatThrownBy(() -> missingListener.findAllByIsDeleted(false))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("FileDetailsQueryEvent");

        IllegalStateException failure = new IllegalStateException("파일 조회 실패");
        var failingListener = new org.example.knockin.room.service.impl.RoomTypeServiceImpl(event -> { throw failure; }, typeRepository, null, null, null);
        assertThatThrownBy(() -> failingListener.findAllByIsDeleted(false)).isSameAs(failure);
    }

    private File persistImage(String name, boolean deleted) {
        return persist(File.builder().type(FileType.ETC).originalFileName(name)
                .savedFileName(name).fileExt("png").isDeleted(deleted).build());
    }

    private RoomOfferProfile persistOffer(Long memberId, Long regionId, RoomType type) {
        RoomOfferProfile profile = persist(RoomOfferProfile.builder().memberId(memberId).regionId(regionId)
                .deposit(500).monthlyRent(50).comeableAt(LocalDateTime.of(2027, 1, 1, 0, 0)).build());
        persist(OfferRoomType.builder().roomOfferProfile(profile).roomType(type).build());
        return profile;
    }

    private RoomSeekerProfile persistSeeker(Long memberId, Long regionId, RoomType type) {
        RoomSeekerProfile profile = persist(RoomSeekerProfile.builder().memberId(memberId)
                .minDeposit(100).maxDeposit(1000).minMonthlyRent(30).maxMonthlyRent(80)
                .comeableAt(LocalDateTime.of(2027, 1, 1, 0, 0)).build());
        persist(SeekerRoomType.builder().roomSeekerProfile(profile).roomType(type).build());
        persist(RoomSeekerProfileRegion.builder().roomSeekerProfile(profile).regionId(regionId).build());
        return profile;
    }

    private <T> T persist(T entity) {
        entityManager.persist(entity);
        return entity;
    }

    @Configuration(proxyBeanMethods = false)
    @EntityScan("org.example.knockin")
    @EnableJpaRepositories("org.example.knockin.room.repository")
    @EnableJpaAuditing
    static class JpaTestConfiguration {
        @Bean
        MetadataQueries metadataQueries() {
            return new MetadataQueries();
        }

        @Bean
        JPAQueryFactory jpaQueryFactory(EntityManager entityManager) {
            return new JPAQueryFactory(entityManager);
        }
    }

    static class MetadataQueries {
        final List<FileDetailsQueryEvent> files = new ArrayList<>();
        final List<RegionHierarchyQueryEvent> regions = new ArrayList<>();

        @EventListener
        public void record(FileDetailsQueryEvent event) { files.add(event); }

        @EventListener
        public void record(RegionHierarchyQueryEvent event) { regions.add(event); }
    }

}
