-- 门户示例表：确认骨架可用后可删除
CREATE TABLE IF NOT EXISTS portal_item (
    id            VARCHAR(32) PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    status        VARCHAR(2)   NOT NULL DEFAULT '1',
    creator_id    VARCHAR(64),
    creator_name  VARCHAR(50),
    modifier_id   VARCHAR(64),
    modifier_name VARCHAR(50),
    create_time   TIMESTAMP,
    modify_time   TIMESTAMP,
    deleted_flag  VARCHAR(2)   NOT NULL DEFAULT '0'
);

COMMENT ON TABLE portal_item IS '门户示例表，可按需删除';
COMMENT ON COLUMN portal_item.status IS '1启用 0停用';
COMMENT ON COLUMN portal_item.deleted_flag IS '0正常 1删除';

CREATE INDEX IF NOT EXISTS idx_portal_item_create_time ON portal_item (create_time DESC);
CREATE INDEX IF NOT EXISTS idx_portal_item_name ON portal_item (name);
