package by.vb.diplomaplanservice.service.impl.optimization;

import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.service.OptimizationHandler;
import by.vb.diplomaplanservice.util.OpeningHoursUtils;

public class ClosedAtVisitTimeHandler extends OptimizationHandler {
	@Override
	public boolean handle(final OptimizationContext context) {
		for (final PlanItem item : context.items()) {
			if (!OpeningHoursUtils.isOpen(context.groundedPlaces().get(item.getPlace().getId()), item.getDayDate(),
					item.getStartTime(), item.getEndTime())) {
				context.issues().put(item, PlanItemIssueType.CLOSED_AT_VISIT_TIME);
			}
		}

		return handleNext(context);
	}
}
