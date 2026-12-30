# 질문 기록

[공부 노트 목차](README.md)

언제 무엇을 궁금해했는지 보는 색인입니다. 답은 링크된 파일에 있습니다. 같은 질문을 다시 하면 새 줄을 만들지 않고 기존 줄에 날짜만 덧붙입니다.

| 날짜 | 질문 | 답이 있는 곳 |
|---|---|---|
| 2026-11-07 | ADR 0006의 "ADR"이 뭐야? | [협업과 프로젝트 운영](common/project-ops.md) |
| 2026-11-23 | iOS 테스트만 컴파일이 안 되는 건 무슨 상황이야? 클래스 어노테이션과 함수 등록 중 뭘 골라? | [Koin › 겪은 함정](mobile/koin.md#5-겪은-함정) |
| 2026-11-23 | 나중에 Mac에서 하면 괜찮은 거야? | [Koin › 겪은 함정](mobile/koin.md#5-겪은-함정), [KMP](mobile/kmp.md) |
| 2026-11-26 | ViewModel 이벤트를 함수 여러 개로 받은 이유가 있어? ADR대로 `onAction`으로 맞추는 게 맞아? | [UDF와 ViewModel](mobile/udf-viewmodel.md) |
| 2026-11-29 | Navigation 3는 Fragment + XML, Navigation Compose 2.x와 뭐가 달라? | [Navigation 3](mobile/navigation3.md) |
| 2026-11-29 | Navigation 3 호환성은? 그냥 개발 트렌드야? | [Navigation 3 › 호환성과 실무에서의 위치](mobile/navigation3.md#7-호환성과-실무에서의-위치) |
| 2026-11-29 | 이제 화면용 XML은 거의 필요 없어? 화면이 바뀌면 부르는 함수만 바뀌는 거야? | [Compose 화면 구조](mobile/compose.md) |
| 2026-11-29 | ViewModel은 보통 몇 개 두는 거야? | [UDF와 ViewModel](mobile/udf-viewmodel.md) |
| 2026-11-29 | "incompatible version (AGP 9.5.1)" 경고, Rabbit으로 옮겨야 해? | [협업과 프로젝트 운영](common/project-ops.md) |
| 2026-11-29 | Android Studio는 버전업 때마다 새로 설치해야 해? | [협업과 프로젝트 운영](common/project-ops.md) |
| 2026-12-13 | 가임기를 넓게 두면 피임에 써도 괜찮은 방법 아니야? 배란일도 기간으로 두면 100% 안전한 기간이 있지 않아? 정자와 난자가 못 만나면 임신이 안 되는 거잖아? 사용자가 배란을 느껴서 알 수 있어? | [주기 예측과 피임](common/cycle-prediction.md) |
| 2026-12-13 | 고정 글만 보여 주는 Q&A 화면에도 UseCase가 필요해? ViewModel이 아무것도 주입받지 않아도 돼? | [아키텍처와 UseCase › UseCase를 어떻게 쓰나 (ADR 0006)](common/architecture.md#4-usecase를-어떻게-쓰나-adr-0006) |
| 2026-12-13 | 아코디언의 펼침 상태는 `rememberSaveable`과 ViewModel 중 어디에 둬? | [Compose 화면 구조](mobile/compose.md) |
| 2026-12-13 | 사람마다 주기가 다르니 평균 주기 입력칸도 넣어야 해? | [DataStore › 기록이 설정보다 우선한다](mobile/datastore.md#6-기록이-설정보다-우선한다) |
| 2026-12-14 | 서버 웹 스택(MVC vs WebFlux), DTO 위치, Gradle 구성을 더 설명해 줘 | [Spring Boot › 웹 스택: MVC + 가상 스레드 vs WebFlux](server/spring-boot.md#5-웹-스택-mvc--가상-스레드-vs-webflux), [앱과 서버의 DTO](server/dto.md), [Spring Boot › Gradle: 같은 빌드 vs 별도 빌드](server/spring-boot.md#9-gradle-같은-빌드-vs-별도-빌드) |
| 2026-12-14 | 프로젝트가 커질수록 DTO는 따로 둬? 서버를 공부하기에는 뭐가 나아? | [앱과 서버의 DTO](server/dto.md) |
| 2026-12-14 | 서버에 대해 조금 더 설명해 줘 (요청 흐름, Spring 구조, SSE, 한도) | [Spring Boot](server/spring-boot.md), [통신 방식 (HTTP, SSE, WebSocket)](server/communication.md) |
| 2026-12-14 | IntelliJ는 유료라던데, 서버도 Android Studio나 VS Code로 할 수 있어? Android Studio에서 서버 작업이 된다는 게 이해가 안 가 | [Spring Boot › 서버 코드는 어떤 IDE로?](server/spring-boot.md#10-서버-코드는-어떤-ide로) |
| 2026-12-14 | AI를 연결하는 방식의 종류를 알고 싶어 | [AI 연결 방식](ai/connection.md) |
| 2026-12-14 | 대화형으로 하고 싶으면 보통 어떻게 해? Claude 말고도 비교해 줘 | [대화형 AI와 맥락 조립 › 대화형(채팅)으로 만들 때](ai/chat.md#1-대화형채팅으로-만들-때) |
| 2026-12-14 | 다른 서비스는 어떻게 활용해? 다 보내는 방식이야? | [대화형 AI와 맥락 조립 › 실제 서비스는 무엇을 보내나: "다 보내기"가 아니라 "맥락 조립"](ai/chat.md#3-실제-서비스는-무엇을-보내나-다-보내기가-아니라-맥락-조립) |
| 2026-12-14 | 나에게 특화되도록 AI 모델을 만들지는 않아? | [나에게 맞춘 AI](ai/customization.md) |
| 2026-12-14 | AI 비용은 어떻게 처리해? 감당이 돼? | [AI 비용과 속도 › AI 비용 어림하기](ai/cost-and-speed.md#1-ai-비용-어림하기-2026-12-기준-추정) |
| 2026-12-14 | effort low에 Haiku로 하면 좀 편할까? | [AI 비용과 속도 › Haiku + effort low로 하면](ai/cost-and-speed.md#3-haiku--effort-low로-하면) |
| 2026-12-14 | 통신 방식이 이해가 잘 안 가 | [통신 방식 (HTTP, SSE, WebSocket)](server/communication.md) |
| 2026-12-14 | 그럼 앱에서는 어떻게 처리해? 보내고 기다려, 아니면 계속 호출하면서 기다려? | [통신 방식 (HTTP, SSE, WebSocket) › 앱 쪽 처리](server/communication.md#5-앱-쪽-처리) |
| 2026-12-14 | 속도는 그렇게 안 느릴 것 같은데 어때? | [AI 비용과 속도 › 응답 속도 (추정)](ai/cost-and-speed.md#5-응답-속도-추정) |
| 2026-12-16 | 다른 PC라서 API 키가 안 되는 거야? 보통 이런 건 어떻게 해? | [협업과 프로젝트 운영](common/project-ops.md) |
| 2026-12-20 | EC2로 하면 배울 게 많을까? ECS(컨테이너)와 EC2의 차이를 자세히 알고 싶어 | [EC2와 ECS 비교](infra/ec2-vs-ecs.md) |
| 2026-12-20 | 백엔드 개발자에게 요구하는 Docker 능력을 키워야 하는데, EC2에서는 Docker가 필요 없어? | [Docker](infra/docker.md) |
| 2026-12-20 | 실무에서는 ECS를 더 많이 쓴다는데 이유가 뭐야? | [컨테이너 운영과 비용 › 실무에서 ECS를 많이 쓰는 이유](infra/container-operations.md#1-실무에서-ecs를-많이-쓰는-이유) |
| 2026-12-20 | 규모가 커지면 직접 개발해서 비용을 줄이지 않아? AWS가 관리해 주면 무조건 더 비싸지 않아? | [컨테이너 운영과 비용 › 규모가 커지면 직접 만드는 게 더 싸지 않나?](infra/container-operations.md#3-규모가-커지면-직접-만드는-게-더-싸지-않나) |
| 2026-12-20 | AI가 이렇게 활성화됐으면 직접 운영을 늘려서 비용을 줄여도 충분하지 않아? 공부도 될 것 같고 | [컨테이너 운영과 비용 › AI가 있으면 직접 운영이 충분히 싸지지 않나?](infra/container-operations.md#6-ai가-있으면-직접-운영이-충분히-싸지지-않나-2026-12-20) |
| 2026-12-23 | EC2와 RDS로 하는 것 말고 통상적인 방법은 뭐가 있어? | [배포 순서와 서버·DB 묶음 › 서버와 DB의 흔한 묶음](infra/deploy-path.md#3-서버와-db의-흔한-묶음) |
| 2026-12-23 | Kubernetes 방식은 다 EKS를 써서 하는 거야? | [컨테이너 운영과 비용 › ECS, EKS, Kubernetes](infra/container-operations.md#2-ecs-eks-kubernetes) |
| 2026-12-23 | 풀스택 개발자에게는 어떤 배포 방식을 추천해? | [배포 순서와 서버·DB 묶음](infra/deploy-path.md) |
| 2026-12-23 | KMP를 쓰면서 웹페이지를 따로 만들면 장점을 버리는 것 아니야? | [KMP › 웹을 따로 만들면 KMP의 장점을 버리는 걸까](mobile/kmp.md#5-웹을-따로-만들면-kmp의-장점을-버리는-걸까) |
| 2026-12-23 | 공부 노트가 커지는데 어떻게 저장하고 공부하는 게 좋아? 다른 도구를 쓰는 건 추천 안 해? | [협업과 프로젝트 운영 › 공부 노트는 어떤 도구에 두나](common/project-ops.md#7-공부-노트는-어떤-도구에-두나-2026-12-23) |
| 2026-12-23 | EC2의 역할은 뭐야? DB를 서버와 같은 컴퓨터에 올리는 방식은 어때? 보통은 어떻게 해? | [EC2의 역할과 DB를 두는 곳](infra/database-location.md) |
| 2026-12-23 | Flyway가 뭐야? | [Flyway](server/flyway.md) |
| 2026-12-23 | Git처럼 Flyway가 DB에서는 독보적인가? | [Flyway › Git처럼 독보적인가](server/flyway.md#5-git처럼-독보적인가) |
| 2026-12-23 | 서버 하루 예산은 왜 만들어? 주소가 공개되면 털릴 수 있어서? | [AI 비용과 속도 › 진짜 위험은 평소 사용이 아니라 남용입니다](ai/cost-and-speed.md#6-진짜-위험은-평소-사용이-아니라-남용입니다) |
| 2026-12-23 | Firebase Remote Config를 활용할까? | [라이브러리 비교 › Firebase Remote Config를 쓸까](mobile/libraries.md#4-firebase-remote-config를-쓸까) |
| 2026-12-27 | 서버 DB를 만드는 데 Docker가 필요한 이유가 뭐야? | [Docker › 개발하는 PC에는 왜 필요한가](infra/docker.md#3-개발하는-pc에는-왜-필요한가) |
| 2026-12-30 | 백엔드에서 Docker를 중요하게 보던데 장단점이 뭐야? | [Docker › 장점과 단점](infra/docker.md#4-장점과-단점) |
| 2026-12-30 | WSL이 뭐야? | [Docker › WSL은 무엇이고 왜 필요한가](infra/docker.md#6-wsl은-무엇이고-왜-필요한가) |
| 2026-12-30 | Docker 환경은 대부분 리눅스로 돌아간다고 보면 되나? | [Docker › Docker는 거의 다 리눅스인가](infra/docker.md#7-docker는-거의-다-리눅스인가) |
| 2026-12-30 | AWS EC2도 리눅스 환경인 거지? | [EC2의 역할과 DB를 두는 곳 › EC2가 하는 일](infra/database-location.md#1-ec2가-하는-일) |
| 2026-12-30 | WSL을 설치한 뒤에는 재부팅해야 해? | [Docker › WSL은 무엇이고 왜 필요한가](infra/docker.md#6-wsl은-무엇이고-왜-필요한가) |

<!-- 새 질문은 표 맨 아래에 한 줄 추가: | YYYY-MM-DD | 질문 한 줄 | [파일 제목](폴더/파일.md#소제목) | -->
