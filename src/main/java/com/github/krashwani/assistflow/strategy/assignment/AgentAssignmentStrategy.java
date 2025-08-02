package com.github.krashwani.assistflow.strategy.assignment;

import com.github.krashwani.assistflow.strategy.assignment.enums.AgentAssignmentStrategyType;

public interface AgentAssignmentStrategy {
    String findAgentIdForTicket(String ticketId);
    AgentAssignmentStrategyType getStrategyType();
}

