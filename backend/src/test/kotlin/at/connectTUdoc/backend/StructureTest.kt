package at.connectTUdoc.backend

import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.domain.PackageMatcher
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

private const val DOMAIN = "..domain.."
private const val APPLICATION = "..application.."
private const val ADAPTER = "..adapter.."
private val FRAMEWORKS = listOf("org.springframework.", "org.hibernate.", "jakarta.persistence.", "jakarta.transaction.", "com.google.firebase.")

/** Classes from before the new structure. Do not add any. If a class no longer needs a framework, remove it here. */
private val STILL_WITH_FRAMEWORK = setOf(
    // Database classes that also contain rules
    "Address", "Appointment", "ChatMessage", "ChatThread", "MedicalWorker", "Medicine", "Office", "OfficeHour", "Patient", "Person",
    "RegistrationCode", "Speciality",
    // Queries
    "AppointmentRepository", "ChatMessageRepository", "ChatThreadRepository", "MedicalWorkerRepository", "MedicineRepository",
    "OfficeRepository", "PatientRepository", "RegistrationCodeRepository", "SpecialityRepository",
    // Use cases
    "AppointmentServiceImpl", "ChatServiceImpl", "MedicalWorkerServiceImpl", "MedicineServiceImpl", "OfficeServiceImpl", "PatientServiceImpl",
    // Login, files, notifications and HTTP answers
    "CurrentUserKt", "FileStorageService", "FirebaseService", "MyFileNotFoundException", "ResourceNotFoundException", "UserNotAuthenticatedException"
)

/** QR-04: the rules (domain) and use cases (application) do not know how they are called and stored (adapter). */
class StructureTest {

    private val classes: JavaClasses = ClassFileImporter()
        .withImportOption(ImportOption.DoNotIncludeTests())
        .importPackages("at.connectTUdoc.backend")

    @Test
    fun everyClass_belongsToALayer() {
        val others = classes.filter { listOf(DOMAIN, APPLICATION, ADAPTER).none { layer -> it.isIn(layer) } }.map { it.outermost() }.toSet()
        assertEquals(setOf("BackendApplication", "BackendApplicationKt"), others)
    }

    @Test
    fun domain_dependsOnNoOtherLayer() =
        noClasses().that().resideInAPackage(DOMAIN).should().dependOnClassesThat().resideInAnyPackage(APPLICATION, ADAPTER).check(classes)

    @Test
    fun application_doesNotDependOnAdapters() =
        noClasses().that().resideInAPackage(APPLICATION).should().dependOnClassesThat().resideInAPackage(ADAPTER).check(classes)

    @Test
    fun domainAndApplication_useNoFramework_exceptForTheClassesInTheList() {
        val found = classes.filter { (it.isIn(DOMAIN) || it.isIn(APPLICATION)) && it.usesFramework() }.map { it.outermost() }.toSet()
        assertEquals(STILL_WITH_FRAMEWORK.sorted().joinToString("\n"), found.sorted().joinToString("\n"))
    }

    private fun JavaClass.isIn(layer: String) = PackageMatcher.of(layer).matches(packageName)

    private fun JavaClass.usesFramework() =
        directDependenciesFromSelf.any { dependency -> FRAMEWORKS.any { dependency.targetClass.baseComponentType.name.startsWith(it) } }

    /** Kotlin creates additional classes for lambdas and the like. */
    private fun JavaClass.outermost() = name.substringAfterLast('.').substringBefore('$')
}
