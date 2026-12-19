package org.example.knockin.member.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.example.knockin.mate.event.RoommateMemberIdsQueryEvent;
import org.example.knockin.member.repository.MemberCompositeQueryRepository;
import org.example.knockin.member.repository.MemberRepository;
import org.example.knockin.member.repository.row.MatchingBasicInfoRow;
import org.example.knockin.member.repository.row.MemberCompositeCandidateRow;
import org.example.knockin.room.entity.RoomProfileType;
import org.example.knockin.room.event.RoomProfileIdsQueryEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class MemberCompositeMatchingQueryServiceTest {
    @Mock
    private MemberCompositeQueryRepository repository;

    @Mock
    private MemberRepository memberRepository;

    @Test
    @DisplayName("요청 수만큼 후보가 모이면 추가 조회 없이 DB의 무작위 순서를 유지한다")
    void stopsWhenRequestedSizeIsSatisfied() {
        List<Long> excluded = List.of(99L);
        List<Long> selected = List.of(3L, 1L, 2L);
        MemberCompositeQueryService service = serviceWithProfiles(List.of(1L, 2L, 3L));
        when(repository.findMatchingCandidateIds(excluded, 99L, 99L, 3)).thenReturn(selected);
        when(repository.findMatchingCandidates(selected, excluded, 99L, 99L))
                .thenReturn(List.of(candidate(1L), candidate(2L), candidate(3L)));

        List<MatchingBasicInfoRow> result = service.findMatchingCandidates(excluded, 3, 99L, 99L);

        assertThat(result).extracting(MatchingBasicInfoRow::memberId).containsExactly(3L, 1L, 2L);
        verify(repository).findMatchingCandidateIds(excluded, 99L, 99L, 3);
        verify(repository).findMatchingCandidates(selected, excluded, 99L, 99L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    @DisplayName("룸 프로필이 없는 후보가 있으면 이미 조회한 회원을 제외하고 부족분만 채운다")
    void refillsOnlyMissingProfilesWithoutReselectingMembers() {
        List<Long> excluded = List.of(99L);
        MemberCompositeQueryService service = serviceWithProfiles(List.of(2L, 3L));
        when(repository.findMatchingCandidateIds(excluded, null, 99L, 2)).thenReturn(List.of(1L, 2L));
        when(repository.findMatchingCandidateIds(List.of(99L, 1L, 2L), null, 99L, 1))
                .thenReturn(List.of(3L));
        when(repository.findMatchingCandidates(List.of(2L, 3L), excluded, null, 99L))
                .thenReturn(List.of(candidate(2L), candidate(3L)));

        List<MatchingBasicInfoRow> result = service.findMatchingCandidates(excluded, 2, null, 99L);

        assertThat(result).extracting(MatchingBasicInfoRow::memberId).containsExactly(2L, 3L);
        verify(repository).findMatchingCandidateIds(excluded, null, 99L, 2);
        verify(repository).findMatchingCandidateIds(List.of(99L, 1L, 2L), null, 99L, 1);
        verify(repository).findMatchingCandidates(List.of(2L, 3L), excluded, null, 99L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    @DisplayName("남은 후보가 요청 수보다 적으면 유효한 후보만 반환하고 종료한다")
    void stopsWhenRemainingCandidatesAreExhausted() {
        MemberCompositeQueryService service = serviceWithProfiles(List.of(2L));
        when(repository.findMatchingCandidateIds(List.of(), null, null, 3)).thenReturn(List.of(1L, 2L));
        when(repository.findMatchingCandidates(List.of(2L), List.of(), null, null))
                .thenReturn(List.of(candidate(2L)));

        List<MatchingBasicInfoRow> result = service.findMatchingCandidates(List.of(), 3, null, null);

        assertThat(result).extracting(MatchingBasicInfoRow::memberId).containsExactly(2L);
        verify(repository).findMatchingCandidateIds(List.of(), null, null, 3);
        verify(repository).findMatchingCandidates(List.of(2L), List.of(), null, null);
        verifyNoMoreInteractions(repository);
    }

    @Test
    @DisplayName("모든 후보에 룸 프로필이 없으면 재선택 없이 빈 목록으로 종료한다")
    void returnsEmptyWhenNoCandidateHasProfile() {
        MemberCompositeQueryService service = serviceWithProfiles(List.of());
        when(repository.findMatchingCandidateIds(List.of(), null, null, 1)).thenReturn(List.of(1L));
        when(repository.findMatchingCandidateIds(List.of(1L), null, null, 1)).thenReturn(List.of());

        assertThat(service.findMatchingCandidates(List.of(), 1, null, null)).isEmpty();

        verify(repository).findMatchingCandidateIds(List.of(), null, null, 1);
        verify(repository).findMatchingCandidateIds(List.of(1L), null, null, 1);
        verifyNoMoreInteractions(repository);
    }

    @Test
    @DisplayName("요청 수가 0 이하면 후보를 조회하지 않는다")
    void doesNotQueryForNonPositiveLimit() {
        MemberCompositeQueryService service = serviceWithProfiles(List.of());

        assertThat(service.findMatchingCandidates(List.of(), 0, null, null)).isEmpty();
        assertThat(service.findMatchingCandidates(List.of(), -1, null, null)).isEmpty();

        verifyNoInteractions(repository, memberRepository);
    }

    private MemberCompositeQueryService serviceWithProfiles(List<Long> memberIdsWithProfiles) {
        ApplicationEventPublisher publisher = event -> {
            if (event instanceof RoomProfileIdsQueryEvent query) {
                Map<Long, RoomProfileIdsQueryEvent.ProfileInfo> profiles = new HashMap<>();
                for (Long memberId : query.getMemberIds()) {
                    if (memberIdsWithProfiles.contains(memberId)) {
                        profiles.put(memberId, new RoomProfileIdsQueryEvent.ProfileInfo(memberId, RoomProfileType.OFFER));
                    }
                }
                query.complete(profiles);
            } else if (event instanceof RoommateMemberIdsQueryEvent query) {
                query.complete(List.of());
            } else {
                throw new AssertionError("Unexpected event: " + event.getClass().getSimpleName());
            }
        };
        return new MemberCompositeQueryService(repository, memberRepository, publisher);
    }

    private MemberCompositeCandidateRow candidate(Long memberId) {
        return new MemberCompositeCandidateRow(memberId, null, "회원" + memberId, null, null);
    }
}
