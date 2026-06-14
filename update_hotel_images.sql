USE minsu;
UPDATE hotel SET images = '["http://localhost:8081/uploads/1.jpg"]' WHERE id = 1;
SELECT id, name, images FROM hotel;
