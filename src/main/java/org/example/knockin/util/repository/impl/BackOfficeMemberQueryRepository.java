package org.example.knockin.util.repository.impl;

import com.querydsl.core.types.ExpressionUtils;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.verification.entity.ApproveType;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.querydsl.core.group.GroupBy.groupBy;
import static com.querydsl.core.group.GroupBy.list;
import static org.example.knockin.declaration.entity.QMemberDeclaration.memberDeclaration;
import static org.example.knockin.member.entity.QBasicInformation.basicInformation;
import static org.example.knockin.member.entity.QMember.member;
import static org.example.knockin.member.entity.QState.state;
import static org.example.knockin.verification.entity.QAuthentication.authentication;
import static org.example.knockin.verification.entity.QAuthenticationApprove.authenticationApprove;

@Repository
@RequiredArgsConstructor
public class BackOfficeMemberQueryRepository {
    private final JPAQueryFactory jpaQueryFactory;

    public List<BoMemberListDto.Response.MemberInfo> findBackOfficeMemberList(Pageable pageable, BoMemberListDto.Request request) {
        return jpaQueryFactory
                .select(Projections.fields(BoMemberListDto.Response.MemberInfo.class,
                        member.id,
                        basicInformation.name,
                        basicInformation.email,
                        member.createdAt,
                        member.role,
                        state.states.as("state"),
                        authentication.type.as("authenticationType")))
                .from(member)
                .leftJoin(basicInformation).on(basicInformation.member.eq(member))
                .leftJoin(state).on(state.member.eq(member))
                .leftJoin(authentication).on(authentication.memberId.eq(member.id))
                .leftJoin(authenticationApprove).on(authenticationApprove.authentication.eq(authentication))
                .where(
                        searchName(request.getSearchName()),
                        searchState(request.getSearchState()),
                        searchApproveType(request.getSearchApproveType()))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
    }

    public BoMemberDetailDto.Response findBackOfficeMember(Long id) {
        return jpaQueryFactory
                .from(member)
                .leftJoin(basicInformation).on(basicInformation.member.eq(member))
                .leftJoin(state).on(state.member.eq(member))
                .leftJoin(authentication).on(authentication.memberId.eq(member.id))
                .where(member.id.eq(id))
                .transform(groupBy(member.id).as(Projections.fields(BoMemberDetailDto.Response.class,
                        member.id,
                        basicInformation.name,
                        basicInformation.email,
                        member.createdAt,
                        member.role,
                        basicInformation.gender,
                        basicInformation.birth,
                        state.states.as("state"),
                        ExpressionUtils.as(JPAExpressions
                                .select(memberDeclaration.count().intValue())
                                .from(memberDeclaration)
                                .where(memberDeclaration.reportedId.eq(member.id)), "reportCount"),
                        list(Projections.fields(BoMemberDetailDto.Response.AuthenticationInfo.class,
                                authentication.type.as("authenticationType"),
                                authentication.email.as("authenticationEmail"))).as("authenticationInfoList"))))
                .get(id);
    }

    private BooleanExpression searchName(String name) {
        return StringUtils.hasText(name) ? basicInformation.name.contains(name) : null;
    }

    private BooleanExpression searchState(MemberState stateInfo) {
        return stateInfo != null ? state.states.eq(stateInfo) : null;
    }

    private BooleanExpression searchApproveType(ApproveType approveType) {
        return approveType != null ? authenticationApprove.status.eq(approveType) : null;
    }
}
