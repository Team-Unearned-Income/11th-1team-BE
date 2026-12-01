package org.example.knockin.board.repository.impl;

import static org.example.knockin.board.entity.QRoommateBoard.roommateBoard;
import static org.example.knockin.board.entity.QRoommateBoardFile.roommateBoardFile;
import static org.example.knockin.board.entity.QRoommateBoardInterest.roommateBoardInterest;
import static org.example.knockin.member.entity.QBasicInformation.basicInformation;
import static org.example.knockin.member.entity.QBasicInformationFile.basicInformationFile;
import static org.example.knockin.member.entity.QBlock.block;
import static org.example.knockin.member.entity.QMember.member;
import static org.example.knockin.member.entity.QState.state;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.*;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.dto.BoBoardDetailDto;
import org.example.knockin.board.dto.BoBoardListDto;
import org.example.knockin.board.dto.BoardListDto;
import org.example.knockin.board.entity.RoommateBoard;
import org.example.knockin.board.repository.RoommateBoardRepositoryCustom;
import org.example.knockin.board.repository.row.BasicInfoRow;
import org.example.knockin.board.repository.row.BoardBaseRow;
import org.example.knockin.board.repository.row.EditFormRow;
import org.example.knockin.board.repository.row.MyRoommateBoardRow;
import org.example.knockin.declaration.event.BoardReportsDeleteEvent;
import org.example.knockin.global.util.QueryDslUtils;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.member.entity.QBasicInformation;
import org.example.knockin.member.entity.QBasicInformationFile;
import org.example.knockin.room.event.RoomTypeCatalogQueryEvent;
import org.example.knockin.meta.event.FileDetailsQueryEvent;
import org.example.knockin.meta.event.RegionHierarchyQueryEvent;
import org.example.knockin.meta.event.RegionIdsQueryEvent;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
@RequiredArgsConstructor
public class RoommateBoardRepositoryImpl implements RoommateBoardRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void deleteForMembers(List<Long> memberIds) {
        if (memberIds.isEmpty()) return;
        List<Long> boardIds = jpaQueryFactory.select(roommateBoard.id).from(roommateBoard)
                .where(roommateBoard.memberId.in(memberIds)).fetch();
        new BoardReportsDeleteEvent(boardIds).publish(eventPublisher);
        jpaQueryFactory.delete(roommateBoardInterest)
                .where(roommateBoardInterest.memberId.in(memberIds)).execute();
        jpaQueryFactory.delete(roommateBoard).where(roommateBoard.memberId.in(memberIds)).execute();
    }

    @Override
    public Slice<BoardBaseRow> search(BoardListDto.Request request, Pageable pageable, LocalDateTime endDate, @Nullable Long requesterId) {
        Map<Long, RoomTypeCatalogQueryEvent.Info> roomTypes = new RoomTypeCatalogQueryEvent().publish(eventPublisher);
        QBasicInformation latestBasicInformation = new QBasicInformation("searchLatestBasicInformation");
        QBasicInformationFile latestBasicInformationFile = new QBasicInformationFile("searchLatestBasicInformationFile");
        String keyword = request.getKeyword();

        Predicate[] searchCondition = {
                keywordContains(keyword, roomTypes),
                roommateBoard.regionId.in(new RegionIdsQueryEvent(request.getRegionIds(), null, true).publish(eventPublisher)),
                roomTypeIn(request.getRoomTypeIds()),
                genderEq(request.getGender()),
                depositBetween(request.getMinDeposit(), request.getMaxDeposit()),
                monthlyRentBetween(request.getMinMounthRent(), request.getMaxMounthRent()),
                isNotDeleted(),
                writerIsActive(),
                comeableDateNotExpired(endDate),
                likedOnly(request.getLikedOnly(), requesterId),
                notBlockedBetween(requesterId)
        };

        List<Tuple> rows = jpaQueryFactory
                .select(roommateBoard.id,
                        roommateBoard.title,
                        roommateBoard.deposit,
                        roommateBoard.monthlyRent,
                        roommateBoard.managementCost,
                        roommateBoard.comeableDate,
                        roommateBoard.hits,
                        roommateBoard.roomTypeId,
                        roommateBoard.regionId,
                        member.id,
                        latestBasicInformation.name,
                        basicInformationFile.fileId,
                        latestBasicInformation.birth,
                        latestBasicInformation.gender,
                        roommateBoard.createdAt)
                .from(roommateBoard)
                .where(roommateBoard.roomTypeId.in(roomTypes.keySet()))
                .join(member).on(roommateBoard.memberId.eq(member.id))
                .leftJoin(latestBasicInformation).on(latestBasicInformation.member.eq(member).and(latestBasicInformationIdEq(latestBasicInformation)))
                //.leftJoin(member.basicInformations, latestBasicInformation).on(latestBasicInformationIdEq(latestBasicInformation))
                .leftJoin(basicInformationFile)
                .on(basicInformationFile.id.eq(
                        JPAExpressions
                                .select(latestBasicInformationFile.id.max())
                                .from(latestBasicInformationFile)
                                .where(latestBasicInformationFile.basicInformation.id.eq(latestBasicInformation.id))
                ))
                .where(searchCondition)
                .orderBy(toBoardOrderSpecifiers(pageable.getSort()))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize() + 1)
                .fetch();
        Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(rows);
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(rows, basicInformationFile.fileId);
        List<BoardBaseRow> content = rows.stream().map(row -> new BoardBaseRow(
                        row.get(roommateBoard.id),
                        row.get(roommateBoard.title),
                        row.get(roommateBoard.deposit),
                        row.get(roommateBoard.monthlyRent),
                        row.get(roommateBoard.managementCost),
                        row.get(roommateBoard.comeableDate),
                        row.get(roommateBoard.hits),
                        roomTypes.get(row.get(roommateBoard.roomTypeId)).name(),
                        regionInfo(regions, row).name(),
                        regionInfo(regions, row).parentName(),
                        regionInfo(regions, row).grandParentName(),
                        row.get(member.id),
                        row.get(latestBasicInformation.name),
                        fileName(files, row.get(basicInformationFile.fileId), true),
                        row.get(latestBasicInformation.birth),
                        row.get(latestBasicInformation.gender),
                        row.get(roommateBoard.createdAt))).collect(Collectors.toCollection(ArrayList::new));

        boolean hasNext = content.size() > pageable.getPageSize();

        if (hasNext) {
            content.remove(pageable.getPageSize());
        }

        return new SliceImpl<>(content, pageable, hasNext);
    }

    private BooleanExpression likedOnly(Boolean likedOnly, Long requesterId) {
        if (!Boolean.TRUE.equals(likedOnly)) {
            return null;
        }

        return JPAExpressions
                .selectOne()
                .from(roommateBoardInterest)
                .where(
                        roommateBoardInterest.roommateBoard.id.eq(roommateBoard.id),
                        roommateBoardInterest.memberId.eq(requesterId),
                        roommateBoardInterest.isDeleted.isFalse()
                )
                .exists();
    }

    private BooleanExpression notBlockedBetween(@Nullable Long requesterId) {
        if (requesterId == null) return null;

        BooleanExpression requesterBlock = JPAExpressions
                .selectOne()
                .from(block)
                .where(
                        block.isDeleted.isFalse(),
                        block.blocker.id.eq(requesterId),
                        block.blocked.id.eq(roommateBoard.memberId)
                )
                .notExists();

        BooleanExpression requesterBlocked = JPAExpressions
                .selectOne()
                .from(block)
                .where(
                        block.isDeleted.isFalse(),
                        block.blocked.id.eq(requesterId),
                        block.blocker.id.eq(roommateBoard.memberId)
                )
                .notExists();

        return requesterBlocked.and(requesterBlock);
    }

    private OrderSpecifier<?>[] toBoardOrderSpecifiers(Sort sort) {
        List<OrderSpecifier<?>> orders = new ArrayList<>();

        for (Sort.Order order : sort) {
            Order direction = order.getDirection().isAscending() ? Order.ASC : Order.DESC;

            switch (order.getProperty()) {
                case "createdAt" -> orders.add(new OrderSpecifier<>(direction, roommateBoard.createdAt));
                case "hits" -> orders.add(new OrderSpecifier<>(direction, roommateBoard.hits));
                default -> throw new IllegalArgumentException("지원하지 않는 정렬 조건입니다.");
            }
        }

        if (orders.isEmpty()) orders.add(roommateBoard.createdAt.desc());
        orders.add(roommateBoard.id.desc());
        return orders.toArray(new OrderSpecifier[0]);
    }

    private BooleanExpression latestBasicInformationIdEq(QBasicInformation latestBasicInformation) {
        QBasicInformation maxBasicInformation = new QBasicInformation("searchMaxBasicInformation");
        return latestBasicInformation.id.eq(
                JPAExpressions
                        .select(maxBasicInformation.id.max())
                        .from(maxBasicInformation)
                        .where(maxBasicInformation.member.id.eq(member.id))
        );
    }

    @Override
    public Optional<BasicInfoRow> getBasicInfo(Long boardId) {
        Map<Long, RoomTypeCatalogQueryEvent.Info> roomTypes = new RoomTypeCatalogQueryEvent().publish(eventPublisher);

        Tuple basicInfo = jpaQueryFactory
                .select(roommateBoard.id,
                        roommateBoard.title,
                        roommateBoard.deposit,
                        roommateBoard.managementCost,
                        roommateBoard.monthlyRent,
                        roommateBoard.roomTypeId,
                        roommateBoard.regionId,
                        roommateBoard.comeableDateNegotiable,
                        roommateBoard.comeableDate,
                        roommateBoard.createdAt,
                        roommateBoard.hits,
                        roommateBoard.contents,
                        member.id,
                        basicInformation.name,
                        basicInformationFile.fileId,
                        basicInformation.birth,
                        basicInformation.gender)
                .from(roommateBoard)
                .where(
                        roommateBoard.id.eq(boardId),
                        roommateBoard.isDeleted.isFalse()
                )
                .where(roommateBoard.roomTypeId.in(roomTypes.keySet()))
                .join(member).on(roommateBoard.memberId.eq(member.id))
                .leftJoin(basicInformation)
                .on(basicInformation.id.eq(
                        JPAExpressions
                                .select(basicInformation.id.max())
                                .from(basicInformation)
                                .where(basicInformation.member.id.eq(member.id))
                ))
                .leftJoin(basicInformationFile)
                .on(basicInformationFile.id.eq(
                        JPAExpressions
                                .select(basicInformationFile.id.max())
                                .from(basicInformationFile)
                                .where(basicInformationFile.basicInformation.id.eq(basicInformation.id))
                ))
                .fetchOne();

        if (basicInfo == null) return Optional.empty();
        Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(List.of(basicInfo));
        if (!regions.containsKey(basicInfo.get(roommateBoard.regionId))) return Optional.empty();
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(List.of(basicInfo), basicInformationFile.fileId);
        return Optional.of(basicInfo).map(row -> new BasicInfoRow(
                        row.get(roommateBoard.id),
                        row.get(roommateBoard.title),
                        row.get(roommateBoard.deposit),
                        row.get(roommateBoard.managementCost),
                        row.get(roommateBoard.monthlyRent),
                        roomTypes.get(row.get(roommateBoard.roomTypeId)).name(),
                        regionInfo(regions, row).name(),
                        regionInfo(regions, row).parentName(),
                        regionInfo(regions, row).grandParentName(),
                        row.get(roommateBoard.comeableDateNegotiable),
                        row.get(roommateBoard.comeableDate),
                        row.get(roommateBoard.createdAt),
                        row.get(roommateBoard.hits),
                        row.get(roommateBoard.contents),
                        row.get(member.id),
                        row.get(basicInformation.name),
                        fileName(files, row.get(basicInformationFile.fileId), true),
                        row.get(basicInformation.birth),
                        row.get(basicInformation.gender)));
    }

    @Override
    public Page<MyRoommateBoardRow> findMyBoardList(Pageable page, Member memberEntity) {
        Map<Long, RoomTypeCatalogQueryEvent.Info> roomTypes = new RoomTypeCatalogQueryEvent().publish(eventPublisher);
        List<Long> regionIds = new RegionIdsQueryEvent(List.of(), null, true).publish(eventPublisher);
        QBasicInformation latestBasicInformation = new QBasicInformation("searchLatestBasicInformation");
        QBasicInformationFile latestBasicInformationFile = new QBasicInformationFile("searchLatestBasicInformationFile");

        List<Tuple> rows = jpaQueryFactory
                .select(roommateBoard.id,
                        roommateBoard.title,
                        roommateBoard.deposit,
                        roommateBoard.monthlyRent,
                        roommateBoard.managementCost,
                        roommateBoard.comeableDate,
                        roommateBoard.hits,
                        roommateBoard.roomTypeId,
                        roommateBoard.regionId,
                        member.id,
                        latestBasicInformation.name,
                        basicInformationFile.fileId,
                        latestBasicInformation.birth,
                        latestBasicInformation.gender,
                        roommateBoard.createdAt)
                .from(roommateBoard)
                .where(roommateBoard.roomTypeId.in(roomTypes.keySet()), roommateBoard.regionId.in(regionIds))
                .join(member).on(roommateBoard.memberId.eq(member.id))
                .leftJoin(latestBasicInformation).on(latestBasicInformation.member.eq(member).and(latestBasicInformationIdEq(latestBasicInformation)))
                //.leftJoin(member.basicInformations, latestBasicInformation).on(latestBasicInformationIdEq(latestBasicInformation))
                .leftJoin(basicInformationFile)
                .on(basicInformationFile.id.eq(
                        JPAExpressions
                                .select(latestBasicInformationFile.id.max())
                                .from(latestBasicInformationFile)
                                .where(latestBasicInformationFile.basicInformation.id.eq(latestBasicInformation.id))
                ))
                .where(member.eq(memberEntity), roommateBoard.isDeleted.isFalse())
                .orderBy(toBoardOrderSpecifiers(page.getSort()))
                .offset(page.getOffset())
                .limit(page.getPageSize())
                .fetch();
        Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(rows);
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(rows, basicInformationFile.fileId);
        List<MyRoommateBoardRow> content = rows.stream().map(row -> new MyRoommateBoardRow(
                        row.get(roommateBoard.id),
                        row.get(roommateBoard.title),
                        row.get(roommateBoard.deposit),
                        row.get(roommateBoard.monthlyRent),
                        row.get(roommateBoard.managementCost),
                        row.get(roommateBoard.comeableDate),
                        row.get(roommateBoard.hits),
                        roomTypes.get(row.get(roommateBoard.roomTypeId)).name(),
                        regionInfo(regions, row).name(),
                        regionInfo(regions, row).parentName(),
                        regionInfo(regions, row).grandParentName(),
                        row.get(member.id),
                        row.get(latestBasicInformation.name),
                        fileName(files, row.get(basicInformationFile.fileId), true),
                        row.get(latestBasicInformation.birth),
                        row.get(latestBasicInformation.gender),
                        row.get(roommateBoard.createdAt))).collect(Collectors.toCollection(ArrayList::new));

        Long total = jpaQueryFactory
                .select(roommateBoard.count())
                .from(roommateBoard)
                .where(roommateBoard.roomTypeId.in(roomTypes.keySet()), roommateBoard.regionId.in(regionIds))
                .where(roommateBoard.memberId.eq(memberEntity.getId()))
                .fetchOne();

        return new PageImpl<>(content, page, total == null ? 0 : total);
    }

    public Optional<EditFormRow> getEditRow(Long boardId) {
        Map<Long, RoomTypeCatalogQueryEvent.Info> roomTypes = new RoomTypeCatalogQueryEvent().publish(eventPublisher);


        Tuple editRow = jpaQueryFactory
                .select(roommateBoard.title,
                        roommateBoard.deposit,
                        roommateBoard.monthlyRent,
                        roommateBoard.managementCost,
                        roommateBoard.roomTypeId,
                        roommateBoard.regionId,
                        roommateBoard.comeableDateNegotiable,
                        roommateBoard.comeableDate,
                        roommateBoard.contents)
                .from(roommateBoard)
                .where(
                        roommateBoard.id.eq(boardId),
                        roommateBoard.isDeleted.isFalse()
                )
                .where(roommateBoard.roomTypeId.in(roomTypes.keySet()))
                .fetchOne();
        if (editRow == null) return Optional.empty();
        Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(List.of(editRow));
        if (!regions.containsKey(editRow.get(roommateBoard.regionId))) return Optional.empty();
        return Optional.of(editRow).map(row -> new EditFormRow(
                        row.get(roommateBoard.title),
                        row.get(roommateBoard.deposit),
                        row.get(roommateBoard.monthlyRent),
                        row.get(roommateBoard.managementCost),
                        row.get(roommateBoard.roomTypeId),
                        roomTypes.get(row.get(roommateBoard.roomTypeId)).name(),
                        roomTypes.get(row.get(roommateBoard.roomTypeId)).imageUrl(),
                        row.get(roommateBoard.regionId),
                        regionInfo(regions, row).name(),
                        regionInfo(regions, row).parentName(),
                        regionInfo(regions, row).grandParentName(),
                        row.get(roommateBoard.comeableDateNegotiable),
                        row.get(roommateBoard.comeableDate),
                        row.get(roommateBoard.contents)));
    }

    @Override
    public List<BoBoardListDto.Response.BoardInfo> findBackOfficeBoardList(Pageable pageable, BoBoardListDto.Request request) {
        List<Tuple> rows = jpaQueryFactory.select(roommateBoard.id, roommateBoard.title, basicInformation.name,
                        roommateBoard.comeableDate, roommateBoard.isDeleted, roommateBoard.createdAt,
                        roommateBoard.comeableDateNegotiable, roommateBoard.regionId)
                .from(roommateBoard).join(member).on(roommateBoard.memberId.eq(member.id))
                .leftJoin(basicInformation).on(basicInformation.member.eq(member))
                .where(searchKeyword(request.getSearchKeyword()), searchState(request.getIsDeleted())).fetch();
        Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(rows);
        return rows.stream().map(row -> BoBoardListDto.Response.BoardInfo.builder()
                .id(row.get(roommateBoard.id)).title(row.get(roommateBoard.title))
                .writer(row.get(basicInformation.name)).region(backOfficeRegion(regionInfo(regions, row)))
                .comeableDate(row.get(roommateBoard.comeableDate)).isDeleted(Boolean.TRUE.equals(row.get(roommateBoard.isDeleted)))
                .createdAt(row.get(roommateBoard.createdAt))
                .comeableDateNegotiable(Boolean.TRUE.equals(row.get(roommateBoard.comeableDateNegotiable))).build()).toList();
    }

    @Override
    public BoBoardDetailDto.Response findBackOffcieBoard(Long id) {
        Tuple row = jpaQueryFactory.select(roommateBoardFile.fileId, roommateBoard.title, basicInformation.name,
                        member.id, roommateBoard.regionId, roommateBoard.deposit.longValue(), roommateBoard.monthlyRent.longValue(),
                        roommateBoard.comeableDateNegotiable, roommateBoard.comeableDate, roommateBoard.createdAt,
                        roommateBoard.hits, roommateBoard.isDeleted)
                .from(roommateBoard).join(member).on(roommateBoard.memberId.eq(member.id))
                .leftJoin(basicInformation).on(basicInformation.member.eq(member))
                .leftJoin(roommateBoardFile).on(roommateBoardFile.roommateBoard.eq(roommateBoard)
                        .and(roommateBoardFile.isThumbnail.isTrue()))
                .where(roommateBoard.id.eq(id)).fetchOne();
        if (row == null) return null;
        Map<Long, RegionHierarchyQueryEvent.Info> regions = findRegions(List.of(row));
        Map<Long, FileDetailsQueryEvent.Info> files = findFiles(List.of(row), roommateBoardFile.fileId);
        return BoBoardDetailDto.Response.builder()
                .thumbnailImage(fileName(files, row.get(roommateBoardFile.fileId), false))
                .title(row.get(roommateBoard.title)).writer(row.get(basicInformation.name)).writerId(row.get(member.id))
                .region(backOfficeRegion(regionInfo(regions, row)))
                .deposit(row.get(roommateBoard.deposit.longValue())).monthlyRent(row.get(roommateBoard.monthlyRent.longValue()))
                .comeableDateNegotiable(Boolean.TRUE.equals(row.get(roommateBoard.comeableDateNegotiable)))
                .comeableDate(row.get(roommateBoard.comeableDate)).createdAt(row.get(roommateBoard.createdAt))
                .hits(row.get(roommateBoard.hits)).isDeleted(Boolean.TRUE.equals(row.get(roommateBoard.isDeleted))).build();
    }

    @Override
    public int increaseHitsById(Long boardId) {
        return Math.toIntExact(jpaQueryFactory.update(roommateBoard)
                .set(roommateBoard.hits, roommateBoard.hits.add(1))
                .where(roommateBoard.id.eq(boardId), roommateBoard.isDeleted.isFalse())
                .execute());
    }

    @Override
    public Optional<RoommateBoard> findByIdForUpdate(Long boardId) {
        return Optional.ofNullable(jpaQueryFactory.selectFrom(roommateBoard)
                .where(roommateBoard.id.eq(boardId), roommateBoard.isDeleted.isFalse())
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .fetchOne());
    }

    private BooleanExpression keywordContains(String keyword, Map<Long, RoomTypeCatalogQueryEvent.Info> roomTypes) {
        if (!StringUtils.hasText(keyword)) return null;
        String normalizedKeyword = keyword.trim();
        List<Long> regionIds = new RegionIdsQueryEvent(List.of(), normalizedKeyword, true).publish(eventPublisher);
        return roommateBoard.title.containsIgnoreCase(normalizedKeyword)
                .or(roommateBoard.roomTypeId.in(roomTypes.values().stream()
                        .filter(type -> type.name().toLowerCase(Locale.ROOT).contains(normalizedKeyword.toLowerCase(Locale.ROOT)))
                        .map(RoomTypeCatalogQueryEvent.Info::id).toList()))
                .or(roommateBoard.regionId.in(regionIds));
    }

    private BooleanExpression roomTypeIn(List<Long> roomTypeIds) {
        if (roomTypeIds == null || roomTypeIds.isEmpty()) return null;
        return roommateBoard.roomTypeId.in(roomTypeIds);
    }

    private BooleanExpression genderEq(Gender gender) {
        if (gender == null) return null;
        QBasicInformation latestBasicInformation = new QBasicInformation("genderLatestBasicInformation");
        QBasicInformation maxBasicInformation = new QBasicInformation("genderMaxBasicInformation");
        return JPAExpressions
                .selectOne()
                .from(latestBasicInformation)
                .where(
                        latestBasicInformation.member.id.eq(roommateBoard.memberId),
                        latestBasicInformation.gender.eq(gender),
                        latestBasicInformation.id.eq(
                                JPAExpressions
                                        .select(maxBasicInformation.id.max())
                                        .from(maxBasicInformation)
                                        .where(maxBasicInformation.member.id.eq(roommateBoard.memberId))
                        )
                )
                .exists();
    }

    private BooleanExpression depositBetween(Integer minDeposit, Integer maxDeposit) {
        return QueryDslUtils.numberBetween(roommateBoard.deposit, minDeposit, maxDeposit);
    }

    private BooleanExpression monthlyRentBetween(Integer minMounthRent, Integer maxMounthRent) {
        return QueryDslUtils.numberBetween(roommateBoard.monthlyRent, minMounthRent, maxMounthRent);
    }

    private BooleanExpression isNotDeleted() {
        return roommateBoard.isDeleted.isFalse();
    }

    private BooleanExpression writerIsActive() {
        return JPAExpressions
                .selectOne()
                .from(state)
                .where(
                        state.member.id.eq(roommateBoard.memberId),
                        state.states.eq(MemberState.ACTIVE)
                )
                .exists();
    }

    private BooleanExpression comeableDateNotExpired(LocalDateTime endDate) {
        if (endDate == null) return null;
        return roommateBoard.comeableDateNegotiable.isTrue()
                .or(roommateBoard.comeableDate.goe(endDate));
    }

    private BooleanExpression searchKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }

        return searchTitle(keyword)
                .or(searchWriter(keyword))
                .or(searchRegion(keyword));
    }

    private BooleanExpression searchTitle(String title) {
        return title != null ? roommateBoard.title.contains(title) : null;
    }

    private BooleanExpression searchWriter(String writer) {
        return writer != null ? basicInformation.name.contains(writer) : null;
    }

    private BooleanExpression searchRegion(String regionName) {
        if (!StringUtils.hasText(regionName)) return null;
        return roommateBoard.regionId.in(new RegionIdsQueryEvent(List.of(), regionName, false).publish(eventPublisher));
    }

    private BooleanExpression searchState(Boolean isDeleted) {
        return isDeleted != null ? roommateBoard.isDeleted.eq(isDeleted) : null;
    }

    private Map<Long, RegionHierarchyQueryEvent.Info> findRegions(List<Tuple> rows) {
        List<Long> ids = rows.stream().map(row -> row.get(roommateBoard.regionId))
                .filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? Map.of() : new RegionHierarchyQueryEvent(ids).publish(eventPublisher);
    }

    private RegionHierarchyQueryEvent.Info regionInfo(Map<Long, RegionHierarchyQueryEvent.Info> regions, Tuple row) {
        Long id = row.get(roommateBoard.regionId);
        RegionHierarchyQueryEvent.Info info = id == null ? null : regions.get(id);
        return info == null ? new RegionHierarchyQueryEvent.Info(id, null, null, null) : info;
    }

    private Map<Long, FileDetailsQueryEvent.Info> findFiles(List<Tuple> rows, Expression<Long> fileId) {
        List<Long> ids = rows.stream().map(row -> row.get(fileId)).filter(Objects::nonNull).distinct().toList();
        return ids.isEmpty() ? Map.of() : new FileDetailsQueryEvent(ids).publish(eventPublisher);
    }

    private String fileName(Map<Long, FileDetailsQueryEvent.Info> files, Long id, boolean activeOnly) {
        FileDetailsQueryEvent.Info info = id == null ? null : files.get(id);
        return info == null || (activeOnly && !Boolean.FALSE.equals(info.deleted())) ? null : info.savedFileName();
    }

    private String backOfficeRegion(RegionHierarchyQueryEvent.Info region) {
        return Objects.toString(region.grandParentName(), "") + " " + Objects.toString(region.parentName(), "")
                + " " + Objects.toString(region.name(), "");
    }

}
