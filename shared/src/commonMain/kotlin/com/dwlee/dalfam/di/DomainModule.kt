package com.dwlee.dalfam.di

import com.dwlee.dalfam.domain.aistatus.AiConsentRepository
import com.dwlee.dalfam.domain.aistatus.AiStatusRepository
import com.dwlee.dalfam.domain.aistatus.usecase.GetCycleSnapshotUseCase
import com.dwlee.dalfam.domain.aistatus.usecase.ObserveAiStatusUseCase
import com.dwlee.dalfam.domain.aistatus.usecase.RequestAiStatusUseCase
import com.dwlee.dalfam.domain.aistatus.usecase.UpdateAiConsentUseCase
import com.dwlee.dalfam.domain.auth.AuthRepository
import com.dwlee.dalfam.domain.auth.usecase.ObserveSignedInUseCase
import com.dwlee.dalfam.domain.auth.usecase.SignInWithGoogleUseCase
import com.dwlee.dalfam.domain.auth.usecase.SignOutUseCase
import com.dwlee.dalfam.domain.common.time.DateProvider
import com.dwlee.dalfam.domain.common.time.DateTimeProvider
import com.dwlee.dalfam.domain.common.time.SystemDateTimeProvider
import com.dwlee.dalfam.domain.common.time.SystemDateProvider
import com.dwlee.dalfam.domain.cycle.CyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.PeriodRepository
import com.dwlee.dalfam.domain.cycle.usecase.CalculateCycleStatsUseCase
import com.dwlee.dalfam.domain.cycle.usecase.GetCycleStatusUseCase
import com.dwlee.dalfam.domain.cycle.usecase.ObserveCyclePreferencesUseCase
import com.dwlee.dalfam.domain.cycle.usecase.ObserveCycleStatusUseCase
import com.dwlee.dalfam.domain.cycle.usecase.ObservePeriodCalendarUseCase
import com.dwlee.dalfam.domain.cycle.usecase.ObservePeriodHistoryUseCase
import com.dwlee.dalfam.domain.cycle.usecase.PredictCycleUseCase
import com.dwlee.dalfam.domain.cycle.usecase.RecordPeriodStartUseCase
import com.dwlee.dalfam.domain.cycle.usecase.TogglePeriodStartUseCase
import com.dwlee.dalfam.domain.cycle.usecase.UpdateCyclePreferencesUseCase
import com.dwlee.dalfam.domain.notification.ReminderSettingsRepository
import com.dwlee.dalfam.domain.notification.usecase.GetPeriodReminderUseCase
import com.dwlee.dalfam.domain.notification.usecase.ObservePeriodReminderUseCase
import com.dwlee.dalfam.domain.notification.usecase.ObserveReminderSettingsUseCase
import com.dwlee.dalfam.domain.notification.usecase.UpdateReminderSettingsUseCase
import com.dwlee.dalfam.domain.theme.ThemeColorRepository
import com.dwlee.dalfam.domain.theme.usecase.ObserveThemeColorUseCase
import com.dwlee.dalfam.domain.theme.usecase.UpdateThemeColorUseCase
import org.koin.core.annotation.Factory
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

/**
 * domain 레이어 등록.
 *
 * domain 모듈은 Koin을 모르는 순수 Kotlin으로 둔다(ADR 0006). 그래서 UseCase 클래스에
 * `@Factory`를 직접 붙일 수 없고, 여기서 "이렇게 만들어라"는 함수를 대신 적는다.
 * Hilt에서 남의 클래스(Retrofit, Room 등)를 `@Provides` 함수로 등록하는 것과 같은 모양이다.
 *
 * - 함수 파라미터 = 필요한 의존성. Koin이 그래프에서 찾아 넣는다.
 * - UseCase는 상태가 없어서 매번 새로 만들어도 되므로 `@Factory`.
 */
@Module
class DomainModule {

    @Singleton
    fun dateProvider(): DateProvider = SystemDateProvider()

    @Singleton
    fun dateTimeProvider(): DateTimeProvider = SystemDateTimeProvider()

    @Factory
    fun calculateCycleStats() = CalculateCycleStatsUseCase()

    @Factory
    fun predictCycle() = PredictCycleUseCase()

    @Factory
    fun getCycleStatus(
        calculateStats: CalculateCycleStatsUseCase,
        predictCycle: PredictCycleUseCase,
    ) = GetCycleStatusUseCase(calculateStats = calculateStats, predictCycle = predictCycle)

    @Factory
    fun observeCycleStatus(
        repository: PeriodRepository,
        preferencesRepository: CyclePreferencesRepository,
        dateProvider: DateProvider,
        getCycleStatus: GetCycleStatusUseCase,
    ) = ObserveCycleStatusUseCase(
        repository = repository,
        preferencesRepository = preferencesRepository,
        dateProvider = dateProvider,
        getCycleStatus = getCycleStatus,
    )

