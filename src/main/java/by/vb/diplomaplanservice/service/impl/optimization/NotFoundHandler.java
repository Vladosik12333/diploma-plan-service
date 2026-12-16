package by.vb.diplomaplanservice.service.impl.optimization;

import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.dto.ItemIssue;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.service.OptimizationHandler;

public class NotFoundHandler extends OptimizationHandler {
	@Override
	public boolean handle(final OptimizationContext context) {
		for (final PlanItem item : context.items()) {
			if (findIssue(context, item).isPresent()) {
				continue;
			}

			if (findPlace(context, item.getPlace()).isEmpty()) {
				context.issues().add(new ItemIssue(item, PlanItemIssueType.NOT_FOUND));
			}
		}

		return handleNext(context);
	}
}
