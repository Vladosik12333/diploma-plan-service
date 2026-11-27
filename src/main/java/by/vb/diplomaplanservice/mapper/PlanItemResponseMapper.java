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

		return new PlanItemResponse(entity.getId(), place.getId(), entity.getDayDate(), place.getName(),
				place.getGooglePlaceId(), place.getImportance(),
				entity.getStartTime(), entity.getEndTime(),
				minutesBetween(entity.getStartTime(), entity.getEndTime()),
				previous == null ? null : minutesBetween(previous.getEndTime(), entity.getStartTime()),
				entity.getIssues().stream().map(PlanItemIssue::getType).toList());
	}

	private static Integer minutesBetween(final LocalTime from, final LocalTime to) {
		return from == null || to == null ? null : (int) Duration.between(from, to).toMinutes();
	}
}
