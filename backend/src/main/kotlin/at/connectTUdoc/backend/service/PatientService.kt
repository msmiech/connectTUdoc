package at.connectTUdoc.backend.service

import at.connectTUdoc.backend.dto.PatientDTO
import com.google.firebase.FirebaseException

interface PatientService {

    fun existsByUid(uid: String): Boolean

    fun findPatientByUid(uid: String): PatientDTO

    fun findPatientById(id: Long): PatientDTO?

    /** Updates the patient if the ID exists, otherwise creates a new one. */
    fun createOrUpdatePatient(patient: PatientDTO?): PatientDTO

    /** Creates the patient from the data at Firebase on the first visit. */
    @Throws(FirebaseException::class)
    fun retrieveCurrentPatient(uid: String): PatientDTO

    fun deletePatientByUid(uid: String)
}
