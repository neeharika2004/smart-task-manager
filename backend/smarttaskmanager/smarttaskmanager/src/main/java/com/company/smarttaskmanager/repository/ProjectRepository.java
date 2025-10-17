package com.company.smarttaskmanager.repository;

import com.company.smarttaskmanager.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findDistinctByTasks_AssignedTo_Id(Long userId);
}
