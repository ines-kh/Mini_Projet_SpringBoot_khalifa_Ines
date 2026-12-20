CREATE TABLE centre_collecte (
  id int AUTO_INCREMENT PRIMARY KEY,
  nom varchar(190) NOT NULL UNIQUE,
  ville varchar(255) NOT NULL
) ENGINE=InnoDB;
