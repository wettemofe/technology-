package com.example.taskapi.repository;

import com.example.taskapi.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Задачи на конкретную дату
    List<Task> findByDueDate(LocalDate date);

    // Задачи на конкретную дату с фильтром выполнения
    List<Task> findByDueDateAndCompleted(LocalDate date, boolean completed);

    // Задачи в диапазоне дат
    List<Task> findByDueDateBetween(LocalDate start, LocalDate end);

    // Задачи в диапазоне дат с фильтром выполнения
    List<Task> findByDueDateBetweenAndCompleted(LocalDate start, LocalDate end, boolean completed);

    // Можно использовать @Query при необходимости
    @Query("SELECT t FROM Task t WHERE t.dueDate BETWEEN :start AND :end AND t.completed = :completed")
    List<Task> findTasksInRangeByCompletion(@Param("start") LocalDate start,
                                            @Param("end") LocalDate end,
                                            @Param("completed") boolean completed);
}
