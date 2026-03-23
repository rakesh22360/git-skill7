package com.example.courseapi.service;

import com.example.courseapi.exception.CourseAlreadyExistsException;
import com.example.courseapi.exception.CourseNotFoundException;
import com.example.courseapi.model.Course;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InMemoryCourseService implements CourseService {

    private final Map<Long, Course> courseStore = new ConcurrentHashMap<>();

    @Override
    public Course addCourse(Course course) {
        Long courseId = course.getCourseId();
        if (courseStore.containsKey(courseId)) {
            throw new CourseAlreadyExistsException("Course with ID " + courseId + " already exists");
        }
        courseStore.put(courseId, cloneCourse(course));
        return courseStore.get(courseId);
    }

    @Override
    public Course updateCourse(Long courseId, Course updatedCourse) {
        if (!courseStore.containsKey(courseId)) {
            throw new CourseNotFoundException("Course with ID " + courseId + " not found");
        }
        updatedCourse.setCourseId(courseId);
        courseStore.put(courseId, cloneCourse(updatedCourse));
        return courseStore.get(courseId);
    }

    @Override
    public void deleteCourse(Long courseId) {
        if (courseStore.remove(courseId) == null) {
            throw new CourseNotFoundException("Course with ID " + courseId + " not found");
        }
    }

    @Override
    public Course getCourseById(Long courseId) {
        Course course = courseStore.get(courseId);
        if (course == null) {
            throw new CourseNotFoundException("Course with ID " + courseId + " not found");
        }
        return cloneCourse(course);
    }

    @Override
    public List<Course> getAllCourses() {
        return courseStore.values().stream()
                .map(this::cloneCourse)
                .sorted(Comparator.comparing(Course::getCourseId))
                .toList();
    }

    @Override
    public List<Course> searchByTitle(String title) {
        String needle = title.trim().toLowerCase();
        List<Course> result = new ArrayList<>();
        for (Course course : courseStore.values()) {
            if (course.getTitle() != null && course.getTitle().toLowerCase().contains(needle)) {
                result.add(cloneCourse(course));
            }
        }
        result.sort(Comparator.comparing(Course::getCourseId));
        return result;
    }

    private Course cloneCourse(Course course) {
        return new Course(course.getCourseId(), course.getTitle(), course.getDuration(), course.getFee());
    }
}
