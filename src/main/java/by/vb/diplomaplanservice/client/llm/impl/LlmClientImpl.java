package by.vb.diplomaplanservice.client.llm.impl;

import by.vb.diplomaplanservice.client.llm.LlmClient;
import by.vb.diplomaplanservice.entity.enums.LlmCallStatus;
import by.vb.diplomaplanservice.entity.enums.LlmCallType;
import by.vb.diplomaplanservice.entity.enums.LlmProvider;
import by.vb.diplomaplanservice.exception.LlmException;
import by.vb.diplomaplanservice.service.LlmJournalService;
import com.networknt.schema.Error;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.EntityParamSpec;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.util.JacksonUtils;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LlmClientImpl implements LlmClient {
	private static final JsonMapper JSON_MAPPER = JacksonUtils.getDefaultJsonMapper();
	private static final SchemaRegistry SCHEMA_REGISTRY =
			SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);

	private final Map<LlmProvider, ChatClient> chatClients;
	private final LlmJournalService llmJournalService;

	@Override
	public <T> T call(final Long planId, final LlmCallType type, final LlmProvider provider, final String model,
			final List<Message> messages, final Class<T> responseType) {
		final long startedAt = System.currentTimeMillis();
		final Prompt prompt = new Prompt(messages, ChatOptions.builder().model(model).build());

		ChatResponse chatResponse = null;
		LlmCallStatus status = LlmCallStatus.FAILED;
		Exception error = null;

		try {
			final ResponseEntity<ChatResponse, T> response = chatClients.get(provider)
					.prompt(prompt)
					.call()
					.responseEntity(responseType, EntityParamSpec::validateSchema);

			chatResponse = response.response();

			if (response.entity() == null) {
				throw new LlmException(provider, type, provider + " returned an empty " + type + " response");
			}

			final List<Error> errors = validate(chatResponse, responseType);

			if (!errors.isEmpty()) {
				throw new LlmException(provider, type, provider + " returned an invalid " + type + " response: "
						+ errors.stream().map(Error::getMessage).collect(Collectors.joining("; ")));
			}

			status = LlmCallStatus.SUCCESS;

			return response.entity();
		} catch (final LlmException e) {
			error = e;
			throw e;
		} catch (final RuntimeException e) {
			error = e;
			throw new LlmException(provider, type, provider + " " + type + " call failed", e);
		} finally {
			journal(planId, type, provider, model, prompt, chatResponse, status,
					System.currentTimeMillis() - startedAt, error);
		}
	}

	private List<Error> validate(final ChatResponse chatResponse, final Class<?> responseType) {
		final Schema schema = SCHEMA_REGISTRY.getSchema(
				JSON_MAPPER.readTree(new BeanOutputConverter<>(responseType).getJsonSchema()));

		return schema.validate(JSON_MAPPER.readTree(chatResponse.getResult().getOutput().getText()));
	}

	private void journal(final Long planId, final LlmCallType type, final LlmProvider provider,
			final String model, final Prompt prompt, final ChatResponse response, final LlmCallStatus status, final long durationMs,
			final Exception error) {
		try {
			llmJournalService.create(planId, type, provider, model, prompt, response, status, durationMs,
					error);
		} catch (final RuntimeException e) {
			log.warn("Failed to save LLM journal entry. planId={}, type={}, provider={}, model={}", planId, type,
					provider, model, e);
		}
	}
}
