# Compose 화면 구조

[공부 노트 목차](../README.md)

## 확인 질문

- Fragment와 Composable 화면은 무엇이 다른가?
- `remember`, `rememberSaveable`, ViewModel은 각각 언제까지 값을 지키나?
- Compose를 써도 남아 있는 XML은 무엇인가?

## 한눈에

- 화면은 **함수 호출**입니다. 화면 이동은 부르는 함수가 바뀌는 것입니다.
- 함수가 화면에서 빠지면 `remember` 값도 사라집니다.
- 달팸은 화면 상태를 **ViewModel 한 곳**에 두고, 부품은 받아서 그리기만 합니다.
- 화면을 그리는 XML은 없어졌고, 리소스와 설정 XML은 남아 있습니다.

## 본문

### 1. 화면은 함수 호출이다

Activity는 `MainActivity` 하나뿐입니다(single-activity). 그 안에서 `NavDisplay`가 부르는 함수만 바뀝니다.

```kotlin
entry<Route.Home> { HomeScreen(...) }
entry<Route.History> { HistoryScreen(...) }
```

Fragment 시절과 비교하면 이렇습니다.

| | Fragment (올드) | Compose |
|---|---|---|
| 화면의 정체 | Fragment **객체** | **함수** |
| 생명주기 | 화면마다 따로 (`onCreateView`, `onDestroyView`…) | 그런 객체가 없음 |
| 화면 그리기 | XML을 inflate | 함수를 부름 |
| 화면 바꾸기 | `FragmentTransaction` | 부르는 함수를 바꿈 |

### 2. 화면에서 빠지면 `remember` 값은 사라진다

지난 기록에 갔다가 홈으로 돌아왔을 때 상태가 남아 있으려면, 누군가 대신 보관해 줘야 합니다.
[Navigation 3](navigation3.md)의 데코레이터가 그 일을 합니다.

| 지킬 것 | 보관하는 데코레이터 |
|---|---|
| `rememberSaveable` 값 | `rememberSaveableStateHolderNavEntryDecorator()` |
| ViewModel | `rememberViewModelStoreNavEntryDecorator()` |

ViewModel은 화면이 백스택에서 빠질 때 함께 버려집니다.

### 3. 펼침·접힘 상태는 어디에 두나

여성 건강 Q&A 화면(`QaScreen`)의 아코디언이 예입니다. 둘 수 있는 곳은 세 군데입니다.

| 두는 곳 | 화면 회전 | 다른 화면에 다녀옴 | 앱이 죽었다 살아남 |
|---|---|---|---|
| `remember` | 사라짐 | 사라짐 | 사라짐 |
| `rememberSaveable` | 남음 | 남음 | 남음 |
| **ViewModel (달팸)** | 남음 | 남음 | 사라짐 |

달팸은 ViewModel의 `StateFlow`에 `expanded: Set<QaTopic>`으로 둡니다. 카드(`QaItem`)는 펼침 여부를 기억하지 않고, 받아서 그리기만 합니다. 이것을 **상태 끌어올리기**(state hoisting)라고 합니다.

```kotlin
QaItem(
    topic = topic,
    expanded = topic in state.expanded,                  // 상태는 위에서 받고
    onClick = { onAction(QaAction.ToggleTopic(topic)) }, // 행동은 위로 올린다
)
```

**ViewModel을 고른 이유**

- "화면 상태는 `XxxUiState` 하나"라는 규칙(ADR 0007)에 맞습니다.
- 화면 없이 일반 단위 테스트로 검사할 수 있습니다(`QaViewModelTest`). 앞의 두 방식은 Compose UI 테스트가 필요합니다.

앱이 죽었다 살아날 때도 지키고 싶으면 `SavedStateHandle`을 씁니다. 펼친 질문 몇 개는 잃어도 괜찮아서 쓰지 않았습니다.

### 4. ViewModel은 문구 대신 키를 든다

ViewModel은 `QaTopic`이라는 enum만 들고 있고, 실제 문구는 화면이 고릅니다. `HomeMessage`도 같은 방식입니다.

```kotlin
private fun QaTopic.questionRes(): StringResource = when (this) {
    QaTopic.OVULATION_SIGNS -> Res.string.qa_ovulation_signs_question
    // ...
}
```

질문을 추가하고 문구를 빠뜨리면 `when`에서 컴파일 에러가 납니다.

### 5. 아직 XML이 필요한 곳

`activity_main.xml` 같은 **화면 레이아웃 XML은 0개**입니다. 아래는 계속 XML입니다.

| 아직 XML인 것 | 달팸에서 |
|---|---|
| 매니페스트 | `androidApp/src/main/AndroidManifest.xml` |
| 문자열·plurals | `composeResources/values/strings.xml` |
| 벡터 아이콘 | `composeResources/drawable/ic_arrow_back.xml` |
| 앱 아이콘, 시작 테마 | `androidApp/src/main/res/` |
| 백업 규칙, 지원 언어 목록 | 아직 없음 (체크리스트에 있음) |

- `composeResources`는 `shared` 모듈에 있습니다. Compose Multiplatform도 Android와 같은 문자열 형식을 씁니다.
- 시작 테마는 Compose가 뜨기 전의 창 배경입니다.
- 지원 언어 목록은 `locales_config`입니다.

### 6. 달력을 그리며 배운 것

**점선은 직접 그린다 (`drawBehind`)**

`border()`는 실선만 됩니다. 생리 예정일의 점선 원은 직접 그렸습니다.

```kotlin
Modifier.drawBehind {
    drawCircle(
        color = color,
        style = Stroke(width = strokeWidth, pathEffect = PathEffect.dashPathEffect(...)),
    )
}
```

블록 안은 `DrawScope`라서 `size`와 `dp.toPx()`를 쓸 수 있습니다. View 시절의 `onDraw(Canvas)`에 해당합니다.

**자리가 모자라면 다음 줄로 (`FlowRow`)**

달력 범례처럼 언어마다 글자 길이가 다를 때 씁니다. 영어 "Expected ovulation"은 한국어보다 깁니다.

**같은 모양은 함수 하나로**

날짜 칸과 범례의 작은 원은 같은 `Modifier.dayMark(mark, colors)`를 씁니다. 한 곳만 고치면 둘 다 바뀌어서 서로 어긋나지 않습니다. `@Composable`이 아닌 일반 확장 함수로 두고, 색(`CycleColors`)은 인자로 받습니다.

**흐리게 하기 전에 읽히는지 본다**

미래 날짜를 투명도 0.38로 흐렸더니, 진한 배란일 원 위의 숫자가 거의 안 보였습니다. 그래서 표시가 없는 미래 칸만 흐립니다.
