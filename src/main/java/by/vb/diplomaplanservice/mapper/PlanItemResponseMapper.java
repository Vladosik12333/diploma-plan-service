package by.vb.diplomaplanservice.mapper;

import by.vb.diplomaplanservice.dto.PlanItemResponse;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanItemIssue;
import by.vb.diplomaplanservice.entity.PlanPlace;
import org.springframework.stereotype.Component;

@Component
public class PlanItemResponseMapper implements Mapper<PlanItem, PlanItemResponse> {
	@Override
	public PlanItemResponse mapTo(final PlanItem entity) {
		final PlanPlace place = entity.getPlace();

		return new PlanItemResponse(entity.getId(), place.getId(), entity.getDayDate(), entity.getPosition(),
				place.getName(), place.getGooglePlaceId(), place.getImportance(),
				entity.getStartTime(), entity.getEndTime(), entity.getEstimatedCost(),
				entity.getIssues().stream().map(PlanItemIssue::getType).toList());
	}
}
