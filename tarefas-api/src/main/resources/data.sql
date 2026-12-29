INSERT IGNORE INTO categorias (id, nome, descricao) VALUES
(1, 'Work', 'Professional and academic tasks'),
(2, 'Personal', 'Everyday personal tasks');
INSERT IGNORE INTO prioridades (id, nome, nivel) VALUES
(1, 'High', 1),
(2, 'Medium', 2),
(3, 'Low', 3);
INSERT IGNORE INTO utilizadores (username, nome, email, password_hash, papel, estado) VALUES
('admin', 'Administrator', 'admin@isep.ipp.pt', '120000:K5ihTSzAe7J6/Gbn6q9Scw==:Og03QWL0VL9f3iB34vc63MI02/i/ZqtySIugKNhiT1s=', 'ADMIN', 'ATIVO'),
('eduardo', 'Eduardo', 'eduardo@isep.ipp.pt', '120000:c2lggEZQnKxw480P6nmT5g==:uJT9BjV+7FAKQNj+CyfET3rjlW0LEZ6CgvrBNZUUn7Q=', 'UTILIZADOR', 'ATIVO');
