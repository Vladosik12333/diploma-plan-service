package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.constant.PlanConstants;
import by.vb.diplomaplanservice.dto.trip.TravelMode;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.service.OptimizationHandler;
import by.vb.diplomaplanservice.service.PlanItemIssueService;
import by.vb.diplomaplanservice.service.PlanOptimizationService;
import by.vb.diplomaplanservice.service.PlanScheduler;
import by.vb.diplomaplanservice.service.PlanVariantService;
import by.vb.diplomaplanservice.service.impl.optimization.*;
import com.google.maps.places.v1.Place;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PlanOptimizationServiceImpl implements PlanOptimizationService {
	private final PlanItemIssueService planItemIssueService;
	private final PlanVariantService planVariantService;
	private final PlanScheduler planScheduler;

	@Override
	@Transactional
	public PlanVariant optimize(final PlanVariant initialPlan, final Map<Long, Place> groundedPlaces,
			final Map<PlanPlace, Place> substitutes, final TravelMode travelMode) {
		final Long planId = initialPlan.getGeneratedPlan().getId();
		final List<PlanItem> items = initialPlan.getItems()
				.stream()
				.sorted(PlanConstants.ITEM_ORDER)
				.toList();

		final OptimizationContext context = OptimizationContext.builder()
				.groundedPlaces(groundedPlaces)
				.substitutes(substitutes)
				.travelMode(travelMode)
				.items(new ArrayList<>(items))
				.issues(new HashMap<>())
				.build();

		final OptimizationHandler chain = optimizationChain();

		chain.handle(context);

		final List<PlanItem> optimizedItems = planScheduler.schedule(items, context.issues(), groundedPlaces,
				substitutes, travelMode);

		context.issues().forEach(planItemIssueService::create);

		final PlanVariant optimized = planVariantService.create(planId, optimizedItems);

		log.info("Optimized plan. planId={}, initialItems={}, issues={}, optimizedItems={}", planId, items.size(),
				context.issues().size(), optimizedItems.size());

		return optimized;
	}

	private OptimizationHandler optimizationChain() {
		return OptimizationHandler.link(
				new NotFoundHandler(),
				new PermanentlyClosedHandler(),
				new DuplicateHandler(),
				new ClosedAtVisitTimeHandler(),
				new NotEnoughTravelTimeHandler());
	}
}
