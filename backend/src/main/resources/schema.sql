CREATE UNIQUE INDEX IF NOT EXISTS uq_active_car_slot
ON inspection_bookings (car_id, inspection_date, time_slot)
WHERE status <> 'CANCELLED';
