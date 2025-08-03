package com.github.krashwani.assistflow.dto;

import com.github.krashwani.assistflow.annotation.validation.ValidEnum;
import com.github.krashwani.assistflow.dto.enums.TicketDTOPriority;
import com.github.krashwani.assistflow.dto.enums.TicketDTOStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketFilterRequestDTO {

    @Min(value = 0, message = "Page number must be 0 or greater")
    private int page = 0;

    @Min(value = 1, message = "Page size must be at least 1")
    private int size = 10;

    // Exact match
    private String id;

    // Ticket title (partial match)
    private String title;

    // Customer filters
    private List<String> customerId = new ArrayList<>();

    private String customerName;
    private String customerEmail;
    private String customerPhone;

    // Enums (multi-select)
    @ValidEnum(enumClass = TicketDTOStatus.class, includeNull = true)
    private List<TicketDTOStatus> status = new ArrayList<>();

    @ValidEnum(enumClass = TicketDTOPriority.class, includeNull = true)
    private List<TicketDTOPriority> priority = new ArrayList<>();

    // Filters
    private List<String> assignedTickets = new ArrayList<>();
    private List<String> skills = new ArrayList<>();

    // Sorting
    @Pattern(regexp = "createdAt|updatedAt|priority|status|title", message = "Invalid sort field")
    private String sortBy = "createdAt";

    @ValidEnum(enumClass = Sort.Direction.class, includeNull = true)
    private Sort.Direction direction = Sort.Direction.DESC;
}
