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
- Secrets live in `.env` (`OPENAI_API_KEY`, `ANTHROPIC_API_KEY`, `GOOGLE_PLACES_API_KEY`). Never print or commit them.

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

- `plan_places`: one row per place per plan, always newly created (no reuse across plans): name,
  `google_place_id`, importance, `source` (`LLM` = suggested by the LLM; `SEARCH` = substitute from Google Places,
  importance `SUBSTITUTE_IMPORTANCE` = 2, not in any variant until the scheduler picks it). Owned by
  `generated_plan_id` so places cascade with the plan.
- `plan_variants`: INITIAL and OPTIMIZED, both stored in full (unchanged OPTIMIZED rows are intended).
- `plan_items`: schedule only: `plan_place_id`, day, start/end time.
  Only the times are stored; everything else is derived: duration `end - start`, order by `start_time` (ties by
  `id`), planned travel gap `next.start - prev.end`. The API returns items sorted
  (`PlanVariantResponseMapper`) with `durationMinutes` and `travelMinutes` (gap since the previous item of the same
  day; null for the first one, negative on overlap) computed in `PlanItemResponseMapper`. Real travel time comes from routing in the optimizer and
  is not stored (Google ToS). The LLM does not send duration or position either.
- `plan_item_issues`: `(plan_item_id, type)`, filled by the optimizer's rules for INITIAL items only (the chain
  runs once; OPTIMIZED items carry no issues). No resolution column;
  moved/retimed/dropped are derived by joining variants on `plan_place_id`.
- Not stored, by decision: place category (LLM guess; real types come from grounding), coordinates, address,
  opening hours, prices (Google Maps ToS allows storing only `place_id`). The LLM does not estimate costs either
  (a guess).
- Deliberate denormalization: `provider`/`model` as strings (immutable metadata, industry convention);
  `generated_plans.user_id` copied from the trip service (ownership never changes).
- `plan_reviews` and the review domain stay, but the review is out of the generation flow for now.

## Where it's parked

- Done: journaling, prompt templates, schema validation, `plan_places`/`plan_item_issues` split
  (migration `005-split-plan-places.sql`).
- Done: step 2 (trip input: budget removed, meals per day added).
- Done: step 3 (grounding). `PlaceGroundingService.ground(location, initialPlan)` (Places API (New) Text Search
  via Google's `google-maps-places` `PlacesClient` bean in `GooglePlacesConfig`, field mask as a fixed header, gax
  default retries; `"name, city, country"`, bias circle 20 km around the trip city, top result taken as is) looks
  up the INITIAL variant's places, stores only `google_place_id` (`PlanPlaceService.updateGooglePlaceId`) and
  returns the grounded `Place` protos in memory for the optimizer. The worker runs it under `OPTIMIZING` after the
  INITIAL variant. Needs `GOOGLE_PLACES_API_KEY` in `.env`. The bias is not a
  filter, but the query names the city, so far-away matches are rare; by decision there is no distance rule
  (`TOO_FAR` was removed: it would also drop legit day trips). Name-mismatched matches are not checked.
- Step 4 redesigned after Google Research's "Optimizing LLM-based trip planning": checks only detect issues, a
  final scheduler builds OPTIMIZED from the usable INITIAL items plus search substitutes (per-day subset
  scheduling, then swaps across days; score = similarity to INITIAL + feasibility + importance).
- Step 4 written, not run yet. Worker order: INITIAL → grounding → substitutes →
  `PlanOptimizationService.optimize(initialPlan, groundedPlaces, substitutes, travelMode)` → `DONE`. `optimize`
  builds an `OptimizationContext` (`dto`: grounded places by `plan_place_id`, substitutes, trip travel mode,
  working `items` in `ITEM_ORDER`, issues; only what the checks use), runs the check chain (`service/OptimizationHandler`, Refactoring.Guru-style CoR: static
  `link`, each handler returns `handleNext`; subclasses in `service/impl/optimization`, linked in
  `PlanOptimizationServiceImpl`), then the scheduler (`service/PlanScheduler.schedule(initialItems, issues,
  groundedPlaces, substitutes, travelMode)`, Strategy, see 4d; it does not get the context, which belongs to the
  checks; the full INITIAL list is passed because the checks remove FATAL items from `context.items()` and the
  scheduler needs their slots), and saves the
  issues on the INITIAL items and the scheduled items as OPTIMIZED (`PlanVariantService.create(planId, items)`,
  cascade), all in one transaction. Design for the thesis: CoR for
  the fact-checking rules, Strategy for the scheduling algorithm.
- 4a checks. Handlers never change items. `context.items()` is a mutable copy of the INITIAL item
  list (not `variant.getItems()`): FATAL checks record their issue and remove the item from it, so later checks
  only see usable items and each item gets one issue; FIXABLE checks only record. At the end it holds the usable
  items, the scheduler's input. Issues are keyed by item (plain `HashMap`: the
  keys are saved INITIAL items with unique ids, not changed during the checks). Each `PlanItemIssueType` has a `PlanItemIssueSeverity` (enum property, not stored): `FATAL` = the item
  cannot be used (only a substitute can replace it), `FIXABLE` = only its time is wrong. Checks, in chain order:
  1. `NOT_FOUND` (FATAL): no Google match.
  2. `PERMANENTLY_CLOSED` (FATAL): business status closed permanently or temporarily.
  3. `DUPLICATE` (FATAL): same Google place twice; the most important (then earliest) stays usable.
  4. `CLOSED_AT_VISIT_TIME` (FIXABLE): outside the weekday's `regularOpeningHours`. No hours → not checked.
     Holidays are not considered by decision (Google gives exceptions only for the next 7 days); a thesis
     limitation.
  5. `NOT_ENOUGH_TRAVEL_TIME` (FIXABLE): the gap since the previous usable item of the day is shorter than the
     travel time between them (`putIfAbsent`: a `CLOSED_AT_VISIT_TIME` item keeps that issue). A place without a
     location counts as 0 travel minutes, so only a real overlap is flagged.
  "No hours = open" and "no location = 0 travel minutes" live in the utils (`OpeningHoursUtils`, `TravelTimeUtils`
  take a `Place`), not in the callers.
  The opening-hours check is shared with the scheduler: `util/OpeningHoursUtils.openRanges(hours, date)` (Guava
  `RangeSet`; adjacent periods merge) and `isOpen(hours, date, start, end)` = `openRanges(...).encloses(...)`.
