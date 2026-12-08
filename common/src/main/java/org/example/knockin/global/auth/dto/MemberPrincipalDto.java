package org.example.knockin.global.auth.dto;

import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.verification.entity.LoginProviderType;

public record MemberPrincipalDto(Long memberId, String providerId, LoginProviderType providerType, MemberRole role) {
}
