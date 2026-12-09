package by.vb.diplomaplanservice.mapper;

import by.vb.diplomaplanservice.dto.GeneratedPlanSummaryResponse;
import by.vb.diplomaplanservice.entity.GeneratedPlan;
import org.springframework.stereotype.Component;

@Component
public class GeneratedPlanSummaryResponseMapper implements Mapper<GeneratedPlan, GeneratedPlanSummaryResponse> {
	@Override
	public GeneratedPlanSummaryResponse mapTo(final GeneratedPlan entity) {
		return GeneratedPlanSummaryResponse.builder()
				.id(entity.getId())
				.tripId(entity.getTripId())
				.status(entity.getStatus())
				.provider(entity.getProvider())
				.model(entity.getModel())
				.createdAt(entity.getCreatedAt())
				.build();
	}
}
