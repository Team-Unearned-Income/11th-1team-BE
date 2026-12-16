package org.example.knockin.readmodel.repository;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.example.knockin.life.dto.MyPreferencesAllDto;
import org.example.knockin.life.dto.MyProfileAllDto;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberPrivacyType;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.room.entity.RoomOfferProfile;
import org.example.knockin.room.entity.RoomProfile;
import org.example.knockin.room.entity.RoomSeekerProfile;
import org.example.knockin.meta.dto.AuthResponse;
import org.example.knockin.member.repository.row.MatchingBasicInfoRow;
import org.example.knockin.member.repository.row.SeekerRegionRow;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;
import org.example.knockin.member.entity.QBasicInformation;
import org.example.knockin.member.entity.QBasicInformationFile;
import org.example.knockin.meta.entity.QRegion;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;


import static org.example.knockin.member.entity.QBlock.block;
import static org.example.knockin.member.entity.QMember.member;
import static org.example.knockin.member.entity.QMemberInterest.memberInterest;
import static org.example.knockin.life.entity.QPreferenceCondition.preferenceCondition;
import static org.example.knockin.life.entity.QMemberLifePattern.memberLifePattern;
import static org.example.knockin.life.entity.QPreferenceConditionWeight.preferenceConditionWeight;
import static org.example.knockin.member.entity.QBasicInformation.basicInformation;
import static org.example.knockin.life.entity.QLifePatternInformation.lifePatternInformation;
import static org.example.knockin.life.entity.QLifePattern.lifePattern;
import static org.example.knockin.member.entity.QBasicInformationFile.basicInformationFile;
import static org.example.knockin.meta.entity.QFile.file;
import static org.example.knockin.room.entity.QRoomProfile.roomProfile;
import static org.example.knockin.room.entity.QOfferRoomType.offerRoomType;
import static org.example.knockin.room.entity.QSeekerRoomType.seekerRoomType;
import static org.example.knockin.room.entity.QRoomType.roomType;
import static org.example.knockin.meta.entity.QRegion.region;
import static org.example.knockin.room.entity.QRoomSeekerProfileRegion.roomSeekerProfileRegion;
import static org.example.knockin.member.entity.QState.state;
import static org.example.knockin.member.entity.QMemberPrivacy.memberPrivacy;
import static org.example.knockin.mate.entity.QRoommateMatchingRequired.roommateMatchingRequired;
import static org.example.knockin.mate.entity.QMyRoommate.myRoommate;

@Repository
@RequiredArgsConstructor
public class MemberCompositeQueryRepository {
    private final JPAQueryFactory jpaQueryFactory;

    public Optional<AuthResponse> findMemberInfo(Long memberId) {
        AuthResponse response = jpaQueryFactory
                .select(Projections.fields(AuthResponse.class,
                        basicInformation.name.as("name"),
                        JPAExpressions.selectOne()
                                .from(memberLifePattern)
                                .where(memberLifePattern.memberId.eq(member.id))
                                .exists()
                                .and(JPAExpressions.selectOne()
                                        .from(basicInformation)
                                        .where(basicInformation.member.eq(member))
                                        .exists())
                                .and(JPAExpressions.selectOne()
                                        .from(roomProfile)
                                        .where(roomProfile.memberId.eq(member.id))
                                        .exists())
                                .as("basicInfo"),
                        JPAExpressions.selectOne()
                                .from(preferenceCondition)
                                .where(preferenceCondition.memberId.eq(member.id))
                                .exists()
                                .and(JPAExpressions.selectOne()
                                                .from(preferenceConditionWeight)
                                                .where(preferenceConditionWeight.memberId.eq(member.id))
                                                .exists())
                                .as("preferenceInfo"),
                        Projections.fields(AuthResponse.DeleteInfo.class,
                                new CaseBuilder().when(member.isDelete.isTrue().or(state.states.eq(MemberState.INACTIVE)))
                                        .then(true).otherwise(false).as("isDelete"),
                                new CaseBuilder().when(member.isDelete.isTrue())
                                        .then("탈퇴한 회원입니다.").otherwise(state.rejectReason).as("reason")).as("deleteInfo"),
                        JPAExpressions.selectOne()
                                .from(myRoommate)
                                .join(myRoommate.roommateMatchingRequired, roommateMatchingRequired)
                                .where(roommateMatchingRequired.requesteeId.eq(memberId).or(roommateMatchingRequired.requesterId.eq(memberId)).and(myRoommate.isDeleted.isFalse()))
                                .exists().as("roommateInfo")
                ))
                .from(member)
                .leftJoin(basicInformation).on(basicInformation.member.eq(member))
                .leftJoin(state).on(state.member.eq(member))
                .where(member.id.eq(memberId))
                .fetchOne();

        return Optional.ofNullable(response);
    }

