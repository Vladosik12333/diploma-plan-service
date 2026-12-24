# diploma-plan-service

Diploma project: generates sightseeing plans for trips with LLMs (OpenAI via Spring AI). The LLM
drafts the full plan (INITIAL variant); a deterministic optimizer (not built yet) will produce the OPTIMIZED
variant with minimal changes. The point of the thesis is measuring how much the optimizer improves the LLM draft
(approach from Google Research's "Optimizing LLM-based trip planning").

Sibling repos in `../`: `diploma-trip-service` (trips, GeoNames cities; this service reads trips from it),
`diploma-gateway` (routes `/api/plan/**`, docker compose for databases), `diploma-client` (Vue UI).

## Commands

- Compile (the only check to run by default): `./mvnw -q -o compile`
- Run: `./mvnw spring-boot:run` (port 9092, context path `/api/plan`; needs plan DB on `localhost:9082` from
  `../diploma-gateway` compose and the trip service on 9091)
- Secrets live in `.env` (`OPENAI_API_KEY`, `GOOGLE_PLACES_API_KEY`). Never print or commit them.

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
- Constants in `constant/*Constants`, one class per area: `LlmSchemaConstants` (LLM response rules used in
  annotations), `ScheduleConstants` (day window, step, `ITEM_ORDER`), `TravelConstants` (travel estimate),
  `PlacesConstants` (Google Places), `PlanConstants` (executor, journal). Annotation values need compile-time constants of the right type.
- Logs: `"Did something. key={}, key={}"`.

## Architecture

- `PlanController` → `PlanGenerationService.start` (request: `tripId` only) loads the trip (`TripServiceClient`, `@HttpExchange` + Resilience4j), creates `GeneratedPlan` (PENDING, 409
  if one is active), then `PlanGenerationWorker.generate` runs `@Async` on the dedicated `planGenerationExecutor`
  (virtual threads, `plan-gen-` prefix, no concurrency limit by decision; `spring.task.execution.mode=force` keeps
  Boot's default executor for everything else): GENERATING → LLM call → save INITIAL variant → DONE, or FAILED on
  any exception.
- Provider/model: OpenAI only (decided; Anthropic was tried and dropped: with
  `AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT` its structured outputs reject our schemas: no `minimum`/
  `maximum`/`minLength`/`maxLength`, `minItems` only 0 or 1, `$defs` lost via Spring AI). One `ChatClient` bean
  (`LlmConfig`, native structured output). Models in config, both read with `@Value` in
  `PlanGenerationServiceImpl` and passed to `PlanGenerationWorker.generate(planId, trip, generationModel,
  reviewModel)`: `llm.generation-model` = `gpt-6-luna` (the smallest model: cheap for many eval runs, weaker
  drafts leave the optimizer something to fix) and `llm.review-model` = `gpt-6.2-sol` (fixed so review scores
  stay comparable, stronger than and different from the generator: self-preference bias; same-family bias is a
  thesis limitation). Reasoning effort `medium`. `start` resolves both models once and passes them down; `LlmClient` only receives it and
  sets it per call via the `Prompt`'s `ChatOptions`, which Spring AI merges into the client defaults (effort, max
  tokens). `LlmProvider` (only `OPENAI`) stays as stored metadata on `generated_plans`, `plan_reviews` and
  `llm_journal`, set in `GeneratedPlanServiceImpl`, `PlanReviewServiceImpl` and `LlmClientImpl`; Anthropic rows
  were deleted in migration `010`.
- `client/llm`: `PromptFactory` renders `src/main/resources/prompts/*.st` (Spring AI `PromptTemplate`,
  StringTemplate; pass plain values, render lists in Java: nested ST templates like
  `{items:{i | ...}; separator=...}` fail Spring AI's variable validation). `LlmClientImpl.call` sends the `Prompt`,
  parses with `responseEntity(type, EntityParamSpec::validateSchema)`, re-validates the final JSON against the same
  schema (Spring's advisor does not throw when retries run out), throws `LlmException`, and journals in `finally`.
- LLM response records (`dto/llm`, `*Response`) carry the rules as `@Schema`/`@ArraySchema` (Spring AI reads
  Swagger annotations, not Jakarta Validation). Services after the client trust the data: no silent coercion.
  `LocalTime` fields use `@Schema(implementation = String.class, pattern = TIME_REGEX)`: the default
  `format: time` means RFC 3339 with offset, and OpenAI strict mode then returns `12:30:00.000Z`.
- `llm_journal` is for auditing only. Never use it for business logic. Retried attempts are not journaled (parked).

## Data model (decided)

- `plan_places`: one row per place per plan, always newly created (no reuse across plans): name,
  `google_place_id`, importance, `source` (`LLM` = suggested by the LLM; `SEARCH` = substitute from Google Places,
  importance `null` (only the LLM rates importance; no made-up value), not in any variant until the scheduler
  picks it). Owned by
  `generated_plan_id` so places cascade with the plan.
- `plan_variants`: INITIAL and OPTIMIZED, both stored in full (unchanged OPTIMIZED rows are intended).
- `plan_items`: schedule only: `plan_place_id`, day, start/end time, and `travel_minutes` (migration `013`): the
  scheduler's estimate from the previous stop of the day, OPTIMIZED only (null for the first stop and for INITIAL; our
  own geodesic estimate, not Google data). Everything else is derived: duration `end - start`, order by `start_time`
  (ties by `id`), gap `next.start - prev.end`. The API returns items sorted (`PlanVariantResponseMapper`) with
  `durationMinutes`, `travelMinutes` and `freeMinutes` from `PlanItemResponseMapper` (both null for the first item of a
  day): OPTIMIZED sends the stored estimate and `gap - travel` as free time (e.g. the slot of a dropped stop); INITIAL
  sends the gap as travel (the LLM's planned travel, negative on overlap; wrong ones carry `NOT_ENOUGH_TRAVEL_TIME`)
  and no free time. The client only prints them. The LLM does not
  send duration or position.
- `plan_item_issues`: `(plan_item_id, type)`, filled by the optimizer's rules for INITIAL items only (the chain
  runs once; OPTIMIZED items carry no issues). No resolution column: issues and changes are not one to one (an
  item without an issue can be pushed later).
- `plan_items.change_type` (migration `014`, nullable, at most one per item): what the scheduler did. `RETIMED`
  (same place, other start) and `REPLACED` (a substitute took the slot) on OPTIMIZED items, set when the scheduler
  builds them; `DROPPED` on the INITIAL item that got no slot, saved by the scheduler itself via
  `PlanItemService.updateChangeType` (inside `optimize`'s transaction). Kept items stay null. A column, not a table
  like issues, because it is one to one. No pairing of a substitute with the item it replaced is stored. The API
  returns it as `change`; also gives per-plan change counts for the thesis.
- Not stored, by decision: place category (LLM guess; real types come from grounding), coordinates, address,
  opening hours, prices (Google Maps ToS allows storing only `place_id`). The LLM does not estimate costs either
  (a guess).
- Deliberate denormalization: `provider`/`model` as strings (immutable metadata, industry convention);
  `generated_plans.user_id` copied from the trip service (ownership never changes).
- `plan_reviews`: one LLM-as-judge review per variant (step 5), both filled from one call. Purpose: score each
  plan as the travellers would actually experience it (a plan whose visits cannot happen is not a good plan),
  on interests, variety, pacing, coherence, overall. After OPTIMIZED the worker goes `REVIEWING` and the fixed
  reviewer (`llm.review-model`, `gpt-6.2-sol`, not the generator: self-preference bias) gets, in one call,
  the trip and both plans, labelled "Optimized plan" (first) and "Initial plan" (not blind, by decision), one line
  per stop (date, times, name). INITIAL items carry their issue type as a mark (`[CLOSED_AT_VISIT_TIME]`,
  rendered in `PromptFactoryImpl` from `item.getIssues()`, filled in memory by `PlanItemIssueService.create`;
  the wording of each type is a legend in `review-system.st`, not in Java); the judge treats them as visits that cannot happen and does not look for
  other problems. Not sent, by decision: Google data (ToS; the issue marks carry our own conclusions),
  unused substitutes (substitutes are judged by name only, a limitation). It scores both plans 1–5 (no summary,
  by decision) on `preferenceFit`, `variety`, `pacing`, `coherence`, `overall` (`LlmPlanReviewResponse` with `optimized`
  and `initial` `LlmPlanScoresResponse`; the worker saves each with `PlanReviewService.create(variant, model, scores)`). The two
  fields share one type, so the schema uses `$ref`; they have no `@JsonPropertyDescription` because OpenAI
  rejects keywords next to `$ref`. Tried and dropped: separate calls per variant, pairwise
  A/B/TIE with a swapped call, blind A/B in one call without issue marks (scored the "richer" but infeasible
  INITIAL higher). Part of the pipeline: a failed review marks the plan `FAILED` (by decision; both variants
  stay saved). Table replaced in migration `009`.

## Where it's parked

- Done: journaling, prompt templates, schema validation, `plan_places`/`plan_item_issues` split
  (migration `005-split-plan-places.sql`).
- Done: step 2 (trip input: budget removed, meals per day added).
- Done: step 3 (grounding). `PlaceGroundingService.ground(location, initialPlan)` (Places API (New) Text Search
  via Google's `google-maps-places` `PlacesClient` bean in `GooglePlacesConfig`, field mask as a fixed header, gax
  default retries; `"name, city, country"`, bias circle 20 km around the trip city, top result taken as is) looks
  up the INITIAL variant's places, stores only `google_place_id` (`PlanPlaceService.updateGooglePlaceId`) and
  returns the matches in memory for the optimizer as `List<GroundedPlace>` (`dto/GroundedPlace(planPlace, place)`:
  our place + its Google `Place`; used instead of maps keyed by entities or bare ids). The worker runs it under `OPTIMIZING` after the
  INITIAL variant. Needs `GOOGLE_PLACES_API_KEY` in `.env`. The bias is not a
  filter, but the query names the city, so far-away matches are rare; by decision there is no distance rule
  (`TOO_FAR` was removed: it would also drop legit day trips). Name-mismatched matches are not checked.
- Step 4 redesigned after Google Research's "Optimizing LLM-based trip planning": checks only detect issues, a
  final scheduler builds OPTIMIZED from the usable INITIAL items plus search substitutes (per-day subset
  scheduling, then swaps across days; score = similarity to INITIAL + feasibility + importance).
- Step 4 written, not run yet. Worker order: INITIAL → grounding → substitutes →
  `PlanOptimizationService.optimize(initialPlan, groundedPlaces, substitutes, travelMode)` → `DONE`. `optimize`
  builds an `OptimizationContext` (`dto`: the `List<GroundedPlace>`, looked up per item with
  the protected `OptimizationHandler.findPlace(context, planPlace)` (by `plan_place_id`, `Optional<Place>`; the
  scheduler, not a handler, streams the list inline); trip
  travel mode,
  working `items` in `ITEM_ORDER`, issues; only what the checks use), runs the check chain (`service/OptimizationHandler`, Refactoring.Guru-style CoR: static
  `link`, each handler returns `handleNext`; subclasses in `service/impl/optimization`, linked in
  `PlanOptimizationServiceImpl`), then the scheduler (`service/PlanScheduler.schedule(initialItems, issues,
  groundedPlaces, substitutes, travelMode)`, Strategy, see 4d; it does not get the context, which belongs to the
  checks; it gets the full INITIAL list and the issues), and saves the
  issues on the INITIAL items and the scheduled items as OPTIMIZED (`PlanVariantService.create(planId, items)`,
  cascade), all in one transaction. Design for the thesis: CoR for
  the fact-checking rules, Strategy for the scheduling algorithm.
- 4a checks. Handlers never change items or `context.items()` (the INITIAL items in `ITEM_ORDER`, nothing is
  removed); they only add issues. One rule for every check: skip items that already have an issue, so each item
  gets at most one. The travel check also ignores items with a FATAL issue as the previous stop. Issues are a `List<ItemIssue>` (`dto/ItemIssue(item, type)`, not entities; no
  entity is a hash key), looked up with the protected `OptimizationHandler.findIssue(context, item)` (by item id). One issue per
  item by decision: it is the main reason the item cannot stay as is, the chain order is the priority. Each `PlanItemIssueType` has a `PlanItemIssueSeverity` (enum property, not stored): `FATAL` = the item
  cannot be used (only a substitute can replace it), `FIXABLE` = only its time is wrong. Checks, in chain order:
  1. `NOT_FOUND` (FATAL): no Google match.
  2. `PERMANENTLY_CLOSED` (FATAL): business status closed permanently or temporarily.
  3. `DUPLICATE` (FATAL): same Google place twice; the most important (then earliest) stays usable.
  4. `CLOSED_AT_VISIT_TIME` (FIXABLE): outside the weekday's `regularOpeningHours`. No hours → not checked.
     Holidays are not considered by decision (Google gives exceptions only for the next 7 days); a thesis
     limitation.
  5. `NOT_ENOUGH_TRAVEL_TIME` (FIXABLE): the gap since the previous usable item of the day is shorter than the
     travel time between them; skipped for items that already have an issue (a `CLOSED_AT_VISIT_TIME` item keeps
     that one, so this count is a lower bound: a thesis limitation). A place without a location counts as 0 travel
     minutes, so only a real overlap is flagged.
  "No hours = open" and "no location = 0 travel minutes" live in the utils (`OpeningHoursUtils`, `TravelTimeUtils`
  take a `Place`), not in the callers.
  The opening-hours check is shared with the scheduler: `util/OpeningHoursUtils.isOpen(place, date, start, end)`
  (plain `java.time`; one period must cover the whole visit).
- INITIAL: `PlanVariantService.create(planId, llmPlan)` gets unsaved items from
  `PlanItemService.buildItems(planId, llmPlan)` (each place via `PlanPlaceService.create(planId, name,
  importance)`), adds them with `variant.addItem` and saves them by cascade, in one transaction.
- 4b substitutes, category search only (decided; no nearby search, so they don't
  depend on the issues and are fetched before the chain). `PlaceGroundingService.findSubstitutes(planId, trip,
  knownPlaces)`: one Text Search per trip category, plus `MEAL_SEARCH_CATEGORY` (`restaurants`) when
  `mealsPerDay > 0` so meal stops have food substitutes (`"<category> in <city>, <country>"`,
  `SUBSTITUTES_PER_CATEGORY` = 5, same bias circle). `PlaceGroundingService` works only with Google data and
  knows nothing about issues. Candidates already grounded in the plan (`knownPlaces`) or found twice are skipped;
  the rest are saved as `plan_places` (`source = SEARCH`, `PlanPlaceService.create(planId, name, googlePlaceId)`,
  migration `008-add-plan-place-source.sql`) and returned as `List<GroundedPlace>` (saved entity + Google data).
  Runs for every plan, also without unusable items.
- 4c travel times are estimated, not fetched (decided: the Routes API was tried and removed as too heavy:
  matrix limits, substitutes, costs). `util/TravelTimeUtils.estimateMinutes(from, to, travelMode)`: geodesic
  distance (GeographicLib `Geodesic.WGS84`) × `TRAVEL_DETOUR_FACTOR` 1.3 ÷ speed per mode (constants in
  `TravelConstants`, checked against published figures: detour factor ~1.2–1.34 in European cities, walking 4.5 km/h
  (design standard 4.3–4.5), transit 20 km/h + 10 min wait (~8–12 km/h door to door, Swiss cities 8.3), car 20 km/h
  (TomTom city rush hour ~13–23) + `CAR_PARKING_MINUTES` 5). Transit and car take `min(walking, mode)`, so short hops
  are walked (e.g. 500 m by transit = 9 min walking, not 12); the UI labels travel neutrally ("to the next stop"),
  not with the trip's mode, so the chosen mode is not stored. Computed where needed from the context's travel mode (`NotEnoughTravelTimeHandler`, the
  scheduler). Places without a location get no travel time. A thesis limitation (straight-line estimate); real
  Routes times may be used later for evaluation only.
- 4d scheduler: `service/impl/PlanSchedulerImpl`, own code, no library (decided after trying and removing
  Timefold Solver twice, Choco Solver and a Guava `RangeSet` variant: too much code or too hard to read; also tried:
  pinning items without issues, which could not make room). Goal: OPTIMIZED is INITIAL with only its problems
  fixed (decided; not a re-plan, no packing of days). One pass over the INITIAL items in order, with a time
  cursor (end of the last placed stop) and the previous place, both reset to `DAY_START` and none when the date
  changes. Per item the candidates are the item itself (if it has no issue or a FIXABLE one) and then the unused
  substitutes: food only for food (Google `types` contain `FOOD_TYPE` = `food`), same `primaryType` first, then
  nearest to the item's place. A `NOT_FOUND` item has no Google place, so it gets all substitutes, nearest to the
  previous stop first. The first candidate that fits takes the slot; otherwise the item is dropped (the cursor
  does not move, so the next items keep their times). Fits = the start closest to the INITIAL start (offsets 0,
  -5, +5, -10, … in `SCHEDULE_STEP_MINUTES` = 5, earlier first on a tie, no shift limit: the window is the whole day)
  that is not before the arrival (cursor + estimated travel time; a wrap past midnight rejects the candidate), ends by
  `DAY_END` and is within the place's opening hours. Moving earlier uses slack the LLM left before the visit (e.g. a
  place closing before its INITIAL visit ends); without a limit, one long delay pushes the rest of the day later
  (`MAX_SHIFT_MINUTES` = 60 was removed by decision). A substitute takes the replaced item's duration. Items without issues keep their time
  unless an earlier change pushes them later. See "Limitations and future work".

## Limitations and future work

Known simplifications, kept for the thesis text; candidates for future work.

- Paper differences: no swaps of activities across days (the paper's stage 2); greedy first-fit per day instead
  of the paper's optimal scheduling of activity subsets; items never change day or order, earlier items and days
  take the nearest substitutes first.
- Visits may shift by any amount within the day, so one long delay can push all later stops of the day.
- Gaps the LLM left itself are not filled, and the slot of a dropped item stays empty (possible `LONG_GAP` rule
  filled with substitutes, never by shifting the next items).
- Items outside `DAY_START`–`DAY_END` (08:00–20:00) are moved or dropped even without an issue (the prompt allows
  them).
- Travel times are straight-line estimates (geodesic × 1.3 ÷ speed), not routed.
- Durations come only from the LLM; a substitute takes the replaced item's duration (Places API has no visit
  length).
- No food check for `NOT_FOUND` items (no Google types); food detection relies on Google's generic `food` type.
- Substitutes only from category search (trip interests, plus restaurants when meals are planned); the judge sees
  them by name only.
- Changes between the variants are tags only (`change_type`): the UI does not show which INITIAL item a substitute
  replaced, and a dropped stop is tagged on the INITIAL side, not shown in the OPTIMIZED timeline.
- An item ending before it starts (e.g. one crossing midnight) is not detected: JSON Schema cannot compare two
  fields, and a check was left out to keep the scope small. The scheduler can then place stops out of order.
- Opening-hours check ignores holidays; `NOT_ENOUGH_TRAVEL_TIME` counts are a lower bound (one issue per item);
  name-mismatched Google matches are not checked.
- HITL is minimal: the user can only regenerate, without telling the LLM what to change. Designed, not built: an
  optional `feedback` on the generate request (stored on `generated_plans`); the plan prompt then also gets the
  trip's latest `DONE` plan (its OPTIMIZED stops, one line each) and the feedback, with an instruction to change only
  what was asked; the rest of the pipeline stays as is. The LLM may still change more than asked, and nothing checks
  that the feedback was followed.

## Plans

The roadmap of the whole project (all four repos) lives here only. Each item is high-level; the details are
decided when it is implemented. The thesis compares the LLM draft (INITIAL) with the optimized plan (OPTIMIZED);
only the automatic pipeline is measured. Any failure in the pipeline, also after the INITIAL variant is saved
(grounding, checks, review), marks the plan `FAILED` (by decision); the saved variants stay.
`GeneratedPlanService.markFailed(planId, reason)` stores `failed_status` (the step the plan was at) and
`failure_reason`
(`PlanFailureReason`, migrations `011-add-plan-failure.sql` and `012-plan-failure-reason-type.sql`; the exception
itself only goes to the log). The reason is set where the failure happens: the abstract
`exception/PlanGenerationException` carries it, and its subclasses are thrown by the failing step: `LlmException`
from `LlmClientImpl` (`LLM_INVALID_RESPONSE` for an empty or schema-invalid response, `LLM_CALL_FAILED` when the call
threw: network, auth, quota, 5xx, unparseable output) and `PlacesException` from `PlaceGroundingServiceImpl` (wraps
gax `ApiException`, `PLACES_UNAVAILABLE`). The worker only reads `getReason()`; any other exception → `INTERNAL`;
plans found unfinished at startup → `INTERRUPTED`. The plan
response also returns `finishedAt` (`updated_at`, once final; nothing updates a final plan) and `generationSeconds`
(`created_at` → `updated_at`, once final) and each item's place `source`.

1. Done: provider/model per stage and the dedicated plan generation executor (see Architecture).
2. Done: Trip input: budget removed, meals per day added (trip-service, here, client).
3. Done: Grounding: resolve the LLM's places to real-world data (Google Places).
4. Done: Optimizer (approach of Google Research's "Optimizing LLM-based trip planning"):
   a. Checks: fact-check INITIAL against the grounded data, record issues with severity.
   b. Substitutes: retrieve alternative places from Google Places.
   c. Travel times: estimated from distance and travel mode (no Routes API).
   d. Scheduler: build OPTIMIZED from usable INITIAL items and substitutes, fixing only INITIAL's problems
      (own greedy scheduler).
5. Done: Review: LLM-as-judge scoring the variants; part of the pipeline (failure → `FAILED`), no regeneration
   loop; `budgetFit` dropped.
6. Done: Another LLM provider: Anthropic tried and dropped; OpenAI only (see Architecture).
7. Done: Finish the optimization step and its UI (the open gaps of step 4):
   a. Done: Review and update the scheduler.
   b. Done: Check for more optimization rules to apply (rules match the paper's constraints; the rest is in
      "Limitations and future work").
   c. Done: Update the UI (client: INITIAL vs OPTIMIZED, issues, scores): issue tags by severity, Google Maps
      links, review comparison table, provider, start/finish/duration, failed step and failure reason type. Marking
      what changed between the variants is moved to "Limitations and future work". GeoNames attribution is not in
      the client, by decision: GeoNames is credited in the thesis's references.
8. Done: Human feedback loop (HITL), minimal version: the user generates a plan, evaluates it (both variants,
   issues, review scores) and can generate a new one for the same trip ("Plan Revision N" tabs). Not part of the
   evals. Revising a plan with written feedback is moved to "Limitations and future work". Groundwork done here:
   a. Done: Rework exceptions: classify failures where they happen (`PlanGenerationException` hierarchy).
   b. Done: A dropped item's empty slot was shown as travel; the scheduler now stores its travel estimate and the
      client shows the rest of the gap as free time.
   c. Done: Scheduler tries earlier starts too (closest to INITIAL first) and has no shift limit
      (`MAX_SHIFT_MINUTES` removed).
   d. Done: Travel constants checked against published figures; car 20 km/h + 5 min parking.
   e. Done: Constants split by area (`LlmSchemaConstants`, `ScheduleConstants`, `TravelConstants`).
9. Auth service: authentication via the gateway. No user features (trip members, sharing) for now.
10. Notifications service with Kafka: emails on plan events.
11. Unit tests and evals in this repo (running the pipeline on test trips and exporting the results), with
    prompt versioning first: each prompt's version saved on `generated_plans` and `plan_reviews`, so eval runs
    stay comparable across prompt changes. The thesis itself (text, charts, analysis) is out of scope of this
    plan, which covers only the software.
12. Infrastructure.
13. Review and refactor the codebase (all four repos).
