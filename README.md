# 🚪 KnockIn (프로그라피 11기 1팀 백엔드)

> **"나와 딱 맞는 룸메이트를 쉽고 빠르게"**  
> 프로그라피 11기 1팀의 룸메이트 매칭 서비스 **KnockIn** 백엔드 애플리케이션 레포지토리입니다.

Java 21 / Spring Boot 기반 **Gradle 멀티모듈 애플리케이션**입니다. 기능별 모듈이 엔터티와 비즈니스 로직을 소유하고, 모듈 간 작업은 Spring 애플리케이션 이벤트로 연결합니다. 루트 프로젝트가 모든 모듈을 조립해 **하나의 Spring Boot 애플리케이션과 하나의 DB**로 실행합니다.

## 🛠️ Tech Stack (기술 스택)

버전은 현재 [build.gradle](build.gradle), 각 모듈의 `build.gradle`, [Gradle Wrapper](gradle/wrapper/gradle-wrapper.properties) 기준입니다.

| 영역 | 구성 |
| --- | --- |
| Language / Framework | Java 21, Spring Boot 4.0.5 |
| Build | Gradle Wrapper 9.4.1, Java Library 멀티모듈 |
| Database | PostgreSQL / Supabase (운영), H2 PostgreSQL 모드 (test 프로필) |
| Persistence | Spring Data JPA, QueryDSL 6.11 (`io.github.openfeign.querydsl`) |
| Authentication | Spring Security, OAuth2 Client, Kakao / Apple, JWT (`jjwt 0.12.6`) |
| Real-time | WebSocket / STOMP, SSE (`SseEmitter`) |
| Push / Email | Firebase Admin SDK 9.9.0, Resend 4.11.0, Svix 1.44.0 |
| File storage | Cloudflare R2, AWS S3 SDK 2.28.23 |
| API documentation | Springdoc OpenAPI Starter WebMVC UI 2.8.0 |
| External calls / Monitoring | OpenFeign, Resilience4j, Actuator, Prometheus |
| Test | JUnit, Mockito, H2, JaCoCo |
| Deployment | GitHub Actions 수동 실행 워크플로, AWS EC2, git-crypt |

## 📌 Key Features (주요 기능)

- **룸메이트 탐색·매칭**: 방·지역·예산·생활패턴 조건 조회, 생활패턴과 선호도 기반 적합도 계산, 관심 회원·차단 관계 반영
- **프로필·생활패턴**: 기본 프로필, 방 제공/구하기 프로필, 생활패턴·선호조건·가중치 및 변경 이력 관리
- **채팅**: STOMP 기반 1:1 채팅, 채팅 요청·입장·퇴장, 이미지 메시지, 룸메이트 요청 상태 전달
- **매칭 후 공동생활**: 룸메이트 요청·수락·거절·취소, 하우스룰, 공유 캘린더, 반복·예외 일정, 카테고리·색상 관리
- **인증**: Kakao / Apple OAuth2 로그인·연동 해제, JWT Access Token 인증, 이메일 인증번호 발급·확인
- **알림**: SSE 인앱 알림, FCM 푸시, 수신 설정, 읽음 처리
- **백오피스**: 회원·게시글 신고 처리, 인증 승인, 공지·FAQ·약관·메타데이터 관리
- **배치**: 탈퇴 회원 관련 데이터 정리 스케줄러와 Spring Batch 작업

## 🏛️ System Architecture

운영 구성은 EC2의 Spring Boot 애플리케이션, Supabase PostgreSQL, Cloudflare R2 및 외부 인증·메시징 서비스로 구성됩니다.

![KnockIn 백엔드 시스템 구성](docs/images/knockin-backend-architecture.svg)

```mermaid
flowchart LR
    CLIENT["Client / Backoffice"]
    APP["Spring Boot application<br/>REST · STOMP · SSE"]
    DB[("Supabase / PostgreSQL")]
    R2["Cloudflare R2"]
    OAUTH["Kakao / Apple"]
    FCM["Firebase FCM"]
    EMAIL["Resend / Svix"]
    METRICS["Prometheus metrics"]

    CLIENT <-->|HTTPS / STOMP / SSE| APP
    APP <-->|JPA / QueryDSL| DB
    APP <-->|S3 SDK| R2
    APP <-->|OAuth2| OAUTH
    APP -->|Push| FCM
    APP <-->|Email / Webhook| EMAIL
    APP -->|Actuator| METRICS
```