    public MyProfileAllDto.Response.UserInfo findByProfile(Member memberEntity) {
        return jpaQueryFactory.select(Projections.fields(MyProfileAllDto.Response.UserInfo.class,
                        basicInformation.gender,
                        basicInformation.name,
                        basicInformation.email,
                        basicInformation.birth,
                        file.savedFileName.as("profile"),
                        memberPrivacy.type.as("memberPrivacyType")
                        ))
                .from(member)
                .leftJoin(basicInformation).on(basicInformation.member.eq(member))
                .leftJoin(basicInformationFile).on(basicInformationFile.basicInformation.eq(basicInformation))
                .leftJoin(file).on(basicInformationFile.fileId.eq(file.id))
                .leftJoin(memberPrivacy).on(memberPrivacy.member.eq(member))
                .where(member.eq(memberEntity)).fetchOne();
    }

    public List<MyProfileAllDto.Response.Lifestyle> findByLifePattern(Member memberEntity) {
        return jpaQueryFactory.select(Projections.fields(MyProfileAllDto.Response.Lifestyle.class,
                        memberLifePattern.id.as("id"),
                        lifePattern.id.as("lifestyleId"),
                        lifePattern.name.as("name"),
                        lifePatternInformation.dvalue.as("value"),
                        lifePatternInformation.description.as("description"),
                        lifePattern.dtype.as("type")
                ))
                .from(memberLifePattern)
                .leftJoin(memberLifePattern.lifePatternInformation, lifePatternInformation)
                .leftJoin(lifePatternInformation.lifePattern, lifePattern)
                .where(memberLifePattern.memberId.eq(memberEntity.getId())).fetch();
    }

    public Optional<RoomProfile> findByRoomProfile(Member memberEntity) {
        return Optional.ofNullable(jpaQueryFactory
                .selectFrom(roomProfile)
                .where(roomProfile.memberId.eq(memberEntity.getId()))
                .orderBy(roomProfile.createdAt.desc())
                .fetchFirst());
    }

    public List<MyProfileAllDto.Response.RoomProfile> findRoomTypes(RoomProfile profile) {
        if (profile instanceof RoomOfferProfile offer) {
            return jpaQueryFactory
                    .select(Projections.fields(MyProfileAllDto.Response.RoomProfile.class,
                            roomType.id.as("roomProfileId"),
                            roomType.name.as("roomProfileName")
                    ))
                    .from(offerRoomType)
                    .join(offerRoomType.roomType, roomType)
                    .where(offerRoomType.roomOfferProfile.eq(offer))
                    .fetch();

        } else if (profile instanceof RoomSeekerProfile seeker) {
            return jpaQueryFactory
                    .select(Projections.fields(MyProfileAllDto.Response.RoomProfile.class,
                            roomType.id.as("roomProfileId"),
                            roomType.name.as("roomProfileName")
                    ))
                    .from(seekerRoomType)
                    .join(seekerRoomType.roomType, roomType)
                    .where(seekerRoomType.roomSeekerProfile.eq(seeker))
                    .fetch();
        }

        return Collections.emptyList();
    }

    @Transactional(readOnly = true)
    public List<MyProfileAllDto.Response.Region> findRegionBySeeker(RoomSeekerProfile seeker) {
        QRegion parentRegion = new QRegion("parentRegion");
        QRegion grandParentRegion = new QRegion("grandParentRegion");

        return jpaQueryFactory
                .select(Projections.constructor(
                        SeekerRegionRow.class,
                        region.id,
                        region.name,
                        parentRegion.name,
                        grandParentRegion.name
                ))
                .from(roomSeekerProfileRegion)
                .join(region).on(roomSeekerProfileRegion.regionId.eq(region.id))
                .leftJoin(region.parent, parentRegion)
                .leftJoin(parentRegion.parent, grandParentRegion)
                .where(roomSeekerProfileRegion.roomSeekerProfile.eq(seeker))
                .fetch().stream()
                .map(row -> new MyProfileAllDto.Response.Region(row.regionId(), row.fullName()))
                .toList();
    }

    public List<MyPreferencesAllDto.Response.Lifestyle> findPreferenceLifeStyle(Member memberEntity) {
        return jpaQueryFactory.select(Projections.fields(MyPreferencesAllDto.Response.Lifestyle.class,
                        preferenceCondition.id.as("id"),
                        lifePattern.id.as("lifestyleId"),
                        lifePattern.name.as("name"),
                        lifePatternInformation.dvalue.as("value"),
                        lifePatternInformation.description.as("description"),
                        lifePattern.dtype.as("type")))
                .from(preferenceCondition)
                .join(preferenceCondition.lifePatternInformation, lifePatternInformation)
                .join(lifePatternInformation.lifePattern, lifePattern)
                .where(preferenceCondition.memberId.eq(memberEntity.getId()))
                .fetch();
    }

