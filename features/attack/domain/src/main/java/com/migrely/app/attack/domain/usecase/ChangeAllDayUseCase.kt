package com.migrely.app.attack.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.attack.domain.model.AllDayChangeDomainModel
import com.migrely.app.attack.domain.model.AttackDetailsLookupResultDomainModel
import com.migrely.app.attack.domain.model.AttackRangeDomainModel
import com.migrely.app.attack.domain.model.ChangeAllDayRequestDomainModel
import com.migrely.app.attack.domain.model.ChangeAllDayResultDomainModel
import com.migrely.app.attack.domain.repository.FindOverlappingAttacksRepository
import com.migrely.app.attack.domain.repository.GetAttackDetailsRepository
import com.migrely.app.attack.domain.repository.GetCurrentTimeRepository
import com.migrely.app.attack.domain.repository.UpdateAttackTimesRepository
import com.migrely.app.attack.domain.usecase.AttackTimesWriter.Outcome
import com.migrely.app.attackdays.domain.AllDay
import com.migrely.app.coroutine.CoroutineContextProvider
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * The "All day" switch in details (BRD D308 (9)), in the attack's own zone (D308 (10)). On, the attack becomes the
 * whole of its start date; off, it gets that date's usual times (D30); a new date makes it the whole of that date. Each
 * goes through the rules of a time edit ([AttackTimesWriter]): an overlap is named for "Merge them", and pain entries
 * left outside are removed. The old times and entries come back with [UndoTimesChangeUseCase] (EC-ATK-35). A change to
 * what the attack already is writes nothing (EC-ATK-37); an attack in progress is never all day (D308 (2)).
 */
class ChangeAllDayUseCase(
    private val getAttackDetailsRepository: GetAttackDetailsRepository,
    private val getCurrentTimeRepository: GetCurrentTimeRepository,
    findOverlappingAttacksRepository: FindOverlappingAttacksRepository,
    updateAttackTimesRepository: UpdateAttackTimesRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<
    ChangeAllDayRequestDomainModel,
    ChangeAllDayResultDomainModel
    >(coroutineContextProvider) {
    private val writer =
        AttackTimesWriter(findOverlappingAttacksRepository, updateAttackTimesRepository)

    override fun executeInBackground(
        request: ChangeAllDayRequestDomainModel
    ): ChangeAllDayResultDomainModel {
        val lookup = getAttackDetailsRepository.attackDetails(request.attackId)
        val attack = when (lookup) {
            is AttackDetailsLookupResultDomainModel.Found -> lookup.details
            AttackDetailsLookupResultDomainModel.NotFound ->
                return ChangeAllDayResultDomainModel.NotFound
            AttackDetailsLookupResultDomainModel.Failed ->
                return ChangeAllDayResultDomainModel.Failed
        }
        if (attack.isInProgress) return ChangeAllDayResultDomainModel.Unchanged
        val now = getCurrentTimeRepository.currentTime().instant
        val zone = attack.startZone
        val startDate = attack.start.atZone(zone).toLocalDate()
        // The date to make whole, or null for the usual times.
        val allDayDate = when (val change = request.change) {
            AllDayChangeDomainModel.TurnOn -> {
                if (attack.isAllDay) return ChangeAllDayResultDomainModel.Unchanged
                startDate
            }

            AllDayChangeDomainModel.TurnOff -> {
                if (!attack.isAllDay) return ChangeAllDayResultDomainModel.Unchanged
                null
            }

            is AllDayChangeDomainModel.MoveTo -> {
                if (attack.isAllDay && change.date == startDate) {
                    return ChangeAllDayResultDomainModel.Unchanged
                }
                change.date
            }
        }
        val times = timesFor(allDayDate, startDate, zone, now)
            ?: return ChangeAllDayResultDomainModel.NotYet
        val outcome = writer.write(
            attack,
            times.start,
            times.endInclusive,
            now,
            snaps = allDayDate == null
        )
        return when (outcome) {
            is Outcome.Written -> ChangeAllDayResultDomainModel.Changed(
                previousStart = attack.start,
                previousEnd = attack.end,
                removedPoints = outcome.removedPoints
            )

            is Outcome.InFuture -> ChangeAllDayResultDomainModel.NotYet
            is Outcome.Overlaps -> ChangeAllDayResultDomainModel.Overlaps(
                requested = AttackRangeDomainModel(times.start, times.endInclusive),
                attacks = outcome.attacks,
                // A merge covers the attack's old date too, so a new date is only changed again.
                mergeable = request.change !is AllDayChangeDomainModel.MoveTo
            )

            Outcome.StorageFull -> ChangeAllDayResultDomainModel.StorageFull
            // A whole day, or two usual hours, cannot snap down to nothing; if it did, nothing was written.
            Outcome.EndBeforeStart,
            Outcome.Failed -> ChangeAllDayResultDomainModel.Failed
        }
    }

    /**
     * The whole of [allDayDate], or the usual times of [startDate] when it is null; null when [allDayDate] is not over
     * yet in the attack's zone (D308 (3)). The usual times stay on [startDate]: when their end would pass its last
     * minute, both move back and keep their length, so turning "All day" off never reaches another date.
     */
    private fun timesFor(
        allDayDate: LocalDate?,
        startDate: LocalDate,
        zone: ZoneId,
        now: Instant
    ): ClosedRange<Instant>? {
        if (allDayDate == null) {
            return withinDate(UsualPastTimes.of(startDate, now, zone), startDate, zone)
        }
        val today = now.atZone(zone).toLocalDate()
        return if (allDayDate.isBefore(today)) AllDay.range(allDayDate, zone) else null
    }

    private fun withinDate(
        times: ClosedRange<Instant>,
        date: LocalDate,
        zone: ZoneId
    ): ClosedRange<Instant> {
        val lastMinute = AllDay.range(date, zone).endInclusive
        if (!times.endInclusive.isAfter(lastMinute)) return times
        val overrun = Duration.between(lastMinute, times.endInclusive)
        return times.start.minus(overrun)..lastMinute
    }
}
