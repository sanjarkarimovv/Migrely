package com.migrely.app.medication.domain.usecase

import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.medication.domain.model.ActiveCountResultDomainModel
import com.migrely.app.medication.domain.model.MedicationCategoryDomainModel
import com.migrely.app.medication.domain.model.MedicationDomainModel
import com.migrely.app.medication.domain.model.MedicationKindDomainModel
import com.migrely.app.medication.domain.model.MedicationLookupResultDomainModel
import com.migrely.app.medication.domain.model.MedicationWriteResultDomainModel
import com.migrely.app.medication.domain.model.MedicationsResultDomainModel
import com.migrely.app.medication.domain.model.SaveMedicationRequestDomainModel
import com.migrely.app.medication.domain.model.SaveMedicationResultDomainModel
import com.migrely.app.medication.domain.model.WriteResultDomainModel
import com.migrely.app.medication.domain.repository.CountActiveMedicationsRepository
import com.migrely.app.medication.domain.repository.CreateMedicationRepository
import com.migrely.app.medication.domain.repository.FindMedicationByNameRepository
import com.migrely.app.medication.domain.repository.GetAllMedicationsRepository
import com.migrely.app.medication.domain.repository.GetMedicationNameRulesRepository
import com.migrely.app.medication.domain.repository.SetMedicationArchivedRepository
import com.migrely.app.medication.domain.repository.UpdateMedicationRepository
import com.migrely.app.names.domain.NameRules
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.given
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

private val ACUTE = MedicationKindDomainModel.Acute
private val SIMPLE = MedicationCategoryDomainModel.SimplePainkiller

private fun medication(id: String = "m", name: String = "Ibuprofen", archived: Boolean = false) =
    MedicationDomainModel(id, name, ACUTE, SIMPLE, "400 mg", archived)

class SaveMedicationUseCaseTest {
    private val findMedicationByNameRepository: FindMedicationByNameRepository = mock()
    private val getAllMedicationsRepository: GetAllMedicationsRepository = mock()
    private val getMedicationNameRulesRepository: GetMedicationNameRulesRepository = mock()
    private val countActiveMedicationsRepository: CountActiveMedicationsRepository = mock()
    private val createMedicationRepository: CreateMedicationRepository = mock()
    private val updateMedicationRepository: UpdateMedicationRepository = mock()
    private val setMedicationArchivedRepository: SetMedicationArchivedRepository = mock()
    private lateinit var classUnderTest: SaveMedicationUseCase

    @Before
    fun setUp() {
        classUnderTest = SaveMedicationUseCase(
            findMedicationByNameRepository,
            getAllMedicationsRepository,
            getMedicationNameRulesRepository,
            countActiveMedicationsRepository,
            createMedicationRepository,
            updateMedicationRepository,
            setMedicationArchivedRepository,
            CoroutineContextProvider.Default
        )
        given(findMedicationByNameRepository.medicationByNameKey(any()))
            .willReturn(MedicationLookupResultDomainModel.NotFound)
        given(countActiveMedicationsRepository.activeMedicationCount())
            .willReturn(ActiveCountResultDomainModel.Counted(3))
        given(getAllMedicationsRepository.allMedications())
            .willReturn(MedicationsResultDomainModel.Loaded(emptyList()))
        given(getMedicationNameRulesRepository.nameRules()).willReturn(NameRules.Plain)
        given(
            createMedicationRepository.createMedication(
                any(),
                any(),
                any(),
                anyOrNull(),
                anyOrNull()
            )
        )
            .willReturn(MedicationWriteResultDomainModel.Done(medication()))
        given(
            updateMedicationRepository.updateMedication(
                any(),
                any(),
                any(),
                any(),
                anyOrNull(),
                anyOrNull()
            )
        ).willReturn(MedicationWriteResultDomainModel.Done(medication()))
    }

    private fun givenStored(rules: NameRules, vararg medications: MedicationDomainModel) {
        given(getMedicationNameRulesRepository.nameRules()).willReturn(rules)
        given(getAllMedicationsRepository.allMedications())
            .willReturn(MedicationsResultDomainModel.Loaded(medications.toList()))
    }

    private fun request(
        name: String = " Ibuprofen ",
        kind: MedicationKindDomainModel = ACUTE,
        category: MedicationCategoryDomainModel? = SIMPLE,
        dose: String? = " 400 mg ",
        id: String? = null
    ) = SaveMedicationRequestDomainModel(id, name, kind, category, dose)

    @Test
    fun `Given a new name when saving then creates it trimmed with a lower-case key`() {
        val actual = classUnderTest.executeInBackground(request())

        assertEquals(SaveMedicationResultDomainModel.Saved(medication()), actual)
        verify(
            createMedicationRepository
        ).createMedication("Ibuprofen", "ibuprofen", ACUTE, SIMPLE, "400 mg")
    }

    @Test
    fun `Given a blank dose when saving then no dose`() {
        classUnderTest.executeInBackground(request(dose = "  "))

        verify(
            createMedicationRepository
        ).createMedication("Ibuprofen", "ibuprofen", ACUTE, SIMPLE, null)
    }

