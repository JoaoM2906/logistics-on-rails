SELECT
    rl.id     AS railline_id,
    rl.name   AS railline_name,
    tt.name   AS track_type,
    COUNT(*)  AS segment_count
FROM railline               rl
         INNER JOIN line_segment           ls  ON ls.rail_line_id = rl.id
         INNER JOIN track_type             tt  ON tt.id = ls.track_type_id
WHERE rl.id = 5
GROUP BY rl.id, rl.name, tt.name