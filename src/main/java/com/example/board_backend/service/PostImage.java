package com.example.board_backend.service;

import com.example.board_backend.exception.InvalidInputException;
import java.io.*;
import java.util.Base64;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

final class PostImage {
    private static final int LIMIT = 3 * 1024 * 1024;

    static byte[] decode(String encoded) {
        if (encoded == null) return null;
        if (encoded.length() > LIMIT * 4 / 3) throw new InvalidInputException("이미지는 3MB 이하만 가능합니다.");
        try {
            byte[] bytes = Base64.getDecoder().decode(encoded);
            try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
                var readers = ImageIO.getImageReaders(input);
                if (!readers.hasNext()) throw new IOException();
                var reader = readers.next();
                try {
                    String format = reader.getFormatName();
                    if (!format.equalsIgnoreCase("png") && !format.equalsIgnoreCase("jpeg")) throw new IOException();
                    reader.setInput(input);
                    if ((long) reader.getWidth(0) * reader.getHeight(0) > 8_000_000) throw new IOException();
                    var output = new ByteArrayOutputStream();
                    ImageIO.write(reader.read(0), format, output);
                    if (output.size() > LIMIT) throw new IOException();
                    return output.toByteArray();
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException | RuntimeException e) {
            throw new InvalidInputException("3MB, 800만 화소 이하의 PNG 또는 JPEG 이미지를 선택해주세요.");
        }
    }
}
