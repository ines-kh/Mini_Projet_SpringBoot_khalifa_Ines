CREATE TABLE notification (
  id int AUTO_INCREMENT PRIMARY KEY,
  destinataire varchar(190) NOT NULL,
  demande_id int,
  sujet varchar(255) NOT NULL,
  message varchar(1000) NOT NULL,
  date_envoi datetime(6) NOT NULL,
  envoyee bit NOT NULL
) ENGINE=InnoDB;
