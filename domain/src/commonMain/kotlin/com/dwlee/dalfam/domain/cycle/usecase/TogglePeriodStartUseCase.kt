package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.cycle.PeriodRepository
import kotlinx.datetime.LocalDate

sealed interface TogglePeriodStartResult {
    /** 그 날짜를 시작일로 새로 기록했다. */
    data object Added : TogglePeriodStartResult

    /** 그 날짜에 시작한 기록을 지웠다. */
    data object Removed : TogglePeriodStartResult

    data object FutureDate : TogglePeriodStartResult

    /** 진행 중인 생리의 시작일과 너무 가깝다. */
    data object AlreadyOngoing : TogglePeriodStartResult

    /** 다른 기록의 기간(추정 포함) 안에 있는 날짜다. */
    data object Overlaps : TogglePeriodStartResult
}

/**
 * 달력에서 날짜를 누를 때. 그 날짜에 시작한 기록이 있으면 지우고, 없으면 시작일로 기록한다.
 *
 * 기록 규칙(미래 날짜 금지, 겹침 검사, 종료일 자동 채우기)은 [RecordPeriodStartUseCase]가 이미
 * 갖고 있으므로 다시 쓰지 않고 그대로 부른다. UseCase가 다른 UseCase를 쓰는 것은
 * [ObserveCycleStatusUseCase]가 [GetCycleStatusUseCase]를 쓰는 것과 같은 모양이다.
 */
class TogglePeriodStartUseCase(
    private val repository: PeriodRepository,
    private val recordPeriodStart: RecordPeriodStartUseCase,
) {

    suspend operator fun invoke(date: LocalDate): TogglePeriodStartResult {
        val existing = repository.getPeriods().firstOrNull { it.startDate == date }
        if (existing != null) {
            repository.delete(existing.id)
            return TogglePeriodStartResult.Removed
        }

        return when (recordPeriodStart(date)) {
            is RecordPeriodStartResult.Success -> TogglePeriodStartResult.Added
            // 같은 날짜는 위에서 지우므로 보통 오지 않는다. 빠르게 두 번 눌러 다른 요청이 먼저
            // 같은 날을 기록한 경우에만 온다. 결과적으로 그 날은 기록돼 있으니 Added로 본다.
            RecordPeriodStartResult.AlreadyRecorded -> TogglePeriodStartResult.Added
            RecordPeriodStartResult.FutureDate -> TogglePeriodStartResult.FutureDate
            RecordPeriodStartResult.AlreadyOngoing -> TogglePeriodStartResult.AlreadyOngoing
            RecordPeriodStartResult.Overlaps -> TogglePeriodStartResult.Overlaps
        }
    }
}
