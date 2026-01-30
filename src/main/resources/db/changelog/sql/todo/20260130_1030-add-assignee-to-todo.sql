ALTER TABLE todos ADD COLUMN assignee_id BIGINT;

ALTER TABLE todos 
    ADD CONSTRAINT fk_todos_assignee 
    FOREIGN KEY (assignee_id) 
    REFERENCES users(id);

CREATE INDEX idx_todos_assignee ON todos(assignee_id);
