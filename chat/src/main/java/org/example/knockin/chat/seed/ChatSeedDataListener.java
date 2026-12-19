package org.example.knockin.chat.seed;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.chat.dto.MessageType;
import org.example.knockin.chat.entity.ChatRoomFile;
import org.example.knockin.chat.entity.ChatRoomMember;
import org.example.knockin.chat.entity.ChatRoomMessage;
import org.example.knockin.chat.entity.ChattingRequired;
import org.example.knockin.chat.entity.ChattingRequiredStatus;
import org.example.knockin.chat.entity.ChattingRoom;
import org.example.knockin.chat.entity.ChattingScore;
import org.example.knockin.chat.repository.ChatRoomFileRepository;
import org.example.knockin.chat.repository.ChatRoomMemberRepository;
import org.example.knockin.chat.repository.ChatRoomMessageRepository;
import org.example.knockin.chat.repository.ChattingRequiredRepository;
import org.example.knockin.chat.repository.ChattingRoomRepository;
import org.example.knockin.chat.repository.ChattingScoreRepository;
import org.example.knockin.global.seed.SeedDataEvents;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class ChatSeedDataListener {

    private final ChattingRequiredRepository chattingRequiredRepository;
    private final ChattingRoomRepository chattingRoomRepository;
    private final ChatRoomMemberRepository chatRoomMemberRepository;
    private final ChatRoomMessageRepository chatRoomMessageRepository;
    private final ChatRoomFileRepository chatRoomFileRepository;
    private final ChattingScoreRepository chattingScoreRepository;

    @EventListener
    public void handle(SeedDataEvents.CreateChats event) {
        SeedDataEvents.Members members = event.getMembers();
        Long boardId = event.getBoardId();
        Long chatFileId = event.getChatFileId();
        SeedDataEvents.LifeDegreeIds degrees = event.getDegrees();

        ChattingRequired chatReq = ChattingRequired.builder()
                .requesterId(members.secondUserId())
                .requesteeId(members.firstUserId())
                .roommateBoardId(boardId)
                .status(ChattingRequiredStatus.ACCEPTED)
                .build();
        chattingRequiredRepository.save(chatReq);

        ChattingRoom chatRoom = ChattingRoom.builder()
                .chattingRequired(chatReq)
                .build();
        chattingRoomRepository.save(chatRoom);

        ChatRoomMember mem1 = ChatRoomMember.of(chatRoom, members.firstUserId());
        ChatRoomMember mem2 = ChatRoomMember.of(chatRoom, members.secondUserId());
        chatRoomMemberRepository.saveAll(List.of(mem1, mem2));

        ChatRoomMessage msg1 = ChatRoomMessage.builder()
                .chattingRoom(chatRoom)
                .memberId(members.secondUserId())
                .contents("안녕하세요! 강남역 게시글 보고 문의드립니다.")
                .type(MessageType.TEXT)
                .isRead(true)
                .build();
        ChatRoomMessage msg2 = ChatRoomMessage.builder()
                .chattingRoom(chatRoom)
                .memberId(members.firstUserId())
                .contents("네 안녕하세요! 언제 보러 오시겠어요?")
                .type(MessageType.TEXT)
                .isRead(false)
                .build();
        chatRoomMessageRepository.saveAll(List.of(msg1, msg2));

        chatRoomFileRepository.save(ChatRoomFile.builder().chatRoomMessage(msg1).fileId(chatFileId).build());
        ChattingScore chattingScore = chattingScoreRepository.save(ChattingScore.builder().chattingRequired(chatReq).memberLifePatternLogDegreeId(degrees.memberPatternId()).preferenceConditionLogDegreeId(degrees.preferenceId()).preferenceConditionWeightLogDegreeId(degrees.preferenceWeightId()).score(90).build());

        event.complete(new SeedDataEvents.ChatIds(chatReq.getId(), chatRoom.getId(), chattingScore.getId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadChats event) {
        List<Long> memberIds = event.getMemberIds();
        List<Long> boardIds = event.getBoardIds();
        Long supportMemberId = event.getSupportMemberId();
        Long chatFileId = event.getChatFileId();
        List<SeedDataEvents.LifeDegreeIds> degrees = event.getDegrees();

        int recordCount = memberIds.size();

        List<ChattingRequired> chattingRequirements = new ArrayList<>(recordCount);
        List<ChattingRoom> chattingRooms = new ArrayList<>(recordCount);
        List<ChatRoomMember> chatRoomMembers = new ArrayList<>(recordCount * 2);
        List<ChatRoomMessage> chatMessages = new ArrayList<>(recordCount * 2);
        List<ChatRoomFile> chatRoomFiles = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            ChattingRequired chattingRequired = ChattingRequired.builder()
                    .requesterId(memberIds.get(i))
                    .requesteeId(supportMemberId)
                    .roommateBoardId(boardIds.get(i))
                    .status(ChattingRequiredStatus.ACCEPTED)
                    .build();
            chattingRequirements.add(chattingRequired);
            ChattingRoom chattingRoom = ChattingRoom.builder().chattingRequired(chattingRequired).build();
            chattingRooms.add(chattingRoom);
            chatRoomMembers.add(ChatRoomMember.of(chattingRoom, memberIds.get(i)));
            chatRoomMembers.add(ChatRoomMember.of(chattingRoom, supportMemberId));
            ChatRoomMessage firstMessage = ChatRoomMessage.builder()
                    .chattingRoom(chattingRoom)
                    .memberId(memberIds.get(i))
                    .contents("부하 테스트 메시지 " + (i + 1) + "-1")
                    .type(MessageType.TEXT)
                    .isRead(true)
                    .build();
            ChatRoomMessage secondMessage = ChatRoomMessage.builder()
                    .chattingRoom(chattingRoom)
                    .memberId(supportMemberId)
                    .contents("부하 테스트 메시지 " + (i + 1) + "-2")
                    .type(MessageType.TEXT)
                    .isRead(false)
                    .build();
            chatMessages.add(firstMessage);
            chatMessages.add(secondMessage);
            chatRoomFiles.add(ChatRoomFile.builder().chatRoomMessage(firstMessage).fileId(chatFileId).build());
        }

        chattingRequiredRepository.saveAll(chattingRequirements);
        chattingRoomRepository.saveAll(chattingRooms);
        chatRoomMemberRepository.saveAll(chatRoomMembers);
        chatRoomMessageRepository.saveAll(chatMessages);
        chatRoomFileRepository.saveAll(chatRoomFiles);

        List<ChattingScore> chattingScores = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            SeedDataEvents.LifeDegreeIds row = degrees.get(i);
            chattingScores.add(ChattingScore.builder().chattingRequired(chattingRequirements.get(i))
                    .memberLifePatternLogDegreeId(row.memberPatternId())
                    .preferenceConditionLogDegreeId(row.preferenceId())
                    .preferenceConditionWeightLogDegreeId(row.preferenceWeightId())
                    .score(50 + i % 51).build());
        }

        chattingScoreRepository.saveAll(chattingScores);

        List<SeedDataEvents.ChatIds> chatIds = new ArrayList<>(recordCount);
        for (int i = 0; i < recordCount; i++) {
            chatIds.add(new SeedDataEvents.ChatIds(chattingRequirements.get(i).getId(), chattingRooms.get(i).getId(),
                    chattingScores.get(i).getId()));
        }

        event.complete(List.copyOf(chatIds));
    }
}