    @Factory
    fun observeCyclePreferences(repository: CyclePreferencesRepository) =
        ObserveCyclePreferencesUseCase(repository = repository)

    @Factory
    fun updateCyclePreferences(repository: CyclePreferencesRepository) =
        UpdateCyclePreferencesUseCase(repository = repository)

    @Factory
    fun observePeriodHistory(repository: PeriodRepository) = ObservePeriodHistoryUseCase(repository = repository)

    @Factory
    fun recordPeriodStart(
        repository: PeriodRepository,
        preferencesRepository: CyclePreferencesRepository,
        dateProvider: DateProvider,
        calculateStats: CalculateCycleStatsUseCase,
    ) = RecordPeriodStartUseCase(
        repository = repository,
        preferencesRepository = preferencesRepository,
        dateProvider = dateProvider,
        calculateStats = calculateStats,
    )

    @Factory
    fun togglePeriodStart(
        repository: PeriodRepository,
        recordPeriodStart: RecordPeriodStartUseCase,
    ) = TogglePeriodStartUseCase(repository = repository, recordPeriodStart = recordPeriodStart)

    @Factory
    fun observePeriodCalendar(
        repository: PeriodRepository,
        preferencesRepository: CyclePreferencesRepository,
        dateProvider: DateProvider,
        calculateStats: CalculateCycleStatsUseCase,
    ) = ObservePeriodCalendarUseCase(
        repository = repository,
        preferencesRepository = preferencesRepository,
        dateProvider = dateProvider,
        calculateStats = calculateStats,
    )

    @Factory
    fun getPeriodReminder(getCycleStatus: GetCycleStatusUseCase) = GetPeriodReminderUseCase(getCycleStatus = getCycleStatus)

    @Factory
    fun observePeriodReminder(
        periodRepository: PeriodRepository,
        preferencesRepository: CyclePreferencesRepository,
        settingsRepository: ReminderSettingsRepository,
        dateTimeProvider: DateTimeProvider,
        getPeriodReminder: GetPeriodReminderUseCase,
    ) = ObservePeriodReminderUseCase(
        periodRepository = periodRepository,
        preferencesRepository = preferencesRepository,
        settingsRepository = settingsRepository,
        dateTimeProvider = dateTimeProvider,
        getPeriodReminder = getPeriodReminder,
    )

    @Factory
    fun observeReminderSettings(repository: ReminderSettingsRepository) =
        ObserveReminderSettingsUseCase(repository = repository)

    @Factory
    fun updateReminderSettings(repository: ReminderSettingsRepository) =
        UpdateReminderSettingsUseCase(repository = repository)

    @Factory
    fun observeThemeColor(repository: ThemeColorRepository) = ObserveThemeColorUseCase(repository = repository)

    @Factory
    fun updateThemeColor(repository: ThemeColorRepository) = UpdateThemeColorUseCase(repository = repository)

    @Factory
    fun getCycleSnapshot(getCycleStatus: GetCycleStatusUseCase) = GetCycleSnapshotUseCase(getCycleStatus = getCycleStatus)

    @Factory
    fun observeAiStatus(
        consentRepository: AiConsentRepository,
        statusRepository: AiStatusRepository,
        periodRepository: PeriodRepository,
        preferencesRepository: CyclePreferencesRepository,
        dateProvider: DateProvider,
        getCycleSnapshot: GetCycleSnapshotUseCase,
    ) = ObserveAiStatusUseCase(
        consentRepository = consentRepository,
        statusRepository = statusRepository,
        periodRepository = periodRepository,
        preferencesRepository = preferencesRepository,
        dateProvider = dateProvider,
        getCycleSnapshot = getCycleSnapshot,
    )

    @Factory
    fun requestAiStatus(
        consentRepository: AiConsentRepository,
        statusRepository: AiStatusRepository,
        periodRepository: PeriodRepository,
        preferencesRepository: CyclePreferencesRepository,
        dateProvider: DateProvider,
        getCycleSnapshot: GetCycleSnapshotUseCase,
    ) = RequestAiStatusUseCase(
        consentRepository = consentRepository,
        statusRepository = statusRepository,
        periodRepository = periodRepository,
        preferencesRepository = preferencesRepository,
        dateProvider = dateProvider,
        getCycleSnapshot = getCycleSnapshot,
    )

    @Factory
    fun observeSignedIn(repository: AuthRepository) = ObserveSignedInUseCase(repository = repository)

    @Factory
    fun signInWithGoogle(repository: AuthRepository) = SignInWithGoogleUseCase(repository = repository)

    @Factory
    fun signOut(repository: AuthRepository) = SignOutUseCase(repository = repository)

    @Factory
    fun updateAiConsent(consentRepository: AiConsentRepository, statusRepository: AiStatusRepository) =
        UpdateAiConsentUseCase(consentRepository = consentRepository, statusRepository = statusRepository)
}
