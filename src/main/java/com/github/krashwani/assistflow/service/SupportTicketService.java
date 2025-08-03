package com.github.krashwani.assistflow.service;

import com.github.krashwani.assistflow.dto.PaginatedResponseDTO;
import com.github.krashwani.assistflow.dto.SupportTicketDTO;
import com.github.krashwani.assistflow.dto.TicketFilterRequestDTO;
import com.github.krashwani.assistflow.dto.TicketStatusDTO;

import java.util.Optional;

public interface SupportTicketService {

    public String createTicket(SupportTicketDTO supportTicketDTO);
    public void updateTicketStatus(String ticketId, TicketStatusDTO ticketStatusDTO);
    public Optional<SupportTicketDTO> getTicketById(String ticketId);
    public PaginatedResponseDTO<SupportTicketDTO> getFilteredTickets(TicketFilterRequestDTO ticketFilterRequestDTO);
}
