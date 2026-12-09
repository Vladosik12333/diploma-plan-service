package by.vb.diplomaplanservice.dto;

import by.vb.diplomaplanservice.entity.enums.LlmProvider;
import lombok.Builder;

@Builder
public record ProviderResponse(LlmProvider provider, String model) {
}
