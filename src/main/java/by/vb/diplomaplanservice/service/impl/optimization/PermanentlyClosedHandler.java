package by.vb.diplomaplanservice.service.impl.optimization;

import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.dto.ItemIssue;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.service.OptimizationHandler;
import com.google.maps.places.v1.Place;

import java.util.Set;

public class PermanentlyClosedHandler extends OptimizationHandler {
	private static final Set<Place.BusinessStatus> CLOSED_STATUSES =
			Set.of(Place.BusinessStatus.CLOSED_PERMANENTLY, Place.BusinessStatus.CLOSED_TEMPORARILY);

	@Override
	public boolean handle(final OptimizationContext context) {
		for (final PlanItem item : context.items()) {
			if (findIssue(context, item).isPresent()) {
				continue;
			}

			final Place place = findPlace(context, item.getPlace()).orElse(null);

			if (CLOSED_STATUSES.contains(place.getBusinessStatus())) {
				context.issues().add(new ItemIssue(item, PlanItemIssueType.PERMANENTLY_CLOSED));
			}
		}

		return handleNext(context);
	}
}