## 🧩 Multi-module Architecture (멀티모듈 구조)

### 모듈 구성과 책임

[settings.gradle](settings.gradle)에 **16개 하위 모듈**이 등록되어 있습니다. 루트 프로젝트는 실행 진입점·설정 리소스·통합 테스트를 두고, 기능 구현은 각 모듈에 배치합니다.

| 모듈 | 주요 책임 |
| --- | --- |
| 루트 `KnockIn` | `KnockInApplication`, 실행 설정, 모듈 조립, `bootJar`, 통합 테스트·커버리지 집계 |
| `common` | 모듈 간 이벤트 계약, 공유 DTO·조회 결과·enum, 공통 API·예외·기반 엔터티 |
| `global` | Security / OAuth2 / JWT, 외부 서비스·JPA·WebSocket 설정, 공통 런타임 처리, 배치·스케줄러 |
| `member` | 회원·상태·기본 프로필·공개 범위·차단·관심 회원, 회원 복합 조회 조합 |
| `life` | 생활패턴·선호조건·가중치, 현재 값과 변경 이력 |
| `room` | 방 제공/구하기 프로필, 방 유형·추가 옵션 |
| `mate` | 룸메이트 매칭·요청, 매칭 관계·점수, 하우스룰·캘린더 |
| `board` | 룸메이트 게시글, 관심·첨부 파일·옵션 |
| `chat` | 채팅 요청·채팅방·참여자·메시지·파일·점수 |
| `alarm` | 알림 저장·설정, SSE·FCM, 도메인 이벤트에 대한 알림 처리 |
| `agreement` | 약관·약관 이력·회원 동의 |
| `verification` | 학생·직장인 이메일 인증, 인증 승인, 메일·웹훅 처리 |
| `declaration` | 회원·게시글 신고 및 처리 상태 |
| `inquiry` | 문의·문의 분류·답변 |
| `meta` | 파일 메타데이터·업로드, 지역·검색·FAQ·앱 버전·인증 이메일 도메인 |
| `payment` | 결제·포인트·포인트 이력 엔터티와 초기 데이터 |
| `util` | 매칭 적합도 계산, 백오피스 요청 조합 |

### Gradle 의존 관계

아래 화살표는 **프로덕션 코드의 Gradle 프로젝트 의존성**입니다. 묶음 안에 있는 각 모듈에 같은 의존성이 적용됩니다.

```mermaid
flowchart TB
    ROOT["루트 KnockIn<br/>실행·설정·모듈 조립"]
    WITH_GLOBAL["member · life · board<br/>chat · mate · room"]
    COMMON_ONLY["alarm · agreement · declaration · inquiry<br/>meta · payment · util · verification"]
    GLOBAL["global<br/>인증·설정·배치·런타임 공통 기능"]
    COMMON["common<br/>이벤트 계약·공유 타입"]

    ROOT --> WITH_GLOBAL
    ROOT --> COMMON_ONLY
    ROOT --> GLOBAL
    ROOT --> COMMON
    WITH_GLOBAL --> GLOBAL
    WITH_GLOBAL --> COMMON
    COMMON_ONLY --> COMMON
    GLOBAL --> COMMON
```

- 모든 기능 모듈은 `common`에 의존합니다. `member`, `life`, `board`, `chat`, `mate`, `room`은 `global`도 참조합니다.
- 기능 모듈끼리 프로덕션 코드의 Gradle 의존성을 직접 연결하지 않습니다. `member → room/life/mate/meta`, `life → meta` 직접 의존성도 없습니다.
- `util`의 `testImplementation project(':life')`는 테스트에만 사용하는 별도 의존성입니다.
- 기능 모듈은 자신의 엔터티·Repository를 소유합니다. 다른 모듈의 데이터는 ID와 공유 계약을 통해 요청합니다.
- `File` 엔터티는 `meta` 모듈의 `org.example.knockin.meta.entity.File`에 있습니다. 파일을 사용하는 모듈은 파일 ID를 보관하고 이벤트로 파일명을 조회합니다.

### 이벤트 기반 협력 흐름

조회에는 `SynchronousQueryEvent<T>`를 사용합니다. 호출자가 이벤트를 발행하면 대상 리스너가 서비스를 호출하고, 서비스가 Repository를 통해 조회한 결과를 `event.complete(...)`로 반환합니다.

