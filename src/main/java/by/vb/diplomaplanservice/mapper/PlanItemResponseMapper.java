package by.vb.diplomaplanservice.mapper;

import by.vb.diplomaplanservice.dto.PlanItemResponse;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanItemIssue;
import by.vb.diplomaplanservice.entity.PlanPlace;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalTime;

@Component
public class PlanItemResponseMapper implements Mapper<PlanItem, PlanItemResponse> {
	@Override
	public PlanItemResponse mapTo(final PlanItem entity) {
		return mapTo(entity, null);
	}

	public PlanItemResponse mapTo(final PlanItem entity, final PlanItem previous) {
		final PlanPlace place = entity.getPlace();

		return PlanItemResponse.builder()
				.id(entity.getId())
				.placeId(place.getId())
				.dayDate(entity.getDayDate())
				.name(place.getName())
				.googlePlaceId(place.getGooglePlaceId())
				.importance(place.getImportance())
				.startTime(entity.getStartTime())
				.endTime(entity.getEndTime())
				.durationMinutes(minutesBetween(entity.getStartTime(), entity.getEndTime()))
				.travelMinutes(previous == null ? null : minutesBetween(previous.getEndTime(), entity.getStartTime()))
				.issues(entity.getIssues().stream().map(PlanItemIssue::getType).toList())
				.build();
	}

	private static Integer minutesBetween(final LocalTime from, final LocalTime to) {
		return from == null || to == null ? null : (int) Duration.between(from, to).toMinutes();
	}
}
