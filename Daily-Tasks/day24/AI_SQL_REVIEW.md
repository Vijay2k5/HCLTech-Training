# AI-Generated SQL Validation Note

## Requirement
Return all registered drivers (`user_role = 'DRIVER'`) along with their count of `COMPLETED` bookings (including `0` for drivers with zero completed bookings).

## Initial Copilot-Generated SQL (Flawed)
```sql
SELECT u.user_id, u.full_name, COUNT(*) AS completed_bookings
FROM app_users u
LEFT JOIN bookings b ON u.user_id = b.user_id
WHERE u.user_role = 'DRIVER' AND b.booking_status = 'COMPLETED'
GROUP BY u.user_id;