--liquibase formatted sql

--changeset diploma-plan-service:14-add-plan-item-change-type

ALTER TABLE plan_items
    ADD COLUMN change_type VARCHAR(30);
