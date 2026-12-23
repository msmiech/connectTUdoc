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
import java.nio.file.StandardOpenOption
import org.springframework.core.io.Resource
import org.springframework.core.io.UrlResource
import org.springframework.stereotype.Service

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

    override fun storeFile(path: String, content: ByteArray) {
        val target = resolve(path)
        try {
            Files.createDirectories(target.parent)
            Files.write(target, content, StandardOpenOption.CREATE_NEW)
        } catch (e: IOException) {
            throw FileStorageException("Konnte die Datei \"$path\" nicht speichern. Bitte versuchen sie es später wieder!", e)
        }
    }

    private fun resolve(path: String): Path {
        val file = folder.resolve(path).normalize()
        if (!file.startsWith(folder)) {
            throw FileStorageException("Entschuldigung! Der Dateiname enthält ungültige zeichen $path")
        }
        return file
    }

    override fun loadFileAsResource(fileName: String): Resource {
        val resource = try {
            UrlResource(resolve(fileName).toUri())
        } catch (e: MalformedURLException) {
            throw MyFileNotFoundException("Datei nicht gefunden: $fileName", e)
        }
        if (!resource.exists()) {
            throw MyFileNotFoundException("Datei nicht gefunden: $fileName")
        }
        return resource
    }
}
