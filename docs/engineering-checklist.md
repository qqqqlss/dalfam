# 엔지니어링 체크리스트

아직 정하지 않은 규칙과 도입 예정 도구를 모아둔다. 처음부터 다 갖추지 않고, 필요해지는 시점에 하나씩 채운다.

- 항목을 끝내면 `[x]`로 바꾸고, 정해진 규칙은 `CLAUDE.md`로, 결정 이유는 `docs/adr/`로 옮긴다.
- "언제" 열은 도입 시점의 기준이다. 그 시점이 오면 이 목록부터 본다.

## 1단계 — 지금 (프로젝트 골격)

- [x] `.gitignore`에 비밀 파일 패턴 추가
- [x] `.gitattributes`로 줄바꿈 LF 고정
- [x] 커밋 이메일을 GitHub noreply로 설정 (이 저장소 로컬 설정)
- [x] `CLAUDE.md`, `CLAUDE.local.md`, `.claude/settings.json` (비밀 파일 읽기 차단)
- [x] ADR 템플릿과 초기 결정 기록 (0001~0004)
- [x] `.editorconfig` (들여쓰기·줄바꿈·인코딩)
- [x] GitHub 저장소: `main` 브랜치 보호 Ruleset (Restrict deletions, Block force pushes)
- [x] 브랜치 전략: Git Flow (ADR 0005), `develop` 브랜치 생성
- [x] GitHub 저장소: 기본 브랜치 `develop`, Ruleset 대상 `main`·`develop`
- [ ] GitHub 저장소: Squash·Merge commit 허용, 머지 후 브랜치 자동 삭제 — **직접 설정**
- [x] 아키텍처·비동기·라이브러리 결정 (ADR 0006~0008)
- [ ] GitHub 계정: Keep my email private, Block command line pushes that expose my email — **직접 설정**
- [ ] GitHub 저장소: Secret scanning, Push protection 켜기 — **직접 설정**
- [x] 커밋 메시지·PR 언어: 한국어 위주, 코드 이름·기술 용어만 영어 (2026-12-13, `CLAUDE.md` "커밋·PR")
- [ ] 커밋 메시지 형식 정하기 (예: Conventional Commits 접두어 `feat:`·`fix:`)

## 2단계 — 첫 기능 코드를 쓰기 전

| 항목 | 내용 | 결과물 |
|---|---|---|
| [x] 패키지·계층 구조 | 계층별 Gradle 모듈, 모듈 안은 기능 → 계층 패키지 | ADR 0006 + `CLAUDE.md` |
| [x] 상태 관리·화면 구조 | UDF(UiState + Action), StateFlow, Navigation 3 | ADR 0007·0008 |
| [ ] Convention Plugin | `build-logic/`에 KMP 라이브러리 모듈 공통 설정 | `build-logic/` |
| [x] `domain`·`data` 모듈 생성 | 의존 방향대로 `settings.gradle.kts`에 등록 | 모듈 |
| [ ] 라이브러리 추가 | 완료: coroutines, kotlinx-datetime, Room 3, Koin + Compiler Plugin 1.2.1, Navigation 3 1.2.0, kotlinx-serialization 1.13.0. 남음: DataStore | `libs.versions.toml` |
| [x] 테스트 라이브러리 | kotlinx-coroutines-test, Turbine | `libs.versions.toml` |
| [ ] 백업 정책 | `allowBackup`, `dataExtractionRules`로 건강 데이터를 자동 백업에서 뺄지, 내보내기 기능을 둘지 | ADR (0002 후속) |
| [ ] 템플릿 예제 코드 정리 | `Greeting`, `Platform` 등 샘플 제거 | 코드 |

## 3단계 — 코드가 쌓이기 시작하면

