CREATE SEQUENCE post_id_seq;

SELECT setval(
    'post_id_seq',
    GREATEST(
        COALESCE((SELECT max(post_id) FROM post_events), 0) + 1,
        1
    ),
    false
);

DROP TABLE posts;
