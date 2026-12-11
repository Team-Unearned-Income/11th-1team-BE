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
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.dto.BoBoardListDto;
import org.example.knockin.board.dto.BoardListDto;
import org.example.knockin.board.entity.RoommateBoard;
import org.example.knockin.board.repository.RoommateBoardRepositoryCustom;
import org.example.knockin.board.repository.row.BoardListSourceRow;
import org.example.knockin.board.repository.row.BoardDetailSourceRow;
import org.example.knockin.board.repository.row.BoardEditSourceRow;
import org.example.knockin.board.repository.row.BackOfficeBoardListRow;
import org.example.knockin.board.repository.row.BackOfficeBoardDetailRow;
import org.example.knockin.board.repository.row.BoardSearchScope;
import org.example.knockin.global.util.QueryDslUtils;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.member.entity.QBasicInformation;
import org.example.knockin.member.entity.QBasicInformationFile;
import org.jspecify.annotations.Nullable;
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

    @Override
    public List<Long> findIdsByMemberIds(List<Long> memberIds) {
        if (memberIds.isEmpty()) return List.of();
        return jpaQueryFactory.select(roommateBoard.id)
                .from(roommateBoard)
                .where(roommateBoard.memberId.in(memberIds))
                .fetch();
    }

    @Override
    public void deleteForMembers(List<Long> memberIds) {
        if (memberIds.isEmpty()) return;
        jpaQueryFactory.delete(roommateBoardInterest)
                .where(roommateBoardInterest.memberId.in(memberIds)).execute();
        jpaQueryFactory.delete(roommateBoard).where(roommateBoard.memberId.in(memberIds)).execute();
    }

    @Override
    public Slice<BoardListSourceRow> search(BoardListDto.Request request, Pageable pageable, LocalDateTime endDate, @Nullable Long requesterId, BoardSearchScope scope) {
        QBasicInformation latestBasicInformation = new QBasicInformation("searchLatestBasicInformation");
        QBasicInformationFile latestBasicInformationFile = new QBasicInformationFile("searchLatestBasicInformationFile");
        String keyword = request.getKeyword();

        Predicate[] searchCondition = {
                keywordContains(keyword, scope),
                roommateBoard.regionId.in(scope.regionIds()),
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
                .where(roommateBoard.roomTypeId.in(scope.roomTypeIds()))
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
        List<BoardListSourceRow> content = rows.stream().map(row -> new BoardListSourceRow(
                row.get(roommateBoard.id),
                row.get(roommateBoard.title),
                row.get(roommateBoard.deposit),
                row.get(roommateBoard.monthlyRent),
                row.get(roommateBoard.managementCost),
                row.get(roommateBoard.comeableDate),
                row.get(roommateBoard.hits),
                row.get(roommateBoard.roomTypeId),
                row.get(roommateBoard.regionId),
                row.get(member.id),
                row.get(latestBasicInformation.name),
                row.get(basicInformationFile.fileId),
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
    public Optional<BoardDetailSourceRow> getBasicInfo(Long boardId) {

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

        return Optional.ofNullable(basicInfo).map(row -> new BoardDetailSourceRow(
                row.get(roommateBoard.id),
                row.get(roommateBoard.title),
                row.get(roommateBoard.deposit),
                row.get(roommateBoard.managementCost),
                row.get(roommateBoard.monthlyRent),
                row.get(roommateBoard.roomTypeId),
                row.get(roommateBoard.regionId),
                row.get(roommateBoard.comeableDateNegotiable),
                row.get(roommateBoard.comeableDate),
                row.get(roommateBoard.createdAt),
                row.get(roommateBoard.hits),
                row.get(roommateBoard.contents),
                row.get(member.id),
                row.get(basicInformation.name),
                row.get(basicInformationFile.fileId),
                row.get(basicInformation.birth),
                row.get(basicInformation.gender)));
    }

    @Override
    public Page<BoardListSourceRow> findMyBoardList(Pageable page, Long memberId, List<Long> roomTypeIds, List<Long> regionIds) {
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
                .where(roommateBoard.roomTypeId.in(roomTypeIds), roommateBoard.regionId.in(regionIds))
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
                .where(roommateBoard.memberId.eq(memberId), roommateBoard.isDeleted.isFalse())
                .orderBy(toBoardOrderSpecifiers(page.getSort()))
                .offset(page.getOffset())
                .limit(page.getPageSize())
                .fetch();
        List<BoardListSourceRow> content = rows.stream().map(row -> new BoardListSourceRow(
                row.get(roommateBoard.id),
                row.get(roommateBoard.title),
                row.get(roommateBoard.deposit),
                row.get(roommateBoard.monthlyRent),
                row.get(roommateBoard.managementCost),
                row.get(roommateBoard.comeableDate),
                row.get(roommateBoard.hits),
                row.get(roommateBoard.roomTypeId),
                row.get(roommateBoard.regionId),
                row.get(member.id),
                row.get(latestBasicInformation.name),
                row.get(basicInformationFile.fileId),
                row.get(latestBasicInformation.birth),
                row.get(latestBasicInformation.gender),
                row.get(roommateBoard.createdAt))).toList();

        Long total = jpaQueryFactory
                .select(roommateBoard.count())
                .from(roommateBoard)
                .where(roommateBoard.roomTypeId.in(roomTypeIds), roommateBoard.regionId.in(regionIds))
                .where(roommateBoard.memberId.eq(memberId))
                .fetchOne();

        return new PageImpl<>(content, page, total == null ? 0 : total);
    }

    public Optional<BoardEditSourceRow> getEditRow(Long boardId) {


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
                .fetchOne();
        return Optional.ofNullable(editRow).map(row -> new BoardEditSourceRow(
                row.get(roommateBoard.title),
                row.get(roommateBoard.deposit),
                row.get(roommateBoard.monthlyRent),
                row.get(roommateBoard.managementCost),
                row.get(roommateBoard.roomTypeId),
                row.get(roommateBoard.regionId),
                row.get(roommateBoard.comeableDateNegotiable),
                row.get(roommateBoard.comeableDate),
                row.get(roommateBoard.contents)));
    }

    @Override
    public List<BackOfficeBoardListRow> findBackOfficeBoardList(Pageable pageable, BoBoardListDto.Request request, List<Long> keywordRegionIds) {
        List<Tuple> rows = jpaQueryFactory.select(roommateBoard.id, roommateBoard.title, basicInformation.name,
                        roommateBoard.comeableDate, roommateBoard.isDeleted, roommateBoard.createdAt,
                        roommateBoard.comeableDateNegotiable, roommateBoard.regionId)
                .from(roommateBoard).join(member).on(roommateBoard.memberId.eq(member.id))
                .leftJoin(basicInformation).on(basicInformation.member.eq(member))
                .where(searchKeyword(request.getSearchKeyword(), keywordRegionIds), searchState(request.getIsDeleted())).fetch();
        return rows.stream().map(row -> new BackOfficeBoardListRow(
                row.get(roommateBoard.id),
                row.get(roommateBoard.title),
                row.get(basicInformation.name),
                row.get(roommateBoard.comeableDate),
                row.get(roommateBoard.isDeleted),
                row.get(roommateBoard.createdAt),
                row.get(roommateBoard.comeableDateNegotiable),
                row.get(roommateBoard.regionId))).toList();
    }

    @Override
    public Optional<BackOfficeBoardDetailRow> findBackOffcieBoard(Long id) {
        Tuple row = jpaQueryFactory.select(roommateBoardFile.fileId, roommateBoard.title, basicInformation.name,
                        member.id, roommateBoard.regionId, roommateBoard.deposit.longValue(), roommateBoard.monthlyRent.longValue(),
                        roommateBoard.comeableDateNegotiable, roommateBoard.comeableDate, roommateBoard.createdAt,
                        roommateBoard.hits, roommateBoard.isDeleted)
                .from(roommateBoard).join(member).on(roommateBoard.memberId.eq(member.id))
                .leftJoin(basicInformation).on(basicInformation.member.eq(member))
                .leftJoin(roommateBoardFile).on(roommateBoardFile.roommateBoard.eq(roommateBoard)
                        .and(roommateBoardFile.isThumbnail.isTrue()))
                .where(roommateBoard.id.eq(id)).fetchOne();
        return Optional.ofNullable(row).map(result -> new BackOfficeBoardDetailRow(
                result.get(roommateBoardFile.fileId),
                result.get(roommateBoard.title),
                result.get(basicInformation.name),
                result.get(member.id),
                result.get(roommateBoard.regionId),
                result.get(roommateBoard.deposit.longValue()),
                result.get(roommateBoard.monthlyRent.longValue()),
                result.get(roommateBoard.comeableDateNegotiable),
                result.get(roommateBoard.comeableDate),
                result.get(roommateBoard.createdAt),
                result.get(roommateBoard.hits),
                result.get(roommateBoard.isDeleted)));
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

    private BooleanExpression keywordContains(String keyword, BoardSearchScope scope) {
        if (!StringUtils.hasText(keyword)) return null;
        return roommateBoard.title.containsIgnoreCase(keyword.trim())
                .or(roommateBoard.roomTypeId.in(scope.keywordRoomTypeIds()))
                .or(roommateBoard.regionId.in(scope.keywordRegionIds()));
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

    private BooleanExpression searchKeyword(String keyword, List<Long> keywordRegionIds) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }

        return searchTitle(keyword)
                .or(searchWriter(keyword))
                .or(roommateBoard.regionId.in(keywordRegionIds));
    }

    private BooleanExpression searchTitle(String title) {
        return title != null ? roommateBoard.title.contains(title) : null;
    }

    private BooleanExpression searchWriter(String writer) {
        return writer != null ? basicInformation.name.contains(writer) : null;
    }

    private BooleanExpression searchState(Boolean isDeleted) {
        return isDeleted != null ? roommateBoard.isDeleted.eq(isDeleted) : null;
    }

}
