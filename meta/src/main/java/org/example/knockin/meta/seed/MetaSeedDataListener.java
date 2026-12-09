package org.example.knockin.meta.seed;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.seed.SeedDataEvents;
import org.example.knockin.meta.entity.AppVersion;
import org.example.knockin.meta.entity.AuthEmail;
import org.example.knockin.meta.entity.Faq;
import org.example.knockin.meta.entity.File;
import org.example.knockin.meta.entity.FileType;
import org.example.knockin.meta.entity.PlatformType;
import org.example.knockin.meta.entity.Region;
import org.example.knockin.meta.entity.Search;
import org.example.knockin.meta.entity.UpdateType;
import org.example.knockin.meta.repository.AppVersionRepository;
import org.example.knockin.meta.repository.AuthEmailRepository;
import org.example.knockin.meta.repository.FaqRepository;
import org.example.knockin.meta.repository.FileRepository;
import org.example.knockin.meta.repository.RegionRepository;
import org.example.knockin.meta.repository.SearchRepository;
import org.example.knockin.verification.entity.AuthenticationType;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class MetaSeedDataListener {

    private final RegionRepository regionRepository;
    private final AppVersionRepository appVersionRepository;
    private final AuthEmailRepository authEmailRepository;
    private final FaqRepository faqRepository;
    private final SearchRepository searchRepository;
    private final FileRepository fileRepository;

    @EventListener
    public void handle(SeedDataEvents.CreateMetadata event) {
        Region seoul = Region.builder().name("서울특별시").scope(1).parent(null).build();
        Region gyeonggi = Region.builder().name("경기도").scope(1).parent(null).build();
        regionRepository.saveAll(List.of(seoul, gyeonggi));

        List<Region> level2Districts = new ArrayList<>();
        List<Region> level3Towns = new ArrayList<>();

        String[] seoulGuList = {"강남구", "마포구", "송파구", "서초구", "성동구", "종로구", "영등포구", "용산구"};
        String[][] seoulDongList = {
                {"역삼동", "삼성동", "청담동", "논현동"},
                {"서교동", "합정동", "망원동", "연남동"},
                {"잠실동", "문정동", "가락동", "방이동"},
                {"반포동", "방배동", "서초동", "양재동"},
                {"성수동", "옥수동", "왕십리동", "마장동"},
                {"혜화동", "명륜동", "삼청동", "평창동"},
                {"여의도동", "당산동", "문래동", "신길동"},
                {"이태원동", "한남동", "이촌동", "후암동"}
        };

        for (int i = 0; i < seoulGuList.length; i++) {
            Region gu = Region.builder().name(seoulGuList[i]).scope(2).parent(seoul).build();
            level2Districts.add(gu);
        }

        String[] gyeonggiSiList = {"수원시 영통구", "성남시 분당구", "고양시 일산동구", "용인시 수지구", "안양시 동안구", "부천시", "남양주시", "화성시"};
        String[][] gyeonggiDongList = {
                {"영통동", "망포동", "매탄동", "이의동"},
                {"삼평동", "서현동", "정자동", "야탑동"},
                {"장항동", "마두동", "백석동", "식사동"},
                {"풍덕천동", "죽전동", "동천동", "상현동"},
                {"범계동", "평촌동", "관양동", "호계동"},
                {"중동", "상동", "심곡동", "소사본동"},
                {"다산동", "별내동", "와부읍", "진접읍"},
                {"동탄동", "향남읍", "봉담읍", "새솔동"}
        };

        for (int i = 0; i < gyeonggiSiList.length; i++) {
            Region si = Region.builder().name(gyeonggiSiList[i]).scope(2).parent(gyeonggi).build();
            level2Districts.add(si);
        }
        regionRepository.saveAll(level2Districts);

        for (int i = 0; i < seoulGuList.length; i++) {
            Region parentGu = level2Districts.get(i);
            for (int j = 0; j < 4; j++) {
                level3Towns.add(Region.builder().name(seoulDongList[i][j]).scope(3).parent(parentGu).build());
            }
        }
        for (int i = 0; i < gyeonggiSiList.length; i++) {
            Region parentSi = level2Districts.get(i + seoulGuList.length);
            for (int j = 0; j < 4; j++) {
                level3Towns.add(Region.builder().name(gyeonggiDongList[i][j]).scope(3).parent(parentSi).build());
            }
        }
        regionRepository.saveAll(level3Towns);

        AppVersion androidVersion = AppVersion.builder()
                .platformType(PlatformType.ANDROID)
                .version("1.0.0")
                .minVersion("1.0.0")
                .updateType(UpdateType.SELECT)
                .isDeleted(false)
                .build();
        AppVersion iosVersion = AppVersion.builder()
                .platformType(PlatformType.IOS)
                .version("1.0.0")
                .minVersion("1.0.0")
                .updateType(UpdateType.SELECT)
                .isDeleted(false)
                .build();
        appVersionRepository.saveAll(List.of(androidVersion, iosVersion));

        // 2. 인증 이메일 도메인 (AuthEmail)
        AuthEmail univEmail = AuthEmail.builder()
                .domain("univ.ac.kr")
                .name("대학교 공통")
                .dtype(AuthenticationType.STUDENT)
                .isDeleted(false)
                .build();
        AuthEmail companyEmail = AuthEmail.builder()
                .domain("company.com")
                .name("일반 기업")
                .dtype(AuthenticationType.COMPANY)
                .isDeleted(false)
                .build();
        authEmailRepository.saveAll(List.of(univEmail, companyEmail));

        File profilePic = File.builder()
                .type(FileType.USER_PROFILE_IMAGE)
                .originalFileName("https://i.pinimg.com/736x/81/58/be/8158be42360c6264c1688d300a0fb8b0.jpg")
                .savedFileName("https://i.pinimg.com/736x/81/58/be/8158be42360c6264c1688d300a0fb8b0.jpg")
                .fileExt("jpg")
                .isDeleted(false)
                .build();
        File boardPic = File.builder()
                .type(FileType.ROOMMATE_BOARD_IMAGE)
                .originalFileName("https://i.pinimg.com/736x/81/58/be/8158be42360c6264c1688d300a0fb8b0.jpg")
                .savedFileName("https://i.pinimg.com/736x/81/58/be/8158be42360c6264c1688d300a0fb8b0.jpg")
                .fileExt("jpg")
                .isDeleted(false)
                .build();
        File roomTypePic = File.builder()
                .type(FileType.ETC)
                .originalFileName("https://i.pinimg.com/736x/81/58/be/8158be42360c6264c1688d300a0fb8b0.jpg")
                .savedFileName("https://i.pinimg.com/736x/81/58/be/8158be42360c6264c1688d300a0fb8b0.jpg")
                .fileExt("jpg")
                .isDeleted(false)
                .build();
        File extraOptionPic = File.builder()
                .type(FileType.ETC)
                .originalFileName("https://velog.velcdn.com/images/sdb016/post/47181c7c-1156-4182-a638-e0ad0b03a3d3/test")
                .savedFileName("https://i.pinimg.com/736x/81/58/be/8158be42360c6264c1688d300a0fb8b0.jpg")
                .fileExt("jpg")
                .isDeleted(false)
                .build();
        File lifePatternPic = File.builder()
                .type(FileType.ETC)
                .originalFileName("https://i.pinimg.com/736x/81/58/be/8158be42360c6264c1688d300a0fb8b0.jpg")
                .savedFileName("https://i.pinimg.com/736x/81/58/be/8158be42360c6264c1688d300a0fb8b0.jpg")
                .fileExt("jpg")
                .isDeleted(false)
                .build();
        File chatRoomPic = File.builder()
                .type(FileType.CHAT_ROOM_IMAGE)
                .originalFileName("https://i.pinimg.com/736x/81/58/be/8158be42360c6264c1688d300a0fb8b0.jpg")
                .savedFileName("https://i.pinimg.com/736x/81/58/be/8158be42360c6264c1688d300a0fb8b0.jpg")
                .fileExt("jpg")
                .isDeleted(false)
                .build();
        fileRepository.saveAll(List.of(profilePic, boardPic, roomTypePic, extraOptionPic, lifePatternPic, chatRoomPic));

        var files = new SeedDataEvents.Files(profilePic.getId(), boardPic.getId(), roomTypePic.getId(),
                extraOptionPic.getId(), lifePatternPic.getId(), chatRoomPic.getId());

        event.complete(new SeedDataEvents.Metadata(seoul.getId(), level3Towns.stream().map(Region::getId).toList(), files));
    }

    @EventListener
    public void handle(SeedDataEvents.CreateMemberMetadata event) {
        var members = event.getMembers();

        Faq faq1 = Faq.builder()
                .title("룸메이트 매칭 서비스 이용 방법")
                .contents("룸메이트 게시글을 작성하고 원하는 조건의 룸메이트와 채팅을 신청해보세요.")
                .memberId(members.adminId())
                .sort(1)
                .isDeleted(false)
                .build();
        Faq faq2 = Faq.builder()
                .title("신원 인증은 어떻게 하나요?")
                .contents("학생증 또는 재직증명서를 첨부하여 인증 신청 시 관리자 확인 후 인증이 완료됩니다.")
                .memberId(members.adminId())
                .sort(2)
                .isDeleted(false)
                .build();
        faqRepository.saveAll(List.of(faq1, faq2));

        Search search2 = Search.builder().memberId(members.firstUserId()).keyword("원룸").build();
        Search search3 = Search.builder().memberId(members.secondUserId()).keyword("강남역").build();
        Search search4 = Search.builder().memberId(members.secondUserId()).keyword("판교").build();
        Search search1 = Search.builder().memberId(members.firstUserId()).keyword("강남역").build();
        Search search5 = Search.builder().memberId(members.secondUserId()).keyword("역삼동").build();
        searchRepository.saveAll(List.of(search1, search2, search3, search4, search5));

        event.complete(true);
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadMemberMetadata event) {
        var memberIds = event.getMemberIds();
        var adminId = event.getAdminId();

        int recordCount = memberIds.size();

        List<Search> searches = new ArrayList<>(recordCount);

        List<Faq> faqs = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            searches.add(Search.builder().memberId(memberIds.get(i)).keyword("부하테스트 " + (i + 1)).build());
            faqs.add(Faq.builder()
                    .title("부하 테스트 FAQ " + (i + 1))
                    .contents("nGrinder FAQ 조회 테스트 데이터입니다. " + (i + 1))
                    .memberId(adminId).sort(i + 1).isDeleted(false).build());
        }

        searchRepository.saveAll(searches);

        faqRepository.saveAll(faqs);

        event.complete(true);
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadMetadata event) {
        var recordCount = event.getRecordCount();

        Region parentRegion = regionRepository.findAll().stream()
                .filter(region -> region.getScope() == 2)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Load test seed requires a level-2 region"));

        List<Region> regions = new ArrayList<>(recordCount);

        List<AppVersion> appVersions = new ArrayList<>(recordCount);
        List<AuthEmail> authEmails = new ArrayList<>(recordCount);
        List<File> files = new ArrayList<>(recordCount);

        for (int i = 1; i <= recordCount; i++) {
            regions.add(Region.builder().name("부하테스트 지역 " + i).scope(3).parent(parentRegion).build());
            appVersions.add(AppVersion.builder().platformType(i % 2 == 0 ? PlatformType.ANDROID : PlatformType.IOS)
                    .version("1.0." + i).minVersion("1.0.0").updateType(UpdateType.SELECT).isDeleted(false).build());
            authEmails.add(AuthEmail.builder().domain("loadtest" + i + ".example.com")
                    .name("부하 테스트 인증 도메인 " + i)
                    .dtype(i % 2 == 0 ? AuthenticationType.STUDENT : AuthenticationType.COMPANY)
                    .isDeleted(false).build());
            files.add(File.builder().type(FileType.ETC)
                    .originalFileName("load-test-" + i + ".jpg")
                    .savedFileName("load-test-" + i + ".jpg")
                    .fileExt("jpg").isDeleted(false).build());
        }

        regionRepository.saveAll(regions);

        appVersionRepository.saveAll(appVersions);
        authEmailRepository.saveAll(authEmails);
        fileRepository.saveAll(files);

        event.complete(files.stream().map(File::getId).toList());
    }
}
