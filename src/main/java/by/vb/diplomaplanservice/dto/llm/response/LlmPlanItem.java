package by.vb.diplomaplanservice.dto.llm.response;

import by.vb.diplomaplanservice.constant.PlanConstants;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;
import lombok.Builder;

@Builder
public record LlmPlanItem(
	@JsonPropertyDescription("Official name of a real, existing place, as it appears on Google Maps")
	@Schema(minLength = PlanConstants.PLACE_NAME_MIN_LENGTH, maxLength = PlanConstants.PLACE_NAME_MAX_LENGTH, pattern = PlanConstants.NOT_BLANK_PATTERN)
	String name,
	@JsonPropertyDescription("How important the place is for this traveller, from 1 (optional) to 5 (must see)")
	@Schema(minimum = PlanConstants.MIN_IMPORTANCE, maximum = PlanConstants.MAX_IMPORTANCE)
	Integer importance,
	@JsonPropertyDescription("Planned arrival time in format " + PlanConstants.TIME_FORMAT)
	@Schema(implementation = String.class, pattern = PlanConstants.TIME_REGEX)
	LocalTime startTime,
	@JsonPropertyDescription("Planned departure time in format " + PlanConstants.TIME_FORMAT)
	@Schema(implementation = String.class, pattern = PlanConstants.TIME_REGEX)
	LocalTime endTime
) {
}
