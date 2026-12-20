-- Les centres sont maintenant gérés par centre-service (base bd_centre) :
-- on garde seulement leurs identifiants.
ALTER TABLE don DROP FOREIGN KEY don_ibfk_2;
ALTER TABLE donneur_centres DROP FOREIGN KEY donneur_centres_ibfk_2;
DROP TABLE centre_collecte;
