package by.vb.diplomaplanservice.dto.llm;

import by.vb.diplomaplanservice.constant.LlmSchemaConstants;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import io.swagger.v3.oas.annotations.media.ArraySchema;

import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

@Builder
public record LlmPlanDayResponse(
	@JsonPropertyDescription("Date in ISO format yyyy-MM-dd")
	LocalDate date,
	@JsonPropertyDescription("Activities of the day, in visiting order")
	@ArraySchema(minItems = LlmSchemaConstants.MIN_DAY_ITEMS)
	List<LlmPlanItemResponse> items
) {
}
