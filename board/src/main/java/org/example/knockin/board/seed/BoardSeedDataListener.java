package org.example.knockin.board.seed;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.board.entity.RoommateBoard;
import org.example.knockin.board.entity.RoommateBoardFile;
import org.example.knockin.board.entity.RoommateBoardInterest;
import org.example.knockin.board.entity.RoommateBoardOption;
import org.example.knockin.board.repository.RoommateBoardFileRepository;
import org.example.knockin.board.repository.RoommateBoardInterestRepository;
import org.example.knockin.board.repository.RoommateBoardOptionRepository;
import org.example.knockin.board.repository.RoommateBoardRepository;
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
public class BoardSeedDataListener {

    private final RoommateBoardRepository roommateBoardRepository;
    private final RoommateBoardOptionRepository roommateBoardOptionRepository;
    private final RoommateBoardFileRepository roommateBoardFileRepository;
    private final RoommateBoardInterestRepository roommateBoardInterestRepository;

    @EventListener
    public void handle(SeedDataEvents.CreateBoards event) {
        SeedDataEvents.Members members = event.getMembers();
        SeedDataEvents.RoomIds room = event.getRoom();
        Long regionId = event.getRegionId();
        Long fileId = event.getFileId();

        RoommateBoard board1 = RoommateBoard.builder()
                .memberId(members.firstUserId())
                .title("강남역 인근 깔끔한 원룸 룸메 구합니다!")
                .contents("채광 좋고 조용한 원룸입니다. 함께 깨끗하게 쓰실 분 환영해요.")
                .deposit(500)
                .monthlyRent(50)
                .managementCost(5)
                .roomTypeId(room.roomTypeIds().getFirst())
                .regionId(regionId)
                .comeableDateNegotiable(true)
                .comeableDate(LocalDateTime.now().plusDays(7))
                .isDeleted(false)
                .hits(10L)
                .build();
        roommateBoardRepository.save(board1);

        RoommateBoardOption boardOption1 = RoommateBoardOption.builder()
                .roommateBoard(board1)
                .roomExtraOptionId(room.firstOptionId())
                .build();
        RoommateBoardOption boardOption2 = RoommateBoardOption.builder()
                .roommateBoard(board1)
                .roomExtraOptionId(room.secondOptionId())
                .build();
        roommateBoardOptionRepository.saveAll(List.of(boardOption1, boardOption2));

        roommateBoardFileRepository.save(RoommateBoardFile.builder().roommateBoard(board1).fileId(fileId).isThumbnail(true).build());
        roommateBoardInterestRepository.save(RoommateBoardInterest.builder().memberId(members.secondUserId()).roommateBoard(board1).isDeleted(false).build());

        RoommateBoard board2 = RoommateBoard.builder()
                .memberId(members.firstUserId())
                .title("강남역 인근 깔끔한 원룸 룸메 구합니다!")
                .contents("채광 좋고 조용한 원룸입니다. 함께 깨끗하게 쓰실 분 환영해요.")
                .deposit(500)
                .monthlyRent(50)
                .managementCost(5)
                .roomTypeId(room.roomTypeIds().getFirst())
                .regionId(regionId)
                .comeableDateNegotiable(true)
                .comeableDate(LocalDateTime.now().plusDays(7))
                .isDeleted(false)
                .hits(10L)
                .build();
        roommateBoardRepository.save(board2);

        RoommateBoardOption boardOption3 = RoommateBoardOption.builder()
                .roommateBoard(board2)
                .roomExtraOptionId(room.firstOptionId())
                .build();
        RoommateBoardOption boardOption4 = RoommateBoardOption.builder()
                .roommateBoard(board2)
                .roomExtraOptionId(room.secondOptionId())
                .build();

        roommateBoardOptionRepository.saveAll(List.of(boardOption3, boardOption4));

        event.complete(new SeedDataEvents.BoardIds(board1.getId(), board2.getId()));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadBoards event) {
        List<Long> memberIds = event.getMemberIds();
        List<Long> regionIds = event.getRegionIds();
        SeedDataEvents.RoomIds room = event.getRoom();
        Long supportMemberId = event.getSupportMemberId();
        Long boardFileId = event.getBoardFileId();

        int recordCount = memberIds.size();
        List<Long> roomTypeIds = room.roomTypeIds();

        List<RoommateBoard> boards = new ArrayList<>(recordCount);
        List<RoommateBoardOption> boardOptions = new ArrayList<>(recordCount * 2);
        List<RoommateBoardFile> boardFiles = new ArrayList<>(recordCount);
        List<RoommateBoardInterest> boardInterests = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            RoommateBoard board = RoommateBoard.builder()
                    .memberId(memberIds.get(i))
                    .title("부하 테스트 게시글 " + (i + 1))
                    .contents("nGrinder 목록 및 검색 부하 테스트용으로 생성된 게시글입니다. " + (i + 1))
                    .deposit(300 + i % 20 * 50)
                    .monthlyRent(30 + i % 10 * 5)
                    .managementCost(5 + i % 5)
                    .roomTypeId(roomTypeIds.get(i % roomTypeIds.size()))
                    .regionId(regionIds.get(i % regionIds.size()))
                    .comeableDateNegotiable(i % 2 == 0)
                    .comeableDate(LocalDateTime.now().plusDays(i % 90 + 1))
                    .isDeleted(false)
                    .hits((long) (i % 1000))
                    .build();
            boards.add(board);
            boardOptions.add(RoommateBoardOption.builder().roommateBoard(board).roomExtraOptionId(room.firstOptionId()).build());
            boardOptions.add(RoommateBoardOption.builder().roommateBoard(board).roomExtraOptionId(room.secondOptionId()).build());
            boardFiles.add(RoommateBoardFile.builder().roommateBoard(board).fileId(boardFileId).isThumbnail(true).build());
            boardInterests.add(RoommateBoardInterest.builder().memberId(supportMemberId).roommateBoard(board).isDeleted(false).build());
        }

        roommateBoardRepository.saveAll(boards);
        roommateBoardOptionRepository.saveAll(boardOptions);
        roommateBoardFileRepository.saveAll(boardFiles);
        roommateBoardInterestRepository.saveAll(boardInterests);

        event.complete(boards.stream().map(RoommateBoard::getId).toList());
    }
}
