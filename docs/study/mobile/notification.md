# 예정일 알림

[공부 노트 목차](../README.md)

## 확인 질문

- WorkManager가 아니라 AlarmManager를 고른 이유는?
- 예약한 알람이 사라지는 때는 언제이고, 어떻게 되살리나?
- 두 `PendingIntent`가 같은지는 무엇으로 정해지나?

## 한눈에

- 달팸은 "예정일 N일 전 오전 9시" 알림 **하나를 미리 예약**합니다(2026-12-13, ADR 0009).
- 기록이나 설정이 바뀌면 다시 계산해 덮어씁니다.
- 예약은 재부팅과 강제 종료로 사라집니다. 앱을 열 때마다 다시 예약합니다.
- 잠금 화면과 본문에 "생리"라는 말을 쓰지 않습니다.

## 본문

### 1. 왜 AlarmManager인가

| | 정확하지 않은 알람 (달팸) | 정확한 알람 | WorkManager |
|---|---|---|---|
| 호출 | `setAndAllowWhileIdle` | `setExactAndAllowWhileIdle` | `OneTimeWorkRequest` |
| 권한 | 없음 | Android 14부터 기본 거부 | 없음 |
| 정확도 | 최대 1시간쯤 늦음 | 분 단위 | 몇 시간 늦을 수 있음 |
| 재부팅 | 직접 다시 예약 | 직접 다시 예약 | 라이브러리가 다시 예약 |
| 맞는 일 | 사용자가 보는 "몇 시 알림" | 알람시계·캘린더 | 미뤄도 되는 작업(동기화, 업로드) |

- 정확한 알람의 권한은 `SCHEDULE_EXACT_ALARM`입니다.
- 1시간은 에뮬레이터에서 확인한 허용 범위입니다(`window=+1h`). 시스템이 다른 알람과 묶어서 보냅니다.
- WorkManager는 `setInitialDelay`로 늦춰 실행하는데, 자주 안 여는 앱일수록 더 늦어집니다.

### 2. 예약이 만들어지는 흐름

```
기록·평소 주기·알림 설정(Flow) → ObservePeriodReminderUseCase(domain, 계산)
  → PeriodReminderSync(shared, 앱 범위) → ReminderScheduler
       ├ Android: AlarmManager → (그 시각) ReminderAlarmReceiver → 알림
       └ iOS: UNUserNotificationCenter + UNCalendarNotificationTrigger
```

### 3. 예약이 사라지는 때

| 때 | 되살리는 방법 |
|---|---|
| 재부팅, 앱 업데이트, 시각·시간대 변경 | 리시버(`ReminderRescheduleReceiver`)가 다시 예약 |
| 강제 종료 (설정 → 앱 → 강제 종료) | 사용자가 앱을 다시 열 때 예약 |

강제 종료된 앱은 다시 열기 전까지 `BOOT_COMPLETED`·`TIME_SET` 같은 방송도 받지 못합니다. 그래서 **앱을 열 때마다 다시 예약**하는 것이 마지막 안전망입니다(`initKoin` → `PeriodReminderSync.start()`).

### 4. 리시버는 짧게 끝낸다

`onReceive`는 메인 스레드에서 10초 안에 끝나야 하고, 끝나면 프로세스가 정리될 수 있습니다. 코루틴 일이 남았으면 `goAsync()`로 "아직 일하는 중"이라고 알립니다.

```kotlin
override fun onReceive(context: Context, intent: Intent) {
    val pendingResult = goAsync()
    sync.syncOnce(onFinished = pendingResult::finish)
}
```

알람 리시버는 문구를 예약할 때 Intent에 담아 둬서, 코루틴 없이 바로 끝납니다.

### 5. `PendingIntent`가 같은지 따지는 기준

컴포넌트·action·requestCode가 같으면 같은 것입니다. **extras는 비교하지 않습니다.**

- 그래서 `FLAG_UPDATE_CURRENT`로 예약을 덮어쓸 수 있습니다.
- extras 없이 만든 PendingIntent로도 `cancel`할 수 있습니다.
- `FLAG_IMMUTABLE`은 Android 12부터 필수입니다.

### 6. 권한과 보안

- **알림 권한 (Android 13+)**: `POST_NOTIFICATIONS`는 실행 중에 묻는 권한입니다. 두 번 거부하면 창이 다시 뜨지 않습니다.
- **권한 창은 화면이 처리합니다.** 플랫폼 UI라서 ViewModel이 아니라 화면(`expect fun rememberNotificationPermissionState`)이 `rememberLauncherForActivityResult(RequestPermission())`로 묻고, 결과만 행동으로 넘깁니다.
- **리시버는 `exported="false"`**: 다른 앱이 부르지 못하게 막습니다. 시스템이 보내는 방송(`BOOT_COMPLETED` 등)은 그래도 받습니다.
- **채널 (Android 8+)**: 사용자가 알림 종류별로 끄거나 소리를 바꾸는 단위입니다. 같은 ID로 다시 만들면 이름만 바뀌고 사용자 설정은 남습니다.

### 7. 잠금 화면에서 숨기기

- **Android**: `VISIBILITY_PRIVATE` + `setPublicVersion`으로 "새 알림이 있어요"만 보입니다.
- **iOS**: 알림마다 정할 수 없고, 사용자의 미리보기 설정을 따릅니다.
- 본문에도 "생리"라는 말을 쓰지 않습니다.

### 8. 에뮬레이터에서 시각을 바꿔 확인하기

```bash
adb shell settings put global auto_time 0       # 자동 시각 끄기
adb shell cmd alarm set-time <밀리초>            # 알림 직전으로 옮기기
adb shell dumpsys alarm                         # 예약 확인
adb shell dumpsys notification                  # 알림 확인
adb shell settings put global auto_time 1       # 끝나면 되돌리기
```

`cmd alarm set-timezone`으로 시간대 변경 리시버도 시험할 수 있습니다.
