package by.vb.diplomaplanservice.service.impl.optimization;

import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.dto.ItemIssue;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.service.OptimizationHandler;
import by.vb.diplomaplanservice.util.OpeningHoursUtils;
import com.google.maps.places.v1.Place;

public class ClosedAtVisitTimeHandler extends OptimizationHandler {
	@Override
	public boolean handle(final OptimizationContext context) {
		for (final PlanItem item : context.items()) {
			if (findIssue(context, item).isPresent()) {
				continue;
			}

			final Place place = findPlace(context, item.getPlace()).orElse(null);

			if (!OpeningHoursUtils.isOpen(place, item.getDayDate(), item.getStartTime(), item.getEndTime())) {
				context.issues().add(new ItemIssue(item, PlanItemIssueType.CLOSED_AT_VISIT_TIME));
			}
		}

		return handleNext(context);
	}
}
