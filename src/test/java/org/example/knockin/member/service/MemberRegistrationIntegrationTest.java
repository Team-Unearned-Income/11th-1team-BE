package org.example.knockin.member.service;

import org.example.knockin.alarm.entity.AlarmSetting;
import org.example.knockin.alarm.entity.AlarmSettingType;
import org.example.knockin.alarm.event.NotificationSettingEventListener;
import org.example.knockin.alarm.repository.AlarmSettingRepository;
import org.example.knockin.alarm.service.impl.NotificationSettingServiceImpl;
import org.example.knockin.global.auth.dto.OAuth2UserInfo;
import org.example.knockin.global.auth.service.Oauth2DeleteFactory;
import org.example.knockin.global.config.QueryDslConfig;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.service.impl.MemberServiceImpl;
import org.example.knockin.verification.entity.LoginProviderType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@DataJpaTest
@ActiveProfiles("test")
@Import({QueryDslConfig.class, MemberServiceImpl.class, NotificationSettingEventListener.class,
        NotificationSettingServiceImpl.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class MemberRegistrationIntegrationTest {

    @Autowired MemberServiceImpl memberService;
    @Autowired MemberRepository memberRepository;
    @Autowired AlarmSettingRepository alarmSettingRepository;
    @Autowired PlatformTransactionManager transactionManager;
    @MockitoBean Oauth2DeleteFactory oauth2DeleteFactory;

    @Test
    void commitsMemberAndEnabledDefaultAlarmSettingsTogether() {
        Long memberId = memberService.getOrSave(oauthUser("registration-commit")).getId();

        assertThat(memberRepository.findById(memberId)).isPresent();
        assertEnabledDefaultAlarmSettings(memberId);
    }

    @Test
    void rollsBackMemberAndDefaultAlarmSettingsTogether() {
        Long memberId = new TransactionTemplate(transactionManager).execute(status -> {
            Long id = memberService.getOrSave(oauthUser("registration-rollback")).getId();
            assertEnabledDefaultAlarmSettings(id);
            status.setRollbackOnly();
            return id;
        });

        assertThat(memberRepository.findById(memberId)).isEmpty();
        assertThat(alarmSettingRepository.findByMemberId(memberId)).isEmpty();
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
