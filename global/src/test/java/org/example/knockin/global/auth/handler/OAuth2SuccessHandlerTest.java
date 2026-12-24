package org.example.knockin.global.auth.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.Cookie;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.example.knockin.global.KnockInProps;
import org.example.knockin.global.auth.dto.MemberPrincipalDto;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.example.knockin.global.auth.repository.HttpCookieOAuth2AuthorizationRequestRepository;
import org.example.knockin.global.auth.util.TokenConstants;
import org.example.knockin.global.auth.util.TokenProvider;
import org.example.knockin.global.exception.AuthErrorCode;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.member.event.MemberAuthenticationEvents;
import org.example.knockin.meta.dto.AuthResponse;
import org.example.knockin.verification.entity.LoginProviderType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
@DisplayName("OAuth2 로그인 성공 핸들러")
class OAuth2SuccessHandlerTest {

    private static final Long MEMBER_ID = 1L;
    private static final String ACCESS_TOKEN = "knockin-access-token";

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private KnockInProps knockInProps;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private HttpCookieOAuth2AuthorizationRequestRepository authorizationRequestRepository;

    private OAuth2AuthenticationToken authentication;
    private OAuth2SuccessHandler successHandler;

    @BeforeEach
    void setUp() {
        successHandler = new OAuth2SuccessHandler(
                tokenProvider,
                knockInProps,
                eventPublisher,
                authorizationRequestRepository
        );
        MemberPrincipalDto member = new MemberPrincipalDto(MEMBER_ID, "kakao-member", LoginProviderType.KAKAO, MemberRole.USER);
        PrincipalDetails principal = new PrincipalDetails(member, Map.of("id", "provider-subject"), "id");
        authentication = new OAuth2AuthenticationToken(principal, principal.getAuthorities(), "kakao");
        when(tokenProvider.generateAccessToken(authentication)).thenReturn(ACCESS_TOKEN);
    }

