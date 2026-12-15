
package com.example.kolend_ai.user;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // CREATE
    public User registerUser(String username, String email, String password) {

        if (username == null || username.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "All fields are required"
            );
        }

        username = username.trim();
        email = email.trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        String passwordHash = passwordEncoder.encode(password);

        User user = new User(username, email, passwordHash);

        return userRepository.save(user);
    }

    public User getUserByEmail(String email) {
    	return userRepository.findByEmail(email)
    			.orElseThrow(() -> new ResponseStatusException(
    					HttpStatus.NOT_FOUND,
    					"User not found"
    					));
    }


    // READ ALL
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // READ BY ID
    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    // UPDATE
    public User updateUser(String id, String username, String email) {

        if (username == null || username.isBlank()
                || email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Username and email are required"
            );
        }

        User user = getUserById(id);

        username = username.trim();
        email = email.trim().toLowerCase(Locale.ROOT);

        User existingUsername =
                userRepository.findByUsername(username).orElse(null);

        if (existingUsername != null
                && !existingUsername.getId().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        User existingEmail =
                userRepository.findByEmail(email).orElse(null);

        if (existingEmail != null
                && !existingEmail.getId().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        user.setUsername(username);
        user.setEmail(email);

        return userRepository.save(user);
    }
    
    

    // DELETE
    public void deleteUser(String id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(
                email.trim().toLowerCase(Locale.ROOT)
        );
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username.trim());
    }
    
}