```mermaid
sequenceDiagram
    participant M as member Service
    participant P as ApplicationEventPublisher
    participant L as room EventListener
    participant S as room Service
    participant R as room Repository
    participant D as Database

    M->>P: RoomProfileIdsQueryEvent(memberIds)
    P->>L: 동기 이벤트 전달
    L->>S: findProfileIds(memberIds)
    S->>R: 프로필 조회
    R->>D: JPA / QueryDSL
    D-->>R: 조회 결과
    R-->>S: 프로필 데이터
    S-->>L: 공유 응답 타입
    L->>L: event.complete(result)
    L-->>P: 리스너 반환
    P-->>M: publishEvent 반환
    M->>M: 이벤트 결과로 응답 조합
```

| 구분 | 현재 처리 방식 |
| --- | --- |
| 동기 조회 | `SynchronousQueryEvent<T>` 발행 → 리스너 → 서비스 → Repository → 결과 반환 |
| 동기 변경 요청 | 처리 완료를 확인하는 이벤트 계약을 사용해 저장·삭제 등 모듈 간 작업 연결 |
| 커밋 이후 처리 | 채팅 메시지 전송, 일부 계정·인증 알림, 검색 이력 등에 `@TransactionalEventListener(AFTER_COMMIT)` 사용 |
| 비동기 작업 | FCM 발송, 검색 이력 처리 등 일부 경로에 `@Async` 사용 |

이 구조는 **이벤트 기반 협력을 사용하는 모듈러 모놀리스**입니다. 모듈은 하나의 JVM과 DB에서 실행되며, 동기 조회는 호출 스레드에서 결과를 기다립니다. 외부 메시지 브로커를 통한 독립 서비스 간 통신이나 모든 이벤트의 비동기 처리를 전제로 하지 않습니다. 리스너는 서비스를 주입받고 실제 DB 조회는 Repository에서 수행합니다.

예를 들어 `MemberCompositeQueryService`는 회원 정보를 직접 조회한 뒤 `room`, `life`, `mate`, `meta`의 이벤트 응답으로 화면 데이터를 조합합니다. 매칭 후보는 DB의 무작위 정렬과 요청 수 제한을 적용하고, 룸 프로필이 없는 후보가 있으면 부족분을 추가 조회합니다.

## 📊 Database & Entity Relationships

### 엔터티·테이블 현황

현재 소스에는 **77개 JPA 엔터티**가 있으며, 아래는 엔터티 매핑 기준의 **77개 테이블 목록**입니다. `common`, `global`, `util`과 루트에는 독립된 JPA 엔터티가 없습니다. `@MappedSuperclass`, enum, 임베디드 ID 및 Spring Batch 등의 프레임워크 관리 테이블은 이 수에 포함하지 않습니다.

운영 DB를 직접 조회한 목록이 아니라 현재 코드의 매핑을 정리한 것입니다. 운영 프로필은 `ddl-auto=none`, test 프로필은 `create-drop`을 사용합니다.

| 소유 모듈 | 개수 | 테이블 |
| --- | ---: | --- |
| `agreement` | 4 | `agreement`, `agreement_log`, `agreement_type`, `member_agreement` |
| `alarm` | 7 | `alarm`, `alarm_setting`, `chatting_required_alarm`, `notification`, `notification_alarm`, `roommate_calendar_alarm`, `roommate_matching_required_alarm` |
| `board` | 4 | `roommate_board`, `roommate_board_file`, `roommate_board_interest`, `roommate_board_option` |
| `chat` | 6 | `chat_room_file`, `chat_room_member`, `chat_room_message`, `chatting_required`, `chatting_room`, `chatting_score` |
| `declaration` | 2 | `member_declaration`, `roommate_board_declaration` |
| `inquiry` | 3 | `inquiry`, `inquiry_category`, `inquiry_comment` |
| `life` | 12 | `life_pattern`, `life_pattern_file`, `life_pattern_information`, `member_life_pattern`, `member_life_pattern_log`, `member_life_pattern_log_degree`, `preference_condition`, `preference_condition_log`, `preference_condition_log_degree`, `preference_condition_weight`, `preference_condition_weight_log`, `preference_condition_weight_log_degree` |
| `mate` | 11 | `exclude_roommate_calendar`, `my_roommate`, `repeat_roommate_calendar`, `roommate_calendar`, `roommate_calendar_category`, `roommate_calendar_category_color`, `roommate_calendar_color`, `roommate_calendar_member`, `roommate_house_rule`, `roommate_matching_required`, `roommate_score` |
| `member` | 7 | `basic_information`, `basic_information_file`, `block`, `member`, `member_interest`, `member_privacy`, `state` |
| `meta` | 6 | `app_version`, `auth_email`, `faq`, `file`, `region`, `search` |
| `payment` | 3 | `payment`, `point`, `point_log` |
| `room` | 10 | `offer_room_type`, `room_extra_option`, `room_extra_option_file`, `room_offer_profile`, `room_profile`, `room_seeker_profile`, `room_seeker_profile_region`, `room_type`, `room_type_file`, `seeker_room_type` |
| `verification` | 2 | `authentication`, `authentication_approve` |
| **합계** | **77** | |

