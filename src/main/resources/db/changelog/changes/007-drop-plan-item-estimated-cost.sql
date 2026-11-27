--liquibase formatted sql

--changeset diploma-plan-service:7-drop-plan-item-estimated-cost

ALTER TABLE plan_items
    DROP COLUMN estimated_cost;
