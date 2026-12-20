CREATE TABLE poche_sang (
  id int AUTO_INCREMENT PRIMARY KEY,
  groupe varchar(10) NOT NULL,
  date_collecte date NOT NULL,
  date_expiration date NOT NULL,
  statut varchar(20) NOT NULL,
  donneur_id int,
  demande_id int,
  reservee_par varchar(190)
) ENGINE=InnoDB;