    @Test
    fun `Given a preventive medication when saving then its category is dropped`() {
        classUnderTest.executeInBackground(request(kind = MedicationKindDomainModel.Preventive))

        verify(createMedicationRepository).createMedication(
            "Ibuprofen",
            "ibuprofen",
            MedicationKindDomainModel.Preventive,
            null,
            "400 mg"
        )
    }

    @Test
    fun `Given a blank or 61-character name when saving then invalid`() {
        assertEquals(
            SaveMedicationResultDomainModel.InvalidName,
            classUnderTest.executeInBackground(request(name = "   "))
        )
        assertEquals(
            SaveMedicationResultDomainModel.InvalidName,
            classUnderTest.executeInBackground(request(name = "x".repeat(61)))
        )
    }

    @Test
    fun `Given a 60-character name when saving then saved`() {
        val actual = classUnderTest.executeInBackground(request(name = "x".repeat(60)))

        assertEquals(SaveMedicationResultDomainModel.Saved(medication()), actual)
    }

    @Test
    fun `Given a 21-character dose when saving then invalid`() {
        assertEquals(
            SaveMedicationResultDomainModel.InvalidDose,
            classUnderTest.executeInBackground(request(dose = "x".repeat(21)))
        )
    }

    @Test
    fun `Given an active medication with the name when adding then duplicate`() {
        given(findMedicationByNameRepository.medicationByNameKey("ibuprofen"))
            .willReturn(MedicationLookupResultDomainModel.Found(medication()))

        val actual = classUnderTest.executeInBackground(request(name = "IBUPROFEN"))

        assertEquals(SaveMedicationResultDomainModel.Duplicate("Ibuprofen"), actual)
        verify(createMedicationRepository, never())
            .createMedication(any(), any(), any(), anyOrNull(), anyOrNull())
    }

    @Test
    fun `Given an archived medication with the name when adding then it comes back as it was`() {
        given(findMedicationByNameRepository.medicationByNameKey("ibuprofen"))
            .willReturn(
                MedicationLookupResultDomainModel.Found(medication(id = "old", archived = true))
            )
        given(setMedicationArchivedRepository.setMedicationArchived("old", false))
            .willReturn(WriteResultDomainModel.Done)

        // The quick form's "Not sure" and empty dose never erase what was stored (EC-MED-07).
        val actual = classUnderTest.executeInBackground(
            request(name = "ibuprofen", category = null, dose = null)
        )

        assertEquals(SaveMedicationResultDomainModel.Restored(medication(id = "old")), actual)
        verify(updateMedicationRepository, never())
            .updateMedication(any(), any(), any(), any(), anyOrNull(), anyOrNull())
    }

    @Test
    fun `Given storage is full when restoring then storage full`() {
        given(findMedicationByNameRepository.medicationByNameKey("ibuprofen"))
            .willReturn(
                MedicationLookupResultDomainModel.Found(medication(id = "old", archived = true))
            )
        given(setMedicationArchivedRepository.setMedicationArchived("old", false))
            .willReturn(WriteResultDomainModel.StorageFull)

        assertEquals(
            SaveMedicationResultDomainModel.StorageFull,
            classUnderTest.executeInBackground(request())
        )
    }

    @Test
    fun `Given 50 active medications when adding then limit reached`() {
        given(countActiveMedicationsRepository.activeMedicationCount())
            .willReturn(ActiveCountResultDomainModel.Counted(50))

        assertEquals(
            SaveMedicationResultDomainModel.LimitReached,
            classUnderTest.executeInBackground(request())
        )
    }

    @Test
    fun `Given 50 active medications when restoring an archived one then limit reached`() {
        given(findMedicationByNameRepository.medicationByNameKey("ibuprofen"))
            .willReturn(
                MedicationLookupResultDomainModel.Found(medication(id = "old", archived = true))
            )
        given(countActiveMedicationsRepository.activeMedicationCount())
            .willReturn(ActiveCountResultDomainModel.Counted(50))

        assertEquals(
            SaveMedicationResultDomainModel.LimitReached,
            classUnderTest.executeInBackground(request())
        )
    }

    @Test
    fun `Given its own name when editing then updates it without a limit check`() {
        given(findMedicationByNameRepository.medicationByNameKey("ibuprofen"))
            .willReturn(MedicationLookupResultDomainModel.Found(medication(id = "m")))
        given(countActiveMedicationsRepository.activeMedicationCount())
            .willReturn(ActiveCountResultDomainModel.Counted(50))

        val actual = classUnderTest.executeInBackground(request(id = "m", dose = "200 mg"))

        assertEquals(SaveMedicationResultDomainModel.Saved(medication()), actual)
        verify(updateMedicationRepository)
            .updateMedication("m", "Ibuprofen", "ibuprofen", ACUTE, SIMPLE, "200 mg")
    }

