package org.example.knockin.global.auth.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.example.knockin.global.auth.dto.MemberPrincipalDto;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.example.knockin.global.exception.AuthErrorCode;
import org.example.knockin.global.exception.AuthException;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.member.event.MemberAuthenticationEvents;
import org.example.knockin.verification.entity.LoginProviderType;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;

class TokenProviderTest {

    private static final String TEST_KEY = "0123456789abcdef".repeat(4);
    private static final SecretKey SIGNING_KEY = Keys.hmacShaKeyFor(TEST_KEY.getBytes(StandardCharsets.UTF_8));
    private static final MemberPrincipalDto MEMBER = new MemberPrincipalDto(
            42L, "stored-provider-id", LoginProviderType.APPLE, MemberRole.USER);

    @Test
    void authenticatesPreviouslyIssuedTokenWithTheExistingClaims() {
        TokenProvider provider = tokenProvider(Optional.of(MEMBER));
        String token = previouslyIssuedToken();

        assertThat(provider.validateToken(token)).isTrue();
        Authentication authentication = provider.getAuthentication(token);
        assertThat(authentication.getAuthorities()).extracting(GrantedAuthority::getAuthority).containsExactly("ADMIN");
        assertThat(authentication.getPrincipal()).isInstanceOfSatisfying(PrincipalDetails.class, principal -> {
            assertThat(principal.getMemberId()).isEqualTo(MEMBER.memberId());
            assertThat(principal.getName()).isEqualTo(MEMBER.providerId());
            assertThat(principal.getProviderType()).isEqualTo(MEMBER.providerType());
        });
    }

    @Test
    void rejectsPreviouslyIssuedTokenWhenTheMemberNoLongerExists() {
        TokenProvider provider = tokenProvider(Optional.empty());

        assertThatThrownBy(() -> provider.getAuthentication(previouslyIssuedToken()))
                .isInstanceOfSatisfying(AuthException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(AuthErrorCode.TOKEN_INVALID));
    }

    @Test
    void generatesTheExistingClaimsFromAnOAuthPrincipal() {
        TokenProvider provider = tokenProvider(Optional.of(MEMBER));
        var principal = new PrincipalDetails(MEMBER, Map.of("sub", "oauth-subject"), "sub");
        var authentication = new OAuth2AuthenticationToken(principal, principal.getAuthorities(), "apple");

        String token = provider.generateAccessToken(authentication);

        Claims claims = Jwts.parser().verifyWith(SIGNING_KEY).build().parseSignedClaims(token).getPayload();
        assertThat(principal.getName()).isEqualTo("oauth-subject");
        assertThat(claims.getSubject()).isEqualTo(MEMBER.providerId());
        assertThat(claims.get("role", String.class)).isEqualTo("USER");
        assertThat(claims.get("memberId", Long.class)).isEqualTo(MEMBER.memberId());
        assertThat(claims.getExpiration().getTime() - claims.getIssuedAt().getTime())
                .isEqualTo(TokenProvider.ACCESS_TOKEN_EXPIRE_DURATION.toMillis());
    }

    private static TokenProvider tokenProvider(Optional<MemberPrincipalDto> member) {
        var provider = new TokenProvider(event -> {
            var findMember = (MemberAuthenticationEvents.FindMember) event;
            assertThat(findMember.getMemberId()).isEqualTo(MEMBER.memberId());
            findMember.complete(member);
        });
        ReflectionTestUtils.setField(provider, "key", TEST_KEY);
        ReflectionTestUtils.invokeMethod(provider, "setSecretKey");
        return provider;
    }

    private static String previouslyIssuedToken() {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(MEMBER.providerId())
                .claim("role", "ADMIN")
                .claim("memberId", MEMBER.memberId())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(3600)))
                .signWith(SIGNING_KEY, Jwts.SIG.HS512)
                .compact();
    }
}