| 항목 | 내용 | 결과물 |
|---|---|---|
| [ ] 테스트 작성 기준 | 무엇을 꼭 테스트할지 (예: 주기 계산·예정일 로직은 필수) | `CLAUDE.md` |
| [ ] 코드 스타일 검사 | ktlint 또는 detekt 포맷 규칙 | Gradle 플러그인 |
| [ ] `commonMain`의 `java.*` 금지 강제 | detekt 금지 import 규칙 | detekt 설정 |
| [x] CI | GitHub Actions: Android 빌드·테스트(Ubuntu), iOS 시뮬레이터 테스트·프레임워크 빌드(macOS) | `.github/workflows/` |
| [ ] PR 필수·검사 통과 | `main`·`develop` Ruleset에 Require a pull request, Require status checks 추가 | Ruleset |
| [ ] 비밀값 검사 | gitleaks (pre-commit 또는 CI) | 설정 파일 |
| [ ] UI 기능 모듈 분리 | 화면이 많아지면 `shared`의 UI를 `feature/*` 모듈로 분리 (`domain`·`data`는 공용 유지) | ADR 0006 후속 |

## 4단계 — 배포를 준비할 때

| 항목 | 내용 | 결과물 |
|---|---|---|
| [ ] 버전 규칙 | `versionName`은 `X.Y.Z`(SemVer), `versionCode` 증가 방식, `main` 태그 `vX.Y.Z` | `CLAUDE.md` |
| [ ] 릴리스 서명 | 키스토어는 저장소 밖에 두고 `local.properties`·환경변수로 주입 | `build.gradle.kts` |
| [ ] 난독화 | `isMinifyEnabled`, R8 규칙 | `proguard-rules.pro` |
| [ ] 개인정보처리방침 | 민감정보(건강) 수집·보관 범위 명시 | 문서 |
| [ ] 웹 계정 삭제 페이지 | 계정을 만드는 앱은 앱을 다시 깔지 않고도 계정과 데이터 삭제를 요청할 수 있는 웹 링크를 Google Play Console(데이터 보안)에 내야 한다. 앱 안의 계정 삭제(ADR 0018)와 별개다. 계정 삭제 API를 만든 뒤 React로 만들고, 출시 직전에 Play 정책을 다시 확인한다 | 웹 페이지 + Play Console 링크 |
| [ ] 크래시 리포트 도입 여부 | 도입 시 건강 데이터가 섞이지 않게 하는 방법 | ADR |

## 5단계 — iOS (Mac 확보 후)

| 항목 | 내용 | 결과물 |
|---|---|---|
| [ ] Apple Team ID 관리 | `Config.xcconfig`에 직접 쓰지 않고 커밋 안 되는 로컬 파일로 분리 | `.gitignore` + xcconfig |
| [ ] iOS 빌드·테스트 | `:shared:iosSimulatorArm64Test` 통과 확인 | — |
| [ ] iOS에서 로컬 서버 호출 | http를 막는 ATS 때문에 개발용 예외가 필요한지 시뮬레이터에서 확인 | `Info.plist` |
| [ ] Swift 연동 | Swift에서 Kotlin 코루틴을 직접 호출해야 하면 SKIE 또는 Swift export(정식 출시 후) 검토 | ADR |

## 6단계 — 서버를 붙일 때

