package com.example.courseapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createCourse_shouldReturnCreated() throws Exception {
        mockMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseId": 1,
                                  "title": "Spring Boot",
                                  "duration": "8 weeks",
                                  "fee": 1999.99
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.courseId").value(1));
    }

    @Test
    void duplicateCourse_shouldReturnBadRequest() throws Exception {
        String body = """
                {
                  "courseId": 5,
                  "title": "Java",
                  "duration": "6 weeks",
                  "fee": 999
                }
                """;

        mockMvc.perform(post("/courses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/courses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void getMissingCourse_shouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/courses/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void updateCourseWithMismatchedId_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseId": 10,
                                  "title": "DSA",
                                  "duration": "5 weeks",
                                  "fee": 1200
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/courses/11")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseId": 10,
                                  "title": "DSA Advanced",
                                  "duration": "6 weeks",
                                  "fee": 1500
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void searchCoursesByTitle_shouldReturnFilteredCourses() throws Exception {
        mockMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseId": 20,
                                  "title": "Java Basics",
                                  "duration": "4 weeks",
                                  "fee": 700
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseId": 21,
                                  "title": "Python Basics",
                                  "duration": "4 weeks",
                                  "fee": 800
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/courses/search/java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].title").value("Java Basics"));
    }

    @Test
    void deleteMissingCourse_shouldReturnNotFound() throws Exception {
        mockMvc.perform(delete("/courses/1000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}
