package com.github.krashwani.assistflow.specification;

import com.github.krashwani.assistflow.domain.model.Agent;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import com.github.krashwani.assistflow.dto.AgentFilterRequestDTO;
import jakarta.persistence.criteria.JoinType;

import java.util.List;
import java.util.Set;

public class AgentSpecification {

    public static Specification<Agent> build(AgentFilterRequestDTO filter) {
        Specification<Agent> spec = null;

        spec = combine(spec, hasNameLike(filter.getName()));
        spec = combine(spec, hasEmailLike(filter.getEmail()));
        spec = combine(spec, hasPhoneLike(filter.getPhone()));
        spec = combine(spec, hasSkills(filter.getSkills()));
        spec = combine(spec, hasAgentIds(filter.getAgentId()));
        spec = combine(spec, isAssignedToTickets(filter.getAssignedTicketId()));

        return spec;
    }

    private static Specification<Agent> combine(Specification<Agent> base, Specification<Agent> addition) {
        return (base == null) ? addition : base.and(addition);
    }

    public static Specification<Agent> hasNameLike(String name) {
        return (name == null || name.isBlank()) ? null :
                (root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Agent> hasEmailLike(String email) {
        return (email == null || email.isBlank()) ? null :
                (root, query, cb) -> cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase() + "%");
    }

    public static Specification<Agent> hasPhoneLike(String phone) {
        return (phone == null || phone.isBlank()) ? null :
                (root, query, cb) -> cb.like(cb.lower(root.get("phone")), "%" + phone.toLowerCase() + "%");
    }

    public static Specification<Agent> hasSkills(List<String> skills) {
        return (skills == null || skills.isEmpty()) ? null :
                (root, query, cb) -> {
                    Predicate[] predicates = skills.stream()
                            .map(skill -> cb.isMember(skill, root.get("skills")))
                            .toArray(Predicate[]::new);
                    return cb.or(predicates);
                };
    }

    public static Specification<Agent> hasAgentIds(List<String> ids) {
        return (ids == null || ids.isEmpty()) ? null :
                (root, query, cb) -> root.get("id").in(ids);
    }

    // ✅ Filter by assigned ticket IDs
    public static Specification<Agent> isAssignedToTickets(List<String> ticketIds) {
        return (ticketIds == null || ticketIds.isEmpty()) ? null :
                (root, query, cb) -> {
                    Join<Object, Object> assignments = root.join("assignedTickets", JoinType.INNER);
                    return assignments.get("ticket").get("id").in(ticketIds);
                };
    }

    public static Specification<Agent> hasAllSkills(Set<String> requiredSkills) {
        return (root, query, cb) -> {
            // Join skills as element collection
            Join<Agent, String> skillsJoin = root.joinSet("skills");

            // Filter only skills present in required set
            Predicate skillInRequiredSet = skillsJoin.in(requiredSkills);

            // Group by agent and count matches
            query.groupBy(root.get("id"));

            // Having count = requiredSkills.size()
            query.having(cb.equal(cb.count(skillsJoin), requiredSkills.size()));

            return skillInRequiredSet;
        };
    }
}

