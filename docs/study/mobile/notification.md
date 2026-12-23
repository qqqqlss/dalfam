# 예정일 알림

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- WorkManager가 아니라 AlarmManager를 고른 이유는?
- 예약한 알람이 사라지는 때는 언제이고, 어떻게 되살리나?
- 두 `PendingIntent`가 같은지는 무엇으로 정해지나?

## 본문

달팸은 "다음 예정일 N일 전 오전 9시" 알림을 **그 시각 하나를 미리 예약**하는 방식으로 보냅니다(2026-12-13, ADR 0009). 기록·설정이 바뀌면 다시 계산해 덮어씁니다.

### Android에서 시각을 정해 일을 시키는 방법

| | AlarmManager 정확하지 않은 알람 (달팸) | AlarmManager 정확한 알람 | WorkManager |
|---|---|---|---|
| 호출 | `setAndAllowWhileIdle` | `setExactAndAllowWhileIdle` | `OneTimeWorkRequest` + `setInitialDelay` |
| 권한 | 없음 | Android 14부터 `SCHEDULE_EXACT_ALARM` 기본 거부 | 없음 |
| 정확도 | 시스템이 묶어서 보냄. 에뮬레이터에서 허용 범위 1시간(`window=+1h`) | 분 단위 | 자주 안 여는 앱은 몇 시간 늦을 수 있음 |
| 재부팅 | 사라짐 → `BOOT_COMPLETED` 리시버로 직접 다시 예약 | 같음 | 라이브러리가 다시 예약 |
| 맞는 일 | 사용자가 보는 "몇 시 알림" | 알람시계·캘린더 | 미뤄도 되는 백그라운드 작업(동기화, 업로드) |

### 흐름

```
기록·평소 주기·알림 설정(Flow) → ObservePeriodReminderUseCase(domain, 계산)
  → PeriodReminderSync(shared, 앱 범위) → ReminderScheduler
       ├ Android: AlarmManager → (그 시각) ReminderAlarmReceiver → 알림
       └ iOS: UNUserNotificationCenter + UNCalendarNotificationTrigger
```

### 알게 된 것

- **알람이 사라지는 때**: 재부팅, 강제 종료(설정 → 앱 → 강제 종료), 시간대 변경 후 어긋남. 강제 종료된 앱은 사용자가 다시 열기 전까지 `BOOT_COMPLETED`·`TIME_SET` 같은 방송도 받지 못합니다. 그래서 "앱을 열 때마다 다시 예약"(`initKoin` → `PeriodReminderSync.start()`)이 마지막 안전망입니다.
- **리시버는 짧게**: `onReceive`는 메인 스레드에서 10초 안에 끝나야 하고, 끝나면 프로세스가 정리될 수 있습니다. 코루틴 일이 남았으면 `goAsync()`로 받은 `PendingResult`를 일이 끝난 뒤 `finish()`합니다(`ReminderRescheduleReceiver`). 알람 리시버는 문구를 예약할 때 Intent에 담아 둬서 코루틴 없이 바로 끝납니다.
- **`PendingIntent`가 같은지**: 같은 컴포넌트·action·requestCode면 같은 것으로 봅니다. extras는 비교하지 않습니다. 그래서 `FLAG_UPDATE_CURRENT`로 예약을 덮어쓰고, extras 없이 만든 PendingIntent로도 `cancel`할 수 있습니다. `FLAG_IMMUTABLE`은 Android 12부터 필수입니다.
- **시스템 방송과 `exported="false"`**: 시스템이 보내는 방송(`BOOT_COMPLETED` 등)은 `exported="false"` 리시버도 받습니다. 다른 앱이 우리 리시버를 부를 수 없게 막는 것이 기본입니다.
- **알림 권한(Android 13+)**: `POST_NOTIFICATIONS`는 런타임 권한이라 화면에서 `rememberLauncherForActivityResult(RequestPermission())`로 묻습니다. 권한 창은 플랫폼 UI라 ViewModel이 아니라 화면(`expect fun rememberNotificationPermissionState`)이 처리하고, 결과만 행동으로 넘깁니다. 두 번 거부하면 창이 다시 뜨지 않습니다.
- **잠금 화면**: `VISIBILITY_PRIVATE` + `setPublicVersion`으로 잠금 화면에는 "새 알림이 있어요"만 보입니다. 본문에도 "생리"라는 말을 쓰지 않습니다. iOS는 알림마다 정할 수 없고 사용자의 미리보기 설정을 따릅니다.
- **채널(Android 8+)**: 사용자가 알림 종류별로 끄거나 소리를 바꾸는 단위입니다. 같은 ID로 다시 만들면 이름만 바뀌고 사용자가 바꾼 설정은 남습니다.
- **에뮬레이터에서 시각 바꿔 확인하기**: `adb shell settings put global auto_time 0` → `adb shell cmd alarm set-time <밀리초>`로 알림 직전으로 옮기고, `adb shell dumpsys alarm`(예약 확인)·`dumpsys notification`(알림 확인)으로 봅니다. `cmd alarm set-timezone`으로 시간대 변경 리시버도 시험할 수 있습니다. 끝나면 `auto_time 1`.
