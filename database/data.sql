-- data.sql · Datos de prueba de Oleum: 4 categorías, 20 productos, 4 usuarios y 7 pedidos.
-- Se ejecuta después de schema.sql, sobre las tablas vacías.
-- Contraseñas (solo de prueba): clientes «Cliente123!», administrador «Admin123!». Aquí solo está su hash bcrypt.

INSERT INTO categoria (id, nombre, descripcion) VALUES
    (1, 'Cosecha temprana', 'Aceites de los primeros días de campaña, verdes e intensos.'),
    (2, 'Ecológico', 'Aceites con certificación de agricultura ecológica.'),
    (3, 'Uso diario', 'Formatos grandes con el mejor precio por litro.'),
    (4, 'Regalo y degustación', 'Estuches, botellines y formatos pequeños para regalar o descubrir variedades.');

INSERT INTO producto (id, categoria_id, nombre, productor, origen, variedad, formato_ml, precio, stock, imagen, activo, descripcion, texto_busqueda) VALUES
    (1, 1, 'Primer Día Picual', 'Almazara Cerro del Aguilón', 'DOP Sierra Mágina', 'Picual', 500, 18.95, 34, 'assets/img/productos/primer-dia-picual.svg', TRUE,
     'Picual recogido en los primeros días de campaña, cuando la aceituna aún está verde. Huele a hierba recién cortada y hoja de tomate, con un amargor y un picor marcados. Para tostadas, ensaladas y para terminar platos en crudo.',
     'primer dia picual almazara cerro del aguilon dop sierra magina picual'),
    (2, 1, 'Verde Temprano Cornicabra', 'Molino del Tajuelo', 'DOP Montes de Toledo', 'Cornicabra', 500, 16.45, 22, 'assets/img/productos/verde-temprano-cornicabra.svg', TRUE,
     'Cornicabra de cosecha temprana de los Montes de Toledo. Aroma a almendra verde y manzana, con un final picante y persistente. Va bien con gazpacho, legumbres y verduras a la plancha.',
     'verde temprano cornicabra molino del tajuelo dop montes de toledo cornicabra'),
    (3, 1, 'Envero Picudo', 'Cortijo La Hoya del Almendro', 'DOP Priego de Córdoba', 'Picudo', 750, 24.90, 15, 'assets/img/productos/envero-picudo.svg', TRUE,
     'Picudo recogido en envero, cuando la aceituna empieza a cambiar de color. Es frutado y suave, con notas de manzana y plátano verde y un amargor ligero. Adecuado para pescados, repostería y para quien empieza con los aceites tempranos.',
     'envero picudo cortijo la hoya del almendro dop priego de cordoba picudo'),
    (4, 1, 'Alba Royal', 'Cortijo Navalcerrado', 'DOP Sierra de Cazorla', 'Royal', 500, 27.80, 0, 'assets/img/productos/alba-royal.svg', TRUE,
     'Aceite de la variedad Royal, poco común y propia de la Sierra de Cazorla. Frutado verde con recuerdos a alcachofa y hierba, y un picor equilibrado. Recomendado en crudo, sobre quesos frescos, carpaccios o pan.',
     'alba royal cortijo navalcerrado dop sierra de cazorla royal'),
    (5, 1, 'Cosecha Nueva Hojiblanca', 'Hacienda Cerro Gordillo', 'DOP Estepa', 'Hojiblanca', 750, 21.35, 40, 'assets/img/productos/cosecha-nueva-hojiblanca.svg', TRUE,
     'Hojiblanca de primera cosecha de la comarca de Estepa. Aroma a hierba y alcachofa, con una entrada dulce y un final ligeramente amargo. Versátil: ensaladas, salmorejo y pescados al horno.',
     'cosecha nueva hojiblanca hacienda cerro gordillo dop estepa hojiblanca'),
    (6, 2, 'Eco Arbequina Coll de Ginesta', 'Masía Coll de Ginesta', 'DOP Les Garrigues', 'Arbequina', 500, 14.75, 28, 'assets/img/productos/eco-arbequina-coll-de-ginesta.svg', TRUE,
     'Arbequina de cultivo ecológico certificado de Les Garrigues. Suave y afrutado, con notas de manzana madura y almendra y casi sin amargor. Ideal para mayonesas, repostería y platos delicados.',
     'eco arbequina coll de ginesta masia coll de ginesta dop les garrigues arbequina'),
    (7, 2, 'Eco Empeltre Val Alta', 'Molino de la Val Alta', 'DOP Aceite del Bajo Aragón', 'Empeltre', 750, 19.60, 18, 'assets/img/productos/eco-empeltre-val-alta.svg', TRUE,
     'Empeltre ecológico del Bajo Aragón, de color dorado y sabor dulce. Recuerda a fruta madura y frutos secos, con un picor muy suave. Para verduras asadas, pescados blancos y bizcochos.',
     'eco empeltre val alta molino de la val alta dop aceite del bajo aragon empeltre'),
    (8, 2, 'Eco Manzanilla Cacereña', 'Lagar Peña Canchera', 'DOP Gata-Hurdes', 'Manzanilla Cacereña', 500, 17.25, 12, 'assets/img/productos/eco-manzanilla-cacerena.svg', TRUE,
     'Manzanilla Cacereña de olivares ecológicos de la Sierra de Gata. Frutado medio con aroma a hierba y manzana, y un amargor y un picor equilibrados. Buena opción para ensaladas, tostadas y guisos suaves.',
     'eco manzanilla cacerena lagar pena canchera dop gata-hurdes manzanilla cacerena'),
    (9, 2, 'Eco Picual Tres Fuentes', 'Cortijo Las Tres Fuentes', 'DOP Sierra Mágina', 'Picual', 1000, 23.40, 9, 'assets/img/productos/eco-picual-tres-fuentes.svg', TRUE,
     'Picual ecológico de Sierra Mágina en lata de un litro, que protege el aceite de la luz. Intenso y herbáceo, con el amargor propio de la variedad. Aguanta bien el calor, así que sirve también para guisar y freír.',
     'eco picual tres fuentes cortijo las tres fuentes dop sierra magina picual'),
    (10, 2, 'Eco Coupage Campo Alto', 'Almazara Campo Alto', 'DOP Baena', 'Coupage', 750, 15.90, 25, 'assets/img/productos/eco-coupage-campo-alto.svg', TRUE,
     'Coupage ecológico de Picual y Hojiblanca de la DOP Baena. La Picual aporta cuerpo y la Hojiblanca un punto dulce, con un resultado equilibrado. Un aceite para todo: en crudo, en guisos y en asados.',
     'eco coupage campo alto almazara campo alto dop baena coupage'),
    (11, 3, 'Diario Picual 1 L', 'Almazara Cerro del Aguilón', 'DOP Sierra Mágina', 'Picual', 1000, 11.95, 60, 'assets/img/productos/diario-picual-1-l.svg', TRUE,
     'Picual de Sierra Mágina en lata de un litro para el uso de cada día. Frutado intenso y estable al calor. Para cocinar, guisar y freír con un virgen extra.',
     'diario picual 1 l almazara cerro del aguilon dop sierra magina picual'),
    (12, 3, 'Garrafa Hojiblanca 3 L', 'Hacienda Cerro Gordillo', 'DOP Estepa', 'Hojiblanca', 3000, 32.70, 45, 'assets/img/productos/garrafa-hojiblanca-3-l.svg', TRUE,
     'Hojiblanca de Estepa en garrafa de tres litros. Sabor suave y ligeramente dulce, que no tapa el de los alimentos. Pensado para la cocina diaria de una familia.',
     'garrafa hojiblanca 3 l hacienda cerro gordillo dop estepa hojiblanca'),
    (13, 3, 'Garrafa Picual 5 L', 'Cortijo Las Tres Fuentes', 'DOP Sierra Mágina', 'Picual', 5000, 44.45, 30, 'assets/img/productos/garrafa-picual-5-l.svg', TRUE,
     'Picual de Sierra Mágina en garrafa de cinco litros. Aroma a hoja de olivo y sabor con cuerpo. Soporta bien las temperaturas altas, por lo que es una buena elección para freír.',
     'garrafa picual 5 l cortijo las tres fuentes dop sierra magina picual'),
    (14, 3, 'Garrafa Coupage 5 L', 'Almazara Campo Alto', 'DOP Baena', 'Coupage', 5000, 39.95, 0, 'assets/img/productos/garrafa-coupage-5-l.svg', TRUE,
     'Coupage de Picual y Hojiblanca de la DOP Baena en garrafa de cinco litros. Equilibrado, con un amargor y un picor moderados. Para guisos, frituras y aliños de todos los días.',
     'garrafa coupage 5 l almazara campo alto dop baena coupage'),
    (15, 3, 'Garrafa Arbequina 5 L', 'Masía Coll de Ginesta', 'DOP Les Garrigues', 'Arbequina', 5000, 57.90, 14, 'assets/img/productos/garrafa-arbequina-5-l.svg', TRUE,
     'Arbequina de Les Garrigues en garrafa de cinco litros. Suave y afrutado, con un sabor que gusta a casi todos. Para aliñar, hornear y preparar salsas.',
     'garrafa arbequina 5 l masia coll de ginesta dop les garrigues arbequina'),
    (16, 4, 'Botellín Degustación Royal', 'Cortijo Navalcerrado', 'DOP Sierra de Cazorla', 'Royal', 100, 5.95, 50, 'assets/img/productos/botellin-degustacion-royal.svg', TRUE,
     'Botellín de 100 ml para probar la variedad Royal de la Sierra de Cazorla. Frutado verde, con notas de alcachofa y un picor equilibrado. Un buen detalle para regalar o para catar junto a otros aceites.',
     'botellin degustacion royal cortijo navalcerrado dop sierra de cazorla royal'),
    (17, 4, 'Botellín Empeltre 250 ml', 'Molino de la Val Alta', 'DOP Aceite del Bajo Aragón', 'Empeltre', 250, 8.40, 36, 'assets/img/productos/botellin-empeltre-250-ml.svg', TRUE,
     'Empeltre del Bajo Aragón en botellín de 250 ml. Dulce y suave, con recuerdos a frutos secos. Pensado como regalo o para descubrir una variedad poco conocida.',
     'botellin empeltre 250 ml molino de la val alta dop aceite del bajo aragon empeltre'),
    (18, 4, 'Estuche Picudo 250 ml', 'Cortijo La Hoya del Almendro', 'DOP Priego de Córdoba', 'Picudo', 250, 12.85, 24, 'assets/img/productos/estuche-picudo-250-ml.svg', TRUE,
     'Estuche con una botella de 250 ml de Picudo de Priego de Córdoba. Afrutado, con notas de manzana y hierba y un amargor ligero. Una presentación cuidada para regalar.',
     'estuche picudo 250 ml cortijo la hoya del almendro dop priego de cordoba picudo'),
    (19, 4, 'Botella Regalo Manzanilla Cacereña', 'Lagar Peña Canchera', 'DOP Gata-Hurdes', 'Manzanilla Cacereña', 500, 13.60, 16, 'assets/img/productos/botella-regalo-manzanilla-cacerena.svg', TRUE,
     'Manzanilla Cacereña de la Sierra de Gata en botella de 500 ml con presentación de regalo. Frutado medio, con aroma a hierba y un picor equilibrado. Acompaña bien a quesos, embutidos y pan.',
     'botella regalo manzanilla cacerena lagar pena canchera dop gata-hurdes manzanilla cacerena'),
    (20, 4, 'Botellín Cornicabra 100 ml', 'Molino del Tajuelo', 'DOP Montes de Toledo', 'Cornicabra', 100, 6.75, 10, 'assets/img/productos/botellin-cornicabra-100-ml.svg', FALSE,
     'Botellín de 100 ml de Cornicabra de los Montes de Toledo. Aroma a almendra verde y un final picante. Pensado para catas y para regalar.',
     'botellin cornicabra 100 ml molino del tajuelo dop montes de toledo cornicabra');

