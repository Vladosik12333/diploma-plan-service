package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.constant.PlanConstants;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.service.OptimizationHandler;
import by.vb.diplomaplanservice.service.PlanItemIssueService;
import by.vb.diplomaplanservice.service.PlanOptimizationService;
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

	@Override
	@Transactional
	public void optimize(final PlanVariant initialPlan, final Map<Long, Place> groundedPlaces) {
		final List<PlanItem> items = initialPlan.getItems()
				.stream()
				.sorted(PlanConstants.ITEM_ORDER)
				.toList();

		final OptimizationContext context = OptimizationContext.builder()
				.groundedPlaces(groundedPlaces)
				.items(new ArrayList<>(items))
				.issues(new HashMap<>())
				.build();

		final OptimizationHandler chain = optimizationChain();

		chain.handle(context);

		context.issues().forEach(planItemIssueService::create);

		log.info("Checked plan. planId={}, items={}, issues={}", initialPlan.getGeneratedPlan().getId(),
				items.size(), context.issues().size());
	}

	private OptimizationHandler optimizationChain() {
		return OptimizationHandler.link(
				new NotFoundHandler(),
				new PermanentlyClosedHandler(),
				new DuplicateHandler(),
				new ClosedAtVisitTimeHandler());
	}
}
