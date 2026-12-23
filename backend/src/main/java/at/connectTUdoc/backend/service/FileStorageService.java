package at.connectTUdoc.backend.service;

import org.springframework.core.io.Resource;

/**
 * Based on https://www.callicoder.com/spring-boot-file-upload-download-rest-api-example/
 */
public interface FileStorageService {

    /**
     * @param path - where to store the file inside the upload folder. Must not contain anything from the caller.
     */
    void storeFile(String path, byte[] content);

    /**
     * Loads a file from the storage
     *
     * @param fileName - the path of the filename
     * @return the resource of the file
     */
    Resource loadFileAsResource(String fileName);
}
