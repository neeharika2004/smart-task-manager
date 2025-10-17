package com.company.smarttaskmanager.requestDto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequest {
    private String title;
    private String description;
    private String status;
    private LocalDate dueDate;
    private Long assignedToId;
    private Long projectId;
}
