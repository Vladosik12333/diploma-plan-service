package by.vb.diplomaplanservice.dto.llm;

import by.vb.diplomaplanservice.constant.LlmSchemaConstants;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import io.swagger.v3.oas.annotations.media.ArraySchema;

import java.util.List;
import lombok.Builder;

@Builder
public record LlmPlanResponse(
	@JsonPropertyDescription("One entry per trip date, in chronological order")
	@ArraySchema(minItems = LlmSchemaConstants.MIN_PLAN_DAYS)
	List<LlmPlanDayResponse> days
) {
}
