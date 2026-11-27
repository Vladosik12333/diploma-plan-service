package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.client.trip.TripServiceClient;
import by.vb.diplomaplanservice.config.LlmProperties;
import by.vb.diplomaplanservice.dto.GeneratePlanRequest;
import by.vb.diplomaplanservice.dto.GeneratedPlanSummaryResponse;
import by.vb.diplomaplanservice.dto.trip.TripResponse;
import by.vb.diplomaplanservice.service.GeneratedPlanService;
import by.vb.diplomaplanservice.service.PlanGenerationService;
import by.vb.diplomaplanservice.service.PlanGenerationWorker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlanGenerationServiceImpl implements PlanGenerationService {
	private final TripServiceClient tripServiceClient;
	private final GeneratedPlanService generatedPlanService;
	private final PlanGenerationWorker planGenerationWorker;
	private final LlmProperties llmProperties;

	@Override
	public GeneratedPlanSummaryResponse start(final Long userId, final GeneratePlanRequest request) {
		final String model = llmProperties.generation().get(request.provider());

		final TripResponse trip = tripServiceClient.getUserTripResponse(request.tripId(), userId).data();
		final GeneratedPlanSummaryResponse plan = generatedPlanService.create(userId, request, model);

		log.info("Started plan generation. planId={}, tripId={}, provider={}, model={}", plan.id(),
				request.tripId(), request.provider(), model);

		planGenerationWorker.generate(plan.id(), trip, request.provider(), model);

		return plan;
	}
}
