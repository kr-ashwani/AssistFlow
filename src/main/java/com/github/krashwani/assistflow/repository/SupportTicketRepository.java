package com.github.krashwani.assistflow.repository;

import com.github.krashwani.assistflow.domain.model.SupportTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SupportTicketRepository extends JpaRepository<SupportTicket,String>, JpaSpecificationExecutor<SupportTicket> {

    @Override
    @EntityGraph(attributePaths = {"tags", "customer", "assignedAgents"})
    Page<SupportTicket> findAll(Specification<SupportTicket> spec,Pageable pageable);

    @Query(" SELECT a FROM SupportTicket a JOIN a.assignedAgents s WHERE s.ticketAssignmentId.agentId = :agentId")
    List<SupportTicket> findTicketsAssignedToAgent(@Param("agentId") String agentId);

}
