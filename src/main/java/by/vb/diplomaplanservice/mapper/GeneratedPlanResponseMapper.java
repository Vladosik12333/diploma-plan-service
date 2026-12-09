package by.vb.diplomaplanservice.mapper;

import by.vb.diplomaplanservice.dto.GeneratedPlanResponse;
import by.vb.diplomaplanservice.entity.GeneratedPlan;
import by.vb.diplomaplanservice.entity.enums.PlanVariantType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GeneratedPlanResponseMapper implements Mapper<GeneratedPlan, GeneratedPlanResponse> {
	private final PlanVariantResponseMapper planVariantResponseMapper;

	@Override
	public GeneratedPlanResponse mapTo(final GeneratedPlan entity) {
		return GeneratedPlanResponse.builder()
				.id(entity.getId())
				.tripId(entity.getTripId())
				.status(entity.getStatus())
				.provider(entity.getProvider())
				.model(entity.getModel())
				.initial(entity.getVariants().stream().filter(variant -> variant.getType() == PlanVariantType.INITIAL).findFirst().map(planVariantResponseMapper::mapTo).orElse(null))
				.optimized(entity.getVariants().stream().filter(variant -> variant.getType() == PlanVariantType.OPTIMIZED).findFirst().map(planVariantResponseMapper::mapTo).orElse(null))
				.createdAt(entity.getCreatedAt())
				.build();
	}
}
