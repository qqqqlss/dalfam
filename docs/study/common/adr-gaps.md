# ADR과 실제 코드가 다른 점

[공부 노트 목차](../README.md)

공부하다 보면 "문서엔 이렇게 써 있는데 코드는 왜 다르지?"가 생깁니다. 발견하면 여기에 적고, 어느 쪽을 맞출지 정합니다.

| 항목 | ADR | 지금 코드 | 메모 |
|---|---|---|---|
| ViewModel 이벤트 받기 | `sealed interface XxxAction` + `onAction(action)` 하나 (0007) | ✅ 일치 (2026-11-26 함수 여러 개 → `HomeAction` + `onAction()`) | 처음엔 버튼이 적어 함수로 짰으나, 규칙과 코드가 갈리지 않게 ADR 쪽으로 맞춤. 비교는 [UDF와 ViewModel](../mobile/udf-viewmodel.md) |
| DI | Koin + **Compiler Plugin** (0008) | ✅ 일치 (2026-11-23 DSL → Annotations 전환) | DSL을 먼저 익힌 뒤 바꿨음. 플러그인 버그로 Koin 조립 테스트 2개는 `commonTest` 밖에 있음 |
| ViewModel 주입 | UseCase만 주입받는다 (0006) | `QaViewModel`은 아무것도 주입받지 않음 (2026-12-13) | 가져올 데이터가 없는 화면이라 규칙과 어긋나지 않는다고 판단. 이유는 [UseCase를 어떻게 쓰나](architecture.md#비교-usecase를-어떻게-쓰나-adr-0006) |
