--liquibase formatted sql

--changeset diploma-plan-service:11-add-plan-failure

ALTER TABLE generated_plans
    ADD COLUMN failed_status VARCHAR(20),
    ADD COLUMN failure_reason VARCHAR(500);