`RoommateCalendarMember`는 별도 `@Table` 지정 없이 기본 네이밍 전략에 따라 `roommate_calendar_member`로 매핑됩니다. `Alarm`과 `RoomProfile`은 `JOINED` 상속을 사용하므로 부모·자식 테이블을 각각 집계했습니다.

### 핵심 도메인 관계

아래는 전체 테이블 중 주요 관계를 발췌한 도식입니다. **실선은 모듈 내부 JPA 연관관계, 점선은 다른 모듈을 가리키는 ID 기반 논리 참조**를 표시합니다. 점선은 운영 DB의 FK 존재 여부를 의미하지 않습니다.

```mermaid
flowchart LR
    subgraph MEMBER["member"]
        M["member"]
        B["basic_information"]
        BF["basic_information_file"]
        P["member_privacy"]
        ST["state"]
        M -->|1:N| B
        B -->|1:N| BF
        M -->|0..1 / member_id PK| P
        M -->|0..1 / member_id unique| ST
    end
    subgraph ROOM["room"]
        RP["room_profile"]
        RO["room_offer_profile"]
        RS["room_seeker_profile"]
        RP -->|JOINED / OFFER| RO
        RP -->|JOINED / SEEKER| RS
    end
    subgraph LIFE["life"]
        LP["life_pattern"]
        LI["life_pattern_information"]
        ML["member_life_pattern"]
        PC["preference_condition"]
        LF["life_pattern_file"]
        LP --> LI
        LI --> ML
        LI --> PC
        LP --> LF
    end
    subgraph META["meta"]
        F["file"]
    end
    M -.->|member_id / unique| RP
    M -.->|member_id| ML
    M -.->|member_id| PC
    BF -.->|file_id| F
    LF -.->|file_id| F
```

- `basic_information.member_id`에는 unique 제약이 없어 회원과 기본 정보는 매핑상 1:N입니다. 회원 복합 조회는 최신 ID의 기본 정보·이미지를 사용합니다.
- `room_profile.member_id`에는 unique 제약이 있어 회원당 룸 프로필은 최대 1개입니다. 제공형·구하기형 상세는 같은 부모 PK를 사용하는 상속 테이블입니다.
- 모듈 간 회원·파일·지역 참조는 엔터티 객체 대신 `memberId`, `fileId`, `regionId` 등 ID를 사용합니다.

### 룸메이트·캘린더 관계

캘린더의 색상과 그룹별 카테고리 연결을 포함한 현재 매핑입니다. 여기의 연결선은 `mate` 모듈 내부 엔터티 연관관계를 나타냅니다.

```mermaid
erDiagram
    roommate_matching_required ||--o{ my_roommate : matching_request
    my_roommate ||--o{ roommate_calendar : calendars
    my_roommate ||--o{ roommate_house_rule : house_rules
    roommate_calendar_category ||--o{ roommate_calendar : category
    roommate_calendar ||--o{ roommate_calendar_member : participants
    roommate_calendar o|--o{ repeat_roommate_calendar : repeat_rules
    repeat_roommate_calendar ||--o{ exclude_roommate_calendar : excluded_dates
    my_roommate ||--o{ roommate_calendar_category_color : group_categories
    roommate_calendar_category ||--o{ roommate_calendar_category_color : category
    roommate_calendar_color ||--o{ roommate_calendar_category_color : color
```