    public List<MyPreferencesAllDto.Response.Condition> findPreferenceCondition(Member memberEntity) {
        return jpaQueryFactory.select(Projections.fields(MyPreferencesAllDto.Response.Condition.class,
                        lifePattern.id.as("conditionsId"),
                        lifePattern.name.as("name")))
                .from(preferenceConditionWeight)
                .join(preferenceConditionWeight.lifePattern, lifePattern)
                .where(preferenceConditionWeight.memberId.eq(memberEntity.getId()))
                .fetch();
    }

    public List<MatchingBasicInfoRow> findMatchingBasicRow(List<Long> excludeMemberIds, Integer size, @Nullable Long likedByMemberId, @Nullable Long requesterId) {
        if (size <= 0) return List.of();

        NumberExpression<Double> randomOrder = Expressions.numberTemplate(Double.class, "function('random')");

        return jpaQueryFactory
                .select(Projections.constructor(
                        MatchingBasicInfoRow.class,
                        member.id,
                        file.savedFileName,
                        basicInformation.name,
                        basicInformation.birth,
                        basicInformation.gender,
                        roomProfile.id,
                        roomProfile.type,
                        JPAExpressions.selectOne()
                                .from(myRoommate)
                                .join(myRoommate.roommateMatchingRequired, roommateMatchingRequired)
                                .where(roommateMatchingRequired.requesteeId.eq(member.id)
                                        .or(roommateMatchingRequired.requesterId.eq(member.id)),
                                        myRoommate.isDeleted.isFalse())
                                .exists()
                ))
                .from(member)
                .where(
                        member.isDelete.isFalse(),
                        memberIsActive(),
                        memberPrivacy.type.eq(MemberPrivacyType.PUBLIC),
                        memberIdNotIn(excludeMemberIds),
                        likedBy(likedByMemberId),
                        notBlockedBetween(requesterId)
                )
                .leftJoin(memberPrivacy)
                .on(memberPrivacy.member.eq(member))
                .leftJoin(basicInformation)
                .on(basicInformation.id.eq(
                        JPAExpressions
                                .select(basicInformation.id.max())
                                .from(basicInformation)
                                .where(basicInformation.member.id.eq(member.id))
                ))
                .join(roomProfile)
                .on(roomProfile.id.eq(
                        JPAExpressions
                                .select(roomProfile.id.max())
                                .from(roomProfile)
                                .where(roomProfile.memberId.eq(member.id))
                ))
                .leftJoin(basicInformationFile)
                .on(basicInformationFile.id.eq(
                        JPAExpressions
                                .select(basicInformationFile.id.max())
                                .from(basicInformationFile)
                                .where(basicInformationFile.basicInformation.id.eq(basicInformation.id))
                ))
                .leftJoin(file).on(basicInformationFile.fileId.eq(file.id))
                .on(file.isDeleted.isFalse())
                .orderBy(randomOrder.asc())
                .limit(size)
                .fetch();
    }

    private BooleanExpression likedBy(Long likedByMemberId) {
        if (likedByMemberId == null) {
            return null;
        }

        return JPAExpressions
                .selectOne()
                .from(memberInterest)
                .where(
                        memberInterest.sender.id.eq(likedByMemberId),
                        memberInterest.receiver.id.eq(member.id),
                        memberInterest.isDeleted.isFalse()
                )
                .exists();
    }

