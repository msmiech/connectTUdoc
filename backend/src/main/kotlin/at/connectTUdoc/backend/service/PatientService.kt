package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dto.PatientDTO
import at.connectTUdoc.backend.helper.CurrentUser

interface PatientService {

    fun existsByUid(uid: String): Boolean

    fun findPatientByUid(uid: String): PatientDTO

    /** Updates the patient if the ID exists, otherwise creates a new one. */
    fun createOrUpdatePatient(patient: PatientDTO?): PatientDTO

    /** Creates the patient on the first visit. */
    fun retrieveCurrentPatient(user: CurrentUser): PatientDTO

    fun deletePatientByUid(uid: String)
}
