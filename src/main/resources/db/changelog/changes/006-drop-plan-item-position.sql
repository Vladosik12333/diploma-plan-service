--liquibase formatted sql

--changeset diploma-plan-service:6-drop-plan-item-position

ALTER TABLE plan_items
    DROP CONSTRAINT ux_plan_items_position,
    DROP COLUMN position;
