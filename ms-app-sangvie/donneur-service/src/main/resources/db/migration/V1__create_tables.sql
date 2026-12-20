CREATE TABLE centre_collecte (
  id int AUTO_INCREMENT PRIMARY KEY,
  nom varchar(190) NOT NULL UNIQUE,
  ville varchar(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE donneur (
  id int AUTO_INCREMENT PRIMARY KEY,
  nom varchar(255),
  prenom varchar(255),
  email varchar(190) NOT NULL UNIQUE,
  telephone varchar(30),
  groupe_sanguin varchar(10),
  date_dernier_don date
) ENGINE=InnoDB;

CREATE TABLE donneur_centres (
  donneur_id int NOT NULL,
  centres_id int NOT NULL,
  FOREIGN KEY (donneur_id) REFERENCES donneur(id),
  FOREIGN KEY (centres_id) REFERENCES centre_collecte(id)
) ENGINE=InnoDB;

CREATE TABLE don (
  id int AUTO_INCREMENT PRIMARY KEY,
  date_don date NOT NULL,
  donneur_id int NOT NULL,
  centre_id int,
  FOREIGN KEY (donneur_id) REFERENCES donneur(id),
  FOREIGN KEY (centre_id) REFERENCES centre_collecte(id)
) ENGINE=InnoDB;
