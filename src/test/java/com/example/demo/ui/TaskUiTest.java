package com.example.demo.ui;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.demo.repository.TaskRepository;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT) // starts app on port 8080
class TaskUiTest {

    private static ChromeDriver driver;

    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(5);

    @BeforeAll
    static void setupClass() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");       // headless for CI
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--remote-allow-origins=*");
        driver = new ChromeDriver(options);
    }

    @AfterAll
    static void tearDownClass() {
        if (driver != null) driver.quit();
    }

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void beforeEach() {
        // Ensure clean slate to avoid interference from previous runs
        taskRepository.deleteAll();
        driver.get("http://localhost:8080/");
    }

    @Test
    void testAddTaskViaUi() {
        String title = "UI Task 1 " + System.currentTimeMillis();
        addTaskAndWait(title);
        assertTaskPresent(title);
    }

    @Test
    void testTaskListShowsExisting() {
        String t1 = "UI Task 2 " + System.currentTimeMillis();
        String t2 = "UI Task 3 " + (System.currentTimeMillis()+1);
        addTaskAndWait(t1);
        addTaskAndWait(t2);
        waitForAll(t1, t2);
        assertTaskPresent(t1);
        assertTaskPresent(t2);
    }

    // --- Helpers ---
    private void addTaskAndWait(String title) {
        WebElement input = driver.findElement(By.id("title"));
        WebElement addBtn = driver.findElement(By.id("addBtn"));
        input.clear();
        input.sendKeys(title);
        addBtn.click();
        // Wait for the list to contain the new task text
        new WebDriverWait(driver, WAIT_TIMEOUT)
                .until(d -> driver.findElement(By.id("tasks")).getText().contains(title));
    }

    private void waitForAll(String... titles) {
        new WebDriverWait(driver, WAIT_TIMEOUT)
                .until(d -> {
                    String text = d.findElement(By.id("tasks")).getText();
                    for (String t : titles) {
                        if (!text.contains(t)) return false;
                    }
                    return true;
                });
    }

    private void assertTaskPresent(String title) {
        WebElement tasksUl = driver.findElement(By.id("tasks"));
        String pageText = tasksUl.getText();
        assertTrue(pageText.contains(title), "Expected to find task: " + title + " in \n" + pageText);
    }
}