INSERT INTO usuario (id, nombre, email, hash_password, rol, activo, direccion, telefono) VALUES
    (1, 'Elena Martínez', 'elena@oleum.es', '$2a$12$6gXUZqjnKhCtSfDJ9hy00.LRF171QBj53q484TgNRyUutp/1MOyau', 'cliente', TRUE, 'Calle Mayor 14, 3º B, 28013 Madrid', '612345678'),
    (2, 'Javier Gómez', 'javier@oleum.es', '$2a$12$mDesdmg2HQUXpZ.oSWIKKOTM5j8EdZEGD9hyQWRviqMQJp9gInkEq', 'cliente', TRUE, 'Avenida de la Constitución 22, 41004 Sevilla', '698765432'),
    (3, 'Carlos Ruiz', 'admin@oleum.es', '$2a$12$2bGAyZsZRT/EFsbNAgyrDuztiSqvuHCeicbeopuzYkPGfLyMlWxSe', 'admin', TRUE, 'Polígono Industrial Olivar, Nave 4, 23009 Jaén', '600112233'),
    (4, 'Usuario Desactivado', 'inactivo@oleum.es', '$2a$12$On0yUP.yB9wLYgxsBqRNk.GeY2Uo3rf1woKQdoDH4bQKiCh7Sef.m', 'cliente', FALSE, 'Calle Sin Salida 1, 28000 Madrid', '655443322');

