-- Campagnes de collecte : relation plusieurs à plusieurs avec les donneurs
CREATE TABLE campagne (
  id int AUTO_INCREMENT PRIMARY KEY,
  titre varchar(190) NOT NULL,
  lieu varchar(255) NOT NULL,
  date_campagne date NOT NULL
) ENGINE=InnoDB;

CREATE TABLE donneur_campagnes (
  donneur_id int NOT NULL,
  campagnes_id int NOT NULL,
  PRIMARY KEY (donneur_id, campagnes_id),
  FOREIGN KEY (donneur_id) REFERENCES donneur(id),
  FOREIGN KEY (campagnes_id) REFERENCES campagne(id)
) ENGINE=InnoDB;

INSERT INTO campagne (titre, lieu, date_campagne) VALUES
  ('Collecte à l''université', 'EPI Sousse', '2027-01-15');
