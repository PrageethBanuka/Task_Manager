package com.example.demo.api;

import io.restassured.RestAssured;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT) // server up
class TaskApiTest {

    @BeforeAll
    static void beforeAll() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 8080;
    }

    @Test
    void testAddTaskApi() {
        given()
                .contentType("application/json")               // specify JSON
                .body("{\"title\":\"API Task 1\"}")           // JSON body
                .when()
                .post("/tasks")
                .then()
                .statusCode(200)
                .body("title", equalTo("API Task 1"))
                .body("id", notNullValue());
    }

    @Test
    void testGetTasksApi() {
        // Ensure there is at least one task first
        given()
                .contentType("application/json")
                .body("{\"title\":\"API Task 2\"}")
                .when()
                .post("/tasks")
                .then()
                .statusCode(200);

        // Now GET tasks
        when()
                .get("/tasks")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0)); // expects array/list JSON
    }
}