# diploma-plan-service

Diploma project: generates sightseeing plans for trips with LLMs (OpenAI, Anthropic via Spring AI). The LLM
drafts the full plan (INITIAL variant); a deterministic optimizer (not built yet) will produce the OPTIMIZED
variant with minimal changes. The point of the thesis is measuring how much the optimizer improves the LLM draft
(approach from Google Research's "Optimizing LLM-based trip planning").

Sibling repos in `../`: `diploma-trip-service` (trips, GeoNames cities; this service reads trips from it),
`diploma-gateway` (routes `/api/plan/**`, docker compose for databases), `diploma-client` (Vue UI).

## Commands

- Compile (the only check to run by default): `./mvnw -q -o compile`
- Run: `./mvnw spring-boot:run` (port 9092, context path `/api/plan`; needs plan DB on `localhost:9082` from
  `../diploma-gateway` compose and the trip service on 9091)
- Secrets live in `.env` (`OPENAI_API_KEY`, `ANTHROPIC_API_KEY`). Never print or commit them.

## Working rules

- Do not run tests, start the app, or curl endpoints unless explicitly asked. Compile only.
- Questions and opinions get an answer or proposal; change code only on an explicit request.
- Prefer minimal, simple code. No extra abstractions (custom converters, advisors) unless asked.
- Never edit a migration that is committed or may have run. Add a new numbered changeset instead. Existing DB data
  does not need preserving (`TRUNCATE` is fine).
- Every table has `created_at` and `updated_at`. No `CHECK` constraints; validation lives in the app.

## Code conventions

- Java 25, Spring Boot 4.1, Spring AI 2.0, Jackson 3 (`tools.jackson`; annotations still `com.fasterxml`).
- Tabs, `final` on parameters and locals, Lombok (`@RequiredArgsConstructor`, `@Slf4j`, `@Getter/@Setter` on
  entities with relations excluded from `@EqualsAndHashCode`/`@ToString`).
- Layers: `controller` → `service` (interface) + `service/impl` → `repository`. One repository and one service per
  entity; a service only uses its own repository and calls other domains through their services.
- Service impls: class-level `@Transactional(readOnly = true)`, `@Transactional` on writing methods.
- Mappers implement `Mapper<S, T>` (`mapTo`). Responses are wrapped in `BasicResponse(data, StringUtils.EMPTY,
  true)`. HTTP errors are `ApiException(HttpStatus, message)`.
- Constants in `constant/*Constants`. Annotation values need compile-time constants of the right type.
- Logs: `"Did something. key={}, key={}"`.

## Architecture

- `PlanController` → `PlanGenerationService.start` resolves the model for the requested provider from
  `llm.generation` (400 if the provider is disabled), loads the trip (`TripServiceClient`, `@HttpExchange` + Resilience4j), creates `GeneratedPlan` (PENDING, 409
  if one is active), then `PlanGenerationWorker.generate` runs `@Async` on the dedicated `planGenerationExecutor`
  (virtual threads, `plan-gen-` prefix, no concurrency limit by decision; `spring.task.execution.mode=force` keeps
  Boot's default executor for everything else): GENERATING → LLM call → save INITIAL variant → DONE, or FAILED on
  any exception.
- Provider/model: the user picks only the generation provider; its model comes from `llm.generation.<provider>`
  (`GET /v1/providers` lists the enabled providers with their models). The enum lists providers the code supports,
  config says which are enabled and with which model. The reviewer is fixed in config (`llm.review.*`) so review
  scores stay comparable across plans.
  `LlmProperties` (`llm.*`) holds both. The caller resolves the model once (`start` for generation) and passes it down;
  `LlmClient` only receives it and sets it per call via the `Prompt`'s `ChatOptions`,
  which Spring AI merges into the client defaults (effort, max tokens).
- `client/llm`: `PromptFactory` renders `src/main/resources/prompts/*.st` (Spring AI `PromptTemplate`,
  StringTemplate; pass plain values, render lists in Java: nested ST templates like
  `{items:{i | ...}; separator=...}` fail Spring AI's variable validation). `LlmClientImpl.call` sends the `Prompt`,
  parses with `responseEntity(type, EntityParamSpec::validateSchema)`, re-validates the final JSON against the same
  schema (Spring's advisor does not throw when retries run out), throws `LlmException`, and journals in `finally`.
- LLM response records (`dto/llm/response`) carry the rules as `@Schema`/`@ArraySchema` (Spring AI reads
  Swagger annotations, not Jakarta Validation). Services after the client trust the data: no silent coercion.
  `LocalTime` fields use `@Schema(implementation = String.class, pattern = TIME_REGEX)`: the default
  `format: time` means RFC 3339 with offset, and OpenAI strict mode then returns `12:30:00.000Z`.
- `llm_journal` is for auditing only. Never use it for business logic. Retried attempts are not journaled (parked).

## Data model (decided)

- `plan_places`: one row per LLM-suggested place per plan, always newly created (no reuse across plans): name,
  `google_place_id`, importance. Owned by `generated_plan_id` so places cascade with the plan.
- `plan_variants`: INITIAL and OPTIMIZED, both stored in full (unchanged OPTIMIZED rows are intended).
- `plan_items`: schedule only: `plan_place_id`, day, start/end time.
  Only the times are stored; everything else is derived: duration `end - start`, order by `start_time` (ties by
  `id`), planned travel gap `next.start - prev.end`. The API returns items sorted
  (`PlanVariantResponseMapper`) with `durationMinutes` and `travelMinutes` (gap since the previous item of the same
  day; null for the first one, negative on overlap) computed in `PlanItemResponseMapper`. Real travel time comes from routing in the optimizer and
  is not stored (Google ToS). The LLM does not send duration or position either.
- `plan_item_issues`: `(plan_item_id, type)`, filled by the optimizer's rules for both variants. No resolution column;
  moved/retimed/dropped are derived by joining variants on `plan_place_id`.
- Not stored, by decision: place category (LLM guess; real types come from grounding), coordinates, address,
  opening hours, prices (Google Maps ToS allows storing only `place_id`). The LLM does not estimate costs either
  (a guess); the budget rule and the optimizer use Places `priceLevel` read during grounding, never stored, and
  treat places without it as unknown, not free. The prompt still asks the model to respect the budget.
- Deliberate denormalization: `provider`/`model` as strings (immutable metadata, industry convention);
  `generated_plans.user_id` copied from the trip service (ownership never changes).
- `plan_reviews` and the review domain stay, but the review is out of the generation flow for now.

## Where it's parked

- Done: journaling, prompt templates, schema validation, `plan_places`/`plan_item_issues` split
  (migration `005-split-plan-places.sql`).
- Next: step 2 of Plans.

## Plans

The roadmap of the whole project (all four repos) lives here only. Each item is high-level; the details are
decided when it is implemented. The thesis compares the LLM draft (INITIAL) with the optimized plan (OPTIMIZED);
only the automatic pipeline is measured. A failure after the INITIAL variant is saved must not fail the plan: it
finishes as `DONE` without the failed part.

1. Done: provider/model per stage and the dedicated plan generation executor (see Architecture).
2. Trip input: remove the budget (cannot be fact-checked) and add meals per day (trip-service, here, client).
3. Grounding: resolve the LLM's places to real-world data (Google Places).
4. Optimizer: fact-checks the INITIAL variant via rules against the grounded data, records the issues and builds
   the OPTIMIZED variant with minimal changes.
5. Review: LLM-as-judge scoring the variants; non-blocking, no regeneration loop.
6. Human feedback loop (HITL): revise an existing plan with the user's feedback. Not part of the evals.
7. Another LLM provider.
8. Prompt versioning on generated plans.
9. Unit tests and evals in this repo; charts for the thesis from the eval results.
10. Client: plans UI redesign (INITIAL vs OPTIMIZED, issues, scores, revise) and a map with the optimized route.
11. Auth service: authentication via the gateway. No user features (trip members, sharing) for now.
12. Notifications service with Kafka: emails on plan events.
13. Infrastructure.
