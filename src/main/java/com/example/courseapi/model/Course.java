package com.example.courseapi.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class Course {

    @NotNull(message = "courseId is required")
    private Long courseId;

    @NotBlank(message = "title is required")
    private String title;

    @NotBlank(message = "duration is required")
    private String duration;

    @NotNull(message = "fee is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "fee must be greater than or equal to 0")
    private BigDecimal fee;

    public Course() {
    }

    public Course(Long courseId, String title, String duration, BigDecimal fee) {
        this.courseId = courseId;
        this.title = title;
        this.duration = duration;
        this.fee = fee;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }
}
