--liquibase formatted sql

--changeset diploma-plan-service:13-add-plan-item-travel-minutes

ALTER TABLE plan_items
    ADD COLUMN travel_minutes INTEGER;
