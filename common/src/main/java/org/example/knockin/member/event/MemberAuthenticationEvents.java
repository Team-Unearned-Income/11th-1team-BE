package org.example.knockin.member.event;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.auth.dto.MemberPrincipalDto;
import org.example.knockin.global.auth.dto.OAuth2UserInfo;
import org.example.knockin.global.event.SynchronousQueryEvent;
import org.example.knockin.meta.dto.AuthResponse;

public final class MemberAuthenticationEvents {
    private MemberAuthenticationEvents() {}

    @Getter
    @RequiredArgsConstructor
    public static final class FindMember extends SynchronousQueryEvent<Optional<MemberPrincipalDto>> {
        private final Long memberId;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class GetOrRegisterMember extends SynchronousQueryEvent<MemberPrincipalDto> {
        private final OAuth2UserInfo userInfo;
    }

    @Getter
    @RequiredArgsConstructor
    public static final class FindLoginResponse extends SynchronousQueryEvent<AuthResponse> {
        private final Long memberId;
    }
}
