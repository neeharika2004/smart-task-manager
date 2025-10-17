package com.company.smarttaskmanager.repository;

import com.company.smarttaskmanager.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    public List<Task> findByAssignedToId(Long id);
    public List<Task> findByProjectId(Long id);
    Optional<Task> findById(Long id);
}
