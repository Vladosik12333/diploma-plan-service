package by.vb.diplomaplanservice.dto;

import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record PlanItemResponse(
	Long id,
	Long placeId,
	LocalDate dayDate,
	Integer position,
	String name,
	String googlePlaceId,
	Integer importance,
	LocalTime startTime,
	LocalTime endTime,
	Integer estimatedCost,
	List<PlanItemIssueType> issues
) {
}
