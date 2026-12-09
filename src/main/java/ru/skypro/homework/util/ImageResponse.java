package ru.skypro.homework.util;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import ru.skypro.homework.storage.ImageData;

/**
 * Формирование HTTP-ответа с байтами картинки.
 * MIME-тип определяется по расширению файла, кеширование отключено,
 * чтобы после обновления картинки браузер не показывал старую версию.
 */
public final class ImageResponse {

    private static final MediaType DEFAULT_MEDIA_TYPE = MediaType.APPLICATION_OCTET_STREAM;

    private ImageResponse() {
    }

    public static ResponseEntity<byte[]> of(ImageData imageData) {
        MediaType mediaType = MediaTypeFactory.getMediaType(imageData.filename())
                .orElse(DEFAULT_MEDIA_TYPE);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .cacheControl(CacheControl.noStore())
                .body(imageData.bytes());
    }
}