| 항목 | 내용 | 결과물 |
|---|---|---|
| [ ] 서버 동기화 결정 | 구글 로그인(앱을 처음 열 때), 기록 동기화(Room 원본 + push/pull, 나중 쓴 쪽이 이김), PostgreSQL, 민감정보 별도 동의, 계정 삭제, 국외 이전 동의(시드니 리전, ADR 0019), 동의 화면·계정 삭제 전에는 실제 기록 저장 안 함(ADR 0018 채택, 2026-12-21). 만드는 순서는 ADR 0018. 1단계 서버 구글 로그인·토큰 발급(메모리 저장소) 완료(2026-12-21). 2단계 Android 로그인 화면·토큰 저장(Keystore)·갱신 완료(2026-12-21). 3단계 /ai/status 로그인 요구·한도를 사용자 ID로 셈·설치 ID 안 보냄(동의 버전 2) 완료(2026-12-21). 4단계의 테이블·동기화 규칙과 PR 6개로 나눈 순서를 정함(ADR 0020, 2026-12-30). 그중 1번(PostgreSQL·Flyway·Testcontainers 기반, 사용자를 DB로) 만듦(2026-12-30) | ADR 0018 (0002 대체)·0019·0020 + 코드 |
| [ ] `server/` 프로젝트 | 독립 Gradle 빌드, Spring Boot 4.2 + MVC + 가상 스레드, Jackson. 골격·상태 확인(2026-12-14), 가짜 AI로 답하는 `/ai/status`·하루 한도 완료(2026-12-15), 실제 Claude 연결 코드(2026-12-16, 기본은 가짜 AI), API 키로 실제 답 1건 확인, 앱의 동의·상태 요약 화면(2026-12-16), 앱에서 실제 답 확인(2026-12-16). 남은 순서: 평가 세트 → 추천 질문 버튼 → 직접 입력(`/ai/chat`) → 출시 전 테스트 | ADR 0011·0015 + 코드 |
| [x] DTO 공유 여부 | 공유하지 않고 앱(`data`)·서버가 각자 정의, JSON 예시 테스트로 검사 | ADR 0011 |
| [x] 서버 CI | Ubuntu에서 `cd server; ./gradlew test` (Java 21) | `.github/workflows/ci.yml` |
| [x] 서버 규칙 문서 | 패키지, DTO, 민감정보, 명령 | `server/CLAUDE.md` |
| [ ] AI 답 평가 | 모델은 Haiku 5.5(effort low)로 정함(2026-12-16). 가상 스냅샷 19개로 안전 규칙(진단 안 함, "안전한 날" 금지, 근거 없이 안심시키지 않음, 진료 이야기 안 함)과 응답 시간을 확인한다(`./gradlew evalStatus`). 찾은 문제를 고친 뒤 두 번 돌려 걸린 답 0개(2026-12-17). 추천 질문과 범위 밖 거절은 대화형 단계에서 더한다 | ADR 0014·0015, `server/eval/status-answers.md` |
| [ ] 앱의 서버 주소 | 지금은 개발 PC의 로컬 서버(`DataPlatformModule`의 `serverUrl`)다. 서버를 배포하면 https 주소로 바꾼다. 그전의 출시 빌드는 AI 요약에 연결하지 못한다 | 코드 |
| [ ] 동의 문구 검토 | 출시 전에 Anthropic의 최신 보관 정책과 민감정보·국외 이전 동의 요건(개인정보 보호법 제23조·제28조의8 원문)에 맞는지 확인한다. AI 동의 화면에 달팸 서버가 호주(시드니)에 있다는 것을 더하고 동의 버전을 올린다(ADR 0019) | 문구 |
| [ ] AI 비용 안전장치 | 세 겹으로 정함(ADR 0017 채택, 2026-12-21): 계정별 하루 한도(0018), 서버 전체 하루 예산, Console 워크스페이스 월 한도·알림과 AWS Budgets. IP 제한은 두지 않음. 자동 분석 규칙은 그대로. 계정별 하루 한도(`QuotaService`)와 하루 예산(`AiBudget`)은 만듦. 남은 것: 직접 설정(Console·AWS) | ADR 0017 + 코드 |
| [ ] 서버 비밀값 | 로컬 DB 비밀번호는 `server/.env`의 `DALFAM_DB_PASSWORD`로 정함. 남은 것: 배포한 서버의 비밀값과 AWS 키 | `server/CLAUDE.md` |
| [ ] 인프라 | AWS 시드니 리전(ap-southeast-2)으로 정함(2026-12-23). DB는 PostgreSQL 18(ADR 0020). 남은 것: 배포 방식·RDS 설정·비밀값 관리 ADR | ADR 0019·0020 + 배포 ADR |