| 테이블 | 역할·매핑 |
| --- | --- |
| `roommate_calendar_color` | 색상 값 목록. `color` 컬럼 unique |
| `roommate_calendar_category_color` | 룸메이트 그룹·카테고리·색상 연결. 세 FK 컬럼 조합에 `uk_calendar_color_category_roommate` unique 제약 |
| `roommate_calendar_member` | 일정 담당 회원. 일정 ID와 회원 ID의 임베디드 복합키 사용 |
| `repeat_roommate_calendar` | 일정의 반복 유형·반복 종료일 |
| `exclude_roommate_calendar` | 특정 반복 일정에서 제외할 회차의 날짜 |

기존 README의 75개 집계에서 빠졌던 색상·카테고리 연결 테이블까지 포함해 77개로 갱신했습니다. 기존 정적 ERD 이미지 대신 위의 소스 기반 테이블 목록과 Mermaid 관계도를 기준으로 유지합니다.

## 📁 Directory Structure (프로젝트 구조)

```text
KnockIn/
├── settings.gradle                  # 16개 하위 모듈 등록
├── build.gradle                     # 실행 앱 의존성·통합 테스트·JaCoCo
├── gradle/wrapper/                  # Gradle 9.4.1
├── src/
│   ├── main/java/org/example/knockin/KnockInApplication.java
│   ├── main/resources/             # application*.properties·외부 연동 리소스
│   └── test/java/                  # 통합·회귀 테스트, 일부 도메인 단위 테스트
├── common/                         # 공유 이벤트·DTO·enum·공통 기반 타입
├── global/                         # 인증·설정·배치 등 런타임 공통 기능
├── member/                         # 회원
├── life/                           # 생활패턴·선호조건
├── room/                           # 방 프로필·방 메타데이터
├── mate/                           # 매칭·공동생활·캘린더
├── board/                          # 게시글
├── chat/                           # 채팅
├── alarm/                          # 알림
├── agreement/                      # 약관
├── verification/                   # 인증
├── declaration/                    # 신고
├── inquiry/                        # 문의
├── meta/                           # 파일·지역·검색·앱 메타데이터
├── payment/                        # 결제·포인트
├── util/                           # 점수 계산·백오피스 조합
├── docs/images/                    # 시스템 구성 이미지
└── .github/workflows/              # 라벨 관리·수동 빌드/배포
```

각 기능 모듈은 자체 `build.gradle`, `src/main/java`와 필요한 테스트를 갖습니다. 구현 패키지는 역할에 따라 `controller`, `dto`, `entity`, `event`, `service`, `repository`로 나뉩니다. 공유 이벤트·DTO 중에는 패키지명이 기능 도메인을 따르더라도 실제 파일은 `common`에 있는 타입이 있습니다.

## 캘린더 수정 API

일반 일정은 `PUT /roommates/me/calendar/{id}`, 기존 반복 일정은 `PUT /roommates/me/calendar/repeat/{id}`를 사용합니다. 공통으로 `calendar`, `categoryId`, `memberIds`를 전달합니다.

- `calendar.isAllDay`: `true`/`false`로 하루종일 설정을 변경합니다. 수정에서 생략하거나 `null`로 보내면 기존 값을 유지합니다. 조회도 저장된 값을 사용합니다. 하루종일 일정은 시작 날짜부터 종료 날짜까지 포함합니다.
- 일반 일정 수정의 `repeatInfo`: `{ "repeatType": "WEEKLY", "endDate": null }`처럼 전달하면 반복 일정으로 전환합니다. 주기는 `WEEKLY`, `BI_WEEKLY`, `MONTHLY`이며 종료일 `null`은 무기한 반복입니다. `repeatInfo` 자체가 없거나 `null`이면 일반 일정을 유지합니다.
- 반복 일정 수정은 `modifyType`과 선택 회차의 기존 시작·종료 시각인 `originalCalendar`도 전달합니다. 일반 수정 API로 기존 반복 일정을 수정하면 400을 반환합니다.

| `modifyType` | `repeatInfo`가 있는 경우 | `repeatInfo`가 없거나 `null`인 경우 |
| --- | --- | --- |
| `THIS` | 해당 회차를 단일 일정으로 분리하며 반복 정보는 적용하지 않음 | 해당 회차를 단일 일정으로 분리 |
| `THIS_AND_FOLLOWING` | 이전 회차를 유지하고 선택 회차부터 새 반복 설정 적용 | 이전 회차를 유지하고 선택 회차만 단일 일정으로 저장, 이후 반복 해제 |
| `ALL` | 전체 반복의 주기·종료일과 일정 정보를 수정 | 반복 및 제외 회차 정보를 제거하고 요청한 날짜의 단일 일정으로 전환 |

