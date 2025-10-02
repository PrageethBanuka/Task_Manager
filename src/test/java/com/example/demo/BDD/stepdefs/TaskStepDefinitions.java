package com.example.demo.BDD.stepdefs;

import com.example.demo.service.TaskService;
import io.cucumber.java.en.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import static org.junit.jupiter.api.Assertions.*;

@ContextConfiguration(classes = {com.example.demo.DemoApplication.class})
public class TaskStepDefinitions {
    @Autowired
    private TaskService service;

    @Given("I have a task service")
    public void i_have_a_task_service() {
        // Service is autowired
    }

    @When("I add a task with title {string}")
    public void i_add_a_task_with_title(String title) {
        service.addTask(title);
    }

    @Then("the task list should contain {string}")
    public void the_task_list_should_contain(String title) {
        assertTrue(service.getAllTasks().stream()
                .anyMatch(t -> t.getTitle().equals(title)));
    }
}