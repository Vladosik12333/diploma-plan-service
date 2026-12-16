--liquibase formatted sql

--changeset diploma-plan-service:10-delete-anthropic-data

DELETE FROM generated_plans
WHERE provider = 'ANTHROPIC';

DELETE FROM plan_reviews
WHERE provider = 'ANTHROPIC';

DELETE FROM llm_journal
WHERE provider = 'ANTHROPIC';
