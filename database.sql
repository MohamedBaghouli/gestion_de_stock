CREATE DATABASE IF NOT EXISTS gestion_stock;
USE gestion_stock;

CREATE TABLE IF NOT EXISTS produits (
    id INT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prix DOUBLE NOT NULL,
    quantite INT NOT NULL,
    categorie VARCHAR(30) NOT NULL,
    detail VARCHAR(100)
);
