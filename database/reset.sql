-- reset.sql · Borra todas las tablas, de las que dependen de otras a las que no dependen de nadie.
-- Después hay que ejecutar schema.sql y data.sql. Con la aplicación basta con parar Tomcat y borrar oleum_bd.

DROP TABLE linea_pedido;
DROP TABLE pedido;
DROP TABLE usuario;
DROP TABLE producto;
DROP TABLE categoria;
