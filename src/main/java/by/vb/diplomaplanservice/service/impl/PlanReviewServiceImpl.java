package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.dto.llm.LlmPlanScoresResponse;
import by.vb.diplomaplanservice.entity.PlanReview;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.entity.LlmProvider;
import by.vb.diplomaplanservice.repository.PlanReviewRepository;
import by.vb.diplomaplanservice.service.PlanReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PlanReviewServiceImpl implements PlanReviewService {
	private final PlanReviewRepository planReviewRepository;

	@Override
	@Transactional
	public PlanReview create(final PlanVariant planVariant, final String model, final LlmPlanScoresResponse scores) {
		final PlanReview review = new PlanReview();

		review.setPlanVariant(planVariant);
		review.setProvider(LlmProvider.OPENAI);
		review.setModel(model);
		review.setPreferenceFit(scores.preferenceFit());
		review.setVariety(scores.variety());
		review.setPacing(scores.pacing());
		review.setCoherence(scores.coherence());
		review.setOverall(scores.overall());

		final PlanReview saved = planReviewRepository.saveAndFlush(review);

		log.info("Created plan review. overall={}", review.getOverall());

		return saved;
	}
}
