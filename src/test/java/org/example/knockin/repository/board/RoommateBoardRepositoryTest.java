package org.example.knockin.repository.board;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.assertj.core.groups.Tuple;
import org.example.knockin.board.dto.BoBoardListDto;
import org.example.knockin.board.dto.BoardDetailDto.Response.RoomExtraOptionInfo;
import org.example.knockin.board.dto.BoardDetailDto;
import org.example.knockin.board.dto.BoardListDto;
import org.example.knockin.board.entity.RoommateBoard;
import org.example.knockin.board.entity.RoommateBoardFile;
import org.example.knockin.board.entity.RoommateBoardInterest;
import org.example.knockin.board.entity.RoommateBoardOption;
import org.example.knockin.board.repository.RoommateBoardFileRepository;
import org.example.knockin.board.repository.RoommateBoardInterestRepository;
import org.example.knockin.board.repository.RoommateBoardOptionRepository;
import org.example.knockin.board.repository.RoommateBoardRepository;
import org.example.knockin.board.repository.row.BasicInfoRow;
import org.example.knockin.board.repository.row.BoardBaseRow;
import org.example.knockin.board.repository.row.BoardInterestCountRow;
import org.example.knockin.board.repository.row.BoardThumbnailRow;
import org.example.knockin.board.repository.row.EditFormRow;
import org.example.knockin.board.repository.row.MyRoommateBoardRow;
import org.example.knockin.board.service.impl.RoommateBoardFileServiceImpl;
import org.example.knockin.board.service.impl.RoommateBoardOptionServiceImpl;
import org.example.knockin.board.service.impl.RoommateBoardQueryService;
import org.example.knockin.global.config.QueryDslConfig;
import org.example.knockin.life.entity.LifePattern;
import org.example.knockin.life.entity.LifePatternFile;
import org.example.knockin.life.entity.LifePatternInformation;
import org.example.knockin.life.entity.LifePatternType;
import org.example.knockin.life.entity.MemberLifePattern;
import org.example.knockin.life.entity.PreferenceCondition;
import org.example.knockin.life.entity.PreferenceConditionWeight;
import org.example.knockin.life.repository.MemberLifePatternRepository;
import org.example.knockin.life.repository.PreferenceConditionRepository;
import org.example.knockin.life.repository.PreferenceConditionWeightRepository;
import org.example.knockin.life.repository.row.MatchingLifestyleRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.entity.BasicInformationFile;
import org.example.knockin.member.entity.Block;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.member.entity.State;
import org.example.knockin.member.event.MemberBoardQueryEventListener;
import org.example.knockin.member.event.MemberMateQueryEventListener;
import org.example.knockin.member.event.MemberNameSearchQueryEventListener;
import org.example.knockin.member.repository.MemberProfileQueryRepository;
import org.example.knockin.member.service.impl.MemberMateQueryService;
import org.example.knockin.member.service.impl.BasicInformationServiceImpl;
import org.example.knockin.member.service.impl.MemberProfileQueryService;
import org.example.knockin.meta.entity.File;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.meta.entity.Region;
import org.example.knockin.meta.event.RegionIdsQueryEvent;
import org.example.knockin.meta.event.RegionIdsQueryEventListener;
import org.example.knockin.meta.event.RoomMetadataQueryEventListener;
import org.example.knockin.meta.repository.RegionLookupRepository;
import org.example.knockin.meta.repository.RoomMetadataQueryRepository;
import org.example.knockin.meta.service.impl.RegionLookupService;
import org.example.knockin.meta.service.impl.RoomMetadataQueryService;
import org.example.knockin.room.entity.RoomExtraOption;
import org.example.knockin.room.entity.RoomExtraOptionFile;
import org.example.knockin.room.entity.RoomType;
import org.example.knockin.room.entity.RoomTypeFile;
import org.example.knockin.room.event.BoardRoomMetadataQueryEventListener;
import org.example.knockin.room.repository.RoomMetadataRepository;
import org.example.knockin.room.service.impl.BoardRoomMetadataQueryService;
import org.example.knockin.verification.entity.Authentication;
import org.example.knockin.verification.entity.AuthenticationType;
import org.example.knockin.verification.entity.LoginProviderType;
import org.example.knockin.verification.repository.AuthenticationRepository;
import org.example.knockin.verification.repository.row.MemberAuthenticationRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

@DataJpaTest
@ActiveProfiles("test")
@Import({QueryDslConfig.class, RoommateBoardQueryService.class, BoardRoomMetadataQueryEventListener.class, BoardRoomMetadataQueryService.class, RoomMetadataRepository.class, RoomMetadataQueryService.class, RoomMetadataQueryRepository.class,
        RoomMetadataQueryEventListener.class, RoomMetadataQueryService.class, RoomMetadataQueryRepository.class,
        RegionIdsQueryEventListener.class, RegionLookupService.class, RegionLookupRepository.class,
        MemberBoardQueryEventListener.class, MemberMateQueryEventListener.class, MemberMateQueryService.class,
        MemberProfileQueryService.class, MemberProfileQueryRepository.class,
        MemberNameSearchQueryEventListener.class, BasicInformationServiceImpl.class})
@DisplayName("룸메이트 게시글 Repository")
class RoommateBoardRepositoryTest {

    @Autowired
    private RoommateBoardRepository roommateBoardRepository;

    @Autowired
    private RoommateBoardQueryService roommateBoardQueryService;

    @Autowired
    private RoommateBoardFileRepository roommateBoardFileRepository;

    @Autowired
    private RoommateBoardOptionRepository roommateBoardOptionRepository;

    @Autowired
    private RoommateBoardInterestRepository roommateBoardInterestRepository;

    @Autowired
    private MemberLifePatternRepository memberLifePatternRepository;

    @Autowired
    private PreferenceConditionRepository preferenceConditionRepository;

    @Autowired
    private PreferenceConditionWeightRepository preferenceConditionWeightRepository;

    @Autowired
    private AuthenticationRepository authenticationRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired private JPAQueryFactory queryFactory;
    @Autowired private ApplicationEventPublisher eventPublisher;

    @Test
    @DisplayName("방 유형 이벤트 조회 결과를 페이지네이션 전에 반영하고 누락된 유형의 게시글은 제외한다")
    void roomTypeMetadataPreservesSearchPaginationAndMyBoardProjection() {
        LocalDateTime cutoff = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member writer = persistMember("event-room-type-writer");
        RoomType type = persistRoomType("Studio");
        Region region = persistRegion("역삼동", 3, null);
        RoommateBoard first = persistBoard("first", writer, type, region, cutoff.plusDays(1));
        RoommateBoard second = persistBoard("second", writer, type, region, cutoff.plusDays(1));
        RoommateBoard missing = persistBoard("missing", writer, type, region, cutoff.plusDays(1));
        missing.modifyRoomType(-1L);
        entityManager.flush();
        entityManager.clear();
        var request = defaultRequest();
        request.setKeyword("  sTuDiO  ");
        var page = PageRequest.of(0, 1);

        var firstSlice = roommateBoardQueryService.search(request, page, cutoff, null);
        var secondSlice = roommateBoardQueryService.search(request, page.next(), cutoff, null);
        assertThat(firstSlice.getContent()).extracting(BoardBaseRow::boardId).containsExactly(second.getId());
        assertThat(firstSlice.hasNext()).isTrue();
        assertThat(secondSlice.getContent()).extracting(BoardBaseRow::boardId).containsExactly(first.getId());
        assertThat(secondSlice.hasNext()).isFalse();
        assertThat(firstSlice.getContent().getFirst().roomTypeName()).isEqualTo("Studio");
        assertThat(roommateBoardQueryService.getBasicInfo(missing.getId())).isEmpty();
        assertThat(roommateBoardQueryService.getEditRow(missing.getId())).isEmpty();
        var ownBoards = roommateBoardQueryService.findMyBoardList(PageRequest.of(0, 20), writer.getId());
        assertThat(ownBoards.getTotalElements()).isEqualTo(2);
        assertThat(ownBoards.getContent()).extracting(MyRoommateBoardRow::getRoomTypeName)
                .containsExactly("Studio", "Studio");
    }

