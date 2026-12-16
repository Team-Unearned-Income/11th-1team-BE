package org.example.knockin.member.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.util.List;
import org.example.knockin.alarm.entity.AlarmSetting;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.event.NotificationSettingEventListener;
import org.example.knockin.alarm.repository.AlarmSettingRepository;
import org.example.knockin.alarm.service.impl.NotificationSettingServiceImpl;
import org.example.knockin.global.auth.dto.OAuth2UserInfo;
import org.example.knockin.global.auth.service.Oauth2DeleteFactory;
import org.example.knockin.global.config.QueryDslConfig;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.member.event.MemberAuthenticationEventListener;
import org.example.knockin.member.event.MemberAuthenticationEvents;
import org.example.knockin.member.event.MemberFcmTokenQueryEvent;
import org.example.knockin.member.event.MemberFcmTokenQueryEventListener;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.StateRepository;
import org.example.knockin.member.service.impl.MemberFcmTokenQueryService;
import org.example.knockin.member.service.impl.MemberServiceImpl;
import org.example.knockin.member.event.MemberCompositeQueryEventListener;
import org.example.knockin.member.repository.MemberCompositeQueryRepository;
import org.example.knockin.life.event.MatchingLifestylesQueryEvent;
import org.example.knockin.life.event.MatchingPreferencesQueryEvent;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionRow;
import org.example.knockin.life.repository.row.MatchingPreferenceConditionWeightRow;
import org.example.knockin.mate.event.MemberHasRoommateQueryEvent;
import org.example.knockin.room.event.MemberRoomProfileQueryEvent;
import org.example.knockin.member.service.MemberCompositeQueryService;
import org.example.knockin.verification.entity.LoginProviderType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.event.EventListener;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@DataJpaTest
@ActiveProfiles("test")
@Import({QueryDslConfig.class, MemberServiceImpl.class, MemberAuthenticationEventListener.class, MemberFcmTokenQueryEventListener.class, MemberFcmTokenQueryService.class,
        MemberCompositeQueryEventListener.class, MemberCompositeQueryService.class,
        MemberCompositeQueryRepository.class,
        NotificationSettingEventListener.class, NotificationSettingServiceImpl.class,
        MemberRegistrationIntegrationTest.CompositeQueryDependencies.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class MemberRegistrationIntegrationTest {

    @TestConfiguration
    static class CompositeQueryDependencies {
        @Bean
        EmptyCompositeQueryEventListener emptyCompositeQueryEventListener() {
            return new EmptyCompositeQueryEventListener();
        }
    }

    static class EmptyCompositeQueryEventListener {
        @EventListener
        public void handle(MatchingLifestylesQueryEvent event) {
            event.complete(List.of());
        }

        @EventListener
        public void handle(MemberRoomProfileQueryEvent event) {
            event.complete(java.util.Optional.empty());
        }

        @EventListener
        public void handle(MatchingPreferencesQueryEvent event) {
            event.complete(new MatchingPreferencesQueryEvent.Details() {
                @Override
                public List<MatchingPreferenceConditionRow> conditions() {
                    return List.of();
                }

                @Override
                public List<MatchingPreferenceConditionWeightRow> weights() {
                    return List.of();
                }
            });
        }

        @EventListener
        public void handle(MemberHasRoommateQueryEvent event) {
            event.complete(false);
        }
    }

    @Autowired ApplicationEventPublisher eventPublisher;
    @Autowired MemberRepository memberRepository;
    @Autowired StateRepository stateRepository;
    @Autowired AlarmSettingRepository alarmSettingRepository;
    @Autowired PlatformTransactionManager transactionManager;
    @MockitoBean Oauth2DeleteFactory oauth2DeleteFactory;

    @Test
    void commitsMemberAndEnabledDefaultAlarmSettingsTogether() {
        Long memberId = new MemberAuthenticationEvents.GetOrRegisterMember(oauthUser("registration-commit"))
                .publish(eventPublisher).memberId();

        assertThat(memberRepository.findById(memberId)).isPresent();
        assertEnabledDefaultAlarmSettings(memberId);
    }

    @Test
    void rollsBackMemberAndDefaultAlarmSettingsTogether() {
        Long memberId = new TransactionTemplate(transactionManager).execute(status -> {
            Long id = new MemberAuthenticationEvents.GetOrRegisterMember(oauthUser("registration-rollback"))
                    .publish(eventPublisher).memberId();
            assertEnabledDefaultAlarmSettings(id);
            status.setRollbackOnly();
            return id;
        });

        assertThat(memberRepository.findById(memberId)).isEmpty();
        assertThat(alarmSettingRepository.findByMemberId(memberId)).isEmpty();
    }

    @Test
    void authenticationEventsRetainThePrincipalAndLoginStatusForExistingMembers() {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            OAuth2UserInfo user = oauthUser("registration-login");
            var member = new MemberAuthenticationEvents.GetOrRegisterMember(user).publish(eventPublisher);
            Long memberId = member.memberId();

            assertThat(member.providerId()).isEqualTo("registration-login");
            assertThat(member.providerType()).isEqualTo(LoginProviderType.KAKAO);
            assertThat(member.role()).isEqualTo(MemberRole.USER);
            assertThat(new MemberAuthenticationEvents.GetOrRegisterMember(user).publish(eventPublisher)).isEqualTo(member);
            assertThat(new MemberAuthenticationEvents.FindMember(memberId).publish(eventPublisher)).contains(member);
            assertThat(new MemberAuthenticationEvents.FindLoginResponse(memberId).publish(eventPublisher)
                    .getDeleteInfo().isDelete()).isFalse();

            stateRepository.findByMemberId(memberId).getFirst().rejectState("이용 정지 사유");
            var suspended = new MemberAuthenticationEvents.FindLoginResponse(memberId).publish(eventPublisher).getDeleteInfo();
            assertThat(suspended.isDelete()).isTrue();
            assertThat(suspended.getReason()).isEqualTo("이용 정지 사유");

            memberRepository.findById(memberId).orElseThrow().delete();
            var withdrawn = new MemberAuthenticationEvents.FindLoginResponse(memberId).publish(eventPublisher).getDeleteInfo();
            assertThat(withdrawn.isDelete()).isTrue();
            assertThat(withdrawn.getReason()).isEqualTo("탈퇴한 회원입니다.");
            status.setRollbackOnly();
        });
    }

    @Test
    void fcmTokenQueryReturnsTheTokenAndDistinguishesAMissingMember() {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            Long memberId = new MemberAuthenticationEvents.GetOrRegisterMember(oauthUser("registration-fcm"))
                    .publish(eventPublisher).memberId();
            assertThat(new MemberFcmTokenQueryEvent(memberId).publish(eventPublisher)).isEmpty();

            memberRepository.findById(memberId).orElseThrow().setFcmProps("test-device", "fcm-token", null);
            assertThat(new MemberFcmTokenQueryEvent(memberId).publish(eventPublisher)).contains("fcm-token");
            status.setRollbackOnly();
        });

        assertThatThrownBy(() -> new MemberFcmTokenQueryEvent(Long.MAX_VALUE).publish(eventPublisher))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MemberErrorCode.MEMBER_NOT_FOUND));
    }

    private void assertEnabledDefaultAlarmSettings(Long memberId) {
        assertThat(alarmSettingRepository.findByMemberId(memberId))
                .allSatisfy(setting -> assertThat(setting.getIsEnabled()).isTrue())
                .extracting(AlarmSetting::getAlarmSettingType)
                .containsExactlyInAnyOrder(AlarmSettingType.values());
    }

    private OAuth2UserInfo oauthUser(String providerId) {
        OAuth2UserInfo user = mock(OAuth2UserInfo.class);
        given(user.getId()).willReturn(providerId);
        given(user.getProviderType()).willReturn(LoginProviderType.KAKAO);
        return user;
    }
}
