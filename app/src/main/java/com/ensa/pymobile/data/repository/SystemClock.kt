package com.ensa.pymobile.data.repository

import com.ensa.pymobile.domain.repository.Clock
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/** Horloge système (fuseau local de l'appareil). Compatible API 24 (pas de java.time). */
class SystemClock @Inject constructor() : Clock {
    override fun nowMillis(): Long = System.currentTimeMillis()

    override fun todayEpochDay(): Long {
        val now = nowMillis()
        return TimeUnit.MILLISECONDS.toDays(now + TimeZone.getDefault().getOffset(now))
    }
}
