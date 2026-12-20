-- Les hôpitaux sont maintenant gérés par hopital-service (base bd_hopital) :
-- on garde seulement leur identifiant dans la demande.
ALTER TABLE demande_sang DROP FOREIGN KEY demande_sang_ibfk_1;
DROP TABLE hopital;
