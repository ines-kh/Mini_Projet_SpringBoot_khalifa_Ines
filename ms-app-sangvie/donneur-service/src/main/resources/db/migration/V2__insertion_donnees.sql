INSERT INTO centre_collecte (nom, ville) VALUES
  ('Centre de transfusion de Sousse', 'Sousse'),
  ('Hopital Sahloul', 'Sousse'),
  ('Centre national de transfusion', 'Tunis');

-- donneur@sangvie.local correspond au compte de démonstration Keycloak
INSERT INTO donneur (nom, prenom, email, telephone, groupe_sanguin) VALUES
  ('Ben Ali', 'Sami', 'donneur@sangvie.local', '20000001', 'O_NEG'),
  ('Trabelsi', 'Amal', 'amal@sangvie.local', '20000002', 'A_POS'),
  ('Gharbi', 'Youssef', 'youssef@sangvie.local', '20000003', 'O_POS');
