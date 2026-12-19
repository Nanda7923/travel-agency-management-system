package com.tms.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.tms.entity.Destination;
import com.tms.entity.ScheduleStatus;
import com.tms.entity.TourPackage;
import com.tms.entity.TourSchedule;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;

import jakarta.persistence.criteria.Root;

public class TourPackageSpecification {
    private TourPackageSpecification() {
    }

    public static Specification<TourPackage> filterBy(
            String keyword,
            Long destinationId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer minDuration,
            Integer maxDuration,
            Boolean hasAvailableSeats) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("active")));
            // keyword filter
            if (keyword != null && !keyword.isBlank()) {
                String searchKeyword = "%" + keyword.trim().toLowerCase() + "%";

                Predicate titleMatch = cb.like(cb.lower(root.get("title")), searchKeyword);
                Predicate descriptionMatch = cb.like(cb.lower(root.get("description")), searchKeyword);
                predicates.add(cb.or(titleMatch, descriptionMatch));
            }

            // destination filter
            // destinations = fieldName from tourPackage entity
            if (destinationId != null) {
                Join<TourPackage, Destination> destinationJoin = root.join("destinations", JoinType.INNER);
                predicates.add(cb.equal(destinationJoin.get("id"), destinationId));
                if (query != null) {
                    query.distinct(true);// for unique
                }
            }

            // min-price filter
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("basePriceMmk"), minPrice));
            }

            // max-price
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("basePriceMmk"), maxPrice));
            }

            // min-duration
            if (minDuration != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("durationDays"), minDuration));
            }

            // max-duration
            if (maxDuration != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("durationDays"), maxDuration));
            }

            // available seat
            if (hasAvailableSeats != null && query != null) {

                // We use a subquery to check whether a TourPackage has matching TourSchedules.
                Subquery<Integer> subquery = query.subquery(Integer.class);

                // Define TourSchedule as the entity to search inside the subquery.
                // scheduleRoot represents each TourSchedule record.
                Root<TourSchedule> scheduleRoot = subquery.from(TourSchedule.class);

                // Select a constant value (1).
                // We only need to check whether a matching record EXISTS,
                // so we do not need to retrieve the actual schedule data.
                subquery.select(cb.literal(1));

                subquery.where(
                        // Check whether this schedule belongs to the current TourPackage.
                        // Connect the TourSchedule's tourPackage.id with the outer query's root.id.
                        cb.equal(scheduleRoot.get("tourPackage").get("id"), root.get("id")),

                        // Check whether the schedule has more than 0 available seats.
                        cb.greaterThan(scheduleRoot.get("availableSeats"), 0),
                        
                        cb.isTrue(scheduleRoot.get("active")),

                        cb.equal(scheduleRoot.get("status"), ScheduleStatus.OPEN),

		                cb.greaterThanOrEqualTo(scheduleRoot.get("departureDate"), LocalDate.now()));
                
		                // Create an EXISTS condition.
		                // It is TRUE if at least one matching TourSchedule exists.
		                Predicate hasSeats = cb.exists(subquery);
		
		                predicates.add(hasAvailableSeats ? hasSeats : cb.not(hasSeats));
            	}

            return cb.and(predicates.toArray(new Predicate[0]));
        };

    }
}
