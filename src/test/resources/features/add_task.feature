Feature: Add Task
  As a user
  I want to add a new task
  So that I can track my work

  Scenario: User adds a task
    Given I have a task service
    When I add a task with title "Learn TDD"
    Then the task list should contain "Learn TDD"


