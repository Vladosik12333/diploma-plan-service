package by.vb.diplomaplanservice.dto;

import by.vb.diplomaplanservice.entity.PlanVariantType;

import java.util.List;
import lombok.Builder;

@Builder
public record PlanVariantResponse(
	Long id,
	PlanVariantType type,
	List<PlanItemResponse> items,
	PlanReviewResponse review
) {
}
