package by.vb.diplomaplanservice.service.impl.optimization;

import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.service.OptimizationHandler;
import by.vb.diplomaplanservice.util.TravelTimeUtils;

import java.time.Duration;

public class NotEnoughTravelTimeHandler extends OptimizationHandler {
	@Override
	public boolean handle(final OptimizationContext context) {
		PlanItem previous = null;

		for (final PlanItem item : context.items()) {
			if (previous != null && previous.getDayDate().equals(item.getDayDate())
					&& Duration.between(previous.getEndTime(), item.getStartTime()).toMinutes()
					< TravelTimeUtils.estimateMinutes(context.groundedPlaces().get(previous.getPlace().getId()),
					context.groundedPlaces().get(item.getPlace().getId()), context.travelMode())) {
				context.issues().putIfAbsent(item, PlanItemIssueType.NOT_ENOUGH_TRAVEL_TIME);
			}

			previous = item;
		}

		return handleNext(context);
	}
}
