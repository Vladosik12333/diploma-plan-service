package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.client.llm.LlmClient;
import by.vb.diplomaplanservice.client.llm.PromptFactory;
import by.vb.diplomaplanservice.config.LlmProperties;
import by.vb.diplomaplanservice.constant.PlanConstants;
import by.vb.diplomaplanservice.dto.llm.response.LlmPlan;
import by.vb.diplomaplanservice.dto.llm.response.LlmPlanReview;
import by.vb.diplomaplanservice.dto.trip.TripResponse;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.entity.enums.GenerationStatus;
import by.vb.diplomaplanservice.entity.enums.LlmCallType;
import by.vb.diplomaplanservice.entity.enums.LlmProvider;
import by.vb.diplomaplanservice.service.GeneratedPlanService;
import by.vb.diplomaplanservice.service.PlaceGroundingService;
import by.vb.diplomaplanservice.service.PlanGenerationWorker;
import by.vb.diplomaplanservice.service.PlanOptimizationService;
import by.vb.diplomaplanservice.service.PlanReviewService;
import by.vb.diplomaplanservice.service.PlanVariantService;
import com.google.maps.places.v1.Place;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;


@Service
@RequiredArgsConstructor
@Slf4j
public class PlanGenerationWorkerImpl implements PlanGenerationWorker {
	private final GeneratedPlanService generatedPlanService;
	private final PlanVariantService planVariantService;
	private final LlmClient llmClient;
	private final PromptFactory promptFactory;
	private final PlaceGroundingService placeGroundingService;
	private final PlanOptimizationService planOptimizationService;
	private final PlanReviewService planReviewService;
	private final LlmProperties llmProperties;


	@Override
	@Async(PlanConstants.PLAN_GENERATION_EXECUTOR)
	public void generate(
			final Long planId, final TripResponse trip, final LlmProvider provider,
			final String model
	) {
		try {
			generatedPlanService.updateStatus(planId, GenerationStatus.GENERATING);

			final LlmPlan llmPlan = llmClient.call(planId, LlmCallType.PLAN, provider, model,
					promptFactory.planPrompt(trip), LlmPlan.class);

			final PlanVariant initial = planVariantService.create(planId, llmPlan);

			generatedPlanService.updateStatus(planId, GenerationStatus.OPTIMIZING);

			final Map<Long, Place> groundedPlaces = placeGroundingService.ground(trip.location(),
					initial);

			final Map<PlanPlace, Place> substitutes = placeGroundingService.findSubstitutes(planId,
					trip, groundedPlaces.values());

			final PlanVariant optimized = planOptimizationService.optimize(initial, groundedPlaces,
					substitutes, trip.travelMode());

			generatedPlanService.updateStatus(planId, GenerationStatus.REVIEWING);

			final LlmPlanReview llmReview = llmClient.call(planId, LlmCallType.REVIEW,
					llmProperties.review().provider(), llmProperties.review().model(),
					promptFactory.reviewPrompt(trip, optimized, initial), LlmPlanReview.class);

			planReviewService.create(optimized, llmProperties.review().provider(),
					llmProperties.review().model(), llmReview.optimized());

			planReviewService.create(initial, llmProperties.review().provider(),
					llmProperties.review().model(), llmReview.initial());

			generatedPlanService.updateStatus(planId, GenerationStatus.DONE);

		} catch (final Exception e) {
			log.error("Plan generation failed. planId={}, provider={}, model={}", planId, provider,
					model, e);
			generatedPlanService.updateStatus(planId, GenerationStatus.FAILED);
		}
	}
}
