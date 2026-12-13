package com.dwlee.dalfam.domain.notification

import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import kotlinx.coroutines.flow.Flow

/** 예정일 알림 설정 저장소. 구현은 data 모듈(DataStore)에 있다. */
interface ReminderSettingsRepository {
    /** 저장된 값이 없으면 기본값([ReminderSettings], 꺼짐)을 흘려보낸다. */
    fun observe(): Flow<ReminderSettings>

    suspend fun update(settings: ReminderSettings)
}
