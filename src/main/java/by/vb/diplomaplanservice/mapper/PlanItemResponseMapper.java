package by.vb.diplomaplanservice.mapper;

import by.vb.diplomaplanservice.dto.PlanItemResponse;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanPlace;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PlanItemResponseMapper implements Mapper<PlanItem, PlanItemResponse> {
	private final PlanItemIssueMapper planItemIssueMapper;

	@Override
	public PlanItemResponse mapTo(final PlanItem entity) {
		return mapTo(entity, null);
	}

	public PlanItemResponse mapTo(final PlanItem entity, final PlanItem previous) {
		final PlanPlace place = entity.getPlace();

		final Integer gapMinutes = Optional.ofNullable(previous)
				.map(p -> minutesBetween(p.getEndTime(), entity.getStartTime()))
				.orElse(null);

		final Integer travelMinutes = entity.getTravelMinutes();

		return PlanItemResponse.builder()
				.id(entity.getId())
				.placeId(place.getId())
				.dayDate(entity.getDayDate())
				.name(place.getName())
				.googlePlaceId(place.getGooglePlaceId())
				.importance(place.getImportance())
				.source(place.getSource())
				.startTime(entity.getStartTime())
				.endTime(entity.getEndTime())
				.durationMinutes(minutesBetween(entity.getStartTime(), entity.getEndTime()))
				.travelMinutes(travelMinutes == null ? gapMinutes : travelMinutes)
				.freeMinutes(travelMinutes == null || gapMinutes == null ? null :
						gapMinutes - travelMinutes)
				.issues(entity.getIssues().stream().map(planItemIssueMapper::mapTo).toList())
				.change(entity.getChangeType())
				.build();
	}

	private static Integer minutesBetween(final LocalTime from, final LocalTime to) {
		return from == null || to == null ? null : (int) Duration.between(from, to).toMinutes();
	}
}
