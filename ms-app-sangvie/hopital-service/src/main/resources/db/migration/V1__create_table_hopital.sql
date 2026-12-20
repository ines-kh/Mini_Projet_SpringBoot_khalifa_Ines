CREATE TABLE hopital (
  id int AUTO_INCREMENT PRIMARY KEY,
  nom varchar(255) NOT NULL,
  ville varchar(255) NOT NULL,
  telephone varchar(30),
  email varchar(190) NOT NULL UNIQUE
) ENGINE=InnoDB;
