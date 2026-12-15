package by.vb.diplomaplanservice.service.impl.optimization;

import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.service.OptimizationHandler;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DuplicateHandler extends OptimizationHandler {
	@Override
	public boolean handle(final OptimizationContext context) {
		final Map<String, PlanItem> keptItems = context.items()
				.stream()
				.collect(Collectors.groupingBy(
						item -> context.groundedPlaces().get(item.getPlace().getId()).getId(),
						Collectors.collectingAndThen(Collectors.maxBy(
										Comparator.comparing(
												(PlanItem item) -> item.getPlace().getImportance())),
								Optional::get)));

		context.items().removeIf(item -> {
			final String googlePlaceId = context.groundedPlaces().get(item.getPlace().getId()).getId();

			if (keptItems.get(googlePlaceId) == item) {
				return false;
			}

			context.issues().put(item, PlanItemIssueType.DUPLICATE);

			return true;
		});

		return handleNext(context);
	}
}
