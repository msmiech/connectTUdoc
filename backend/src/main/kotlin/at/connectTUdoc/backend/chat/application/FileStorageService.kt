package at.connectTUdoc.backend.chat.application

import org.springframework.core.io.Resource

/**
 * Based on https://www.callicoder.com/spring-boot-file-upload-download-rest-api-example/
 */
interface FileStorageService {

    /** @param path where to store the file inside the upload folder. Must not contain anything from the caller. */
    fun storeFile(path: String, content: ByteArray)

    fun loadFileAsResource(fileName: String): Resource
}
