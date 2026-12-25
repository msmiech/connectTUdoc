package at.connectTUdoc.backend.chat.adapter

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Based on https://www.callicoder.com/spring-boot-file-upload-download-rest-api-example/
 */
@ConfigurationProperties(prefix = "file")
class FileStorageProperties(val uploadDir: String)