    @Test
    @DisplayName("입주 가능시기가 노출 기준일 이전인 게시글은 목록에서 제외한다")
    void searchExcludesBoardsBeforeVisibleEndDate() {
        // Given
        LocalDateTime visibleEndDate = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member member = persistMember("provider-visible");
        RoomType roomType = persistRoomType("원룸");
        Region region = persistRegion("서초동", 3, null);
        persistBoard("기준일 게시글", member, roomType, region, visibleEndDate);
        persistBoard("미래 게시글", member, roomType, region, visibleEndDate.plusDays(1));
        persistBoard("숨김 게시글", member, roomType, region, visibleEndDate.minusSeconds(1));
        entityManager.flush();
        entityManager.clear();

        BoardListDto.Request request = defaultRequest();
        PageRequest pageable = PageRequest.of(0, 20);

        // When
        Slice<BoardBaseRow> result = roommateBoardQueryService.search(request, pageable, visibleEndDate, null);

        // Then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent())
                .extracting(BoardBaseRow::title)
                .containsExactlyInAnyOrder("기준일 게시글", "미래 게시글")
                .doesNotContain("숨김 게시글");
    }

    @Test
    @DisplayName("입주 시기 협의 가능 게시글은 입주 가능일이 없어도 목록에 포함한다")
    void searchIncludesNegotiableBoardWithoutComeableDate() {
        // Given
        LocalDateTime visibleEndDate = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member member = persistMember("provider-negotiable");
        RoomType roomType = persistRoomType("원룸");
        Region region = persistRegion("서초동", 3, null);
        persistBoard("협의 가능 게시글", member, roomType, region, null, true);
        persistBoard("입주일 없음 게시글", member, roomType, region, null, false);
        persistBoard("지난 입주일 게시글", member, roomType, region, visibleEndDate.minusSeconds(1), false);
        entityManager.flush();
        entityManager.clear();

        BoardListDto.Request request = defaultRequest();
        PageRequest pageable = PageRequest.of(0, 20);

        // When
        Slice<BoardBaseRow> result = roommateBoardQueryService.search(request, pageable, visibleEndDate, null);

        // Then
        assertThat(result.getContent())
                .extracting(BoardBaseRow::title)
                .containsExactly("협의 가능 게시글");
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    @DisplayName("조회 페이지에 게시글이 없으면 다음 페이지가 없는 빈 Slice를 반환한다")
    void searchReturnsEmptySliceWhenRequestedPageIsEmpty() {
        // Given
        LocalDateTime visibleEndDate = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member member = persistMember("provider-empty-slice");
        RoomType roomType = persistRoomType("투룸");
        Region region = persistRegion("역삼동", 3, null);
        persistBoard("첫 번째 게시글", member, roomType, region, visibleEndDate.plusDays(1));
        persistBoard("두 번째 게시글", member, roomType, region, visibleEndDate.plusDays(2));
        entityManager.flush();
        entityManager.clear();

        BoardListDto.Request request = defaultRequest();
        PageRequest pageable = PageRequest.of(1, 20);

        // When
        Slice<BoardBaseRow> result = roommateBoardQueryService.search(request, pageable, visibleEndDate, null);

        // Then
        assertThat(result.getContent()).isEmpty();
        assertThat(result.hasNext()).isFalse();
        assertThat(result.isLast()).isTrue();
        assertThat(result.getPageable()).isEqualTo(pageable);
    }

    @ParameterizedTest
    @CsvSource({"0, 0, false", "19, 19, false", "20, 20, false", "21, 20, true"})
    @DisplayName("목록은 페이지 크기까지만 반환하고 추가 게시글이 있을 때만 다음 페이지가 있다")
    void searchDeterminesHasNextAtPageSizeBoundary(int boardCount, int expectedSize, boolean expectedHasNext) {
        // Given
        LocalDateTime visibleEndDate = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member member = persistMember("provider-slice-boundary");
        RoomType roomType = persistRoomType("원룸");
        Region region = persistRegion("역삼동", 3, null);
        for (int i = 0; i < boardCount; i++) {
            persistBoard("게시글 " + i, member, roomType, region, visibleEndDate.plusDays(1));
        }
        entityManager.flush();
        entityManager.clear();
        PageRequest pageable = PageRequest.of(0, 20);

        // When
        Slice<BoardBaseRow> result = roommateBoardQueryService.search(
                defaultRequest(), pageable, visibleEndDate, null);

        // Then
        assertThat(result.getContent()).hasSize(expectedSize);
        assertThat(result.hasNext()).isEqualTo(expectedHasNext);
        assertThat(result.isLast()).isEqualTo(!expectedHasNext);
        assertThat(result.getPageable()).isEqualTo(pageable);
    }

    @ParameterizedTest
    @ValueSource(strings = {"createdAt", "hits"})
    @DisplayName("정렬 값이 같은 게시글도 ID 내림차순으로 이어 조회하고 추가 조회한 행을 누락하지 않는다")
    void searchReturnsConsecutiveSlicesWithoutLosingLookaheadRow(String sortProperty) {
        // Given
        LocalDateTime visibleEndDate = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member member = persistMember("provider-consecutive-slices");
        RoomType roomType = persistRoomType("원룸");
        Region region = persistRegion("역삼동", 3, null);
        List<Long> boardIds = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            boardIds.add(persistBoard("게시글 " + i, member, roomType, region, visibleEndDate.plusDays(1)).getId());
        }
        entityManager.flush();
        entityManager.createNativeQuery("update roommate_board set created_at = :createdAt")
                .setParameter("createdAt", visibleEndDate)
                .executeUpdate();
        entityManager.clear();
        PageRequest firstPage = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, sortProperty));
        BoardListDto.Request request = defaultRequest();

        // When
        Slice<BoardBaseRow> first = roommateBoardQueryService.search(request, firstPage, visibleEndDate, null);
        Slice<BoardBaseRow> second = roommateBoardQueryService.search(request, firstPage.next(), visibleEndDate, null);
        Slice<BoardBaseRow> third = roommateBoardQueryService.search(request, firstPage.next().next(), visibleEndDate, null);

        // Then
        assertThat(first.getContent()).extracting(BoardBaseRow::boardId)
                .containsExactly(boardIds.get(4), boardIds.get(3));
        assertThat(second.getContent()).extracting(BoardBaseRow::boardId)
                .containsExactly(boardIds.get(2), boardIds.get(1));
        assertThat(third.getContent()).extracting(BoardBaseRow::boardId)
                .containsExactly(boardIds.get(0));
        assertThat(first.hasNext()).isTrue();
        assertThat(second.hasNext()).isTrue();
        assertThat(third.hasNext()).isFalse();
    }

    @Test
    @DisplayName("성별 필터는 회원의 최신 기본정보를 기준으로 게시글을 조회한다")
    void searchFiltersGenderByLatestBasicInformation() {
        // Given
        LocalDateTime visibleEndDate = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member member = persistMember("provider-gender");
        BasicInformation oldBasicInformation = persistBasicInformation(
                member, "이전정보", Gender.MALE, "old@example.com", LocalDate.of(2000, 1, 1));
        persistBasicInformationFile(oldBasicInformation, persistFile("old-profile.jpg"));
        LocalDate latestBirth = LocalDate.of(1997, 5, 20);
        BasicInformation latestBasicInformation = persistBasicInformation(
                member, "최신정보", Gender.FEMALE, "new@example.com", latestBirth);
        persistBasicInformationFile(latestBasicInformation, persistFile("profile-old.jpg"));
        persistBasicInformationFile(latestBasicInformation, persistFile("profile-latest.jpg"));
        RoomType roomType = persistRoomType("오피스텔");
        Region region = persistRegion("합정동", 3, null);
        persistBoard("최신 성별 기준 게시글", member, roomType, region, visibleEndDate.plusDays(1));
        entityManager.flush();
        entityManager.clear();

        BoardListDto.Request femaleRequest = request(
                null,
                null,
                Gender.FEMALE,
                null,
                null,
                null,
                null
        );
        BoardListDto.Request maleRequest = request(
                null,
                null,
                Gender.MALE,
                null,
                null,
                null,
                null
        );
        PageRequest pageable = PageRequest.of(0, 20);

        // When
        Slice<BoardBaseRow> femaleResult = roommateBoardQueryService.search(femaleRequest, pageable, visibleEndDate, null);
        Slice<BoardBaseRow> maleResult = roommateBoardQueryService.search(maleRequest, pageable, visibleEndDate, null);

        // Then
        assertThat(femaleResult.getContent())
                .extracting(BoardBaseRow::title)
                .containsExactly("최신 성별 기준 게시글");
        assertThat(femaleResult.getContent()).singleElement().satisfies(row -> {
            assertThat(row.memberName()).isEqualTo("최신정보");
            assertThat(row.memberProfileImageUrl()).isEqualTo("profile-latest.jpg");
            assertThat(row.memberBirth()).isEqualTo(latestBirth);
            assertThat(row.memberGender()).isEqualTo(Gender.FEMALE);
        });
        assertThat(maleResult.getContent()).isEmpty();
    }

    @Test
    @DisplayName("키워드는 게시글 제목, 지역 계층, 방 유형을 기준으로 검색한다")
    void searchFiltersBoardsByKeyword() {
        // Given
        LocalDateTime visibleEndDate = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member member = persistMember("provider-keyword");
        Region seoul = persistRegion("서울", 1, null);
        Region gangnam = persistRegion("강남구", 2, seoul);
        Region yeoksam = persistRegion("역삼동", 3, gangnam);
        Region busan = persistRegion("부산", 1, null);
        Region haeundae = persistRegion("해운대구", 2, busan);
        Region jungdong = persistRegion("중동", 3, haeundae);
        RoomType oneRoom = persistRoomType("원룸");
        RoomType officetel = persistRoomType("오피스텔");
        persistBoard("햇살 좋은 집", member, oneRoom, yeoksam, visibleEndDate.plusDays(1));
        persistBoard("조용한 방", member, officetel, jungdong, visibleEndDate.plusDays(1));
        entityManager.flush();
        entityManager.clear();

        BoardListDto.Request request = defaultRequest();
        PageRequest pageable = PageRequest.of(0, 20);

        // When & Then
        request.setKeyword("햇살");
        assertThat(roommateBoardQueryService.search(request, pageable, visibleEndDate, null).getContent())
                .extracting(BoardBaseRow::title)
                .containsExactly("햇살 좋은 집");

        request.setKeyword("강남구");
        assertThat(roommateBoardQueryService.search(request, pageable, visibleEndDate, null).getContent())
                .extracting(BoardBaseRow::title)
                .containsExactly("햇살 좋은 집");

        request.setKeyword("오피스");
        assertThat(roommateBoardQueryService.search(request, pageable, visibleEndDate, null).getContent())
                .extracting(BoardBaseRow::title)
                .containsExactly("조용한 방");

        request.setKeyword("  해운대  ");
        assertThat(roommateBoardQueryService.search(request, pageable, visibleEndDate, null).getContent())
                .extracting(BoardBaseRow::title)
                .containsExactly("조용한 방");

        request.setKeyword("   ");
        assertThat(roommateBoardQueryService.search(request, pageable, visibleEndDate, null).getContent())
                .extracting(BoardBaseRow::title)
                .containsExactlyInAnyOrder("햇살 좋은 집", "조용한 방");
    }

    @Test
    @DisplayName("관심 게시글 필터는 요청 회원이 활성화한 게시글만 조회한다")
    void searchFiltersOnlyActiveInterestedBoards() {
        // Given
        LocalDateTime visibleEndDate = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member requester = persistMember("provider-liked-requester");
        Member owner = persistMember("provider-liked-owner");
        RoomType roomType = persistRoomType("원룸");
        Region region = persistRegion("역삼동", 3, null);
        RoommateBoard activeBoard = persistBoard(
                "활성 관심 게시글", owner, roomType, region, visibleEndDate.plusDays(1));
        RoommateBoard deletedBoard = persistBoard(
                "해제한 관심 게시글", owner, roomType, region, visibleEndDate.plusDays(2));
        persistBoard("관심하지 않은 게시글", owner, roomType, region, visibleEndDate.plusDays(3));
        entityManager.persist(RoommateBoardInterest.builder()
                .memberId(requester.getId())
                .roommateBoard(activeBoard)
                .isDeleted(false)
                .build());
        entityManager.persist(RoommateBoardInterest.builder()
                .memberId(requester.getId())
                .roommateBoard(deletedBoard)
                .isDeleted(true)
                .build());
        entityManager.flush();
        entityManager.clear();

        BoardListDto.Request request = defaultRequest();
        request.setLikedOnly(true);

        // When
        Slice<BoardBaseRow> result = roommateBoardQueryService.search(
                request,
                PageRequest.of(0, 20),
                visibleEndDate,
                requester.getId()
        );

        // Then
        assertThat(result.hasNext()).isFalse();
        assertThat(result.getContent())
                .extracting(BoardBaseRow::title)
                .containsExactly("활성 관심 게시글");
        assertThat(roommateBoardInterestRepository.findActiveBoardIdsByMemberIdAndBoardIds(
                requester.getId(),
                List.of(activeBoard.getId(), deletedBoard.getId())
        )).containsExactly(activeBoard.getId());
    }

    @Test
    @DisplayName("게시글별 관심 수는 활성 관심만 집계한다")
    void findActiveInterestCountsByBoardIdsCountsOnlyActiveInterests() {
        // Given
        Member owner = persistMember("provider-interest-owner");
        Member activeMember = persistMember("provider-interest-active");
        Member deletedMember = persistMember("provider-interest-deleted");
        RoomType roomType = persistRoomType("원룸");
        Region region = persistRegion("역삼동", 3, null);
        RoommateBoard interestedBoard = persistBoard(
                "관심 집계 게시글", owner, roomType, region, LocalDateTime.now().plusDays(1));
        RoommateBoard noInterestBoard = persistBoard(
                "관심 없는 게시글", owner, roomType, region, LocalDateTime.now().plusDays(1));
        entityManager.persist(RoommateBoardInterest.builder()
                .memberId(activeMember.getId())
                .roommateBoard(interestedBoard)
                .isDeleted(false)
                .build());
        entityManager.persist(RoommateBoardInterest.builder()
                .memberId(deletedMember.getId())
                .roommateBoard(interestedBoard)
                .isDeleted(true)
                .build());
        entityManager.flush();
        entityManager.clear();

        // When
        List<BoardInterestCountRow> result =
                roommateBoardInterestRepository.findActiveInterestCountsByBoardIds(
                        List.of(interestedBoard.getId(), noInterestBoard.getId()));

        // Then
        assertThat(result)
                .containsExactly(new BoardInterestCountRow(interestedBoard.getId(), 1L));
    }

    @Test
    @DisplayName("게시글 목록은 요청자와 양방향 활성 차단 관계인 작성자의 게시글을 제외한다")
    void searchExcludesBoardsWrittenByBlockedMembersInBothDirections() {
        // Given
        LocalDateTime visibleEndDate = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member requester = persistMember("provider-block-requester");
        Member blockedByRequester = persistMember("provider-blocked-by-requester");
        Member requesterBlockedBy = persistMember("provider-requester-blocked-by");
        Member deletedOutgoingBlockOwner = persistMember("provider-deleted-outgoing-block-owner");
        Member deletedIncomingBlockOwner = persistMember("provider-deleted-incoming-block-owner");
        Member visibleOwner = persistMember("provider-visible-owner");
        RoomType roomType = persistRoomType("원룸");
        Region region = persistRegion("역삼동", 3, null);
        persistBoard("내가 차단한 작성자 게시글", blockedByRequester, roomType, region, visibleEndDate.plusDays(1));
        persistBoard("나를 차단한 작성자 게시글", requesterBlockedBy, roomType, region, visibleEndDate.plusDays(2));
        persistBoard("내가 차단 해제한 작성자 게시글", deletedOutgoingBlockOwner, roomType, region, visibleEndDate.plusDays(3));
        persistBoard("나를 차단 해제한 작성자 게시글", deletedIncomingBlockOwner, roomType, region, visibleEndDate.plusDays(3));
        persistBoard("노출 작성자 게시글", visibleOwner, roomType, region, visibleEndDate.plusDays(4));
        persistBlock(requester, blockedByRequester, false);
        persistBlock(requesterBlockedBy, requester, false);
        persistBlock(blockedByRequester, requester, true);
        persistBlock(requester, requesterBlockedBy, true);
        persistBlock(requester, deletedOutgoingBlockOwner, true);
        persistBlock(deletedIncomingBlockOwner, requester, true);
        persistBlock(visibleOwner, blockedByRequester, false);
        persistBlock(requesterBlockedBy, visibleOwner, false);
        entityManager.flush();
        entityManager.clear();

        // When
        Slice<BoardBaseRow> result = roommateBoardQueryService.search(
                defaultRequest(),
                PageRequest.of(0, 3),
                visibleEndDate,
                requester.getId()
        );

        // Then
        assertThat(result.hasNext()).isFalse();
        assertThat(result.getContent())
                .extracting(BoardBaseRow::title)
                .containsExactlyInAnyOrder("내가 차단 해제한 작성자 게시글", "나를 차단 해제한 작성자 게시글", "노출 작성자 게시글")
                .doesNotContain("내가 차단한 작성자 게시글", "나를 차단한 작성자 게시글");
    }

    @Test
    @DisplayName("비로그인 목록 조회는 회원 사이에 활성 차단이 있어도 게시글을 제외하지 않는다")
    void searchDoesNotFilterBlockedMembersForAnonymousRequester() {
        // Given
        LocalDateTime visibleEndDate = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member firstMember = persistMember("provider-anonymous-first");
        Member secondMember = persistMember("provider-anonymous-second");
        RoomType roomType = persistRoomType("원룸");
        Region region = persistRegion("역삼동", 3, null);
        persistBoard("첫 회원 게시글", firstMember, roomType, region, visibleEndDate.plusDays(1));
        persistBoard("두 번째 회원 게시글", secondMember, roomType, region, visibleEndDate.plusDays(1));
        persistBlock(firstMember, secondMember, false);
        persistBlock(secondMember, firstMember, false);
        entityManager.flush();
        entityManager.clear();

        // When
        Slice<BoardBaseRow> result = roommateBoardQueryService.search(
                defaultRequest(), PageRequest.of(0, 20), visibleEndDate, null);

        // Then
        assertThat(result.getContent()).extracting(BoardBaseRow::title)
                .containsExactlyInAnyOrder("첫 회원 게시글", "두 번째 회원 게시글");
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    @DisplayName("게시글 목록은 비활성 회원이 작성한 게시글을 제외한다")
    void searchExcludesBoardsWrittenByInactiveMembers() {
        // Given
        LocalDateTime visibleEndDate = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member activeOwner = persistMember("provider-active-owner");
        Member inactiveOwner = persistMember("provider-inactive-owner", MemberState.INACTIVE);
        RoomType roomType = persistRoomType("원룸");
        Region region = persistRegion("서초동", 3, null);
        persistBoard("활성 회원 게시글", activeOwner, roomType, region, visibleEndDate.plusDays(1));
        persistBoard("비활성 회원 게시글", inactiveOwner, roomType, region, visibleEndDate.plusDays(2));
        entityManager.flush();
        entityManager.clear();

        // When
        Slice<BoardBaseRow> result = roommateBoardQueryService.search(
                defaultRequest(),
                PageRequest.of(0, 20),
                visibleEndDate,
                null
        );

        // Then
        assertThat(result.hasNext()).isFalse();
        assertThat(result.getContent())
                .extracting(BoardBaseRow::title)
                .containsExactly("활성 회원 게시글")
                .doesNotContain("비활성 회원 게시글");
    }

    @Test
    @DisplayName("상세 기본 정보 조회는 응답 가공 전 원천 데이터를 반환한다")
    void getBasicInfoReturnsRawBasicInfoRow() {
        // Given
        Member member = persistMember("provider-detail");
        LocalDate birth = LocalDate.of(1998, 1, 1);
        BasicInformation oldBasicInformation = persistBasicInformation(member, "이전작성자", Gender.MALE, "old-detail@example.com", LocalDate.of(2000, 1, 1));
        persistBasicInformationFile(oldBasicInformation, persistFile("old-profile.png"));
        BasicInformation latestBasicInformation = persistBasicInformation(member, "상세작성자", Gender.FEMALE, "detail@example.com", birth);
        persistBasicInformationFile(latestBasicInformation, persistFile("profile-old.png"));
        persistBasicInformationFile(latestBasicInformation, persistFile("profile-latest.png"));

        Region city = persistRegion("서울", 1, null);
        Region district = persistRegion("강남구", 2, city);
        Region dong = persistRegion("역삼동", 3, district);
        RoomType roomType = persistRoomType("원룸");
        RoommateBoard board = persistBoard("상세 게시글", member, roomType, dong,
                LocalDateTime.of(2026, 7, 1, 9, 0), true);

        entityManager.flush();
        entityManager.clear();

        // When
        BasicInfoRow row = roommateBoardQueryService.getBasicInfo(board.getId()).orElseThrow();

        // Then
        assertThat(row.boardId()).isEqualTo(board.getId());
        assertThat(row.title()).isEqualTo("상세 게시글");
        assertThat(row.contents()).isEqualTo("테스트 게시글 내용");
        assertThat(row.deposit()).isEqualTo(1_000);
        assertThat(row.managementCost()).isEqualTo(10);
        assertThat(row.monthlyRent()).isEqualTo(50);
        assertThat(row.roomTypeName()).isEqualTo("원룸");
        assertThat(row.regionName()).isEqualTo("역삼동");
        assertThat(row.parentRegionName()).isEqualTo("강남구");
        assertThat(row.grandParentRegionName()).isEqualTo("서울");
        assertThat(row.comeableDateNegotiable()).isTrue();
        assertThat(row.comeableDate()).isEqualTo(LocalDateTime.of(2026, 7, 1, 9, 0));
        assertThat(row.hits()).isZero();
        assertThat(row.memberId()).isEqualTo(member.getId());
        assertThat(row.memberName()).isEqualTo("상세작성자");
        assertThat(row.memberProfileImageUrl()).isEqualTo("profile-latest.png");
        assertThat(row.birth()).isEqualTo(birth);
        assertThat(row.gender()).isEqualTo(Gender.FEMALE);
    }

    @Test
    @DisplayName("상세 기본 정보 조회는 대상 게시글이 없으면 빈 Optional을 반환한다")
    void getBasicInfoReturnsEmptyWhenBoardDoesNotExist() {
        // When & Then
        assertThat(roommateBoardQueryService.getBasicInfo(999L)).isEmpty();
    }

    @Test
    @DisplayName("수정 폼 기본 정보 조회는 게시글과 방 유형 및 지역 계층 원천 데이터를 반환한다")
    void getEditRowReturnsRawEditFormRow() {
        // Given
        Member member = persistMember("provider-edit");
        Region city = persistRegion("서울", 1, null);
        Region district = persistRegion("강남구", 2, city);
        Region dong = persistRegion("역삼동", 3, district);
        RoomType roomType = persistRoomType("원룸");
        persistRoomTypeFile(roomType, persistFile("one-room.png"));
        RoommateBoard board = persistBoard("수정 게시글", member, roomType, dong,
                LocalDateTime.of(2026, 7, 1, 9, 0), true);
        entityManager.flush();
        entityManager.clear();

        // When
        EditFormRow row = roommateBoardQueryService.getEditRow(board.getId()).orElseThrow();

        // Then
        assertThat(row.title()).isEqualTo("수정 게시글");
        assertThat(row.contents()).isEqualTo("테스트 게시글 내용");
        assertThat(row.deposit()).isEqualTo(1_000);
        assertThat(row.managementCost()).isEqualTo(10);
        assertThat(row.monthlyRent()).isEqualTo(50);
        assertThat(row.roomTypeId()).isEqualTo(roomType.getId());
        assertThat(row.roomTypeName()).isEqualTo("원룸");
        assertThat(row.roomTypeImageUrl()).isEqualTo("one-room.png");
        assertThat(row.regionId()).isEqualTo(dong.getId());
        assertThat(row.regionName()).isEqualTo("역삼동");
        assertThat(row.parentRegionName()).isEqualTo("강남구");
        assertThat(row.grandParentRegionName()).isEqualTo("서울");
        assertThat(row.comeableDateNegotiable()).isTrue();
        assertThat(row.comeableDate()).isEqualTo(LocalDateTime.of(2026, 7, 1, 9, 0));
    }

    @Test
    @DisplayName("수정 폼 기본 정보 조회는 삭제된 게시글이면 빈 Optional을 반환한다")
    void getEditRowReturnsEmptyWhenBoardIsDeleted() {
        // Given
        Member member = persistMember("provider-deleted-edit");
        Region region = persistRegion("역삼동", 3, null);
        RoomType roomType = persistRoomType("원룸");
        RoommateBoard board = persistBoard("삭제된 수정 게시글", member, roomType, region, LocalDateTime.of(2026, 7, 1, 9, 0));
        ReflectionTestUtils.setField(board, "isDeleted", true);
        entityManager.flush();
        entityManager.clear();

        // When & Then
        assertThat(roommateBoardQueryService.getEditRow(board.getId())).isEmpty();
    }

    @Test
    @DisplayName("이미지 조회는 대표 이미지를 먼저 반환하고 최대 10개까지만 반환한다")
    void getFileDetailDtoByBoardIdReturnsThumbnailFirstAndLimitsTen() {
        // Given
        Member member = persistMember("provider-detail-images");
        Region region = persistRegion("역삼동", 3, null);
        RoomType roomType = persistRoomType("원룸");
        RoommateBoard board = persistBoard("이미지 게시글", member, roomType, region, LocalDateTime.of(2026, 7, 1, 9, 0));

        for (int i = 1; i <= 11; i++) {
            persistBoardFile(board, persistFile("room-" + i + ".jpg"), false);
        }
        RoommateBoardFile thumbnailBoardFile = persistBoardFile(board, persistFile("thumbnail.jpg"), true);
        entityManager.flush();
        entityManager.clear();

        // When
        List<BoardDetailDto.Response.FileDetailDto> images =
                new RoommateBoardFileServiceImpl(roommateBoardFileRepository, eventPublisher).findFileDetailDtoByBoardId(board.getId());

        // Then
        assertThat(images).hasSize(10);
        assertThat(images.getFirst().getBoardFileId()).isEqualTo(thumbnailBoardFile.getId());
        assertThat(images.getFirst().getUrl()).isEqualTo("thumbnail.jpg");
    }

    @Test
    @DisplayName("게시글 ID 목록의 삭제되지 않은 대표 이미지를 한 번에 조회한다")
    void findThumbnailsByBoardIdsReturnsOnlyActiveThumbnails() {
        // Given
        Member member = persistMember("provider-list-thumbnails");
        Region region = persistRegion("역삼동", 3, null);
        RoomType roomType = persistRoomType("원룸");
        RoommateBoard firstBoard = persistBoard(
                "첫 게시글", member, roomType, region, LocalDateTime.of(2026, 7, 1, 9, 0));
        RoommateBoard secondBoard = persistBoard(
                "두 번째 게시글", member, roomType, region, LocalDateTime.of(2026, 7, 2, 9, 0));
        RoommateBoard excludedBoard = persistBoard(
                "조회 제외 게시글", member, roomType, region, LocalDateTime.of(2026, 7, 3, 9, 0));
        persistBoardFile(firstBoard, persistFile("first-normal.jpg"), false);
        persistBoardFile(firstBoard, persistFile("first-thumbnail.jpg"), true);
        File deletedThumbnail = persistFile("deleted-thumbnail.jpg");
        deletedThumbnail.softDelete();
        persistBoardFile(firstBoard, deletedThumbnail, true);
        persistBoardFile(secondBoard, persistFile("second-thumbnail.jpg"), true);
        persistBoardFile(excludedBoard, persistFile("excluded-thumbnail.jpg"), true);
        entityManager.flush();
        entityManager.clear();

        // When
        List<BoardThumbnailRow> rows = new RoommateBoardFileServiceImpl(roommateBoardFileRepository, eventPublisher).findThumbnailsByBoardIds(
                List.of(firstBoard.getId(), secondBoard.getId()));

        // Then
        assertThat(rows)
                .extracting(BoardThumbnailRow::boardId, BoardThumbnailRow::imageUrl)
                .containsExactlyInAnyOrder(
                        Tuple.tuple(firstBoard.getId(), "first-thumbnail.jpg"),
                        Tuple.tuple(secondBoard.getId(), "second-thumbnail.jpg")
                );
    }

    @Test
    @DisplayName("방 추가 옵션 조회는 삭제되지 않은 옵션과 대표 이미지 URL을 반환한다")
    void getExtraOptionsByBoardIdReturnsOnlyActiveOptionInfos() {
        // Given
        Member member = persistMember("provider-detail-options");
        Region region = persistRegion("역삼동", 3, null);
        RoomType roomType = persistRoomType("원룸");
        RoommateBoard board = persistBoard("옵션 게시글", member, roomType, region, LocalDateTime.of(2026, 7, 1, 9, 0));
        RoomExtraOption activeOption = persistRoomExtraOption("풀옵션");
        persistRoomExtraOptionFile(activeOption, persistFile("full-option.png"));
        persistRoommateBoardOption(board, activeOption);
        RoomExtraOption deletedOption = persistRoomExtraOption("삭제된 옵션");
        ReflectionTestUtils.setField(deletedOption, "isDeleted", true);
        persistRoommateBoardOption(board, deletedOption);
        entityManager.persist(RoommateBoardOption.builder().roommateBoard(board).roomExtraOptionId(-1L).build());
        entityManager.flush();
        entityManager.clear();

        // When
        var optionService = new RoommateBoardOptionServiceImpl(eventPublisher, roommateBoardOptionRepository);
        List<RoomExtraOptionInfo> optionInfos = optionService.findExtraOptionsByBoardId(board.getId());

        // Then
        assertThat(roommateBoardOptionRepository.findByBoardId(board.getId())).hasSize(3);
        assertThat(optionService.findWithRoomExtraOptionByBoardId(board.getId()))
                .extracting(RoommateBoardOption::getRoomExtraOptionId).containsExactly(activeOption.getId());
        assertThat(optionInfos).singleElement()
                .satisfies(optionInfo -> {
                    assertThat(optionInfo.getExtraOptionId()).isEqualTo(activeOption.getId());
                    assertThat(optionInfo.getName()).isEqualTo("풀옵션");
                    assertThat(optionInfo.getImageUrl()).isEqualTo("full-option.png");
                });
    }

    @Test
    @DisplayName("생활패턴 조회는 회원의 생활패턴 정보를 sort 순서대로 반환한다")
    void findLifestyleRowsByMemberIdReturnsMemberLifePatterns() {
        // Given
        Member member = persistMember("provider-detail-lifestyles");
        LifePattern sleepPattern = persistLifePattern("취침", LifePatternType.SCALE, 2);
        File sleepImage = persistFile("sleep.png");
        persistLifePatternFile(sleepPattern, sleepImage);
        persistMemberLifePattern(member, persistLifePatternInformation(sleepPattern, "23:00", "일찍 자요"));
        LifePattern visitorPattern = persistLifePattern("방문객", LifePatternType.SINGLE_CHOICE, 1);
        File visitorImage = persistFile("visitor.png");
        persistLifePatternFile(visitorPattern, visitorImage);
        persistMemberLifePattern(member, persistLifePatternInformation(visitorPattern, "가끔", "가끔 방문해요"));
        entityManager.flush();
        entityManager.clear();

        // When
        List<MatchingLifestyleRow> lifeStyles =
                memberLifePatternRepository.findLifestyleRowsByMemberId(member.getId());
        List<MatchingLifestyleRow> matchingRows =
                memberLifePatternRepository.findAllLifestyleByMemberIdIn(List.of(member.getId()));

        // Then
        assertThat(lifeStyles)
                .extracting(MatchingLifestyleRow::name)
                .containsExactly("방문객", "취침");
        assertThat(lifeStyles)
                .filteredOn(lifeStyle -> lifeStyle.name().equals("취침"))
                .singleElement()
                .satisfies(lifeStyle -> {
                    assertThat(lifeStyle.lifestyleId()).isNotNull();
                    assertThat(lifeStyle.value()).isEqualTo("23:00");
                    assertThat(lifeStyle.description()).isEqualTo("일찍 자요");
                    assertThat(lifeStyle.type()).isEqualTo(LifePatternType.SCALE);
                    assertThat(lifeStyle.imageUrl()).isNull();
                    assertThat(lifeStyle.imageFileId()).isEqualTo(sleepImage.getId());
                });
        assertThat(matchingRows)
                .extracting(MatchingLifestyleRow::name, MatchingLifestyleRow::imageFileId)
                .containsExactly(
                        Tuple.tuple("방문객", visitorImage.getId()),
                        Tuple.tuple("취침", sleepImage.getId())
                );
    }

    @Test
    @DisplayName("선호 룸메이트 조건 조회는 조건의 이름과 표시 정보를 반환한다")
    void findConditionRowsByMemberIdReturnsPreferenceConditions() {
        // Given
        Member member = persistMember("provider-detail-conditions");
        LifePattern smokingPattern = persistLifePattern("흡연", LifePatternType.BOOLEAN);
        File smokingImage = persistFile("smoking.png");
        persistLifePatternFile(smokingPattern, smokingImage);
        persistPreferenceCondition(member, persistLifePatternInformation(smokingPattern, "비흡연", "비흡연 선호"));
        entityManager.flush();
        entityManager.clear();

        // When
        List<MatchingPreferenceConditionRow> conditions =
                preferenceConditionRepository.findConditionRowsByMemberId(member.getId());
        List<MatchingPreferenceConditionRow> matchingRows =
                preferenceConditionRepository.findAllPreferenceConditionByMemberIdIn(List.of(member.getId()));

        // Then
        assertThat(conditions).singleElement()
                .satisfies(condition -> {
                    assertThat(condition.conditionId()).isNotNull();
                    assertThat(condition.name()).isEqualTo("흡연");
                    assertThat(condition.value()).isEqualTo("비흡연");
                    assertThat(condition.description()).isEqualTo("비흡연 선호");
                    assertThat(condition.type()).isEqualTo(LifePatternType.BOOLEAN);
                    assertThat(condition.imageUrl()).isNull();
                    assertThat(condition.imageFileId()).isEqualTo(smokingImage.getId());
                });
        assertThat(matchingRows).singleElement()
                .satisfies(row -> {
                    assertThat(row.imageUrl()).isNull();
                    assertThat(row.imageFileId()).isEqualTo(smokingImage.getId());
                });
    }

    @Test
    @DisplayName("중요 조건 조회는 회원이 선택한 중요 조건명을 반환한다")
    void findConditionWeightRowsByMemberIdReturnsPreferenceConditionWeights() {
        // Given
        Member member = persistMember("provider-detail-condition-weights");
        LifePattern sleepPattern = persistLifePattern("취침", LifePatternType.SCALE, 2);
        LifePattern noisePattern = persistLifePattern("소음", LifePatternType.SCALE, 1);
        File sleepImage = persistFile("sleep.png");
        File noiseImage = persistFile("noise.png");
        persistLifePatternFile(sleepPattern, sleepImage);
        persistLifePatternFile(noisePattern, noiseImage);
        persistPreferenceConditionWeight(member, sleepPattern);
        persistPreferenceConditionWeight(member, noisePattern);
        entityManager.flush();
        entityManager.clear();

        // When
        List<MatchingPreferenceConditionWeightRow> conditionWeights =
                preferenceConditionWeightRepository.findConditionWeightRowsByMemberId(member.getId());
        List<MatchingPreferenceConditionWeightRow> matchingRows =
                preferenceConditionWeightRepository.findAllPreferenceConditionWeightByMemberIdIn(
                        List.of(member.getId()));

        // Then
        assertThat(conditionWeights)
                .extracting(MatchingPreferenceConditionWeightRow::name)
                .containsExactlyInAnyOrder("취침", "소음");
        assertThat(conditionWeights)
                .extracting(MatchingPreferenceConditionWeightRow::conditionWeightId)
                .doesNotContainNull();
        assertThat(conditionWeights)
                .extracting(MatchingPreferenceConditionWeightRow::imageFileId)
                .containsExactlyInAnyOrder(sleepImage.getId(), noiseImage.getId());
        assertThat(matchingRows)
                .extracting(MatchingPreferenceConditionWeightRow::name,
                        MatchingPreferenceConditionWeightRow::imageFileId)
                .containsExactlyInAnyOrder(
                        Tuple.tuple("취침", sleepImage.getId()),
                        Tuple.tuple("소음", noiseImage.getId())
                );
    }

    @Test
    @DisplayName("승인 인증 조회는 승인되고 삭제되지 않은 인증 타입만 반환한다")
    void getAcceptedAuthenticationTypeByMemberIdReturnsOnlyAcceptedActiveTypes() {
        // Given
        Member member = persistMember("provider-detail-auth");
        persistAuthentication(member, AuthenticationType.STUDENT);
        Authentication notAccepted = persistAuthentication(member, AuthenticationType.COMPANY);
        ReflectionTestUtils.setField(notAccepted, "isAccepted", false);
        Authentication deleted = persistAuthentication(member, AuthenticationType.STUDENT);
        ReflectionTestUtils.setField(deleted, "isDeleted", true);
        entityManager.flush();
        entityManager.clear();

        // When
        List<AuthenticationType> authenticationTypes =
                authenticationRepository.getAcceptedAuthenticationTypeByMemberId(member.getId());

        // Then
        assertThat(authenticationTypes).containsExactly(AuthenticationType.STUDENT);
    }

    @Test
    @DisplayName("회원 ID 목록의 승인되고 삭제되지 않은 인증을 한 번에 조회한다")
    void findAcceptedByMemberIdsReturnsOnlyAcceptedActiveAuthentications() {
        // Given
        Member firstMember = persistMember("provider-list-auth-first");
        Member secondMember = persistMember("provider-list-auth-second");
        Member excludedMember = persistMember("provider-list-auth-excluded");
        persistAuthentication(firstMember, AuthenticationType.STUDENT);
        Authentication notAccepted = persistAuthentication(firstMember, AuthenticationType.COMPANY);
        ReflectionTestUtils.setField(notAccepted, "isAccepted", false);
        persistAuthentication(secondMember, AuthenticationType.COMPANY);
        Authentication deleted = persistAuthentication(secondMember, AuthenticationType.STUDENT);
        ReflectionTestUtils.setField(deleted, "isDeleted", true);
        persistAuthentication(excludedMember, AuthenticationType.STUDENT);
        entityManager.flush();
        entityManager.clear();

        // When
        List<MemberAuthenticationRow> rows = authenticationRepository.findAcceptedByMemberIds(
                List.of(firstMember.getId(), secondMember.getId()));

        // Then
        assertThat(rows)
                .extracting(MemberAuthenticationRow::memberId, MemberAuthenticationRow::type)
                .containsExactlyInAnyOrder(
                        Tuple.tuple(firstMember.getId(), AuthenticationType.STUDENT),
                        Tuple.tuple(secondMember.getId(), AuthenticationType.COMPANY)
                );
    }

    @Test
    @DisplayName("조회수 증가 쿼리는 삭제되지 않은 게시글의 조회수를 1 증가시킨다")
    void increaseHitsByIdIncrementsVisibleBoardHits() {
        // Given
        Member member = persistMember("provider-hit-up");
        RoomType roomType = persistRoomType("투룸");
        Region region = persistRegion("방배동", 3, null);
        RoommateBoard board = persistBoard("조회수 증가 게시글", member, roomType, region, LocalDateTime.of(2026, 7, 1, 9, 0));
        entityManager.flush();
        entityManager.clear();

        // When
        int updatedCount = roommateBoardRepository.increaseHitsById(board.getId());
        entityManager.flush();
        entityManager.clear();

        // Then
        RoommateBoard foundBoard = entityManager.find(RoommateBoard.class, board.getId());
        assertThat(updatedCount).isEqualTo(1);
        assertThat(foundBoard.getHits()).isEqualTo(1L);
    }

    @Test
    @DisplayName("조회수 증가 쿼리는 삭제된 게시글이면 변경하지 않는다")
    void increaseHitsByIdDoesNotUpdateDeletedBoard() {
        // Given
        Member member = persistMember("provider-deleted-hit-up");
        RoomType roomType = persistRoomType("원룸");
        Region region = persistRegion("논현동", 3, null);
        RoommateBoard board = persistBoard("삭제된 게시글", member, roomType, region, LocalDateTime.of(2026, 7, 1, 9, 0));
        ReflectionTestUtils.setField(board, "isDeleted", true);
        entityManager.flush();
        entityManager.clear();

        // When
        int updatedCount = roommateBoardRepository.increaseHitsById(board.getId());
        entityManager.flush();
        entityManager.clear();

        // Then
        RoommateBoard foundBoard = entityManager.find(RoommateBoard.class, board.getId());
        assertThat(updatedCount).isZero();
        assertThat(foundBoard.getHits()).isZero();
    }

    @Test
    void regionFiltersAndKeywordsApplyBeforePaginationAndExcludeMissingRegions() {
        LocalDateTime cutoff = LocalDateTime.of(2026, 6, 1, 12, 0);
        Member writer = persistMember("region-filter-writer");
        RoomType type = persistRoomType("원룸");
        Region city = persistRegion("Seoul", 1, null);
        Region district = persistRegion("Gangnam", 2, city);
        Region town = persistRegion("Yeoksam", 3, district);
        Region otherRegion = persistRegion("Busan", 1, null);
        RoommateBoard first = persistBoard("first", writer, type, town, cutoff.plusDays(1));
        RoommateBoard second = persistBoard("second", writer, type, town, cutoff.plusDays(1));
        persistBoard("other", writer, type, otherRegion, cutoff.plusDays(1));
        RoommateBoard missing = persistBoard("Seoul missing", writer, type, town, cutoff.plusDays(1));
        missing.modifyRegion(-1L);
        entityManager.flush();
        entityManager.clear();

        for (Long regionId : List.of(city.getId(), district.getId(), town.getId())) {
            BoardListDto.Request request = defaultRequest();
            request.setRegionIds(Arrays.asList(regionId, null, regionId));
            request.setKeyword("  sEoUL  ");
            var firstPage = roommateBoardQueryService.search(request, PageRequest.of(0, 1), cutoff, null);
            var secondPage = roommateBoardQueryService.search(request, PageRequest.of(1, 1), cutoff, null);
            assertThat(firstPage.getContent()).extracting(BoardBaseRow::boardId).containsExactly(second.getId());
            assertThat(firstPage.hasNext()).isTrue();
            assertThat(secondPage.getContent()).extracting(BoardBaseRow::boardId).containsExactly(first.getId());
            assertThat(secondPage.hasNext()).isFalse();
            assertThat(firstPage.getContent().getFirst().grandParentRegionName()).isEqualTo("Seoul");
        }
        assertThat(roommateBoardQueryService.getBasicInfo(missing.getId())).isEmpty();
        assertThat(roommateBoardQueryService.getEditRow(missing.getId())).isEmpty();
        var ownBoards = roommateBoardQueryService.findMyBoardList(PageRequest.of(0, 1), writer.getId());
        assertThat(ownBoards.getTotalElements()).isEqualTo(3);
        assertThat(ownBoards.getContent()).extracting("boardId").doesNotContain(missing.getId());
    }

    @Test
    void imageLimitIsAppliedAfterRemovingMissingAndDeletedFiles() {
        Member writer = persistMember("filtered-files-writer");
        RoomType type = persistRoomType("원룸");
        Region region = persistRegion("서울", 1, null);
        RoommateBoard board = persistBoard("images", writer, type, region, LocalDateTime.of(2027, 1, 1, 0, 0));
        for (int i = 0; i < 12; i++) {
            File file = persistFile("deleted-" + i + ".jpg");
            file.softDelete();
            persistBoardFile(board, file, true);
        }
        entityManager.persist(RoommateBoardFile.builder().roommateBoard(board).fileId(-1L).isThumbnail(true).build());
        for (int i = 0; i < 11; i++) persistBoardFile(board, persistFile("active-" + i + ".jpg"), false);
        persistBoardFile(board, persistFile("active-thumbnail.jpg"), true);
        entityManager.flush();
        entityManager.clear();

        var images = new RoommateBoardFileServiceImpl(roommateBoardFileRepository, eventPublisher).findFileDetailDtoByBoardId(board.getId());
        assertThat(images).hasSize(10);
        assertThat(images.getFirst().getUrl()).isEqualTo("active-thumbnail.jpg");
        assertThat(images).extracting(BoardDetailDto.Response.FileDetailDto::getUrl)
                .containsExactly("active-thumbnail.jpg", "active-0.jpg", "active-1.jpg", "active-2.jpg",
                        "active-3.jpg", "active-4.jpg", "active-5.jpg", "active-6.jpg", "active-7.jpg", "active-8.jpg");
        assertThat(new RoommateBoardFileServiceImpl(roommateBoardFileRepository, eventPublisher).findThumbnailsByBoardIds(List.of(board.getId())))
                .extracting(BoardThumbnailRow::imageUrl).containsExactly("active-thumbnail.jpg");
    }

    @Test
    void deletedLatestMemberImageDoesNotFallBackToOlderImage() {
        Member writer = persistMember("deleted-profile-image-writer");
        RoomType type = persistRoomType("원룸");
        Region region = persistRegion("서울", 1, null);
        BasicInformation basic = persistBasicInformation(writer, "작성자", Gender.MALE, "writer@example.com");
        persistBasicInformationFile(basic, persistFile("old-profile.jpg"));
        File deleted = persistFile("deleted-profile.jpg");
        deleted.softDelete();
        persistBasicInformationFile(basic, deleted);
        RoommateBoard board = persistBoard("profile image", writer, type, region, LocalDateTime.of(2027, 1, 1, 0, 0));
        entityManager.flush();
        entityManager.clear();

        var list = roommateBoardQueryService.search(defaultRequest(), PageRequest.of(0, 10), null, null);
        assertThat(list.getContent()).singleElement().satisfies(row -> {
            assertThat(row.memberName()).isEqualTo("작성자");
            assertThat(row.memberProfileImageUrl()).isNull();
        });
        assertThat(roommateBoardQueryService.getBasicInfo(board.getId()).orElseThrow().memberProfileImageUrl()).isNull();
        assertThat(roommateBoardQueryService.findMyBoardList(PageRequest.of(0, 10), writer.getId()).getContent())
                .singleElement().satisfies(row -> assertThat(row.getMemberProfileImageUrl()).isNull());
    }

    @Test
    void backOfficePreservesMissingRegionsDeletedThumbnailsAndCaseSensitiveSearch() {
        Member writer = persistMember("back-office-meta-writer");
        persistBasicInformation(writer, "작성자", Gender.MALE, "writer@example.com");
        RoomType type = persistRoomType("원룸");
        Region city = persistRegion("Seoul", 1, null);
        Region district = persistRegion("Gangnam", 2, city);
        Region town = persistRegion("Yeoksam", 3, district);
        RoommateBoard board = persistBoard("matching", writer, type, town, LocalDateTime.of(2027, 1, 1, 0, 0));
        RoommateBoard missing = persistBoard("orphan", writer, type, town, LocalDateTime.of(2027, 1, 1, 0, 0), null);
        missing.modifyRegion(-1L);
        File image = persistFile("deleted-thumbnail.jpg");
        image.softDelete();
        persistBoardFile(board, image, true);
        entityManager.flush();
        entityManager.clear();

        var rows = roommateBoardQueryService.findBackOfficeBoardList(PageRequest.of(0, 10), new BoBoardListDto.Request(null, null));
        assertThat(rows).extracting(BoBoardListDto.Response.BoardInfo::getRegion)
                .containsExactlyInAnyOrder("Seoul Gangnam Yeoksam", "  ");
        assertThat(roommateBoardQueryService.findBackOfficeBoardList(PageRequest.of(0, 10), new BoBoardListDto.Request("Seoul", null)))
                .extracting(BoBoardListDto.Response.BoardInfo::getId).containsExactly(board.getId());
        assertThat(roommateBoardQueryService.findBackOfficeBoardList(PageRequest.of(0, 10), new BoBoardListDto.Request("seoul", null)))
                .isEmpty();
        var detail = roommateBoardQueryService.findBackOffcieBoard(board.getId());
        assertThat(detail.getThumbnailImage()).isEqualTo("deleted-thumbnail.jpg");
        assertThat(detail.getRegion()).isEqualTo("Seoul Gangnam Yeoksam");
        assertThat(detail.getDeposit()).isEqualTo(1000L);
        assertThat(detail.getMonthlyRent()).isEqualTo(50L);
        var missingDetail = roommateBoardQueryService.findBackOffcieBoard(missing.getId());
        assertThat(missingDetail.getRegion()).isEqualTo("  ");
        assertThat(missingDetail.getThumbnailImage()).isNull();
        assertThat(missingDetail.isComeableDateNegotiable()).isFalse();
        assertThat(roommateBoardQueryService.findBackOffcieBoard(-1L)).isNull();
    }

    @Test
    void missingOrFailingRegionListenerDoesNotSilentlyBroadenSearch() {
        RoommateBoardQueryService missing = new RoommateBoardQueryService(roommateBoardRepository, event -> {
            if (!(event instanceof RegionIdsQueryEvent)) eventPublisher.publishEvent(event);
        });
        assertThatThrownBy(() -> missing.search(defaultRequest(), PageRequest.of(0, 10), null, null))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("RegionIdsQueryEvent");
        IllegalStateException failure = new IllegalStateException("지역 조회 실패");
        RoommateBoardQueryService failing = new RoommateBoardQueryService(roommateBoardRepository, event -> {
            if (event instanceof RegionIdsQueryEvent) throw failure;
            eventPublisher.publishEvent(event);
        });
        assertThatThrownBy(() -> failing.search(defaultRequest(), PageRequest.of(0, 10), null, null)).isSameAs(failure);
    }

    private BoardListDto.Request defaultRequest() {
        return request(null, null, null, null, null, null, null);
    }

    private BoardListDto.Request request(
            List<Long> regionIds,
            List<Long> roomTypeIds,
            Gender gender,
            Integer minDeposit,
            Integer maxDeposit,
            Integer minMounthRent,
            Integer maxMounthRent
    ) {
        BoardListDto.Request request = new BoardListDto.Request();
        request.setRegionIds(regionIds);
        request.setRoomTypeIds(roomTypeIds);
        request.setGender(gender);
        request.setMinDeposit(minDeposit);
        request.setMaxDeposit(maxDeposit);
        request.setMinMounthRent(minMounthRent);
        request.setMaxMounthRent(maxMounthRent);
        return request;
    }

    private Member persistMember(String providerId) {
        return persistMember(providerId, MemberState.ACTIVE);
    }

    private Member persistMember(String providerId, MemberState memberState) {
        Member member = Member.builder()
                .providerType(LoginProviderType.KAKAO)
                .providerId(providerId)
                .role(MemberRole.USER)
                .isDelete(false)
                .build();
        entityManager.persist(member);
        entityManager.persist(State.builder()
                .member(member)
                .states(memberState)
                .build());
        return member;
    }

    private void persistBlock(Member blocker, Member blocked, boolean isDeleted) {
        entityManager.persist(Block.builder()
                .blocker(blocker)
                .blocked(blocked)
                .isDeleted(isDeleted)
                .build());
    }

    private BasicInformation persistBasicInformation(Member member, String name, Gender gender, String email) {
        return persistBasicInformation(member, name, gender, email, LocalDate.of(1998, 1, 1));
    }

    private BasicInformation persistBasicInformation(Member member, String name, Gender gender, String email, LocalDate birth) {
        BasicInformation basicInformation = BasicInformation.builder()
                .member(member)
                .name(name)
                .birth(birth)
                .gender(gender)
                .email(email)
                .build();
        entityManager.persist(basicInformation);
        return basicInformation;
    }

    private RoomType persistRoomType(String name) {
        RoomType roomType = newInstance(RoomType.class);
        ReflectionTestUtils.setField(roomType, "name", name);
        ReflectionTestUtils.setField(roomType, "isDeleted", false);
        entityManager.persist(roomType);
        return roomType;
    }

    private Region persistRegion(String name, Integer scope, Region parent) {
        Region region = newInstance(Region.class);
        ReflectionTestUtils.setField(region, "name", name);
        ReflectionTestUtils.setField(region, "scope", scope);
        ReflectionTestUtils.setField(region, "parent", parent);
        entityManager.persist(region);
        return region;
    }

    private RoommateBoard persistBoard(
            String title,
            Member member,
            RoomType roomType,
            Region region,
            LocalDateTime comeableDate
    ) {
        return persistBoard(title, member, roomType, region, comeableDate, false);
    }

    private RoommateBoard persistBoard(
            String title,
            Member member,
            RoomType roomType,
            Region region,
            LocalDateTime comeableDate,
            Boolean comeableDateNegotiable
    ) {
        RoommateBoard board = RoommateBoard.builder()
                .memberId(member.getId())
                .title(title)
                .contents("테스트 게시글 내용")
                .deposit(1_000)
                .monthlyRent(50)
                .managementCost(10)
                .roomTypeId(roomType.getId())
                .regionId(region.getId())
                .comeableDateNegotiable(comeableDateNegotiable)
                .comeableDate(comeableDate)
                .build();
        entityManager.persist(board);
        return board;
    }

    private File persistFile(String savedFileName) {
        File file = File.builder()
                .type(FileType.ROOMMATE_BOARD_IMAGE)
                .originalFileName(savedFileName)
                .savedFileName(savedFileName)
                .fileExt("jpg")
                .build();
        entityManager.persist(file);
        return file;
    }

    private RoomTypeFile persistRoomTypeFile(RoomType roomType, File file) {
        RoomTypeFile roomTypeFile = RoomTypeFile.builder()
                .roomType(roomType)
                .fileId(file.getId())
                .build();
        entityManager.persist(roomTypeFile);
        return roomTypeFile;
    }

    private RoomExtraOptionFile persistRoomExtraOptionFile(RoomExtraOption roomExtraOption, File file) {
        RoomExtraOptionFile roomExtraOptionFile = RoomExtraOptionFile.builder()
                .roomExtraOption(roomExtraOption)
                .fileId(file.getId())
                .build();
        entityManager.persist(roomExtraOptionFile);
        return roomExtraOptionFile;
    }

    private LifePatternFile persistLifePatternFile(LifePattern lifePattern, File file) {
        LifePatternFile lifePatternFile = LifePatternFile.builder()
                .lifePattern(lifePattern)
                .fileId(file.getId())
                .build();
        entityManager.persist(lifePatternFile);
        return lifePatternFile;
    }

    private BasicInformationFile persistBasicInformationFile(BasicInformation basicInformation, File file) {
        BasicInformationFile basicInformationFile = newInstance(BasicInformationFile.class);
        ReflectionTestUtils.setField(basicInformationFile, "basicInformation", basicInformation);
        ReflectionTestUtils.setField(basicInformationFile, "fileId", file.getId());
        entityManager.persist(basicInformationFile);
        return basicInformationFile;
    }

    private RoommateBoardFile persistBoardFile(RoommateBoard board, File file, boolean isThumbnail) {
        RoommateBoardFile roommateBoardFile = RoommateBoardFile.builder()
                .roommateBoard(board)
                .fileId(file.getId())
                .isThumbnail(isThumbnail)
                .build();
        entityManager.persist(roommateBoardFile);
        return roommateBoardFile;
    }

    private RoomExtraOption persistRoomExtraOption(String name) {
        RoomExtraOption option = newInstance(RoomExtraOption.class);
        ReflectionTestUtils.setField(option, "name", name);
        ReflectionTestUtils.setField(option, "isDeleted", false);
        entityManager.persist(option);
        return option;
    }

    private RoommateBoardOption persistRoommateBoardOption(RoommateBoard board, RoomExtraOption option) {
        RoommateBoardOption roommateBoardOption = newInstance(RoommateBoardOption.class);
        ReflectionTestUtils.setField(roommateBoardOption, "roommateBoard", board);
        ReflectionTestUtils.setField(roommateBoardOption, "roomExtraOptionId", option.getId());
        entityManager.persist(roommateBoardOption);
        return roommateBoardOption;
    }

    private LifePattern persistLifePattern(String name, LifePatternType type) {
        return persistLifePattern(name, type, 0);
    }

    private LifePattern persistLifePattern(String name, LifePatternType type, Integer sort) {
        LifePattern pattern = newInstance(LifePattern.class);
        ReflectionTestUtils.setField(pattern, "name", name);
        ReflectionTestUtils.setField(pattern, "dtype", type);
        ReflectionTestUtils.setField(pattern, "isDeleted", false);
        ReflectionTestUtils.setField(pattern, "sort", sort);
        ReflectionTestUtils.setField(pattern, "lifePatternDescription", "생활패턴 설명");
        ReflectionTestUtils.setField(pattern, "preferenceDescription", "선호조건 설명");
        entityManager.persist(pattern);
        return pattern;
    }

    private LifePatternInformation persistLifePatternInformation(LifePattern pattern, String value, String description) {
        LifePatternInformation information = newInstance(LifePatternInformation.class);
        ReflectionTestUtils.setField(information, "lifePattern", pattern);
        ReflectionTestUtils.setField(information, "dvalue", value);
        ReflectionTestUtils.setField(information, "description", description);
        entityManager.persist(information);
        return information;
    }

    private MemberLifePattern persistMemberLifePattern(Member member, LifePatternInformation information) {
        MemberLifePattern memberLifePattern = MemberLifePattern.builder()
                .memberId(member.getId())
                .lifePatternInformation(information)
                .build();
        entityManager.persist(memberLifePattern);
        return memberLifePattern;
    }

    private PreferenceCondition persistPreferenceCondition(Member member, LifePatternInformation information) {
        PreferenceCondition preferenceCondition = newInstance(PreferenceCondition.class);
        ReflectionTestUtils.setField(preferenceCondition, "memberId", member.getId());
        ReflectionTestUtils.setField(preferenceCondition, "lifePatternInformation", information);
        entityManager.persist(preferenceCondition);
        return preferenceCondition;
    }

    private PreferenceConditionWeight persistPreferenceConditionWeight(Member member, LifePattern pattern) {
        PreferenceConditionWeight preferenceConditionWeight = PreferenceConditionWeight.builder()
                .memberId(member.getId())
                .lifePattern(pattern)
                .build();
        entityManager.persist(preferenceConditionWeight);
        return preferenceConditionWeight;
    }

    private Authentication persistAuthentication(Member member, AuthenticationType type) {
        Authentication authentication = newInstance(Authentication.class);
        ReflectionTestUtils.setField(authentication, "memberId", member.getId());
        ReflectionTestUtils.setField(authentication, "type", type);
        ReflectionTestUtils.setField(authentication, "email", "auth@example.com");
        ReflectionTestUtils.setField(authentication, "code", "123456");
        ReflectionTestUtils.setField(authentication, "isAccepted", true);
        ReflectionTestUtils.setField(authentication, "isDeleted", false);
        entityManager.persist(authentication);
        return authentication;
    }

    private <T> T newInstance(Class<T> type) {
        try {
            Constructor<T> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                 NoSuchMethodException e) {
            throw new IllegalStateException("테스트 엔티티 생성에 실패했습니다.", e);
        }
    }
}
