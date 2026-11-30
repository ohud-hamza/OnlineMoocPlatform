package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Course;

import java.util.List;

public interface CourseService {

    Course getCourseById(Long id);

    List<Course> getAllCourses();

    Course createCourse(Course course);

    Course updateCourse(Long id, Course updatedCourse);

    Course publishCourse(Long id);

     void deleteCourse(Long id);
}