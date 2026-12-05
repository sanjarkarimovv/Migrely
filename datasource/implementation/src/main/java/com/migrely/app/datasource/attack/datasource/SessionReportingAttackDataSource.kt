package com.migrely.app.datasource.attack.datasource

import com.migrely.app.datasource.attack.model.AttackTagDataModel
import com.migrely.app.datasource.attack.model.IntensityPointDataModel
import com.migrely.app.datasource.session.datasource.SessionSavesDataSource
import java.time.Instant

/**
 * Reports every successful migraine write to [sessionSavesDataSource] (BRD D306, design D2); reads and the purge of
 * expired deletions, which runs on its own at start, do not count. A write that throws reports nothing.
 */
@Suppress("TooManyFunctions")
class SessionReportingAttackDataSource(
    private val attackDataSource: AttackDataSource,
    private val sessionSavesDataSource: SessionSavesDataSource
) : AttackDataSource by attackDataSource {
    override fun createEnded(start: Instant, zoneId: String, end: Instant) =
        reported { attackDataSource.createEnded(start, zoneId, end) }

    override fun merge(
        survivorId: String,
        absorbedIds: List<String>,
        start: Instant,
        startZoneId: String,
        end: Instant?,
        functionalImpact: Int?,
        note: String
    ) = reported {
        attackDataSource.merge(
            survivorId,
            absorbedIds,
            start,
            startZoneId,
            end,
            functionalImpact,
            note
        )
    }

    override fun startIfNoneInProgress(start: Instant, zoneId: String) =
        reported { attackDataSource.startIfNoneInProgress(start, zoneId) }

    override fun addIntensityPoint(attackId: String, at: Instant, value: Int) =
        reported { attackDataSource.addIntensityPoint(attackId, at, value) }

    override fun replaceLatestIntensityPoint(attackId: String, at: Instant, value: Int) =
        reported { attackDataSource.replaceLatestIntensityPoint(attackId, at, value) }

    override fun removeIntensityPoint(attackId: String, point: IntensityPointDataModel) =
        reported { attackDataSource.removeIntensityPoint(attackId, point) }

    override fun updateStart(attackId: String, start: Instant) =
        reported { attackDataSource.updateStart(attackId, start) }

    override fun updateTimes(
        attackId: String,
        start: Instant,
        end: Instant?,
        pointsToRemove: List<IntensityPointDataModel>
    ) = reported { attackDataSource.updateTimes(attackId, start, end, pointsToRemove) }

    override fun restoreTimes(
        attackId: String,
        start: Instant,
        end: Instant?,
        points: List<IntensityPointDataModel>
    ) = reported { attackDataSource.restoreTimes(attackId, start, end, points) }

    override fun end(attackId: String, end: Instant) = reported {
        attackDataSource.end(attackId, end)
    }

    override fun reopen(attackId: String) = reported { attackDataSource.reopen(attackId) }

    override fun delete(attackId: String) = reported { attackDataSource.delete(attackId) }

    override fun softDelete(attackId: String) = reported { attackDataSource.softDelete(attackId) }

    override fun restore(attackId: String) = reported { attackDataSource.restore(attackId) }

    override fun updateLongAttackCheck(attackId: String, confirmedAt: Instant?, disabled: Boolean) =
        reported { attackDataSource.updateLongAttackCheck(attackId, confirmedAt, disabled) }

    override fun setTag(attackId: String, tag: AttackTagDataModel, selected: Boolean) =
        reported { attackDataSource.setTag(attackId, tag, selected) }

    override fun setFunctionalImpact(attackId: String, impact: Int?) =
        reported { attackDataSource.setFunctionalImpact(attackId, impact) }

    override fun setNote(attackId: String, note: String) =
        reported { attackDataSource.setNote(attackId, note) }

    private inline fun <T> reported(write: () -> T): T =
        write().also { sessionSavesDataSource.reportSaved() }
}
