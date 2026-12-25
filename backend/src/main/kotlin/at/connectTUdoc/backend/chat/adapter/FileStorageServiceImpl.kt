package at.connectTUdoc.backend.chat.adapter

import at.connectTUdoc.backend.chat.application.FileStorageException
import at.connectTUdoc.backend.chat.application.FileStorageService
import at.connectTUdoc.backend.chat.application.MyFileNotFoundException
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardOpenOption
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

    override fun findFile(path: String): Path {
        val file = resolve(path)
        if (!Files.exists(file)) {
            throw MyFileNotFoundException("Datei nicht gefunden: $path")
        }
        return file
    }
}
