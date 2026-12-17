--liquibase formatted sql

--changeset diploma-plan-service:12-plan-failure-reason-type

ALTER TABLE generated_plans
    ALTER COLUMN failure_reason TYPE VARCHAR(30);
