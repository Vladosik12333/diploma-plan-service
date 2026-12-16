package by.vb.diplomaplanservice.service.impl.optimization;

import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.dto.ItemIssue;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.service.OptimizationHandler;

public class NotFoundHandler extends OptimizationHandler {
	@Override
	public boolean handle(final OptimizationContext context) {
		context.items().removeIf(item -> {
			if (findPlace(context, item.getPlace()).isPresent()) {
				return false;
			}

			context.issues().add(new ItemIssue(item, PlanItemIssueType.NOT_FOUND));

			return true;
		});

		return handleNext(context);
	}
}
