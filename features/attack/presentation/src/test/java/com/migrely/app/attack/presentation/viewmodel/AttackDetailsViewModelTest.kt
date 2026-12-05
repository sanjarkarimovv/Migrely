package com.migrely.app.attack.presentation.viewmodel

import com.migrely.app.architecture.presentation.viewmodel.BaseViewModelTest
import com.migrely.app.attack.domain.model.AllDayChangeDomainModel
import com.migrely.app.attack.domain.model.AllDaySwitchDomainModel
import com.migrely.app.attack.domain.model.ChangeAllDayRequestDomainModel
import com.migrely.app.attack.domain.model.ChangeAllDayResultDomainModel
import com.migrely.app.attack.domain.model.AddCustomTagRequestDomainModel
import com.migrely.app.attack.domain.model.AddCustomTagResultDomainModel
import com.migrely.app.attack.domain.model.AddIntensityPointRequestDomainModel
import com.migrely.app.attack.domain.model.AddIntensityPointResultDomainModel
import com.migrely.app.attack.domain.model.AttackDetailsDomainModel
import com.migrely.app.attack.domain.model.AttackDetailsResultDomainModel
import com.migrely.app.attack.domain.model.AttackDetailsScreenDomainModel
import com.migrely.app.attack.domain.model.AttackIntakeDomainModel
import com.migrely.app.attack.domain.model.AttackIntakeEffectDomainModel
import com.migrely.app.attack.domain.model.AttackRangeDomainModel
import com.migrely.app.attack.domain.model.AttackTagDomainModel
import com.migrely.app.attack.domain.model.CustomTagDomainModel
import com.migrely.app.attack.domain.model.HeadLocationDomainModel
import com.migrely.app.attack.domain.model.IntensityPointDomainModel
import com.migrely.app.attack.domain.model.MergeAttacksRequestDomainModel
import com.migrely.app.attack.domain.model.MergeAttacksResultDomainModel
import com.migrely.app.attack.domain.model.RemoveIntensityPointRequestDomainModel
import com.migrely.app.attack.domain.model.RestoreIntakeRequestDomainModel
import com.migrely.app.attack.domain.model.SelectAttackTagRequestDomainModel
import com.migrely.app.attack.domain.model.SetFunctionalImpactRequestDomainModel
import com.migrely.app.attack.domain.model.SetIntakeEffectRequestDomainModel
import com.migrely.app.attack.domain.model.TagKindDomainModel
import com.migrely.app.attack.domain.model.TimeFieldDomainModel
import com.migrely.app.attack.domain.model.UndoTimesChangeRequestDomainModel
import com.migrely.app.attack.domain.model.UndoTimesChangeResultDomainModel
import com.migrely.app.attack.domain.model.UpdateAttackNoteRequestDomainModel
import com.migrely.app.attack.domain.model.UpdateAttackNoteResultDomainModel
import com.migrely.app.attack.domain.model.UpdateAttackTimesRequestDomainModel
import com.migrely.app.attack.domain.model.UpdateAttackTimesResultDomainModel
import com.migrely.app.attack.domain.model.WriteResultDomainModel
import com.migrely.app.attack.domain.usecase.AddCustomTagUseCase
import com.migrely.app.attack.domain.usecase.AddIntensityPointUseCase
import com.migrely.app.attack.domain.usecase.ArchiveCustomTagUseCase
import com.migrely.app.attack.domain.usecase.ChangeAllDayUseCase
import com.migrely.app.attack.domain.usecase.DeleteAttackUseCase
import com.migrely.app.attack.domain.usecase.GetAttackDetailsUseCase
import com.migrely.app.attack.domain.usecase.MarkSafetyCardShownUseCase
import com.migrely.app.attack.domain.usecase.MergeAttacksUseCase
import com.migrely.app.attack.domain.usecase.RemoveIntakeUseCase
import com.migrely.app.attack.domain.usecase.RemoveIntensityPointUseCase
import com.migrely.app.attack.domain.usecase.RestoreIntakeUseCase
import com.migrely.app.attack.domain.usecase.SelectAttackTagUseCase
import com.migrely.app.attack.domain.usecase.SetFunctionalImpactUseCase
import com.migrely.app.attack.domain.usecase.SetIntakeEffectUseCase
import com.migrely.app.attack.domain.usecase.UndoTimesChangeUseCase
import com.migrely.app.attack.domain.usecase.UpdateAttackNoteUseCase
import com.migrely.app.attack.domain.usecase.UpdateAttackTimesUseCase
import com.migrely.app.attack.presentation.mapper.AllDaySwitchPresentationMapper
import com.migrely.app.attack.presentation.mapper.AttackDetailsPresentationMapper
import com.migrely.app.attack.presentation.mapper.AttackIntakeDomainMapper
import com.migrely.app.attack.presentation.mapper.AttackIntakePresentationMapper
import com.migrely.app.attack.presentation.mapper.AttackRangePresentationMapper
import com.migrely.app.attack.presentation.mapper.AttackTagDomainMapper
import com.migrely.app.attack.presentation.mapper.BuiltInSymptomDomainMapper
import com.migrely.app.attack.presentation.mapper.BuiltInSymptomPresentationMapper
import com.migrely.app.attack.presentation.mapper.BuiltInTriggerDomainMapper
import com.migrely.app.attack.presentation.mapper.BuiltInTriggerPresentationMapper
import com.migrely.app.attack.presentation.mapper.CustomTagDomainMapper
import com.migrely.app.attack.presentation.mapper.CustomTagPresentationMapper
import com.migrely.app.attack.presentation.mapper.FunctionalImpactDomainMapper
import com.migrely.app.attack.presentation.mapper.FunctionalImpactPresentationMapper
import com.migrely.app.attack.presentation.mapper.HeadLocationDomainMapper
import com.migrely.app.attack.presentation.mapper.HeadLocationPresentationMapper
import com.migrely.app.attack.presentation.mapper.IntensityPointDomainMapper
import com.migrely.app.attack.presentation.mapper.IntensityPointPresentationMapper
import com.migrely.app.attack.presentation.mapper.TagKindDomainMapper
import com.migrely.app.attack.presentation.mapper.TagKindPresentationMapper
import com.migrely.app.attack.presentation.mapper.TimeFieldPresentationMapper
import com.migrely.app.attack.presentation.model.AllDaySwitchPresentationModel
import com.migrely.app.attack.presentation.model.AttackDetailsPresentationNotification
import com.migrely.app.attack.presentation.model.AttackDetailsViewState
import com.migrely.app.attack.presentation.model.AttackIntakeEffectPresentationModel
import com.migrely.app.attack.presentation.model.AttackIntakePresentationModel
import com.migrely.app.attack.presentation.model.AttackRangePresentationModel
import com.migrely.app.attack.presentation.model.AttackTagPresentationModel
import com.migrely.app.attack.presentation.model.HeadLocationPresentationModel
import com.migrely.app.attack.presentation.model.IntensityPointPresentationModel
import com.migrely.app.attack.presentation.model.PointRejectionPresentationModel
import com.migrely.app.attack.presentation.model.TagKindPresentationModel
import com.migrely.app.attack.presentation.model.TimeFieldPresentationModel
import com.migrely.app.attack.presentation.model.TimeRejectionPresentationModel
import com.migrely.app.attack.presentation.model.TimesUndoPresentationModel
import com.migrely.app.attack.presentation.navigation.AttackDetailsPresentationNavigationEvent
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.CoroutineStart.UNDISPATCHED
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

