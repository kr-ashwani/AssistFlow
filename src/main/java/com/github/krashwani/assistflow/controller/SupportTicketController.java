package com.github.krashwani.assistflow.controller;

import com.github.krashwani.assistflow.dto.PaginatedResponseDTO;
import com.github.krashwani.assistflow.dto.SupportTicketDTO;
import com.github.krashwani.assistflow.dto.TicketFilterRequestDTO;
import com.github.krashwani.assistflow.dto.TicketStatusDTO;
import com.github.krashwani.assistflow.exception.apiError.BadRequestException;
import com.github.krashwani.assistflow.exception.domain.TicketNotFoundException;
import com.github.krashwani.assistflow.payload.ApiResponse;
import com.github.krashwani.assistflow.service.SupportTicketService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tickets")
public class SupportTicketController {
    private final SupportTicketService supportTicketService;

    public SupportTicketController(SupportTicketService supportTicketService) {
        this.supportTicketService = supportTicketService;
    }

    @PostMapping
    ApiResponse<String> createTicket(@RequestBody @Valid SupportTicketDTO supportTicketDTO){
        String ticketId = supportTicketService.createTicket(supportTicketDTO);
        return ApiResponse.success(String.format("Ticket with id '%s' created successfully!",ticketId));
    }

    @GetMapping("/{ticketId}")
    ApiResponse<SupportTicketDTO> getCustomerById(@PathVariable String ticketId){
        SupportTicketDTO supportTicketDTO = supportTicketService.getTicketById(ticketId).orElseThrow(
                ()-> new TicketNotFoundException(String.format("Ticket id '%s' is not present.",ticketId))
        );
        return ApiResponse.success(supportTicketDTO,"Ticket is fetched successfully!");
    }

    @PatchMapping("/{ticketId}/status")
    ApiResponse<String> updateCustomerStatus(@PathVariable String ticketId,@RequestBody @Valid TicketStatusDTO ticketStatusDTO){
        supportTicketService.updateTicketStatus(ticketId,ticketStatusDTO);
        return ApiResponse.success(String.format("Ticket id '%s' successfully updated with status '%s'",ticketId,ticketStatusDTO.getStatus()));
    }

    @GetMapping
    ApiResponse<PaginatedResponseDTO<SupportTicketDTO>> getAllTickets(@Valid @RequestBody TicketFilterRequestDTO ticketFilterRequestDTO){
        PaginatedResponseDTO<SupportTicketDTO> allTickets = supportTicketService.getAllTickets(ticketFilterRequestDTO);
        return ApiResponse.success(allTickets,"Tickets are fetched successfully!");
    }
}