    @Test
    @DisplayName("활성 회원의 SDK 로그인은 HTTP 200과 서비스 액세스 토큰을 반환한다")
    void sdkLoginReturnsAccessTokenForActiveMember() throws Exception {
        MockHttpServletRequest request = sdkLoginRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        completeLoginResponse(authResponse(false, null));

        successHandler.onAuthenticationSuccess(request, response, authentication);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getContentType()).isEqualTo("application/json;charset=UTF-8");
        assertThat(response.getContentAsString())
                .contains("\"status\":200")
                .contains("\"accessToken\":\"" + ACCESS_TOKEN + "\"")
                .contains("\"reason\":null");
    }

    @Test
    @DisplayName("정지 또는 탈퇴 회원의 SDK 로그인은 HTTP 401과 사유를 반환하고 서비스 토큰을 제거한다")
    void sdkLoginRejectsUnavailableMemberWithoutAccessToken() throws Exception {
        MockHttpServletRequest request = sdkLoginRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        String reason = "신고 누적으로 이용이 정지되었습니다.";
        AuthResponse authResponse = authResponse(true, reason);
        completeLoginResponse(authResponse);

        successHandler.onAuthenticationSuccess(request, response, authentication);

        assertThat(response.getStatus())
                .isEqualTo(AuthErrorCode.MEMBER_IS_DELETE.getHttpStatus().value());
        assertThat(response.getContentType()).isEqualTo("application/json;charset=UTF-8");
        assertThat(response.getContentAsString())
                .contains("\"status\":401")
                .contains("\"accessToken\":null")
                .contains("\"delete\":true")
                .contains("\"reason\":\"" + reason + "\"");
        assertThat(authResponse.getAccessToken()).isNull();
        assertThat(response.getHeaders(HttpHeaders.SET_COOKIE)).isEmpty();
    }

    @Test
    void webLoginRedirectsWithTheAccessTokenCookie() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(knockInProps.getClientSuccessUrl()).thenReturn("https://client.example/login");
        completeLoginResponse(authResponse(false, null));

        successHandler.onAuthenticationSuccess(request, response, authentication);

        assertThat(response.getRedirectedUrl()).startsWith("https://client.example/login?commonResponse=");
        assertThat(response.getRedirectedUrl()).doesNotContain(ACCESS_TOKEN);
        String query = URI.create(response.getRedirectedUrl()).getRawQuery();
        String payload = URLDecoder.decode(query.substring("commonResponse=".length()), StandardCharsets.UTF_8);
        var commonResponse = new ObjectMapper().readTree(payload);
        assertThat(commonResponse.get("status").asInt()).isEqualTo(200);
        assertThat(commonResponse.get("data").get("basicInfo").asBoolean()).isTrue();
        assertThat(commonResponse.get("data").get("preferenceInfo").asBoolean()).isTrue();
        assertThat(commonResponse.get("data").get("accessToken").isNull()).isTrue();
        assertThat(response.getHeader(HttpHeaders.SET_COOKIE))
                .startsWith(TokenConstants.ACCESS_TOKEN_COOKIE_NAME + "=" + ACCESS_TOKEN)
                .contains("Path=/", "Max-Age=604800", "Secure", "HttpOnly", "SameSite=None");
        verify(authorizationRequestRepository).clearCookies(request, response);
    }

    @Test
    void webLoginRedirectIncludesUnavailableMemberStatusWithoutLeakingToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(knockInProps.getClientSuccessUrl()).thenReturn("https://client.example/login");
        completeLoginResponse(authResponse(true, "account closed"));

        successHandler.onAuthenticationSuccess(request, response, authentication);

        assertThat(response.getRedirectedUrl()).doesNotContain(ACCESS_TOKEN);
        String query = URI.create(response.getRedirectedUrl()).getRawQuery();
        String payload = URLDecoder.decode(query.substring("commonResponse=".length()), StandardCharsets.UTF_8);
        var commonResponse = new ObjectMapper().readTree(payload);
        assertThat(commonResponse.get("status").asInt()).isEqualTo(401);
        assertThat(commonResponse.get("data").get("deleteInfo").get("reason").asString())
                .isEqualTo("account closed");
        assertThat(commonResponse.get("data").get("accessToken").isNull()).isTrue();
    }

    @Test
    void appLoginRedirectRetainsTheProviderNameAndDeletionFields() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie(HttpCookieOAuth2AuthorizationRequestRepository.REDIRECT_URI_PARAM_COOKIE_NAME,
                "knockinrn://login"));
        MockHttpServletResponse response = new MockHttpServletResponse();
        completeLoginResponse(authResponse(true, "account closed"));

        successHandler.onAuthenticationSuccess(request, response, authentication);

        assertThat(response.getRedirectedUrl()).startsWith("knockinrn://login?")
                .contains("accessToken=" + ACCESS_TOKEN, "basicInfo=true", "preferenceInfo=true",
                        "name=kakao-member", "isDelete=true", "reason=account%20closed");
        verify(authorizationRequestRepository).clearCookies(request, response);
    }

    private void completeLoginResponse(AuthResponse response) {
        doAnswer(invocation -> {
            MemberAuthenticationEvents.FindLoginResponse event = invocation.getArgument(0);
            assertThat(event.getMemberId()).isEqualTo(MEMBER_ID);
            event.complete(response);
            return null;
        }).when(eventPublisher).publishEvent(any(MemberAuthenticationEvents.FindLoginResponse.class));
    }

    private MockHttpServletRequest sdkLoginRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute("isSdkLogin", true);
        return request;
    }

    private AuthResponse authResponse(boolean delete, String reason) {
        AuthResponse.DeleteInfo deleteInfo = new AuthResponse.DeleteInfo();
        deleteInfo.setDelete(delete);
        deleteInfo.setReason(reason);

        return AuthResponse.builder()
                .basicInfo(true)
                .preferenceInfo(true)
                .deleteInfo(deleteInfo)
                .build();
    }
}
