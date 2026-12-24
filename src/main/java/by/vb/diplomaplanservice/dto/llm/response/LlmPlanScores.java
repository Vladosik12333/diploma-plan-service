package by.vb.diplomaplanservice.dto.llm.response;

import by.vb.diplomaplanservice.constant.LlmSchemaConstants;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record LlmPlanScores(
	@JsonPropertyDescription("How well the places match the travellers' interests, from 1 (poor) to 5 (excellent)")
	@Schema(minimum = LlmSchemaConstants.MIN_REVIEW_SCORE, maximum = LlmSchemaConstants.MAX_REVIEW_SCORE)
	Integer preferenceFit,
	@JsonPropertyDescription("How varied the places and activities are, from 1 (poor) to 5 (excellent)")
	@Schema(minimum = LlmSchemaConstants.MIN_REVIEW_SCORE, maximum = LlmSchemaConstants.MAX_REVIEW_SCORE)
	Integer variety,
	@JsonPropertyDescription("How well the days are paced, neither too full nor too empty, from 1 (poor) to 5 (excellent)")
	@Schema(minimum = LlmSchemaConstants.MIN_REVIEW_SCORE, maximum = LlmSchemaConstants.MAX_REVIEW_SCORE)
	Integer pacing,
	@JsonPropertyDescription("How logical the order and grouping of places within each day are, from 1 (poor) to 5 (excellent)")
	@Schema(minimum = LlmSchemaConstants.MIN_REVIEW_SCORE, maximum = LlmSchemaConstants.MAX_REVIEW_SCORE)
	Integer coherence,
	@JsonPropertyDescription("Overall quality of the plan for these travellers, from 1 (poor) to 5 (excellent)")
	@Schema(minimum = LlmSchemaConstants.MIN_REVIEW_SCORE, maximum = LlmSchemaConstants.MAX_REVIEW_SCORE)
	Integer overall
) {
}
