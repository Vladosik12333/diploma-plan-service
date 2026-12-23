package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.client.llm.LlmClient;
import by.vb.diplomaplanservice.client.llm.PromptFactory;
import by.vb.diplomaplanservice.constant.PlanConstants;
import by.vb.diplomaplanservice.dto.GroundedPlace;
import by.vb.diplomaplanservice.dto.llm.response.LlmPlan;
import by.vb.diplomaplanservice.dto.llm.response.LlmPlanReview;
import by.vb.diplomaplanservice.dto.trip.TripResponse;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.entity.enums.GenerationStatus;
import by.vb.diplomaplanservice.entity.enums.LlmCallType;
import by.vb.diplomaplanservice.entity.enums.PlanFailureReason;
import by.vb.diplomaplanservice.exception.PlanGenerationException;
import by.vb.diplomaplanservice.service.GeneratedPlanService;
import by.vb.diplomaplanservice.service.PlaceGroundingService;
import by.vb.diplomaplanservice.service.PlanGenerationWorker;
import by.vb.diplomaplanservice.service.PlanOptimizationService;
import by.vb.diplomaplanservice.service.PlanReviewService;
import by.vb.diplomaplanservice.service.PlanVariantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;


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

	@Override
	@Async(PlanConstants.PLAN_GENERATION_EXECUTOR)
	public void generate(
			final Long planId, final TripResponse trip, final String generationModel,
			final String reviewModel
	) {
		try {
			generatedPlanService.updateStatus(planId, GenerationStatus.GENERATING);

			final LlmPlan llmPlan = llmClient.call(planId, LlmCallType.PLAN, generationModel,
					promptFactory.planPrompt(trip), LlmPlan.class);

			final PlanVariant initial = planVariantService.create(planId, llmPlan);

			generatedPlanService.updateStatus(planId, GenerationStatus.OPTIMIZING);

			final List<GroundedPlace> groundedPlaces = placeGroundingService.ground(trip.location(),
					initial);

			final List<GroundedPlace> substitutes = placeGroundingService.findSubstitutes(planId,
					trip, groundedPlaces);

			final PlanVariant optimized = planOptimizationService.optimize(initial, groundedPlaces,
					substitutes, trip.travelMode());

			generatedPlanService.updateStatus(planId, GenerationStatus.REVIEWING);

			final LlmPlanReview llmReview = llmClient.call(planId, LlmCallType.REVIEW, reviewModel,
					promptFactory.reviewPrompt(trip, optimized, initial), LlmPlanReview.class);

			planReviewService.create(optimized, reviewModel, llmReview.optimized());

			planReviewService.create(initial, reviewModel, llmReview.initial());

			generatedPlanService.updateStatus(planId, GenerationStatus.DONE);

		} catch (final PlanGenerationException e) {
			log.error("Plan generation failed. planId={}, generationModel={}, reviewModel={}",
					planId, generationModel, reviewModel, e);
			generatedPlanService.markFailed(planId, e.getReason());
		} catch (final Exception e) {
			log.error("Plan generation failed with generic error. planId={}, generationModel={}, " +
			          "reviewModel={}",
					planId, generationModel, reviewModel, e);
			generatedPlanService.markFailed(planId, PlanFailureReason.INTERNAL);
		}
	}
}
