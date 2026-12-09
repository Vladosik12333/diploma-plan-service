package by.vb.diplomaplanservice.controller;

import by.vb.diplomaplanservice.config.LlmProperties;
import by.vb.diplomaplanservice.dto.BasicResponse;
import by.vb.diplomaplanservice.dto.ProviderResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/providers")
@RequiredArgsConstructor
@Tag(name = "Providers", description = "LLM providers available for plan generation")
public class ProviderController {
	private final LlmProperties llmProperties;

	@GetMapping
	@Operation(summary = "List providers", description = "Returns the providers available for plan generation with the model each one uses.")
	@ApiResponse(responseCode = "200", description = "Providers returned")
	public BasicResponse<List<ProviderResponse>> getProviders() {
		final List<ProviderResponse> providers = llmProperties.generation().entrySet().stream()
 				.map(entry -> ProviderResponse.builder().provider(entry.getKey()).model(entry.getValue()).build())
				.toList();

		return BasicResponse.<List<ProviderResponse>>builder()
				.data(providers).message(StringUtils.EMPTY).success(true).build();
	}
}
