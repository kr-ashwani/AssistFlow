package com.github.krashwani.assistflow.repository;

import com.github.krashwani.assistflow.domain.model.TicketAssignment;
import com.github.krashwani.assistflow.domain.model.TicketAssignmentId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketAssignmentRepository extends JpaRepository<TicketAssignment, TicketAssignmentId> {
}