`ALL`에서 반복 주기를 변경하면 요청한 선택 회차가 새 주기에 포함되도록 기준일을 재계산합니다. 시작 범위 이전으로 반복을 늘리지 않으며, 새 주기에 맞지 않는 기존 회차는 유지하지 않습니다.

`THIS`로 이미 분리한 단일 일정은 이후 원래 반복 일정을 수정하거나 해제해도 별도 일정으로 유지됩니다. `THIS_AND_FOLLOWING`으로 반복을 분리할 때 선택 회차 이후의 제외 정보도 새 반복으로 이동합니다. 월간 반복을 유지한 채 날짜를 바꾸면 개월 간격과 변경한 일자를 기준으로 회차와 제외 정보를 이동하며, 해당 일자가 없는 달은 건너뜁니다. 삭제된 일정은 수정할 수 없으며, 같은 일정의 수정·삭제는 잠금으로 순차 처리합니다. 반복을 유지하려면 `THIS_AND_FOLLOWING`과 `ALL` 요청에 `repeatInfo`를 반드시 포함해야 합니다.

## 🚀 Local Setup & Run (로컬 실행 가이드)

### 1. 실행 환경 준비

- JDK 21과 저장소의 Gradle Wrapper를 사용합니다.
- 기본 프로필은 `test`이며 H2 메모리 DB와 8080 포트를 사용합니다.
- OAuth2·JWT·FCM·메일·스토리지 등 필요한 설정과 리소스를 준비합니다. git-crypt로 관리되는 파일은 프로젝트의 키 접근 권한이 있어야 복호화할 수 있습니다.
- `test` 프로필의 스키마는 `create-drop`으로 관리됩니다. 운영은 `prod` 프로필, HTTPS 443 포트, PostgreSQL 및 `ddl-auto=none` 설정입니다.

### 2. 빌드·테스트

```bash
# 전체 모듈 빌드와 기본 테스트, 통합 커버리지 검증
./gradlew clean build

# 전체 프로젝트 기본 테스트 + JaCoCo 보고서·검증
./gradlew test

# 특정 모듈 테스트
./gradlew :life:test

# 루트에 등록된 동시성 / 성능 테스트
./gradlew concurrencyTest
./gradlew performanceTest

# 실행 가능한 Spring Boot JAR 생성
./gradlew bootJar
```

기본 `test`에서는 `concurrency`, `performance` 태그를 제외합니다. 루트 JaCoCo는 모듈별 실행 결과를 집계하며 보고서는 `build/reports/jacoco/test/html/index.html`에 생성됩니다. 현재 기준은 라인 커버리지 60%, 브랜치 0%이며 일부 설정·인증·Repository 구현 패키지는 집계에서 제외됩니다.

### 3. 애플리케이션 실행

```bash
# 기본 test 프로필
./gradlew bootRun

# 프로필 명시
./gradlew bootRun --args='--spring.profiles.active=test'

# 운영 설정이 준비된 환경
./gradlew bootRun --args='--spring.profiles.active=prod'
```

### 4. 로컬 HTTPS Keystore (선택)

HTTPS 환경의 OAuth2 검증이 필요하면 준비한 인증서와 개인키로 Keystore를 만듭니다.

```bash
openssl pkcs12 -export -out keystore.p12 \
  -inkey ssl/key.pem -in ssl/cert.pem -name springboot
```

생성한 파일의 위치와 비밀번호를 해당 환경의 SSL 설정에 지정합니다.

## 🔗 Main Endpoints & Documentation

test 프로필의 기본 주소는 `http://localhost:8080`입니다.

| 용도 | 경로 |
| --- | --- |
| Swagger UI | `/swagger-ui/index.html` |
| OpenAPI 문서 | `/v3/api-docs` |
| H2 Console (test 프로필) | `/h2-console` |
| STOMP 연결 | `/ws-chat` |
| SSE 알림 구독 | `GET /alarms/subscribe` |
| 상태·메트릭 | `/actuator/health`, `/actuator/prometheus` |

인증이 필요한 API는 Swagger의 보안 설정과 각 컨트롤러의 계약을 확인합니다. CI/CD는 현재 GitHub Actions에서 수동 실행하며, 테스트·커버리지 검증 후 `bootJar`를 EC2에 배포합니다.
