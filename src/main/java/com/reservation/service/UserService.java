package com.reservation.service;

import com.reservation.model.RegisteredUser;
import com.reservation.model.User;
import com.reservation.storage.FileStorageService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Manages user CRUD with file-backed persistence and HashMap-based lookup. */
public class UserService {

    private final FileStorageService<User> storage;
    private final Map<String, User> userIndex;     // userId -> User
    private final Map<String, User> emailIndex;    // email  -> User

    public UserService() {
        this.storage = new FileStorageService<>("users.dat");
        this.userIndex = new HashMap<>();
        this.emailIndex = new HashMap<>();
        load();
    }

    private void load() {
        for (User u : storage.readAll()) {
            userIndex.put(u.getUserId(), u);
            emailIndex.put(u.getEmail().toLowerCase(), u);
        }
    }

    private void persist() {
        storage.writeAll(List.copyOf(userIndex.values()));
    }

    public synchronized RegisteredUser register(String name, String email) {
        if (emailIndex.containsKey(email.toLowerCase())) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }
        String id = "U-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        RegisteredUser user = new RegisteredUser(id, name, email);
        userIndex.put(id, user);
        emailIndex.put(email.toLowerCase(), user);
        persist();
        return user;
    }

    public Optional<User> findById(String userId) {
        return Optional.ofNullable(userIndex.get(userId));
    }

    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(emailIndex.get(email.toLowerCase()));
    }

    public List<User> findAll() {
        return List.copyOf(userIndex.values());
    }

    public synchronized void update(User user) {
        userIndex.put(user.getUserId(), user);
        emailIndex.put(user.getEmail().toLowerCase(), user);
        persist();
    }
}
