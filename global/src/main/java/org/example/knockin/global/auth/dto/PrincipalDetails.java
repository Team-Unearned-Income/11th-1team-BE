package org.example.knockin.global.auth.dto;

import jakarta.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.example.knockin.verification.entity.LoginProviderType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

@AllArgsConstructor
public class PrincipalDetails implements OAuth2User, UserDetails, AuthenticatedMember {
    private final MemberPrincipalDto member;
    private final Map<String, Object> attributes;
    private final String attributeKey;

    public PrincipalDetails(MemberPrincipalDto member) {
        this(member, Collections.emptyMap(), null);
    }

    @Override
    public Long getMemberId() {
        return member.memberId();
    }

    public String getProviderId() {
        return member.providerId();
    }

    public LoginProviderType getProviderType() {
        return member.providerType();
    }

    @Override
    public String getName() {
        return attributeKey == null ? getUsername() : attributes.get(attributeKey).toString();
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(
                new SimpleGrantedAuthority(member.role().name()));
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public @Nullable String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return getProviderId();
    }
}
