package org.example.knockin.declaration.service.impl;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.declaration.entity.DeclarationType;
import org.example.knockin.declaration.entity.MemberDeclaration;
import org.example.knockin.declaration.entity.RoommateBoardDeclaration;
import org.example.knockin.declaration.repository.MemberDeclarationRepository;
import org.example.knockin.declaration.repository.RoommateBoardDeclarationRepository;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class DeclarationSeedDataService {

    private final MemberDeclarationRepository memberDeclarationRepository;
    private final RoommateBoardDeclarationRepository roommateBoardDeclarationRepository;

    public Boolean createDeclarations(SeedDataEvents.Members members, SeedDataEvents.BoardIds boards) {

        memberDeclarationRepository.save(MemberDeclaration.builder().reporterId(members.firstUserId()).reportedId(members.secondUserId()).reason("불쾌한 채팅 메세지").declarationType(DeclarationType.PENDING).build());

        roommateBoardDeclarationRepository.save(RoommateBoardDeclaration.builder().memberId(members.secondUserId()).roommateBoardId(boards.firstId()).reason("허위 매물 등록 의심").declarationType(DeclarationType.PENDING).build());

        roommateBoardDeclarationRepository.save(RoommateBoardDeclaration.builder().memberId(members.secondUserId()).roommateBoardId(boards.secondId()).reason("허위 매물 등록 의심").declarationType(DeclarationType.PENDING).build());

        return true;
    }

    public Boolean createLoadDeclarations(List<Long> memberIds, List<Long> boardIds, Long supportMemberId) {

        int recordCount = memberIds.size();

        List<MemberDeclaration> memberDeclarations = new ArrayList<>(recordCount);
        List<RoommateBoardDeclaration> boardDeclarations = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            memberDeclarations.add(MemberDeclaration.builder()
                    .reporterId(memberIds.get(i)).reportedId(supportMemberId).reason("부하 테스트 신고 " + (i + 1))
                    .declarationType(DeclarationType.PENDING).build());
            boardDeclarations.add(RoommateBoardDeclaration.builder()
                    .memberId(supportMemberId).roommateBoardId(boardIds.get(i)).reason("부하 테스트 게시글 신고 " + (i + 1))
                    .declarationType(DeclarationType.PENDING).build());
        }

        memberDeclarationRepository.saveAll(memberDeclarations);
        roommateBoardDeclarationRepository.saveAll(boardDeclarations);

        return true;
    }

}
