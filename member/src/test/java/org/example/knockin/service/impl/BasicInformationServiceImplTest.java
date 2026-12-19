package org.example.knockin.service.impl;
 
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.MemberErrorCode;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.entity.Gender;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.event.MemberCompositeQueryEvent;
import org.example.knockin.member.repository.BasicInformationRepository;
import org.example.knockin.member.repository.row.ChattingRoomBasicInfoRow;
import org.example.knockin.member.service.impl.MemberChatQueryService;
import org.example.knockin.member.service.impl.BasicInformationServiceImpl;
import org.springframework.context.ApplicationEventPublisher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("기본 정보 서비스")
class BasicInformationServiceImplTest {
 
    @Mock
    private BasicInformationRepository basicInformationRepository;
 
    @InjectMocks
    private BasicInformationServiceImpl basicInformationService;
 
    @Test
    @DisplayName("회원이 주어지면 해당 회원의 기본 정보 목록을 조회한다")
    void findByMemberTest() {
        // Given
        Member member = mock(Member.class);
        BasicInformation info = mock(BasicInformation.class);
        given(basicInformationRepository.findByMember(member)).willReturn(List.of(info));
 
        // When
        List<BasicInformation> result = basicInformationService.findByMember(member);
 
        // Then
        assertThat(result).hasSize(1);
        verify(basicInformationRepository).findByMember(member);
    }
 
    @Test
    @DisplayName("기본 정보가 주어지면 Repository에 저장하고 저장 결과를 반환한다")
    void saveTest() {
        // Given
        BasicInformation info = mock(BasicInformation.class);
        given(basicInformationRepository.save(any(BasicInformation.class))).willReturn(info);
 
        // When
        BasicInformation result = basicInformationService.save(info);
 
        // Then
        assertThat(result).isEqualTo(info);
        verify(basicInformationRepository).save(info);
    }

    @Test
    @DisplayName("채팅 프로필 조회 이벤트에 결과가 있으면 프로필 행을 반환한다")
    void findChatProfileReturnsRow() {
        // Given
        Long memberId = 1L;
        ChattingRoomBasicInfoRow row = new ChattingRoomBasicInfoRow(
                memberId,
                "홍길동",
                LocalDate.of(2000, 1, 1),
                Gender.MALE,
                "profile.jpg"
        );
        ApplicationEventPublisher publisher = event -> {
            MemberCompositeQueryEvent.ChatProfile query = (MemberCompositeQueryEvent.ChatProfile) event;
            query.complete(Optional.of(row));
        };

        // When
        ChattingRoomBasicInfoRow result = new MemberChatQueryService(null, null, null, publisher).findChatProfile(memberId);

        // Then
        assertThat(result).isSameAs(row);
    }

    @Test
    @DisplayName("회원 ID에 해당하는 채팅방 기본 정보가 없으면 기본 정보 없음 예외를 던진다")
    void findChatProfileThrowsWhenRowDoesNotExist() {
        // Given
        Long memberId = 1L;
        ApplicationEventPublisher publisher = event -> {
            MemberCompositeQueryEvent.ChatProfile query = (MemberCompositeQueryEvent.ChatProfile) event;
            query.complete(Optional.empty());
        };

        // When & Then
        MemberChatQueryService chatQueryService = new MemberChatQueryService(null, null, null, publisher);
        assertThatThrownBy(() -> chatQueryService.findChatProfile(memberId))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(MemberErrorCode.BASIC_INFO_NOT_FOUND));
    }
}
