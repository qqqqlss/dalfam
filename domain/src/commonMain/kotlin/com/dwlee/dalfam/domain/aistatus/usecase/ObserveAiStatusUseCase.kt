package com.dwlee.dalfam.domain.aistatus.usecase

import com.dwlee.dalfam.domain.aistatus.AiConsentRepository
import com.dwlee.dalfam.domain.aistatus.AiStatusRepository
import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiStatusReport
import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import com.dwlee.dalfam.domain.common.time.DateProvider
import com.dwlee.dalfam.domain.cycle.CyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.PeriodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** AI 상태 요약 화면이 지금 무엇을 보여 줘야 하는지. */
sealed interface AiStatusOverview {
    /** 아직 동의하지 않았다. */
    data object ConsentRequired : AiStatusOverview

    /** 기록이 없어 물어볼 것이 없다. */
    data object NoRecords : AiStatusOverview

    /**
     * @property snapshot 지금 기록으로 만든 값.
     * @property report 저장해 둔 답. 아직 받은 적이 없으면 null.
     * @property isUpToDate [report]가 [snapshot]을 보고 한 답인지. 날이 바뀌거나 기록이 바뀌면 false가 된다.
     * @property quota 오늘 남은 새로고침 횟수. 오늘 서버에서 받은 적이 없으면 null.
     */
    data class Ready(
        val snapshot: CycleSnapshot,
        val report: AiStatusReport?,
        val isUpToDate: Boolean,
        val quota: AiQuota?,
    ) : AiStatusOverview
}

/** 동의, 기록, 저장해 둔 답을 합쳐 흘려보낸다. 서버를 부르지는 않는다. */
class ObserveAiStatusUseCase(
    private val consentRepository: AiConsentRepository,
    private val statusRepository: AiStatusRepository,
    private val periodRepository: PeriodRepository,
    private val preferencesRepository: CyclePreferencesRepository,
    private val dateProvider: DateProvider,
    private val getCycleSnapshot: GetCycleSnapshotUseCase = GetCycleSnapshotUseCase(),
) {
    operator fun invoke(): Flow<AiStatusOverview> =
        combine(
            consentRepository.observe(),
            periodRepository.observePeriods(),
            preferencesRepository.observe(),
            statusRepository.observeSaved(),
            statusRepository.observeQuota(),
        ) { agreed, periods, preferences, saved, quota ->
            val today = dateProvider.today()
            val snapshot = getCycleSnapshot(periods, today, preferences)
            when {
                !agreed -> AiStatusOverview.ConsentRequired
                snapshot == null -> AiStatusOverview.NoRecords
                else -> AiStatusOverview.Ready(
                    snapshot = snapshot,
                    report = saved?.report,
                    isUpToDate = saved?.snapshot == snapshot,
                    quota = quota?.takeIf { it.date == today },
                )
            }
        }.distinctUntilChanged()
}