-- El 1002 se compró cuando el producto 1 costaba 17,95 € (hoy 18,95 €) y el 1006 incluye un producto ya dado de baja.
-- El 1006 y el 1007 son de otro cliente: sirven para probar que nadie ve pedidos ajenos (7.1).
INSERT INTO pedido (id, usuario_id, fecha, estado, direccion_envio, metodo_pago, gastos_envio, total) VALUES
    (1001, 1, '2026-10-01 12:00:00', 'cancelado', 'Elena Martínez, Calle Mayor 14, 3º B, 28013 Madrid', 'Transferencia bancaria (simulada)', 4.95, 29.85),
    (1002, 1, '2026-10-15 10:14:00', 'entregado', 'Elena Martínez, Calle Mayor 14, 3º B, 28013 Madrid', 'Tarjeta bancaria (simulada)', 4.95, 46.80),
    (1003, 1, '2026-11-02 16:45:00', 'enviado', 'Elena Martínez, Calle Mayor 14, 3º B, 28013 Madrid', 'Bizum (simulado)', 0.00, 52.85),
    (1004, 1, '2026-11-05 09:20:00', 'en_preparacion', 'Elena Martínez, Calle Mayor 14, 3º B, 28013 Madrid', 'Tarjeta bancaria (simulada)', 4.95, 44.15),
    (1005, 1, '2026-11-07 18:05:00', 'recibido', 'Elena Martínez, Calle Mayor 14, 3º B, 28013 Madrid', 'Tarjeta bancaria (simulada)', 4.95, 17.80),
    (1006, 2, '2026-10-20 19:30:00', 'entregado', 'Javier Gómez, Avenida de la Constitución 22, 41004 Sevilla', 'Tarjeta bancaria (simulada)', 4.95, 30.40),
    (1007, 2, '2026-11-06 11:00:00', 'en_preparacion', 'Javier Gómez, Avenida de la Constitución 22, 41004 Sevilla', 'Bizum (simulado)', 4.95, 51.75);

INSERT INTO linea_pedido (pedido_id, producto_id, cantidad, precio_unitario) VALUES
    (1001, 3, 1, 24.90),
    (1002, 1, 2, 17.95),
    (1002, 16, 1, 5.95),
    (1003, 13, 1, 44.45),
    (1003, 17, 1, 8.40),
    (1004, 7, 2, 19.60),
    (1005, 18, 1, 12.85),
    (1006, 20, 2, 6.75),
    (1006, 11, 1, 11.95),
    (1007, 9, 2, 23.40);

-- Los datos llevan su id escrito, así que se avisa a cada tabla de por dónde debe seguir contando.
ALTER TABLE categoria ALTER COLUMN id RESTART WITH 5;
ALTER TABLE producto ALTER COLUMN id RESTART WITH 21;
ALTER TABLE usuario ALTER COLUMN id RESTART WITH 5;
ALTER TABLE pedido ALTER COLUMN id RESTART WITH 1008;
