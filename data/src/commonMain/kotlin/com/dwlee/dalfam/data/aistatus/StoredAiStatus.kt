package com.dwlee.dalfam.data.aistatus

import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiStatusReport
import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import com.dwlee.dalfam.domain.aistatus.model.Likelihood
import com.dwlee.dalfam.domain.aistatus.model.Possibility
import com.dwlee.dalfam.domain.aistatus.model.SavedAiStatus
import com.dwlee.dalfam.domain.cycle.model.CycleAlert
import com.dwlee.dalfam.domain.cycle.model.CyclePhase
import com.dwlee.dalfam.domain.cycle.model.Fertility
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

/*
 * 기기에 저장하는 모양. 서버 DTO와 비슷하지만 따로 둔다. 서버 응답이 바뀌어도 저장해 둔 파일은 그대로여야 한다.
 * enum은 이름(String)으로 저장한다. 모르는 이름이 나오면 valueOf가 IllegalArgumentException을 던지고,
 * 저장소가 "저장해 둔 답 없음"으로 본다. 다시 받으면 되는 값이라 옮겨 담지(마이그레이션) 않는다.
 */

@Serializable
internal data class StoredAiStatus(
    val snapshot: StoredSnapshot,
    val summary: String,
    val observations: List<String>,
    val possibilities: List<StoredPossibility>,
    val consultReasons: List<String>,
)

@Serializable
internal data class StoredSnapshot(
    val today: LocalDate,
    val recentStartDates: List<LocalDate>,
    val cycleDay: Int,
    val phase: String,
    val fertility: String,
    val fertileWindowStart: LocalDate,
    val fertileWindowEnd: LocalDate,
    val daysUntilNextPeriod: Int,
    val daysLate: Int,
    val averageCycleLength: Int,
    val averagePeriodLength: Int,
    val recordedCycleCount: Int,
    val alerts: List<String>,
)

@Serializable
internal data class StoredPossibility(val title: String, val likelihood: String, val reason: String)

@Serializable
internal data class StoredAiQuota(val date: LocalDate, val remaining: Int, val limit: Int)

internal fun SavedAiStatus.toStored() = StoredAiStatus(
    snapshot = StoredSnapshot(
        today = snapshot.today,
        recentStartDates = snapshot.recentStartDates,
        cycleDay = snapshot.cycleDay,
        phase = snapshot.phase.name,
        fertility = snapshot.fertility.name,
        fertileWindowStart = snapshot.fertileWindow.start,
        fertileWindowEnd = snapshot.fertileWindow.endInclusive,
        daysUntilNextPeriod = snapshot.daysUntilNextPeriod,
        daysLate = snapshot.daysLate,
        averageCycleLength = snapshot.averageCycleLength,
        averagePeriodLength = snapshot.averagePeriodLength,
        recordedCycleCount = snapshot.recordedCycleCount,
        alerts = snapshot.alerts.map { it.name },
    ),
    summary = report.summary,
    observations = report.observations,
    possibilities = report.possibilities.map { StoredPossibility(it.title, it.likelihood.name, it.reason) },
    consultReasons = report.consultReasons,
)

internal fun StoredAiStatus.toDomain() = SavedAiStatus(
    snapshot = CycleSnapshot(
        today = snapshot.today,
        recentStartDates = snapshot.recentStartDates,
        cycleDay = snapshot.cycleDay,
        phase = CyclePhase.valueOf(snapshot.phase),
        fertility = Fertility.valueOf(snapshot.fertility),
        fertileWindow = snapshot.fertileWindowStart..snapshot.fertileWindowEnd,
        daysUntilNextPeriod = snapshot.daysUntilNextPeriod,
        daysLate = snapshot.daysLate,
        averageCycleLength = snapshot.averageCycleLength,
        averagePeriodLength = snapshot.averagePeriodLength,
        recordedCycleCount = snapshot.recordedCycleCount,
        alerts = snapshot.alerts.map(CycleAlert::valueOf).toSet(),
    ),
    report = AiStatusReport(
        summary = summary,
        observations = observations,
        possibilities = possibilities.map { Possibility(it.title, Likelihood.valueOf(it.likelihood), it.reason) },
        consultReasons = consultReasons,
    ),
)

internal fun AiQuota.toStored() = StoredAiQuota(date = date, remaining = remaining, limit = limit)

internal fun StoredAiQuota.toDomain() = AiQuota(date = date, remaining = remaining, limit = limit)
