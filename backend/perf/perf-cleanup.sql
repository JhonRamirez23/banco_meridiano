BEGIN;

DELETE FROM libranza
WHERE id LIKE 'LP-%'
   OR pensionado_id IN (
       SELECT id
       FROM pensionado
       WHERE documento LIKE 'TEST%'
   );

DELETE FROM pensionado
WHERE documento LIKE 'TEST%';

COMMIT;
