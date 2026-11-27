package by.vb.diplomaplanservice.config;

import by.vb.diplomaplanservice.entity.enums.LlmProvider;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties("llm")
public record LlmProperties(Map<LlmProvider, String> generation, Review review, Anthropic anthropic) {
	public record Review(LlmProvider provider, String model) {
	}

	public record Anthropic(String effort) {
	}
}
