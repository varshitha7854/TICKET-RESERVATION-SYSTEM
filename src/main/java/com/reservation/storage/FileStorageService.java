package com.reservation.storage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Generic file-based persistence using Java Serialization.
 * Provides CRUD primitives without any external database.
 */
public class FileStorageService<T extends Serializable> {

    private final Path filePath;

    public FileStorageService(String fileName) {
        Path dataDir = Paths.get("data");
        try {
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not create data dir", e);
        }
        this.filePath = dataDir.resolve(fileName);
    }

    /** Reads all records (returns empty list if file is missing). */
    @SuppressWarnings("unchecked")
    public synchronized List<T> readAll() {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois =
                     new ObjectInputStream(new BufferedInputStream(Files.newInputStream(filePath)))) {
            Object obj = ois.readObject();
            if (obj instanceof List) {
                return new ArrayList<>((List<T>) obj);
            }
            return new ArrayList<>();
        } catch (EOFException eof) {
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Storage] Failed to read " + filePath + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /** Overwrites all records atomically. */
    public synchronized void writeAll(List<T> records) {
        Path tmp = filePath.resolveSibling(filePath.getFileName() + ".tmp");
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(tmp)))) {
            oos.writeObject(new ArrayList<>(records));
            oos.flush();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write " + filePath, e);
        }
        try {
            Files.move(tmp, filePath,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new IllegalStateException("Failed atomic move for " + filePath, e);
        }
    }

    /** Append a single record. */
    public synchronized void append(T record) {
        List<T> all = readAll();
        all.add(record);
        writeAll(all);
    }
}
