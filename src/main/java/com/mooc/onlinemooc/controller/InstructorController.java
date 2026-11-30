package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.dto.InstructorCreateRequest;
import com.mooc.onlinemooc.dto.UserResponse;
import com.mooc.onlinemooc.dto.UserUpdateRequest;
import com.mooc.onlinemooc.service.InstructorService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/instructors")
public class InstructorController {

    private final InstructorService instructorService;

    public InstructorController(InstructorService instructorService) {
        this.instructorService = instructorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createInstructor(
            @RequestBody InstructorCreateRequest request) {
        return UserResponse.from(
                instructorService.createInstructor(request));
    }

    @GetMapping
    public List<UserResponse> getAllInstructors() {
        return UserResponse.from(
                instructorService.getAllInstructors());
    }

    @GetMapping("/{id}")
    public UserResponse getInstructorById(@PathVariable Long id) {
        return UserResponse.from(
                instructorService.getInstructorById(id));
    }

    @PutMapping("/{id}")
    public UserResponse updateInstructor(
            @PathVariable Long id,
            @RequestBody UserUpdateRequest request) {
        return UserResponse.from(
                instructorService.updateInstructor(id, request));
    }

    @DeleteMapping("/{id}")
    public String deleteInstructor(@PathVariable Long id) {
        instructorService.deleteInstructor(id);
        return "Instructor deleted successfully.";
    }
}
