package at.connectTUdoc.backend.service.impl

import at.connectTUdoc.backend.exception.FileStorageException
import at.connectTUdoc.backend.exception.MyFileNotFoundException
import at.connectTUdoc.backend.property.FileStorageProperties
import at.connectTUdoc.backend.service.FileStorageService
import java.io.IOException
import java.net.MalformedURLException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import org.springframework.core.io.Resource
import org.springframework.core.io.UrlResource
import org.springframework.stereotype.Service
import org.springframework.util.StringUtils
import org.springframework.web.multipart.MultipartFile

/**
 * Based on https://www.callicoder.com/spring-boot-file-upload-download-rest-api-example/
 */
@Service
class FileStorageServiceImpl(properties: FileStorageProperties) : FileStorageService {

    private val folder: Path = Paths.get(properties.uploadDir).toAbsolutePath().normalize()

    init {
        try {
            Files.createDirectories(folder)
        } catch (e: IOException) {
            throw FileStorageException("Konnte das Verzeichnis nicht anlegen wo die Dateien gespeichert werden.", e)
        }
    }

    override fun storeFile(file: MultipartFile): String? {
        val fileName = StringUtils.cleanPath(file.originalFilename ?: return null)
        if (".." in fileName) {
            throw FileStorageException("Entschuldigung! Der Dateiname enthält ungültige zeichen $fileName")
        }
        try {
            val target = folder.resolve(fileName)
            Files.createDirectories(target.parent)
            file.inputStream.use { Files.copy(it, target, StandardCopyOption.REPLACE_EXISTING) }
            return fileName
        } catch (e: IOException) {
            throw FileStorageException("Konnte die Datei \"$fileName\" nicht speichern. Bitte versuchen sie es später wieder!", e)
        }
    }

    override fun loadFileAsResource(fileName: String): Resource {
        val resource = try {
            UrlResource(folder.resolve(fileName).normalize().toUri())
        } catch (e: MalformedURLException) {
            throw MyFileNotFoundException("Datei nicht gefunden: $fileName", e)
        }
        if (!resource.exists()) {
            throw MyFileNotFoundException("Datei nicht gefunden: $fileName")
        }
        return resource
    }
}
