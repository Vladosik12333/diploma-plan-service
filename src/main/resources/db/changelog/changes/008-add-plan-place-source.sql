--liquibase formatted sql

--changeset diploma-plan-service:8-add-plan-place-source

ALTER TABLE plan_places
    ADD COLUMN source VARCHAR(20) NOT NULL DEFAULT 'LLM';