- INITIAL: `PlanVariantService.create(planId, llmPlan)` gets unsaved items from
  `PlanItemService.buildItems(planId, llmPlan)` (each place via `PlanPlaceService.create(planId, name,
  importance)`), adds them with `variant.addItem` and saves them by cascade, in one transaction.
- 4b substitutes, category search only (decided; no nearby search, so they don't
  depend on the issues and are fetched before the chain). `PlaceGroundingService.findSubstitutes(planId, trip,
  knownPlaces)`: one Text Search per trip category (`"<category> in <city>, <country>"`,
  `SUBSTITUTES_PER_CATEGORY` = 5, same bias circle). `PlaceGroundingService` works only with Google data and
  knows nothing about issues. Candidates already grounded in the plan (`knownPlaces`) or found twice are skipped;
  the rest are saved as `plan_places` (`source = SEARCH`, `PlanPlaceService.create(planId, name, googlePlaceId)`,
  migration `008-add-plan-place-source.sql`) and returned as `Map<PlanPlace, Place>` (saved entity → Google data).
  Runs for every plan, also without unusable items.
- 4c travel times are estimated, not fetched (decided: the Routes API was tried and removed as too heavy:
  matrix limits, substitutes, costs). `util/TravelTimeUtils.estimateMinutes(from, to, travelMode)`: geodesic
  distance (GeographicLib `Geodesic.WGS84`) × `TRAVEL_DETOUR_FACTOR` 1.3 ÷ speed per mode (constants in
  `PlanConstants`). Computed where needed from the context's travel mode (`NotEnoughTravelTimeHandler`, the
  scheduler). Places without a location get no travel time. A thesis limitation (straight-line estimate); real
  Routes times may be used later for evaluation only.
- 4d scheduler: own greedy `service/impl/PlanSchedulerImpl` (decided: Timefold Solver was tried and removed as
  too much code). Walks the INITIAL items in `ITEM_ORDER`: no issue → copied (`PlanItem.toBuilder()`,
  place/day/times only); FIXABLE → moved, same day and duration, to the start nearest the planned one inside the
  free time, computed with Guava `RangeSet<LocalTime>` (explicit `guava` 33.6.0-jre, same as the transitive one):
  the place's open ranges that day (`OpeningHoursUtils.openRanges`; no hours = whole day), cut to
  `DAY_START`–`DAY_END` (06:00–23:00), minus every other INITIAL item of that day widened by the estimated travel
  time to and from it; the planned start is clamped into each free range long enough and the nearest wins.
  FATAL, or FIXABLE that cannot be
  moved → replaced in the same slot by the unused substitute open at that time with the shortest estimated travel
  time from the dropped place (first one if no location); otherwise dropped. Decisions are local, in item order
  (no shifting of other items to make room). Deterministic.

## Plans

The roadmap of the whole project (all four repos) lives here only. Each item is high-level; the details are
decided when it is implemented. The thesis compares the LLM draft (INITIAL) with the optimized plan (OPTIMIZED);
only the automatic pipeline is measured. Any failure in the pipeline, also after the INITIAL variant is saved
(grounding, checks), marks the plan `FAILED` (by decision); the saved INITIAL variant stays.

1. Done: provider/model per stage and the dedicated plan generation executor (see Architecture).
2. Done: Trip input: budget removed, meals per day added (trip-service, here, client).
3. Done: Grounding: resolve the LLM's places to real-world data (Google Places).
4. Done (not run yet): Optimizer (approach of Google Research's "Optimizing LLM-based trip planning"):
   a. Checks: fact-check INITIAL against the grounded data, record issues with severity.
   b. Substitutes: retrieve alternative places from Google Places.
   c. Travel times: estimated from distance and travel mode (no Routes API).
   d. Scheduler: build OPTIMIZED from usable INITIAL items and substitutes, as close to INITIAL as possible
      (own greedy scheduler).
5. Review: LLM-as-judge scoring the variants; non-blocking, no regeneration loop. Drop or replace `budgetFit`
   (`PlanReview`, the review schema, client `plans.ts`): there is no budget any more.
6. Another LLM provider.
7. Human feedback loop (HITL): revise an existing plan with the user's feedback. Not part of the evals.
8. Prompt versioning on generated plans.
9. Unit tests and evals in this repo; charts for the thesis from the eval results.
10. Client: plans UI redesign (INITIAL vs OPTIMIZED, issues, scores, revise) and a map with the optimized route.
11. Auth service: authentication via the gateway. No user features (trip members, sharing) for now.
12. Notifications service with Kafka: emails on plan events.
13. Infrastructure.
