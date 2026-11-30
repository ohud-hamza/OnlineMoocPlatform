
package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.CourseStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByStatus(CourseStatus status);
    List<Course> findByTitleContainingIgnoreCase(String title);
}
