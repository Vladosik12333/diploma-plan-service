package by.vb.diplomaplanservice.mapper;

import by.vb.diplomaplanservice.dto.PlanReviewResponse;
import by.vb.diplomaplanservice.entity.PlanReview;
import org.springframework.stereotype.Component;

@Component
public class PlanReviewResponseMapper implements Mapper<PlanReview, PlanReviewResponse> {
	@Override
	public PlanReviewResponse mapTo(final PlanReview entity) {
		return PlanReviewResponse.builder()
				.provider(entity.getProvider())
				.model(entity.getModel())
				.preferenceFit(entity.getPreferenceFit())
				.variety(entity.getVariety())
				.pacing(entity.getPacing())
				.coherence(entity.getCoherence())
				.overall(entity.getOverall())
				.build();
	}
}