    @Test
    fun `Given another medication's name when editing then duplicate`() {
        given(findMedicationByNameRepository.medicationByNameKey("ibuprofen"))
            .willReturn(MedicationLookupResultDomainModel.Found(medication(id = "other")))

        assertEquals(
            SaveMedicationResultDomainModel.Duplicate("Ibuprofen"),
            classUnderTest.executeInBackground(request(id = "m"))
        )
    }

    @Test
    fun `Given an archived medication's name when editing then archived name, nothing saved`() {
        given(findMedicationByNameRepository.medicationByNameKey("ibuprofen"))
            .willReturn(
                MedicationLookupResultDomainModel.Found(medication(id = "other", archived = true))
            )

        assertEquals(
            SaveMedicationResultDomainModel.ArchivedName("Ibuprofen"),
            classUnderTest.executeInBackground(request(id = "m"))
        )
        verify(updateMedicationRepository, never())
            .updateMedication(any(), any(), any(), any(), anyOrNull(), anyOrNull())
    }

    @Test
    fun `Given the lookup fails when saving then failed`() {
        given(findMedicationByNameRepository.medicationByNameKey(any()))
            .willReturn(MedicationLookupResultDomainModel.Failed)

        assertEquals(
            SaveMedicationResultDomainModel.Failed,
            classUnderTest.executeInBackground(request())
        )
    }

    @Test
    fun `Given the count fails when adding then failed`() {
        given(countActiveMedicationsRepository.activeMedicationCount())
            .willReturn(ActiveCountResultDomainModel.Failed)

        assertEquals(
            SaveMedicationResultDomainModel.Failed,
            classUnderTest.executeInBackground(request())
        )
    }

    @Test
    fun `Given the disk is full when adding then storage full`() {
        given(
            createMedicationRepository.createMedication(
                any(),
                any(),
                any(),
                anyOrNull(),
                anyOrNull()
            )
        )
            .willReturn(MedicationWriteResultDomainModel.StorageFull)

        assertEquals(
            SaveMedicationResultDomainModel.StorageFull,
            classUnderTest.executeInBackground(request())
        )
    }

    /** EC-L10N-91: another spelling of a stored name is that name; the typed text is never stored or rewritten. */
    @Test
    fun `Given the Uzbek app and a stored name when adding another spelling then duplicate`() {
        val stored = medication(id = "tea", name = "O\u02BBzbek choyi")
        givenStored(NameRules.Uzbek, medication(id = "x"), stored)

        val spellings =
            listOf("\u00D6zbek \u00E7oyi", "O'zbek choyi", "Ozbek choyi", "O\u0308zbek \u00E7oyi")
        spellings.forEach {
            assertEquals(
                it,
                SaveMedicationResultDomainModel.Duplicate("O\u02BBzbek choyi"),
                classUnderTest.executeInBackground(request(name = it))
            )
        }
        verify(createMedicationRepository, never())
            .createMedication(any(), any(), any(), anyOrNull(), anyOrNull())
    }

    @Test
    fun `Given the Uzbek app and an archived other spelling when adding then brings it back`() {
        val archived = medication(id = "old", name = "Choy", archived = true)
        givenStored(NameRules.Uzbek, archived)
        given(setMedicationArchivedRepository.setMedicationArchived("old", false))
            .willReturn(WriteResultDomainModel.Done)

        val actual = classUnderTest.executeInBackground(request(name = "\u00C7oy"))

        val restored = archived.copy(archived = false)
        assertEquals(SaveMedicationResultDomainModel.Restored(restored), actual)
    }

    @Test
    fun `Given the Uzbek app when renaming to its own other spelling then it is saved`() {
        givenStored(NameRules.Uzbek, medication(id = "m", name = "Choy"))

        classUnderTest.executeInBackground(request(name = "\u00C7oy", id = "m"))

        verify(updateMedicationRepository)
            .updateMedication("m", "\u00C7oy", "\u00E7oy", ACUTE, SIMPLE, "400 mg")
    }

    @Test
    fun `Given the Uzbek app when renaming to another's other spelling then duplicate`() {
        val other = medication(id = "o", name = "\u00C7oy")
        givenStored(NameRules.Uzbek, medication(id = "m", name = "Choy"), other)

        val actual = classUnderTest.executeInBackground(request(name = "CHOY", id = "m"))

        assertEquals(SaveMedicationResultDomainModel.Duplicate("\u00C7oy"), actual)
    }

    @Test
    fun `Given German then schon is a new medication beside schön`() {
        givenStored(NameRules.Plain, medication(id = "s", name = "sch\u00F6n"))

        classUnderTest.executeInBackground(request(name = "schon"))

        verify(createMedicationRepository)
            .createMedication("schon", "schon", ACUTE, SIMPLE, "400 mg")
    }

    @Test
    fun `Given the medications cannot be read for the check when adding then failed`() {
        given(getAllMedicationsRepository.allMedications())
            .willReturn(MedicationsResultDomainModel.Failed)

        val actual = classUnderTest.executeInBackground(request())

        assertEquals(SaveMedicationResultDomainModel.Failed, actual)
    }
}
