package ru.skypro.homework.storage;

import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

/**
 * Хранилище картинок. В БД хранится только имя файла,
 * сами файлы лежат в файловой системе (см. ТЗ, этап IV).
 */
public interface ImageStorage {

    /**
     * Сохраняет картинку и возвращает имя созданного файла.
     *
     * @param file загруженный файл картинки
     * @return имя файла в хранилище
     */
    String store(MultipartFile file);

    /**
     * Читает файл картинки.
     *
     * @param filename имя файла
     * @return содержимое файла или {@link Optional#empty()}, если файла нет
     */
    Optional<byte[]> load(String filename);

    /**
     * Удаляет файл картинки, если он существует.
     *
     * @param filename имя файла
     */
    void delete(String filename);
}
