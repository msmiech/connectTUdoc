package at.connectTUdoc.backend.service.impl;

import at.connectTUdoc.backend.exception.FileStorageException;
import at.connectTUdoc.backend.exception.MyFileNotFoundException;
import at.connectTUdoc.backend.property.FileStorageProperties;
import at.connectTUdoc.backend.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;


/**
 * Based on https://www.callicoder.com/spring-boot-file-upload-download-rest-api-example/
 */
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final Path fileStorageLocation;

    @Autowired
    public FileStorageServiceImpl(FileStorageProperties fileStorageProperties) {
        this.fileStorageLocation = Paths.get(fileStorageProperties.getUploadDir())
                .toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new FileStorageException("Konnte das Verzeichnis nicht anlegen wo die Dateien gespeichert werden.", ex);
        }
    }

    @Override
    public void storeFile(String path, byte[] content) {
        Path target = resolve(path);
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, content, StandardOpenOption.CREATE_NEW);
        } catch (IOException ex) {
            throw new FileStorageException("Konnte die Datei \"" + path + "\" nicht speichern. Bitte versuchen sie es später wieder!", ex);
        }
    }

    private Path resolve(String path) {
        Path file = this.fileStorageLocation.resolve(path).normalize();
        if (!file.startsWith(this.fileStorageLocation)) {
            throw new FileStorageException("Entschuldigung! Der Dateiname enthält ungültige zeichen " + path);
        }
        return file;
    }

    @Override
    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = resolve(fileName);
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            } else {
                throw new MyFileNotFoundException("Datei nicht gefunden: " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new MyFileNotFoundException("Datei nicht gefunden: " + fileName, ex);
        }
    }
}
