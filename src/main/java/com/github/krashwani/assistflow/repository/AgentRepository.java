package com.github.krashwani.assistflow.repository;

import com.github.krashwani.assistflow.domain.model.Agent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AgentRepository extends JpaRepository<Agent,String>, JpaSpecificationExecutor<Agent> {
    @Query("SELECT a FROM Agent a JOIN a.skills s WHERE s IN :tags GROUP BY a HAVING COUNT(s) > 0")
    List<Agent> findAgentsWithAnyMatchingSkills(@Param("tags") List<String> tags);

    @Override
    @EntityGraph(attributePaths = {"skills", "assignedTickets"})
    Page<Agent> findAll(Specification<Agent> spec, Pageable pageable);

}
