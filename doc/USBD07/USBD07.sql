SELECT
    c.short_name AS owner_short_name,
    rl.name AS rail_line_name,
    rl.id AS rail_line_id,
    ls.id AS line_segment_id,
    ls.sequence_order,
    ls.length,
    ls.max_speed,
    ls.max_weight,
    ls.eletrified,
    tt.name AS track_type,
    rl.id AS rail_line_id
FROM LINE_SEGMENT ls
    INNER JOIN COMPANY c ON c.ID = ls.OWNER_ID
    INNER JOIN RAILLINE_LINESEGMENT rlls ON rlls.LINE_SEGMENT_ID = ls.ID
    INNER JOIN RAILLINE rl ON rl.ID = rlls.RAILLINE_ID
    INNER JOIN TRACK_TYPE tt ON tt.ID = ls.TRACK_TYPE_ID
WHERE
    ls.OWNER_ID = 1
ORDER BY
    rl.ID,
    ls.ID,
    ls.sequence_order;