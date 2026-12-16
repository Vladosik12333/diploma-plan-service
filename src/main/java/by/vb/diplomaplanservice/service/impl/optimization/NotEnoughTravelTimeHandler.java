package by.vb.diplomaplanservice.service.impl.optimization;

import by.vb.diplomaplanservice.dto.ItemIssue;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueSeverity;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.service.OptimizationHandler;
import by.vb.diplomaplanservice.util.TravelTimeUtils;
import com.google.maps.places.v1.Place;

import java.time.Duration;

public class NotEnoughTravelTimeHandler extends OptimizationHandler {
	@Override
	public boolean handle(final OptimizationContext context) {
		PlanItem previous = null;

		for (final PlanItem item : context.items()) {
			final PlanItemIssueType issue = findIssue(context, item).orElse(null);

			if (issue != null && issue.getSeverity() == PlanItemIssueSeverity.FATAL) {
				continue;
			}

			if (issue == null && previous != null && previous.getDayDate().equals(item.getDayDate())) {
				final Place from = findPlace(context, previous.getPlace()).orElse(null);
				final Place to = findPlace(context, item.getPlace()).orElse(null);
				final long gapMinutes = Duration.between(previous.getEndTime(), item.getStartTime()).toMinutes();
				final int travelMinutes = TravelTimeUtils.estimateMinutes(from, to, context.travelMode());

				if (gapMinutes < travelMinutes) {
					context.issues().add(new ItemIssue(item, PlanItemIssueType.NOT_ENOUGH_TRAVEL_TIME));
				}
			}

			previous = item;
		}

		return handleNext(context);
	}
}
