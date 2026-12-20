CREATE TABLE hopital (
  id int AUTO_INCREMENT PRIMARY KEY,
  nom varchar(255) NOT NULL,
  ville varchar(255) NOT NULL,
  telephone varchar(30),
  email varchar(190) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE demande_sang (
  id int AUTO_INCREMENT PRIMARY KEY,
  hopital_id int NOT NULL,
  groupe varchar(10) NOT NULL,
  quantite int NOT NULL,
  urgente bit NOT NULL,
  statut varchar(20) NOT NULL,
  date_demande datetime(6) NOT NULL,
  FOREIGN KEY (hopital_id) REFERENCES hopital(id)
) ENGINE=InnoDB;
