package com.example.gestion_conges.util;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class FileClean{

    public static Optional<String> sanitizeAndValidateFileName(
            String originalFilename,
            Set<String> allowedExtensions,
            int maxLength
    ) {
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            return Optional.empty();
        }

        String fileName = Paths.get(originalFilename).getFileName().toString();


        fileName = fileName.replaceAll("\\.\\.+", ".");
        fileName = fileName.replaceAll("[/\\\\]", "_");

        String extension = "";
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0 && lastDot < fileName.length() - 1) {
            extension = fileName.substring(lastDot + 1).toLowerCase(Locale.ROOT);
        } else {
            return Optional.empty();
        }

        if (allowedExtensions == null || !allowedExtensions.contains(extension)) {
            return Optional.empty();
        }

        String baseName = fileName.substring(0, lastDot);
        baseName = baseName.trim();

        baseName = baseName.replaceAll("[^A-Za-z0-9._-]", "_");

        String cleaned = baseName + "." + extension;
        if (cleaned.length() > maxLength) {
            int extAndDot = extension.length() + 1;
            int allowedBase = Math.max(1, maxLength - extAndDot);
            baseName = baseName.substring(0, Math.min(baseName.length(), allowedBase));
            cleaned = baseName + "." + extension;
        }

        String safeName = UUID.randomUUID().toString() + "_" + cleaned;

        return Optional.of(safeName);
    }
}
