
package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.InstructorCreateRequest;
import com.mooc.onlinemooc.dto.UserUpdateRequest;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.InstructorService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstructorServiceImpl implements InstructorService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public InstructorServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User createInstructor(InstructorCreateRequest request) {

        String password = request.password();

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "password must not be blank"
            );
        }

        User instructor = new User();

        instructor.setFullName(request.fullName());
        instructor.setEmail(request.email());
        instructor.setRole(UserRole.INSTRUCTOR);
        instructor.setDeleted(false);

        // The clear text password is hashed before it reaches the database
        instructor.setPasswordHash(passwordEncoder.encode(password));

        return userRepository.save(instructor);
    }

    @Override
    public List<User> getAllInstructors() {

        return userRepository.findByRoleAndDeletedFalse(
                UserRole.INSTRUCTOR
        );
    }

    @Override
    public User getInstructorById(Long id) {

        User instructor = userRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Instructor not found with ID: " + id
                        ));

        if (instructor.getRole() != UserRole.INSTRUCTOR
                || instructor.isDeleted()) {

            throw new NotFoundException(
                    "Instructor not found or has been deleted"
            );
        }

        return instructor;
    }

    @Override
    public User updateInstructor(Long id, UserUpdateRequest request) {

        User existingInstructor = getInstructorById(id);

        // A field the caller left out is not a request to clear it
        if (request.fullName() != null && !request.fullName().isBlank()) {
            existingInstructor.setFullName(request.fullName().trim());
        }

        if (request.email() != null && !request.email().isBlank()) {
            existingInstructor.setEmail(request.email().trim());
        }

        return userRepository.save(existingInstructor);
    }

    @Override
    public void deleteInstructor(Long instructorId) {

        User instructor = getInstructorById(instructorId);

        instructor.setDeleted(true);

        userRepository.save(instructor);
    }
}
