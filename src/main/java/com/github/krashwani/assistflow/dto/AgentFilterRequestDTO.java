package com.github.krashwani.assistflow.dto;

import jakarta.validation.constraints.Min;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentFilterRequestDTO {

    @Min(value = 0, message = "Page number must be 0 or greater")
    private int page = 0;

    @Min(value = 1, message = "Page size must be at least 1")
    private int size = 10;

    private String name;
    private String email;
    private String phone;

    private List<String> skills = new ArrayList<>();
    private List<String> agentId = new ArrayList<>();

    // Agents assigned to these ticket IDs
    private List<String> assignedTicketId = new ArrayList<>();
}
