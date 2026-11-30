package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.dto.InstructorCreateRequest;
import com.mooc.onlinemooc.dto.UserUpdateRequest;
import com.mooc.onlinemooc.entity.User;

import java.util.List;

public interface InstructorService {

    User createInstructor(InstructorCreateRequest request);

    List<User> getAllInstructors();

    User getInstructorById(Long id);

    User updateInstructor(Long id, UserUpdateRequest request);

    void deleteInstructor(Long id);
}
