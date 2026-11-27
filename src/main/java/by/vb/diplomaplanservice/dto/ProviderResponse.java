package by.vb.diplomaplanservice.dto;

import by.vb.diplomaplanservice.entity.enums.LlmProvider;

public record ProviderResponse(LlmProvider provider, String model) {
}