    public Optional<MatchingBasicInfoRow> findMatchingBasicRowById(Long memberId) {
        return Optional.ofNullable(jpaQueryFactory
                .select(Projections.constructor(
                        MatchingBasicInfoRow.class,
                        member.id,
                        file.savedFileName,
                        basicInformation.name,
                        basicInformation.birth,
                        basicInformation.gender,
                        roomProfile.id,
                        roomProfile.type,
                        JPAExpressions.selectOne()
                                .from(myRoommate)
                                .join(myRoommate.roommateMatchingRequired, roommateMatchingRequired)
                                .where(roommateMatchingRequired.requesteeId.eq(memberId).or(roommateMatchingRequired.requesterId.eq(memberId)).and(myRoommate.isDeleted.isFalse()))
                                .exists().as("matched")
                ))
                .from(member)
                .where(
                        member.id.eq(memberId),
                        member.isDelete.isFalse(),
                        memberPrivacy.type.eq(MemberPrivacyType.PUBLIC)
                )
                .leftJoin(memberPrivacy)
                .on(memberPrivacy.member.eq(member))
                .leftJoin(basicInformation)
                .on(basicInformation.id.eq(
                        JPAExpressions
                                .select(basicInformation.id.max())
                                .from(basicInformation)
                                .where(basicInformation.member.id.eq(member.id))
                ))
                .join(roomProfile)
                .on(roomProfile.id.eq(
                        JPAExpressions
                                .select(roomProfile.id.max())
                                .from(roomProfile)
                                .where(roomProfile.memberId.eq(member.id))
                ))
                .leftJoin(basicInformationFile)
                .on(basicInformationFile.id.eq(
                        JPAExpressions
                                .select(basicInformationFile.id.max())
                                .from(basicInformationFile)
                                .where(basicInformationFile.basicInformation.id.eq(basicInformation.id))
                ))
                .leftJoin(file).on(basicInformationFile.fileId.eq(file.id))
                .on(file.isDeleted.isFalse())
                .fetchOne());
    }

    public Optional<ChattingRoomBasicInfoRow> findChatProfile(Long memberId) {
        QBasicInformationFile latestBasicInformationFile = new QBasicInformationFile("latestBasicInformationFile");
        return Optional.ofNullable(jpaQueryFactory
                .select(Projections.constructor(ChattingRoomBasicInfoRow.class,
                        basicInformation.member.id,
                        basicInformation.name,
                        basicInformation.birth,
                        basicInformation.gender,
                        file.savedFileName))
                .from(basicInformation)
                .leftJoin(basicInformationFile)
                .on(basicInformationFile.id.eq(JPAExpressions
                        .select(latestBasicInformationFile.id.max())
                        .from(latestBasicInformationFile)
                        .where(latestBasicInformationFile.basicInformation.id.eq(basicInformation.id))))
                .leftJoin(file).on(basicInformationFile.fileId.eq(file.id))
                .where(basicInformation.member.id.eq(memberId))
                .orderBy(basicInformation.id.desc())
                .fetchFirst());
    }

    public List<ChattingRoomBasicInfoRow> findChatProfiles(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) return List.of();
        QBasicInformation latestBasicInformation = new QBasicInformation("latestBasicInformation");
        QBasicInformationFile latestBasicInformationFile = new QBasicInformationFile("latestBasicInformationFile");
        return jpaQueryFactory
                .select(Projections.constructor(ChattingRoomBasicInfoRow.class,
                        basicInformation.member.id,
                        basicInformation.name,
                        basicInformation.birth,
                        basicInformation.gender,
                        file.savedFileName))
                .from(basicInformation)
                .leftJoin(basicInformationFile)
                .on(basicInformationFile.id.eq(JPAExpressions
                        .select(latestBasicInformationFile.id.max())
                        .from(latestBasicInformationFile)
                        .where(latestBasicInformationFile.basicInformation.id.eq(basicInformation.id))))
                .leftJoin(file).on(basicInformationFile.fileId.eq(file.id))
                .where(basicInformation.member.id.in(memberIds),
                        basicInformation.id.eq(JPAExpressions
                                .select(latestBasicInformation.id.max())
                                .from(latestBasicInformation)
                                .where(latestBasicInformation.member.id.eq(basicInformation.member.id))))
                .orderBy(basicInformation.id.desc())
                .fetch();
    }

    private BooleanExpression memberIsActive() {
        return JPAExpressions
                .selectOne()
                .from(state)
                .where(
                        state.member.id.eq(member.id),
                        state.states.eq(MemberState.ACTIVE)
                )
                .exists();
    }

    private BooleanExpression memberIdNotIn(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return null;
        }

        List<Long> filteredIds = memberIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        return filteredIds.isEmpty() ? null : member.id.notIn(filteredIds);
    }

    private BooleanExpression notBlockedBetween(@Nullable Long requesterId) {
        if (requesterId == null) {
            return null;
        }

        BooleanExpression requesterBlock = JPAExpressions
                .selectOne()
                .from(block)
                .where(
                        block.isDeleted.isFalse(),
                        block.blocker.id.eq(requesterId),
                        block.blocked.id.eq(member.id)
                )
                .notExists();

        BooleanExpression requesterBlocked = JPAExpressions
                .selectOne()
                .from(block)
                .where(
                        block.isDeleted.isFalse(),
                        block.blocked.id.eq(requesterId),
                        block.blocker.id.eq(member.id)
                )
                .notExists();

        return requesterBlocked.and(requesterBlock);
    }
}
