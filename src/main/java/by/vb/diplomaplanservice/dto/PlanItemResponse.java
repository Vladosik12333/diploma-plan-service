package by.vb.diplomaplanservice.dto;

import by.vb.diplomaplanservice.entity.PlanItemChangeType;
import by.vb.diplomaplanservice.entity.PlanItemIssueType;
import by.vb.diplomaplanservice.entity.PlanPlaceSource;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.Builder;

@Builder
public record PlanItemResponse(
	Long id,
	Long placeId,
	LocalDate dayDate,
	String name,
	String googlePlaceId,
	Integer importance,
	PlanPlaceSource source,
	LocalTime startTime,
	LocalTime endTime,
	Integer durationMinutes,
	Integer travelMinutes,
	Integer freeMinutes,
	List<PlanItemIssueType> issues,
	PlanItemChangeType change
) {
}