private val START: Instant = Instant.parse("2026-10-23T09:00:00Z")
private val END: Instant = START.plusSeconds(7_200)
private val DETAILS = AttackDetailsDomainModel(
    id = "a",
    start = START,
    startZone = ZoneId.of("Asia/Tashkent"),
    end = END,
    intensityPoints = emptyList(),
    locations = emptySet(),
    symptoms = emptySet(),
    triggers = emptySet(),
    functionalImpact = null,
    note = ""
)
private val SCREEN = AttackDetailsScreenDomainModel(
    DETAILS,
    emptyList(),
    emptyList(),
    END,
    AllDaySwitchDomainModel.NotYet
)

@RunWith(MockitoJUnitRunner::class)
class AttackDetailsViewModelTest :
    BaseViewModelTest<
        AttackDetailsViewState,
        AttackDetailsPresentationNotification,
        AttackDetailsViewModel
        >() {
    @Mock private lateinit var getAttackDetailsUseCase: GetAttackDetailsUseCase

    @Mock private lateinit var updateAttackTimesUseCase: UpdateAttackTimesUseCase

    @Mock private lateinit var undoTimesChangeUseCase: UndoTimesChangeUseCase

    @Mock private lateinit var addIntensityPointUseCase: AddIntensityPointUseCase

    @Mock private lateinit var removeIntensityPointUseCase: RemoveIntensityPointUseCase

    @Mock private lateinit var selectAttackTagUseCase: SelectAttackTagUseCase

    @Mock private lateinit var setFunctionalImpactUseCase: SetFunctionalImpactUseCase

    @Mock private lateinit var updateAttackNoteUseCase: UpdateAttackNoteUseCase

    @Mock private lateinit var addCustomTagUseCase: AddCustomTagUseCase

    @Mock private lateinit var archiveCustomTagUseCase: ArchiveCustomTagUseCase

    @Mock private lateinit var deleteAttackUseCase: DeleteAttackUseCase

    @Mock private lateinit var mergeAttacksUseCase: MergeAttacksUseCase

    @Mock private lateinit var removeIntakeUseCase: RemoveIntakeUseCase

    @Mock private lateinit var restoreIntakeUseCase: RestoreIntakeUseCase

    @Mock private lateinit var setIntakeEffectUseCase: SetIntakeEffectUseCase

    @Mock private lateinit var markSafetyCardShownUseCase: MarkSafetyCardShownUseCase

    @Mock private lateinit var changeAllDayUseCase: ChangeAllDayUseCase

    private val presentationMapper = AttackDetailsPresentationMapper(
        HeadLocationPresentationMapper(),
        BuiltInSymptomPresentationMapper(),
        BuiltInTriggerPresentationMapper(),
        CustomTagPresentationMapper(TagKindPresentationMapper()),
        FunctionalImpactPresentationMapper(),
        IntensityPointPresentationMapper(),
        AttackIntakePresentationMapper(),
        AllDaySwitchPresentationMapper()
    )
    private val ready = AttackDetailsViewState.Ready(presentationMapper.toPresentation(SCREEN))

    @Before
    fun setUp() {
        classUnderTest = AttackDetailsViewModel(
            getAttackDetailsUseCase,
            updateAttackTimesUseCase,
            undoTimesChangeUseCase,
            addIntensityPointUseCase,
            removeIntensityPointUseCase,
            selectAttackTagUseCase,
            setFunctionalImpactUseCase,
            updateAttackNoteUseCase,
            addCustomTagUseCase,
            archiveCustomTagUseCase,
            deleteAttackUseCase,
            mergeAttacksUseCase,
            presentationMapper,
            AttackTagDomainMapper(
                HeadLocationDomainMapper(),
                BuiltInSymptomDomainMapper(),
                BuiltInTriggerDomainMapper(),
                CustomTagDomainMapper(TagKindDomainMapper())
            ),
            FunctionalImpactDomainMapper(),
            IntensityPointDomainMapper(),
            IntensityPointPresentationMapper(),
            TagKindDomainMapper(),
            AttackRangePresentationMapper(),
            TimeFieldPresentationMapper(),
            removeIntakeUseCase,
            restoreIntakeUseCase,
            AttackIntakeDomainMapper(),
            setIntakeEffectUseCase,
            markSafetyCardShownUseCase,
            changeAllDayUseCase,
            useCaseExecutor
        )
    }

    private fun givenDetails(
        result: AttackDetailsResultDomainModel = AttackDetailsResultDomainModel.Loaded(SCREEN)
    ) {
        getAttackDetailsUseCase.givenSuccessfulExecution("a", result)
    }

    private fun givenTimes(
        start: Instant,
        end: Instant?,
        result: UpdateAttackTimesResultDomainModel
    ) {
        updateAttackTimesUseCase.givenSuccessfulExecution(
            UpdateAttackTimesRequestDomainModel("a", start, end),
            result
        )
    }

    @Test
    fun `When entering then shows loading and then the details`() = runTest {
        givenDetails()
        val states = async(start = UNDISPATCHED) { classUnderTest.viewState.take(2).toList() }

        classUnderTest.onEnter("a", attacksMerged = false)

        assertEquals(listOf(AttackDetailsViewState.Loading, ready), states.await())
    }

    @Test
    fun `Given the attack is gone when entering then not found`() = runTest {
        givenDetails(AttackDetailsResultDomainModel.NotFound)
        val states = async(start = UNDISPATCHED) { classUnderTest.viewState.take(2).toList() }

        classUnderTest.onEnter("a", attacksMerged = false)

        assertEquals(AttackDetailsViewState.NotFound, states.await().last())
    }

    @Test
    fun `Given a valid start when changing times then reloads without a message`() = runTest {
        val newStart = START.minusSeconds(600)
        givenTimes(
            newStart,
            END,
            UpdateAttackTimesResultDomainModel.Updated(START, END, emptyList())
        )
        givenDetails()
        val state = nextViewState()

        classUnderTest.onTimesAction("a", TimeFieldPresentationModel.Start, newStart, END)

        assertEquals(ready, state.await())
    }

    @Test
    fun `Given points left outside when changing the end then offers to undo with the old times`() =
        runTest {
            val removed = IntensityPointDomainModel(END.minusSeconds(60), 8)
            val newEnd = END.minusSeconds(3_600)
            givenTimes(
                START,
                newEnd,
                UpdateAttackTimesResultDomainModel.Updated(START, END, listOf(removed))
            )
            givenDetails()
            val notification = nextNotification()

            classUnderTest.onTimesAction("a", TimeFieldPresentationModel.End, START, newEnd)

            assertEquals(
                AttackDetailsPresentationNotification.PointsRemovedByTimeChange(
                    TimesUndoPresentationModel(
                        "a",
                        START,
                        END,
                        listOf(IntensityPointPresentationModel(removed.at, 8))
                    )
                ),
                notification.await()
            )
        }

    @Test
    fun `Given an end in the future when changing times then rejects the end`() = runTest {
        givenTimes(
            START,
            END,
            UpdateAttackTimesResultDomainModel.InFuture(TimeFieldDomainModel.End)
        )
        val notification = nextNotification()

        classUnderTest.onTimesAction("a", TimeFieldPresentationModel.End, START, END)

        assertEquals(
            AttackDetailsPresentationNotification.TimeRejected(
                TimeFieldPresentationModel.End,
                TimeRejectionPresentationModel.InFuture
            ),
            notification.await()
        )
    }

    @Test
    fun `Given a start after the end when changing the start then rejects it under the start`() =
        runTest {
            givenTimes(END, END, UpdateAttackTimesResultDomainModel.EndBeforeStart)
            val notification = nextNotification()

            classUnderTest.onTimesAction("a", TimeFieldPresentationModel.Start, END, END)

            assertEquals(
                AttackDetailsPresentationNotification.TimeRejected(
                    TimeFieldPresentationModel.Start,
                    TimeRejectionPresentationModel.EndBeforeStart
                ),
                notification.await()
            )
        }

    @Test
    fun `Given an overlap when changing the start then names the other attack`() = runTest {
        val otherStart = START.minusSeconds(7_200)
        val otherEnd = START.minusSeconds(1_800)
        givenTimes(
            START.minusSeconds(3_600),
            END,
            UpdateAttackTimesResultDomainModel.Overlaps(
                listOf(AttackRangeDomainModel(otherStart, otherEnd))
            )
        )
        val notification = nextNotification()

        classUnderTest.onTimesAction(
            "a",
            TimeFieldPresentationModel.Start,
            START.minusSeconds(3_600),
            END
        )

        assertEquals(
            AttackDetailsPresentationNotification.TimeRejected(
                TimeFieldPresentationModel.Start,
                TimeRejectionPresentationModel.Overlaps(
                    listOf(AttackRangePresentationModel(otherStart, otherEnd)),
                    START.minusSeconds(3_600),
                    END
                )
            ),
            notification.await()
        )
    }

    @Test
    fun `When undoing a time change then restores and confirms`() = runTest {
        val point = IntensityPointPresentationModel(END, 8)
        undoTimesChangeUseCase.givenSuccessfulExecution(
            UndoTimesChangeRequestDomainModel(
                "a",
                START,
                END,
                listOf(IntensityPointDomainModel(END, 8))
            ),
            UndoTimesChangeResultDomainModel.Restored
        )
        givenDetails()
        val notification = nextNotification()

        classUnderTest.onUndoTimesChangeAction(
            TimesUndoPresentationModel("a", START, END, listOf(point))
        )

        assertEquals(AttackDetailsPresentationNotification.Undone, notification.await())
    }

    @Test
    fun `Given the first 10 when adding a point then shows the safety card`() = runTest {
        val at = START.plusSeconds(60)
        addIntensityPointUseCase.givenSuccessfulExecution(
            AddIntensityPointRequestDomainModel("a", IntensityPointDomainModel(at, 10)),
            AddIntensityPointResultDomainModel.Added(firstMaximum = true)
        )
        givenDetails()
        val notification = nextNotification()

        classUnderTest.onAddPointAction("a", IntensityPointPresentationModel(at, 10))

        assertEquals(
            AttackDetailsPresentationNotification.FirstMaximumRecorded,
            notification.await()
        )
        // Its moment is kept, so no rating is asked for in the next 3 days (BRD D188).
        verify(useCaseExecutor).execute(
            useCase = eq(markSafetyCardShownUseCase),
            onResult = any(),
            onException = any()
        )
    }

    @Test
    fun `Given a 10 that is not the first when adding a point then no safety card is marked`() {
        val at = START.plusSeconds(60)
        addIntensityPointUseCase.givenSuccessfulExecution(
            AddIntensityPointRequestDomainModel("a", IntensityPointDomainModel(at, 10)),
            AddIntensityPointResultDomainModel.Added(firstMaximum = false)
        )
        givenDetails()

        classUnderTest.onAddPointAction("a", IntensityPointPresentationModel(at, 10))

        verify(useCaseExecutor, never()).execute(
            useCase = eq(markSafetyCardShownUseCase),
            onResult = any(),
            onException = any()
        )
    }

    /** Every message [action] shows, in order, once the collector has run. */
    private fun TestScope.messagesOf(
        action: () -> Unit
    ): List<AttackDetailsPresentationNotification> {
        val messages = mutableListOf<AttackDetailsPresentationNotification>()
        val collector = launch(start = UNDISPATCHED) {
            classUnderTest.notification.toList(messages)
        }
        action()
        runCurrent()
        collector.cancel()
        return messages
    }

    private fun TestScope.messagesWhenAdding10(
        result: AddIntensityPointResultDomainModel,
        at: Instant = START.plusSeconds(60)
    ): List<AttackDetailsPresentationNotification> {
        addIntensityPointUseCase.givenSuccessfulExecution(
            AddIntensityPointRequestDomainModel("a", IntensityPointDomainModel(at, 10)),
            result
        )
        givenDetails()
        return messagesOf {
            classUnderTest.onAddPointAction("a", IntensityPointPresentationModel(at, 10))
        }
    }

    @Test
    fun `Given a first 10 saved then the card shows, then the save`() = runTest {
        assertEquals(
            listOf(
                AttackDetailsPresentationNotification.FirstMaximumRecorded,
                AttackDetailsPresentationNotification.Saved
            ),
            messagesWhenAdding10(AddIntensityPointResultDomainModel.Added(firstMaximum = true))
        )
    }

    @Test
    fun `Given a first 10 hits a full disk then the card shows, then storage full`() = runTest {
        assertEquals(
            listOf(
                AttackDetailsPresentationNotification.FirstMaximumRecorded,
                AttackDetailsPresentationNotification.StorageFull
            ),
            messagesWhenAdding10(
                AddIntensityPointResultDomainModel.StorageFull(firstMaximum = true)
            )
        )
    }

    @Test
    fun `Given a first 10 fails to save then the card shows, then the failure`() = runTest {
        assertEquals(
            listOf(
                AttackDetailsPresentationNotification.FirstMaximumRecorded,
                AttackDetailsPresentationNotification.SomethingWentWrong
            ),
            messagesWhenAdding10(AddIntensityPointResultDomainModel.Failed(firstMaximum = true))
        )
    }

    @Test
    fun `Given a first 10 outside the attack then the card shows, then the rejection`() = runTest {
        assertEquals(
            listOf(
                AttackDetailsPresentationNotification.FirstMaximumRecorded,
                AttackDetailsPresentationNotification.PointRejected(
                    PointRejectionPresentationModel.OutsideAttack
                )
            ),
            messagesWhenAdding10(
                AddIntensityPointResultDomainModel.OutsideAttack(firstMaximum = true),
                END.plusSeconds(60)
            )
        )
    }

    @Test
    fun `Given a first 10 in the future then the card shows, then the rejection`() = runTest {
        assertEquals(
            listOf(
                AttackDetailsPresentationNotification.FirstMaximumRecorded,
                AttackDetailsPresentationNotification.PointRejected(
                    PointRejectionPresentationModel.InFuture
                )
            ),
            messagesWhenAdding10(AddIntensityPointResultDomainModel.InFuture(firstMaximum = true))
        )
    }

    @Test
    fun `Given a later 10 hits a full disk then only storage full shows`() = runTest {
        assertEquals(
            listOf(AttackDetailsPresentationNotification.StorageFull),
            messagesWhenAdding10(
                AddIntensityPointResultDomainModel.StorageFull(firstMaximum = false)
            )
        )
    }

    @Test
    fun `Given the attack is gone when adding a 10 then no card`() = runTest {
        val state = nextViewState()

        val messages = messagesWhenAdding10(AddIntensityPointResultDomainModel.NotFound)

        assertEquals(emptyList<AttackDetailsPresentationNotification>(), messages)
        assertEquals(AttackDetailsViewState.NotFound, state.await())
    }

    @Test
    fun `Given a time outside the attack when adding a point then rejects it`() = runTest {
        val at = END.plusSeconds(60)
        addIntensityPointUseCase.givenSuccessfulExecution(
            AddIntensityPointRequestDomainModel("a", IntensityPointDomainModel(at, 5)),
            AddIntensityPointResultDomainModel.OutsideAttack(firstMaximum = false)
        )
        val notification = nextNotification()

        classUnderTest.onAddPointAction("a", IntensityPointPresentationModel(at, 5))

        assertEquals(
            AttackDetailsPresentationNotification.PointRejected(
                PointRejectionPresentationModel.OutsideAttack
            ),
            notification.await()
        )
    }

    @Test
    fun `When removing a point then offers to undo it`() = runTest {
        val point = IntensityPointPresentationModel(START, 6)
        removeIntensityPointUseCase.givenSuccessfulExecution(
            RemoveIntensityPointRequestDomainModel("a", IntensityPointDomainModel(START, 6)),
            WriteResultDomainModel.Written
        )
        givenDetails()
        val notification = nextNotification()

        classUnderTest.onRemovePointAction("a", point)

        assertEquals(
            AttackDetailsPresentationNotification.PointRemoved("a", point),
            notification.await()
        )
    }

    @Test
    fun `When selecting a location then stores the domain tag and reloads`() = runTest {
        selectAttackTagUseCase.givenSuccessfulExecution(
            SelectAttackTagRequestDomainModel(
                "a",
                AttackTagDomainModel.Location(HeadLocationDomainModel.Forehead),
                true
            ),
            WriteResultDomainModel.Written
        )
        givenDetails()
        val state = nextViewState()

        classUnderTest.onTagAction(
            "a",
            AttackTagPresentationModel.Location(HeadLocationPresentationModel.Forehead),
            selected = true
        )

        assertEquals(ready, state.await())
    }

    @Test
    fun `Given the list is full when adding a custom trigger then says so`() = runTest {
        addCustomTagUseCase.givenSuccessfulExecution(
            AddCustomTagRequestDomainModel("a", TagKindDomainModel.Trigger, "Perfume"),
            AddCustomTagResultDomainModel.LimitReached
        )
        val notification = nextNotification()

        classUnderTest.onAddCustomTagAction("a", TagKindPresentationModel.Trigger, "Perfume")

        assertEquals(AttackDetailsPresentationNotification.TagLimitReached, notification.await())
    }

    @Test
    fun `Given storage is full when saving the note then says so`() = runTest {
        updateAttackNoteUseCase.givenSuccessfulExecution(
            UpdateAttackNoteRequestDomainModel("a", "Note"),
            UpdateAttackNoteResultDomainModel.StorageFull
        )
        val notification = nextNotification()

        classUnderTest.onNoteAction("a", "Note")

        assertEquals(AttackDetailsPresentationNotification.StorageFull, notification.await())
    }

    @Test
    fun `When deleting then leaves for home`() = runTest {
        deleteAttackUseCase.givenSuccessfulExecution("a", WriteResultDomainModel.Written)
        val event = async(start = UNDISPATCHED) { classUnderTest.navigationEvent.first() }

        classUnderTest.onDeleteAction("a")

        assertEquals(AttackDetailsPresentationNavigationEvent.OnAttackDeleted, event.await())
    }

    @Test
    fun `Given storage is full when deleting then stays and says so`() = runTest {
        deleteAttackUseCase.givenSuccessfulExecution("a", WriteResultDomainModel.StorageFull)
        val notification = nextNotification()

        classUnderTest.onDeleteAction("a")

        assertEquals(AttackDetailsPresentationNotification.StorageFull, notification.await())
    }

    @Test
    fun `When leaving then emits the leave event`() = runTest {
        val event = async(start = UNDISPATCHED) { classUnderTest.navigationEvent.first() }

        classUnderTest.onLeaveAction()

        assertTrue(event.await() is AttackDetailsPresentationNavigationEvent.OnLeave)
    }

    @Test
    fun `Given the screen opens on a merge when entering then confirms the merge`() = runTest {
        givenDetails()
        val notification = nextNotification()

        classUnderTest.onEnter("a", attacksMerged = true)

        assertEquals(AttackDetailsPresentationNotification.AttacksMerged, notification.await())
    }

    @Test
    fun `When merging then confirms and reloads`() = runTest {
        givenMerge(START.minusSeconds(3_600), END, MergeAttacksResultDomainModel.Merged("a"))
        givenDetails()
        val notification = nextNotification()
        val state = nextViewState()

        classUnderTest.onMergeAction("a", START.minusSeconds(3_600), END, note = null)

        assertEquals(AttackDetailsPresentationNotification.AttacksMerged, notification.await())
        assertEquals(ready, state.await())
    }

    @Test
    fun `Given an edited note when merging then sends it with the merge`() = runTest {
        givenMerge(START, END, MergeAttacksResultDomainModel.Merged("a"), note = "Took ibuprofen")
        givenDetails()
        val notification = nextNotification()

        classUnderTest.onMergeAction("a", START, END, note = "Took ibuprofen")

        assertEquals(AttackDetailsPresentationNotification.AttacksMerged, notification.await())
    }

    @Test
    fun `Given nothing overlaps any more when merging then reloads without a message`() = runTest {
        givenMerge(START, END, MergeAttacksResultDomainModel.Saved("a"))
        givenDetails()
        val state = nextViewState()

        classUnderTest.onMergeAction("a", START, END, note = null)

        assertEquals(ready, state.await())
    }

    @Test
    fun `Given the start is now in the future when merging then rejects the start`() = runTest {
        givenMerge(
            START,
            END,
            MergeAttacksResultDomainModel.InFuture(TimeFieldDomainModel.Start)
        )
        val notification = nextNotification()

        classUnderTest.onMergeAction("a", START, END, note = null)

        assertEquals(
            AttackDetailsPresentationNotification.TimeRejected(
                TimeFieldPresentationModel.Start,
                TimeRejectionPresentationModel.InFuture
            ),
            notification.await()
        )
    }

    @Test
    fun `Given the attack is gone when merging then not found`() = runTest {
        givenMerge(START, END, MergeAttacksResultDomainModel.NotFound)
        val state = nextViewState()

        classUnderTest.onMergeAction("a", START, END, note = null)

        assertEquals(AttackDetailsViewState.NotFound, state.await())
    }

    @Test
    fun `Given storage is full when merging then says so`() = runTest {
        givenMerge(START, END, MergeAttacksResultDomainModel.StorageFull)
        val notification = nextNotification()

        classUnderTest.onMergeAction("a", START, END, note = null)

        assertEquals(AttackDetailsPresentationNotification.StorageFull, notification.await())
    }

    private fun givenMerge(
        start: Instant,
        end: Instant?,
        result: MergeAttacksResultDomainModel,
        note: String? = null
    ) {
        mergeAttacksUseCase.givenSuccessfulExecution(
            MergeAttacksRequestDomainModel("a", start, end, editedNote = note),
            result
        )
    }

    private fun TestScope.nextViewState() = async(start = UNDISPATCHED) {
        classUnderTest.viewState.first()
    }

    private fun TestScope.nextNotification() = async(start = UNDISPATCHED) {
        classUnderTest.notification.first()
    }

    private val intake = AttackIntakePresentationModel(
        "i",
        "m",
        "Ibuprofen",
        "400 mg",
        Instant.parse("2026-10-24T09:20:00Z"),
        ZoneId.of("Asia/Tashkent")
    )

    @Test
    fun `When logging a medication then opens Medication taken for the attack`() = runTest {
        val event = async(start = UNDISPATCHED) { classUnderTest.navigationEvent.first() }

        classUnderTest.onLogMedicationAction("a")

        assertEquals(AttackDetailsPresentationNavigationEvent.OnLogMedication("a"), event.await())
    }

    @Test
    fun `When removing an intake then offers its undo`() = runTest {
        removeIntakeUseCase.givenSuccessfulExecution("i", WriteResultDomainModel.Written)
        val notification = async(start = UNDISPATCHED) { classUnderTest.notification.first() }

        classUnderTest.onRemoveIntakeAction("a", intake)

        assertEquals(
            AttackDetailsPresentationNotification.IntakeRemoved("a", intake),
            notification.await()
        )
    }

    @Test
    fun `When undoing an intake removal then stores the same intake again`() = runTest {
        restoreIntakeUseCase.givenSuccessfulExecution(
            RestoreIntakeRequestDomainModel(
                "a",
                AttackIntakeDomainModel(
                    "i",
                    "m",
                    "Ibuprofen",
                    "400 mg",
                    intake.takenAt,
                    intake.zone
                )
            ),
            WriteResultDomainModel.Written
        )
        val notification = async(start = UNDISPATCHED) { classUnderTest.notification.first() }

        classUnderTest.onUndoIntakeRemovalAction("a", intake)

        assertEquals(AttackDetailsPresentationNotification.Undone, notification.await())
    }

    @Test
    fun `When answering about an intake then stores it and reloads the details`() = runTest {
        setIntakeEffectUseCase.givenSuccessfulExecution(
            SetIntakeEffectRequestDomainModel("i", AttackIntakeEffectDomainModel.ALot),
            WriteResultDomainModel.Written
        )
        givenDetails()
        val state = async(start = UNDISPATCHED) { classUnderTest.viewState.first() }

        classUnderTest.onIntakeEffectAction("a", "i", AttackIntakeEffectPresentationModel.ALot)

        assertEquals(ready, state.await())
    }

    @Test
    fun `Given storage is full when answering about an intake then says so`() = runTest {
        setIntakeEffectUseCase.givenSuccessfulExecution(
            SetIntakeEffectRequestDomainModel("i", AttackIntakeEffectDomainModel.NotAtAll),
            WriteResultDomainModel.StorageFull
        )
        val notification = async(start = UNDISPATCHED) { classUnderTest.notification.first() }

        classUnderTest.onIntakeEffectAction("a", "i", AttackIntakeEffectPresentationModel.NotAtAll)

        assertEquals(AttackDetailsPresentationNotification.StorageFull, notification.await())
    }

    @Test
    fun `When undoing the removal of an answered intake then its answer is stored again`() =
        runTest {
            val answered = intake.copy(effect = AttackIntakeEffectPresentationModel.ALittle)
            restoreIntakeUseCase.givenSuccessfulExecution(
                RestoreIntakeRequestDomainModel(
                    "a",
                    AttackIntakeDomainModel(
                        "i",
                        "m",
                        "Ibuprofen",
                        "400 mg",
                        intake.takenAt,
                        intake.zone,
                        AttackIntakeEffectDomainModel.ALittle
                    )
                ),
                WriteResultDomainModel.Written
            )
            val notification = async(start = UNDISPATCHED) { classUnderTest.notification.first() }

            classUnderTest.onUndoIntakeRemovalAction("a", answered)

            assertEquals(AttackDetailsPresentationNotification.Undone, notification.await())
        }

    // A write that saves with no message of its own says so, so the screen can replace an error with
    // "Saved." (BRD D165 (4), EC-UX-34; #167). One test per write path.

    private fun TestScope.assertSavedOnly(action: () -> Unit) {
        assertEquals(listOf(AttackDetailsPresentationNotification.Saved), messagesOf(action))
    }

    @Test
    fun `Given a point saves when adding it then says it saved`() = runTest {
        val at = START.plusSeconds(60)
        addIntensityPointUseCase.givenSuccessfulExecution(
            AddIntensityPointRequestDomainModel("a", IntensityPointDomainModel(at, 6)),
            AddIntensityPointResultDomainModel.Added(firstMaximum = false)
        )
        givenDetails()

        assertSavedOnly {
            classUnderTest.onAddPointAction("a", IntensityPointPresentationModel(at, 6))
        }
    }

    @Test
    fun `Given new times save with no point left out then says it saved`() = runTest {
        val newStart = START.minusSeconds(600)
        givenTimes(
            newStart,
            END,
            UpdateAttackTimesResultDomainModel.Updated(START, END, emptyList())
        )
        givenDetails()

        assertSavedOnly {
            classUnderTest.onTimesAction("a", TimeFieldPresentationModel.Start, newStart, END)
        }
    }

    @Test
    fun `Given nothing overlaps any more when merging then says it saved`() = runTest {
        givenMerge(START, END, MergeAttacksResultDomainModel.Saved("a"))
        givenDetails()

        assertSavedOnly { classUnderTest.onMergeAction("a", START, END, note = null) }
    }

    @Test
    fun `Given the note saves then says it saved`() = runTest {
        updateAttackNoteUseCase.givenSuccessfulExecution(
            UpdateAttackNoteRequestDomainModel("a", "Note"),
            UpdateAttackNoteResultDomainModel.Saved
        )
        givenDetails()

        assertSavedOnly { classUnderTest.onNoteAction("a", "Note") }
    }

    @Test
    fun `Given a tag saves then says it saved`() = runTest {
        selectAttackTagUseCase.givenSuccessfulExecution(
            SelectAttackTagRequestDomainModel(
                "a",
                AttackTagDomainModel.Location(HeadLocationDomainModel.Forehead),
                true
            ),
            WriteResultDomainModel.Written
        )
        givenDetails()

        assertSavedOnly {
            classUnderTest.onTagAction(
                "a",
                AttackTagPresentationModel.Location(HeadLocationPresentationModel.Forehead),
                selected = true
            )
        }
    }

    @Test
    fun `Given the impact saves then says it saved`() = runTest {
        setFunctionalImpactUseCase.givenSuccessfulExecution(
            SetFunctionalImpactRequestDomainModel("a", null),
            WriteResultDomainModel.Written
        )
        givenDetails()

        assertSavedOnly { classUnderTest.onImpactAction("a", null) }
    }

    @Test
    fun `Given an intake's effect saves then says it saved`() = runTest {
        setIntakeEffectUseCase.givenSuccessfulExecution(
            SetIntakeEffectRequestDomainModel("i", AttackIntakeEffectDomainModel.ALot),
            WriteResultDomainModel.Written
        )
        givenDetails()

        assertSavedOnly {
            classUnderTest.onIntakeEffectAction("a", "i", AttackIntakeEffectPresentationModel.ALot)
        }
    }

    @Test
    fun `Given a custom tag saves then says it saved`() = runTest {
        addCustomTagUseCase.givenSuccessfulExecution(
            AddCustomTagRequestDomainModel("a", TagKindDomainModel.Trigger, "Perfume"),
            AddCustomTagResultDomainModel.Added(
                CustomTagDomainModel("t", TagKindDomainModel.Trigger, "Perfume", archived = false)
            )
        )
        givenDetails()

        assertSavedOnly {
            classUnderTest.onAddCustomTagAction("a", TagKindPresentationModel.Trigger, "Perfume")
        }
    }

    @Test
    fun `Given a custom tag is archived then says it saved`() = runTest {
        archiveCustomTagUseCase.givenSuccessfulExecution("t", WriteResultDomainModel.Written)
        givenDetails()

        assertSavedOnly { classUnderTest.onArchiveCustomTagAction("a", "t") }
    }

    @Test
    fun `Given a write with its own message then it does not also say it saved`() = runTest {
        val point = IntensityPointPresentationModel(START.plusSeconds(60), 6)
        removeIntensityPointUseCase.givenSuccessfulExecution(
            RemoveIntensityPointRequestDomainModel("a", IntensityPointDomainModel(point.at, 6)),
            WriteResultDomainModel.Written
        )
        givenDetails()

        assertEquals(
            listOf(AttackDetailsPresentationNotification.PointRemoved("a", point)),
            messagesOf { classUnderTest.onRemovePointAction("a", point) }
        )
    }

    @Test
    fun `Given a write fails then it does not say it saved`() = runTest {
        updateAttackNoteUseCase.givenSuccessfulExecution(
            UpdateAttackNoteRequestDomainModel("a", "Note"),
            UpdateAttackNoteResultDomainModel.StorageFull
        )

        assertEquals(
            listOf(AttackDetailsPresentationNotification.StorageFull),
            messagesOf { classUnderTest.onNoteAction("a", "Note") }
        )
    }

    @Test
    fun `When the details only reload on resume then nothing says it saved`() = runTest {
        givenDetails()

        assertEquals(
            emptyList<AttackDetailsPresentationNotification>(),
            messagesOf {
                classUnderTest.onResume("a")
            }
        )
    }

    private fun givenAllDay(change: AllDayChangeDomainModel, result: ChangeAllDayResultDomainModel) {
        changeAllDayUseCase.givenSuccessfulExecution(
            ChangeAllDayRequestDomainModel("a", change),
            result
        )
    }

    private val wholeDayStart = Instant.parse("2026-10-22T19:00:00Z")
    private val wholeDayEnd = Instant.parse("2026-10-23T18:59:00Z")

    @Test
    fun `Given no entry removed when turning all day on then says the time changed, with undo`() =
        runTest {
            givenAllDay(
                AllDayChangeDomainModel.TurnOn,
                ChangeAllDayResultDomainModel.Changed(START, END, emptyList())
            )
            givenDetails()

            assertEquals(
                listOf(
                    AttackDetailsPresentationNotification.TimesChanged(
                        TimesUndoPresentationModel("a", START, END, emptyList())
                    )
                ),
                messagesOf { classUnderTest.onAllDayAction("a", on = true) }
            )
        }

    @Test
    fun `Given an entry removed when turning all day on then says entries were removed, with undo`() =
        runTest {
            val removed = IntensityPointDomainModel(END.minusSeconds(60), 7)
            givenAllDay(
                AllDayChangeDomainModel.TurnOn,
                ChangeAllDayResultDomainModel.Changed(START, END, listOf(removed))
            )
            givenDetails()

            assertEquals(
                listOf(
                    AttackDetailsPresentationNotification.PointsRemovedByTimeChange(
                        TimesUndoPresentationModel(
                            "a",
                            START,
                            END,
                            listOf(IntensityPointPresentationModel(removed.at, 7))
                        )
                    )
                ),
                messagesOf { classUnderTest.onAllDayAction("a", on = true) }
            )
        }

    @Test
    fun `When turning all day off then the whole day comes back with undo, and the details reload`() =
        runTest {
            givenAllDay(
                AllDayChangeDomainModel.TurnOff,
                ChangeAllDayResultDomainModel.Changed(wholeDayStart, wholeDayEnd, emptyList())
            )
            givenDetails()
            val state = nextViewState()

            assertEquals(
                listOf(
                    AttackDetailsPresentationNotification.TimesChanged(
                        TimesUndoPresentationModel("a", wholeDayStart, wholeDayEnd, emptyList())
                    )
                ),
                messagesOf { classUnderTest.onAllDayAction("a", on = false) }
            )
            assertEquals(ready, state.await())
        }

    @Test
    fun `When picking another date while all day then says the time changed, with undo`() = runTest {
        val date = LocalDate.parse("2026-10-20")
        givenAllDay(
            AllDayChangeDomainModel.MoveTo(date),
            ChangeAllDayResultDomainModel.Changed(wholeDayStart, wholeDayEnd, emptyList())
        )
        givenDetails()

        assertEquals(
            listOf(
                AttackDetailsPresentationNotification.TimesChanged(
                    TimesUndoPresentationModel("a", wholeDayStart, wholeDayEnd, emptyList())
                )
            ),
            messagesOf { classUnderTest.onAllDayDateAction("a", date) }
        )
    }

    @Test
    fun `When picking the same date again then no message and the details reload`() = runTest {
        val date = LocalDate.parse("2026-10-22")
        givenAllDay(AllDayChangeDomainModel.MoveTo(date), ChangeAllDayResultDomainModel.Unchanged)
        givenDetails()
        val state = nextViewState()

        assertEquals(
            emptyList<AttackDetailsPresentationNotification>(),
            messagesOf { classUnderTest.onAllDayDateAction("a", date) }
        )
        assertEquals(ready, state.await())
    }

    @Test
    fun `Given another attack that date when picking it then names it under the date for merging`() =
        runTest {
            val date = LocalDate.parse("2026-10-20")
            val other = AttackRangeDomainModel(START.minusSeconds(86_400), null)
            givenAllDay(
                AllDayChangeDomainModel.MoveTo(date),
                ChangeAllDayResultDomainModel.Overlaps(
                    AttackRangeDomainModel(wholeDayStart, wholeDayEnd),
                    listOf(other)
                )
            )

            assertEquals(
                listOf(
                    AttackDetailsPresentationNotification.TimeRejected(
                        TimeFieldPresentationModel.AllDay,
                        TimeRejectionPresentationModel.Overlaps(
                            listOf(AttackRangePresentationModel(other.start, null)),
                            requestedStart = wholeDayStart,
                            requestedEnd = wholeDayEnd
                        )
                    )
                ),
                messagesOf { classUnderTest.onAllDayDateAction("a", date) }
            )
        }

    @Test
    fun `Given the date is not over when turning all day on then rejects it as in the future`() =
        runTest {
            givenAllDay(AllDayChangeDomainModel.TurnOn, ChangeAllDayResultDomainModel.NotYet)

            assertEquals(
                listOf(
                    AttackDetailsPresentationNotification.TimeRejected(
                        TimeFieldPresentationModel.AllDay,
                        TimeRejectionPresentationModel.InFuture
                    )
                ),
                messagesOf { classUnderTest.onAllDayAction("a", on = true) }
            )
        }

    @Test
    fun `Given storage is full when turning all day on then says so and nothing else`() = runTest {
        givenAllDay(AllDayChangeDomainModel.TurnOn, ChangeAllDayResultDomainModel.StorageFull)

        assertEquals(
            listOf(AttackDetailsPresentationNotification.StorageFull),
            messagesOf { classUnderTest.onAllDayAction("a", on = true) }
        )
    }

    @Test
    fun `Given the write fails when turning all day off then says something went wrong`() =
        runTest {
            givenAllDay(AllDayChangeDomainModel.TurnOff, ChangeAllDayResultDomainModel.Failed)

            assertEquals(
                listOf(AttackDetailsPresentationNotification.SomethingWentWrong),
                messagesOf { classUnderTest.onAllDayAction("a", on = false) }
            )
        }

    @Test
    fun `Given the attack is gone when turning all day on then not found`() = runTest {
        givenAllDay(AllDayChangeDomainModel.TurnOn, ChangeAllDayResultDomainModel.NotFound)
        val state = nextViewState()

        classUnderTest.onAllDayAction("a", on = true)

        assertEquals(AttackDetailsViewState.NotFound, state.await())
    }

    @Test
    fun `Given storage is full when undoing an all-day change then says so and the change stays`() =
        runTest {
            undoTimesChangeUseCase.givenSuccessfulExecution(
                UndoTimesChangeRequestDomainModel("a", START, END, emptyList()),
                UndoTimesChangeResultDomainModel.StorageFull
            )

            assertEquals(
                listOf(AttackDetailsPresentationNotification.StorageFull),
                messagesOf {
                    classUnderTest.onUndoTimesChangeAction(
                        TimesUndoPresentationModel("a", START, END, emptyList())
                    )
                }
            )
        }

    @Test
    fun `When undoing an all-day change with a removed entry then restores the times and the entry`() =
        runTest {
            val removed = IntensityPointDomainModel(END.minusSeconds(60), 7)
            undoTimesChangeUseCase.givenSuccessfulExecution(
                UndoTimesChangeRequestDomainModel("a", START, END, listOf(removed)),
                UndoTimesChangeResultDomainModel.Restored
            )
            givenDetails()

            assertEquals(
                listOf(AttackDetailsPresentationNotification.Undone),
                messagesOf {
                    classUnderTest.onUndoTimesChangeAction(
                        TimesUndoPresentationModel(
                            "a",
                            START,
                            END,
                            listOf(IntensityPointPresentationModel(removed.at, 7))
                        )
                    )
                }
            )
        }

    @Test
    fun `Given an all-day attack when loading then the switch is on with its date`() = runTest {
        val date = LocalDate.parse("2026-10-23")
        val latest = LocalDate.parse("2026-10-24")
        givenDetails(
            AttackDetailsResultDomainModel.Loaded(
                SCREEN.copy(allDay = AllDaySwitchDomainModel.On(date, latest))
            )
        )
        val state = nextViewState()

        classUnderTest.onResume("a")

        assertEquals(
            AllDaySwitchPresentationModel.On(date, latest),
            (state.await() as AttackDetailsViewState.Ready).details.allDay
        )
    }
}
