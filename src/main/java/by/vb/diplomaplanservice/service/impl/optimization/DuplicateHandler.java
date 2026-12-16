package by.vb.diplomaplanservice.service.impl.optimization;

import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.dto.ItemIssue;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.service.OptimizationHandler;
import com.google.maps.places.v1.Place;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DuplicateHandler extends OptimizationHandler {
	@Override
	public boolean handle(final OptimizationContext context) {
		final List<PlanItem> checkedItems = context.items()
				.stream()
				.filter(item -> findIssue(context, item).isEmpty())
				.toList();

		final Map<String, PlanItem> keptItems = checkedItems.stream()
				.collect(Collectors.groupingBy(
						item -> {
							final Place place = findPlace(context, item.getPlace()).orElse(null);

							return place.getId();
						},
						Collectors.collectingAndThen(Collectors.maxBy(
										Comparator.comparing(
												(PlanItem item) -> item.getPlace().getImportance())),
								Optional::get)));

		for (final PlanItem item : checkedItems) {
			final Place place = findPlace(context, item.getPlace()).orElse(null);

			if (keptItems.get(place.getId()) != item) {
				context.issues().add(new ItemIssue(item, PlanItemIssueType.DUPLICATE));
			}
		}

		return handleNext(context);
	}
}
