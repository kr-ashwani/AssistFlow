package com.github.krashwani.assistflow.service;

import com.github.krashwani.assistflow.dto.AgentRequestDTO;
import com.github.krashwani.assistflow.dto.AgentResponseDTO;
import com.github.krashwani.assistflow.dto.SupportTicketDTO;

import java.util.List;
import java.util.Optional;

public interface AgentService {
    public String createAgent(AgentRequestDTO agentRequestDTO);
    public Optional<AgentResponseDTO> getAgentById(String agentId);
    public List<SupportTicketDTO> getAllTicketsAssignedToAgent(String agentId);
    public void assignTicketToAgent(String agentId, String ticketId);
    public String autoAssignTicketToAgent(String ticketId);
    public List<AgentResponseDTO> findAgentsWithAnyMatchingSkills(List<String> skills);
    public List<AgentResponseDTO> findAgentsWithAllMatchingSkills( List<String> skills);
}
