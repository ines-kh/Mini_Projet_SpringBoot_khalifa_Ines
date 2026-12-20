-- Évolution du schéma : la ville du donneur est ajoutée avec une valeur par défaut explicite
ALTER TABLE donneur ADD COLUMN ville varchar(255) NOT NULL DEFAULT 'Sousse';
