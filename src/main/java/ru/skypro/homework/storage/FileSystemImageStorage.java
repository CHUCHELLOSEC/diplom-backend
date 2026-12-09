package ru.skypro.homework.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Хранение картинок в файловой системе.
 * <p>
 * Папка задаётся свойством {@code app.images.dir} (по умолчанию {@code images}
 * в рабочей директории приложения). В БД сохраняется только имя файла.
 */
@Component
public class FileSystemImageStorage implements ImageStorage {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    private static final Map<String, String> CONTENT_TYPE_TO_EXTENSION = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/gif", ".gif",
            "image/webp", ".webp"
    );

    private static final String DEFAULT_EXTENSION = ".jpg";

    private final Path rootDirectory;

    public FileSystemImageStorage(@Value("${app.images.dir}") String directory) {
        this.rootDirectory = Paths.get(directory).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootDirectory);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось создать папку для картинок: " + rootDirectory, e);
        }
    }

    @Override
    public String store(MultipartFile file) {
        String filename = UUID.randomUUID() + resolveExtension(file);
        Path target = resolvePath(filename);
        try {
            Files.copy(file.getInputStream(), target);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось сохранить картинку " + filename, e);
        }
        return filename;
    }

    @Override
    public Optional<byte[]> load(String filename) {
        Path path = resolvePath(filename);
        if (!Files.isRegularFile(path)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Files.readAllBytes(path));
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать картинку " + filename, e);
        }
    }

    @Override
    public void delete(String filename) {
        try {
            Files.deleteIfExists(resolvePath(filename));
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось удалить картинку " + filename, e);
        }
    }

    /** Защита от выхода за пределы папки картинок (path traversal). */
    private Path resolvePath(String filename) {
        Path path = rootDirectory.resolve(filename).normalize();
        if (!path.startsWith(rootDirectory)) {
            throw new IllegalArgumentException("Недопустимое имя файла картинки: " + filename);
        }
        return path;
    }

    private String resolveExtension(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = StringUtils.getFilenameExtension(originalFilename);
        if (extension != null) {
            extension = "." + extension.toLowerCase(Locale.ROOT);
            if (ALLOWED_EXTENSIONS.contains(extension)) {
                return extension;
            }
        }
        String contentType = file.getContentType();
        if (contentType != null) {
            return CONTENT_TYPE_TO_EXTENSION.getOrDefault(contentType.toLowerCase(Locale.ROOT), DEFAULT_EXTENSION);
        }
        return DEFAULT_EXTENSION;
    }
}
