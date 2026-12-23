package at.connectTUdoc.backend.service

import org.springframework.core.io.Resource
import org.springframework.web.multipart.MultipartFile

/**
 * Based on https://www.callicoder.com/spring-boot-file-upload-download-rest-api-example/
 */
interface FileStorageService {

    /** @return the path to pass to [loadFileAsResource], or null if the file has no name */
    fun storeFile(file: MultipartFile): String?

    fun loadFileAsResource(fileName: String): Resource
}
