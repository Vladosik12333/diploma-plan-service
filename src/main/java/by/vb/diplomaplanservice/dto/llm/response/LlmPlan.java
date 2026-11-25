package by.vb.diplomaplanservice.dto.llm.response;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import io.swagger.v3.oas.annotations.media.ArraySchema;

import java.util.List;

public record LlmPlan(
	@JsonPropertyDescription("One entry per trip date, in chronological order")
	@ArraySchema(minItems = 1)
	List<LlmPlanDay> days
) {
}
