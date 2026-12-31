package com.wipro.talentnext.courses.api;

import com.wipro.talentnext.courses.domain.Course;

public record CourseResponse(Long id, String courseName, String courseCode, String description, int credits) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(course.getId(), course.getCourseName(), course.getCourseCode(),
                course.getDescription(), course.getCredits());
    }
}
