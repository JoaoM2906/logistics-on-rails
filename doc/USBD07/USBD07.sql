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
    tt.name AS track_type
FROM LINE_SEGMENT ls
         INNER JOIN OWNER o ON o.company_id = ls.owner_company_id
         INNER JOIN COMPANY c ON c.id = o.company_id
         INNER JOIN RAILLINE rl ON rl.ID = ls.RAIL_LINE_ID
         INNER JOIN TRACK_TYPE tt ON tt.ID = ls.TRACK_TYPE_ID
WHERE
    ls.owner_company_id = 1
ORDER BY
    rl.ID,
    ls.ID,
    ls.sequence_order;