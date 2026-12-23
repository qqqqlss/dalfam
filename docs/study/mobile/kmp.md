# KMP

[공부 노트 목차](../README.md)

## 확인 질문

- `expect`/`actual`은 언제 쓰나?
- Windows에서 iOS 코드는 어디까지 확인할 수 있나?
- KMP를 쓰면서 웹을 React로 따로 만들어도 괜찮은 경우는?

## 한눈에

- KMP는 로직과 화면을 한 번 쓰고 Android와 iOS에서 함께 쓰는 방식입니다.
- 플랫폼마다 달라야 하는 것만 `expect`/`actual`로 나눕니다.
- 같은 코드도 플랫폼마다 따로 컴파일되므로 한쪽만 깨질 수 있습니다.
- 앱과 로직이 겹치지 않는 웹 페이지는 React로 따로 만들어도 손해가 없습니다.

## 본문

### 1. 왜 KMP + Compose Multiplatform인가 (ADR 0001)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 올드 | Android 네이티브만 | iOS를 낼 때 처음부터 다시 만들어야 함 |
| 대안 | Flutter, React Native | Kotlin 공부라는 목적과 맞지 않음 |
| 대안 | KMP + 플랫폼별 UI(SwiftUI) | Mac 없이는 iOS UI를 못 만들고, UI를 두 벌 관리해야 함 |
| **선택** | **KMP + Compose Multiplatform** | UI까지 공유. Windows에서도 대부분 작성·테스트 가능 |

### 2. 플랫폼마다 다른 것은 `expect` / `actual`

공통 코드에는 "이런 게 있다"고 선언만 하고(`expect`), 플랫폼마다 실제 구현을 둡니다(`actual`). 달팸에서는 DB 빌더(`dalfamDatabaseBuilder`)가 예입니다.

- **라이브러리가 `actual`을 만들어 주기도 합니다.** Room의 `DalfamDatabaseConstructor`가 그렇습니다.
- **Koin 모듈은 예외입니다.** `expect`/`actual` 대신 `@Configuration`을 씁니다. 이유는 [Koin의 겪은 함정](koin.md#5-겪은-함정)에 있습니다.

### 3. `commonMain`에서는 `java.*`를 못 쓴다

iOS에는 JVM이 없기 때문입니다. 그래서 `java.time` 대신 `kotlinx-datetime`을 씁니다.

### 4. 플랫폼마다 따로 컴파일된다

같은 코드라도 Android 메인, Android 테스트, iOS 메인, iOS 테스트가 각각 컴파일됩니다. 그래서 한 곳만 깨질 수 있습니다.

| | Windows | Mac |
|---|---|---|
| iOS 코드 **컴파일** | 됨 (`allTests`가 iOS 테스트까지 컴파일) | 됨 |
| iOS 앱 **링크와 실행** | 안 됨 | 됨 |

Windows에서도 iOS 컴파일 문제는 미리 잡을 수 있습니다.

### 5. 웹을 따로 만들면 KMP의 장점을 버리는 걸까

> 2026-12-23 확인

**같은 앱을 웹에서 다시 만들 때만 그렇습니다.** 주기 계산을 TypeScript로 또 짜면 로직이 두 벌이 되고, 서로 어긋날 수 있습니다. 앱과 겹치는 로직이 없는 페이지라면 버리는 것이 없습니다.

| 웹을 만드는 방법 | 공유하는 것 | 상태 | 맞는 경우 |
|---|---|---|---|
| Compose Multiplatform 웹 (Kotlin/Wasm) | 로직 + 화면 | Beta | 로그인해서 쓰는 앱 같은 화면 |
| `domain`을 Kotlin/JS로 내보내고 화면은 React | 로직만 | Kotlin/JS는 Stable | 로직은 하나, 화면은 웹답게 |
| React로 따로 | 없음 (서버 API만 같이 씀) | 업계에서 흔함 | 소개·약관·계정 삭제 페이지 |

- Compose 웹은 검색에 걸려야 하는 페이지에는 덜 맞습니다.
- Kotlin/JS 방식은 두 언어를 잇는 코드와 빌드가 늘어납니다.

**달팸에서는**

- 웹 타깃은 만들지 않기로 했습니다(ADR 0001). 정식 버전만 쓰는 규칙도 있어서, Compose 웹을 넣으려면 새 ADR이 필요합니다.
- 계정을 만드는 앱은 Google Play에 **웹에서 계정 삭제를 요청하는 링크**를 내야 합니다. 앱과 로직이 겹치지 않으면서 실제로 필요한 웹 페이지입니다.
