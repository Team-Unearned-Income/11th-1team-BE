package org.example.knockin.backoffice;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.example.knockin.declaration.entity.DeclarationType;
import org.example.knockin.declaration.entity.MemberDeclaration;
import org.example.knockin.declaration.event.MemberReportCountQueryEventListener;
import org.example.knockin.declaration.repository.MemberDeclarationRepository;
import org.example.knockin.declaration.service.impl.DeclarationServiceImpl;
import org.example.knockin.global.auth.service.Oauth2DeleteFactory;
import org.example.knockin.global.config.QueryDslConfig;
import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.member.entity.MemberState;
import org.example.knockin.member.entity.State;
import org.example.knockin.member.event.MemberBackOfficeEventListener;
import org.example.knockin.member.repository.BasicInformationRepository;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.MemberProfileQueryRepository;
import org.example.knockin.member.repository.StateRepository;
import org.example.knockin.member.service.impl.MemberServiceImpl;
import org.example.knockin.member.service.impl.MemberProfileQueryService;
import org.example.knockin.util.event.BackOfficeMemberQueryEventListener;
import org.example.knockin.util.service.impl.BackOfficeMemberQueryService;
import org.example.knockin.util.service.impl.BackOfficeServiceImpl;
import org.example.knockin.verification.entity.ApproveType;
import org.example.knockin.verification.entity.Authentication;
import org.example.knockin.verification.entity.AuthenticationApprove;
import org.example.knockin.verification.entity.AuthenticationType;
import org.example.knockin.verification.entity.LoginProviderType;
import org.example.knockin.verification.event.BackOfficeMemberVerificationQueryEventListener;
import org.example.knockin.verification.repository.AuthenticationApproveRepository;
import org.example.knockin.verification.repository.AuthenticationRepository;
import org.example.knockin.member.event.MemberBackOfficeProfileQueryEventListener;
import org.example.knockin.verification.service.impl.BackOfficeMemberVerificationQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@DataJpaTest(properties = "spring.jpa.show-sql=false")
@ActiveProfiles("test")
@Import({QueryDslConfig.class, BackOfficeServiceImpl.class, BackOfficeMemberQueryEventListener.class, BackOfficeMemberQueryService.class,
        MemberBackOfficeEventListener.class, MemberServiceImpl.class,
        BackOfficeMemberVerificationQueryEventListener.class, BackOfficeMemberVerificationQueryService.class, MemberBackOfficeProfileQueryEventListener.class,
        MemberProfileQueryService.class, MemberProfileQueryRepository.class,
        MemberReportCountQueryEventListener.class, DeclarationServiceImpl.class})
@MockitoBean(types = Oauth2DeleteFactory.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class BackOfficeMemberQueryIntegrationTest {
    @Autowired BackOfficeServiceImpl backOfficeService;
    @Autowired MemberRepository members;
    @Autowired BasicInformationRepository basicInformation;
    @Autowired StateRepository states;
    @Autowired AuthenticationRepository authentications;
    @Autowired AuthenticationApproveRepository approvals;
    @Autowired MemberDeclarationRepository reports;

    @Test
    void appliesMemberAndApprovalFiltersBeforePagingJoinedRows() {
        Member matching = member("list-user", "목록회원", MemberState.ACTIVE);
        Member inactive = member("list-inactive", "목록휴면", MemberState.INACTIVE);
        Member otherName = member("list-other", "다른회원", MemberState.ACTIVE);
        verification(matching, AuthenticationType.STUDENT, ApproveType.ACCEPTED);
        verification(matching, AuthenticationType.COMPANY, ApproveType.ACCEPTED);
        verification(matching, AuthenticationType.COMPANY, ApproveType.REJECT);
        verification(inactive, AuthenticationType.STUDENT, ApproveType.ACCEPTED);
        verification(otherName, AuthenticationType.STUDENT, ApproveType.ACCEPTED);

        var request = new BoMemberListDto.Request("목록", MemberState.ACTIVE, ApproveType.ACCEPTED);
        var rows = backOfficeService.findMemberList(PageRequest.of(0, 2), request).getMemberInfoList();

        assertThat(rows).extracting(BoMemberListDto.Response.MemberInfo::getId)
                .containsExactly(matching.getId());
        assertThat(rows).extracting(BoMemberListDto.Response.MemberInfo::getAuthenticationType)
                .containsAnyOf(AuthenticationType.STUDENT, AuthenticationType.COMPANY);
        assertThat(backOfficeService.findMemberList(PageRequest.of(2, 1), request).getMemberInfoList()).isEmpty();
    }

    @Test
    void memberDetailIncludesAllAuthenticationRowsAndOnlyReportsAgainstTheMember() {
        Member target = member("detail-target", "상세회원", MemberState.ACTIVE);
        Member reporter = member("detail-reporter", "신고회원", MemberState.ACTIVE);
        verification(target, AuthenticationType.STUDENT, ApproveType.ACCEPTED);
        verification(target, AuthenticationType.COMPANY, ApproveType.REJECT);
        reports.save(MemberDeclaration.builder().reporterId(reporter.getId()).reportedId(target.getId())
                .declarationType(DeclarationType.PENDING).build());
        reports.save(MemberDeclaration.builder().reporterId(target.getId()).reportedId(reporter.getId())
                .declarationType(DeclarationType.PENDING).build());

        var detail = backOfficeService.findMember(target.getId());

        assertThat(detail.getName()).isEqualTo("상세회원");
        assertThat(detail.getReportCount()).isEqualTo(1);
        assertThat(detail.getAuthenticationInfoList())
                .extracting(BoMemberDetailDto.Response.AuthenticationInfo::getAuthenticationType)
                .containsExactlyInAnyOrder(AuthenticationType.STUDENT, AuthenticationType.COMPANY);
    }

    private Member member(String providerId, String name, MemberState state) {
        Member member = members.save(Member.builder().providerId(providerId).providerType(LoginProviderType.KAKAO)
                .role(MemberRole.USER).build());
        basicInformation.save(BasicInformation.builder().member(member).name(name)
                .birth(LocalDate.of(2000, 1, 1)).gender(Gender.FEMALE).build());
        states.save(State.builder().member(member).states(state).build());
        return member;
    }

    private void verification(Member member, AuthenticationType type, ApproveType status) {
        Authentication authentication = authentications.save(Authentication.builder().memberId(member.getId())
                .type(type).email("test@example.com").code("test-code").build());
        approvals.save(AuthenticationApprove.builder().authentication(authentication).status(status).build());
    }
}
