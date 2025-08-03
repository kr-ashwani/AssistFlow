package com.github.krashwani.assistflow.specification;

import com.github.krashwani.assistflow.domain.enums.TicketPriority;
import com.github.krashwani.assistflow.domain.enums.TicketStatus;
import com.github.krashwani.assistflow.domain.model.SupportTicket;
import com.github.krashwani.assistflow.dto.TicketFilterRequestDTO;
import com.github.krashwani.assistflow.dto.enums.TicketDTOPriority;
import com.github.krashwani.assistflow.dto.enums.TicketDTOStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class SupportTicketSpecification {

    public static Specification<SupportTicket> build(TicketFilterRequestDTO filter) {
        Specification<SupportTicket> spec = null;

        spec = combine(spec, hasId(filter.getId()));
        spec = combine(spec, hasTitleLike(filter.getTitle()));
        spec = combine(spec, hasCustomerNameLike(filter.getCustomerName()));
        spec = combine(spec, hasCustomerEmailLike(filter.getCustomerEmail()));
        spec = combine(spec, hasCustomerPhoneLike(filter.getCustomerPhone()));
        spec = combine(spec, hasCustomerIds(filter.getCustomerId()));
        spec = combine(spec, hasStatuses(filter.getStatus()));
        spec = combine(spec, hasPriorities(filter.getPriority()));
        spec = combine(spec, hasAssignedTicketIds(filter.getAssignedTickets()));
        spec = combine(spec, hasTags(filter.getSkills()));

        return spec;
    }

    private static Specification<SupportTicket> combine(Specification<SupportTicket> base, Specification<SupportTicket> addition) {
        return (base == null) ? addition : base.and(addition);
    }

    public static Specification<SupportTicket> hasId(String id) {
        return (id == null || id.isBlank()) ? null :
                (root, query, cb) -> cb.equal(root.get("id"), id);
    }

    public static Specification<SupportTicket> hasTitleLike(String title) {
        return (title == null || title.isBlank()) ? null :
                (root, query, cb) -> cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
    }

    public static Specification<SupportTicket> hasCustomerNameLike(String name) {
        return (name == null || name.isBlank()) ? null :
                (root, query, cb) -> cb.like(cb.lower(root.join("customer").get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<SupportTicket> hasCustomerEmailLike(String email) {
        return (email == null || email.isBlank()) ? null :
                (root, query, cb) -> cb.like(cb.lower(root.join("customer").get("email")), "%" + email.toLowerCase() + "%");
    }

    public static Specification<SupportTicket> hasCustomerPhoneLike(String phone) {
        return (phone == null || phone.isBlank()) ? null :
                (root, query, cb) -> cb.like(cb.lower(root.join("customer").get("phone")), "%" + phone.toLowerCase() + "%");
    }

    public static Specification<SupportTicket> hasCustomerIds(List<String> ids) {
        return (ids == null || ids.isEmpty()) ? null :
                (root, query, cb) -> root.join("customer").get("id").in(ids);
    }

    public static Specification<SupportTicket> hasStatuses(List<TicketDTOStatus> statuses) {
        return (statuses == null || statuses.isEmpty()) ? null :
                (root, query, cb) -> {
                    var inClause = cb.in(root.get("status"));
                    statuses.forEach(dto -> inClause.value(mapStatus(dto)));
                    return inClause;
                };
    }

    public static Specification<SupportTicket> hasPriorities(List<TicketDTOPriority> priorities) {
        return (priorities == null || priorities.isEmpty()) ? null :
                (root, query, cb) -> {
                    var inClause = cb.in(root.get("priority"));
                    priorities.forEach(dto -> inClause.value(mapPriority(dto)));
                    return inClause;
                };
    }

    public static Specification<SupportTicket> hasAssignedTicketIds(List<String> ids) {
        return (ids == null || ids.isEmpty()) ? null :
                (root, query, cb) -> root.get("id").in(ids);
    }

    public static Specification<SupportTicket> hasTags(List<String> tags) {
        return (tags == null || tags.isEmpty()) ? null :
                (root, query, cb) -> {
                    Predicate[] predicates = tags.stream()
                            .map(tag -> cb.isMember(tag, root.get("tags")))
                            .toArray(Predicate[]::new);
                    return cb.or(predicates);
                };
    }

    private static TicketStatus mapStatus(TicketDTOStatus dtoStatus) {
        return switch (dtoStatus) {
            case OPEN -> TicketStatus.OPEN;
            case PROGRESS -> TicketStatus.PROGRESS;
            case RESOLVED -> TicketStatus.RESOLVED;
            case CLOSED -> TicketStatus.CLOSED;
        };
    }

    private static TicketPriority mapPriority(TicketDTOPriority dtoPriority) {
        return TicketPriority.valueOf(dtoPriority.name());
    }
}
