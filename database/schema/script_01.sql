-- Comentario de archivo: Script SQL para crear o preparar la estructura de base de datos de Stock-E.
-- Creación de la base de datos desde cero
DROP DATABASE IF EXISTS stocke_db;
CREATE DATABASE stocke_db;
USE stocke_db;

-- ==========================================
-- 1. Catálogos Base y Configuración Global
-- ==========================================
CREATE TABLE configuracion (
    clave VARCHAR(50) PRIMARY KEY,
    valor DOUBLE NOT NULL
);

CREATE TABLE rol (
    idRol INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE plantel (
    idPlantel INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(150) NOT NULL,
    cct VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE tipoespacio (
    idTipoEspacio INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) UNIQUE NOT NULL
);

CREATE TABLE materia (
    idMateria INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(150) UNIQUE NOT NULL
);

CREATE TABLE estadorecurso (
    idEstado INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(50) UNIQUE NOT NULL,
    descripcion VARCHAR(255)
);

CREATE TABLE tiporecurso (
    idTipoRecurso INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(50) UNIQUE NOT NULL
);

-- ==========================================
-- 2. Entidades Maestras
-- ==========================================
CREATE TABLE recursomaestro (
    idRecursoMaestro INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    idTipoRecurso INT NOT NULL,
    esIndividual BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (idTipoRecurso) REFERENCES tiporecurso(idTipoRecurso)
);

-- ==========================================
-- 3. Entidades Operativas y Físicas
-- ==========================================
CREATE TABLE usuario (
    idUsuario INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(150) NOT NULL,
    correo VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    idPlantel INT,
    idRol INT,
    FOREIGN KEY (idPlantel) REFERENCES plantel(idPlantel),
    FOREIGN KEY (idRol) REFERENCES rol(idRol)
);

CREATE TABLE espacio (
    idEspacio INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    cupoAlumnos INT NOT NULL,
    idTipoEspacio INT,
    idPlantel INT,
    FOREIGN KEY (idTipoEspacio) REFERENCES tipoespacio(idTipoEspacio),
    FOREIGN KEY (idPlantel) REFERENCES plantel(idPlantel)
);

-- Tabla Puente
CREATE TABLE espacio_recurso_permitido (
    idEspacio INT NOT NULL,
    idRecursoMaestro INT NOT NULL,
    PRIMARY KEY (idEspacio, idRecursoMaestro),
    FOREIGN KEY (idEspacio) REFERENCES espacio(idEspacio) ON DELETE CASCADE,
    FOREIGN KEY (idRecursoMaestro) REFERENCES recursomaestro(idRecursoMaestro) ON DELETE CASCADE
);

CREATE TABLE recursoinstancia (
    idInstancia INT PRIMARY KEY AUTO_INCREMENT,
    numSerie VARCHAR(100) UNIQUE NOT NULL,
    idEstado INT,
    idRecursoMaestro INT,
    idEspacio INT,
    FOREIGN KEY (idEstado) REFERENCES estadorecurso(idEstado),
    FOREIGN KEY (idRecursoMaestro) REFERENCES recursomaestro(idRecursoMaestro),
    FOREIGN KEY (idEspacio) REFERENCES espacio(idEspacio)
);

-- Tabla operativa para recursos grupales/masivos
CREATE TABLE recursolote (
    idLote INT PRIMARY KEY AUTO_INCREMENT,
    cantidadActivo INT NOT NULL,
    cantidadInactivo INT NOT NULL,
    cantidadBaja INT NOT NULL,
    idRecursoMaestro INT NOT NULL,
    idEspacio INT NOT NULL,
    FOREIGN KEY (idRecursoMaestro) REFERENCES recursomaestro(idRecursoMaestro),
    FOREIGN KEY (idEspacio) REFERENCES espacio(idEspacio)
);

-- ==========================================
-- 4. Tablas de Relación y Auditoría
-- ==========================================
CREATE TABLE espaciomateria (
    idRelacion INT PRIMARY KEY AUTO_INCREMENT,
    idEspacio INT,
    idMateria INT,
    FOREIGN KEY (idEspacio) REFERENCES espacio(idEspacio),
    FOREIGN KEY (idMateria) REFERENCES materia(idMateria)
);

CREATE TABLE bitacora (
    idMovimiento INT PRIMARY KEY AUTO_INCREMENT,
    descripcionAccion VARCHAR(255) NOT NULL,
    fechaHora DATETIME NOT NULL,
    idUsuario INT,
    idEspacio INT,
    idInstancia INT NULL,
    idLote INT NULL,
    FOREIGN KEY (idUsuario) REFERENCES usuario(idUsuario),
    FOREIGN KEY (idEspacio) REFERENCES espacio(idEspacio),
    FOREIGN KEY (idInstancia) REFERENCES recursoinstancia(idInstancia),
    FOREIGN KEY (idLote) REFERENCES recursolote(idLote)
);

-- ==========================================
-- 5. Inserciones Base Iniciales
-- ==========================================
INSERT INTO configuracion (clave, valor) VALUES ('INDICE_CRITICO', 0.6);

-- Inserción de los dos roles del sistema
INSERT INTO rol (nombre) VALUES ('Administrador del Sistema'); -- idRol = 1
INSERT INTO rol (nombre) VALUES ('Administrador de la Escuela'); -- idRol = 2

INSERT INTO plantel (nombre, cct) VALUES ('CECyT 9 Juan de Dios Bátiz', '09DPT00009');

-- El usuario inicial se asocia correctamente al rol de Administrador del Sistema (1)
INSERT INTO usuario (nombre, correo, password, idPlantel, idRol) 
VALUES ('Administrador Maestro', 'adminstocke@gmail.com', 'Master2026', 1, 1);

INSERT INTO estadorecurso (idEstado, nombre, descripcion) VALUES 
(1, 'Activo', 'El recurso funciona correctamente y está en uso.'),
(2, 'Inactivo', 'El recurso requiere reparación, mantenimiento o no está habilitado.'),
(3, 'Baja', 'El recurso está inhabilitado permanentemente del inventario operativo.');