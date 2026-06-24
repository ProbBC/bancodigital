INSERT INTO usuario (nome, email, senha, data_criacao) VALUES
    ('Maria Silva', 'maria@email.com',
     '$2a$10$t1N5oAv89kLjLfuLXEGUo.UQvz0nOhasf/Mjv.t0XCNYGFHLGkB4S',
     CURRENT_TIMESTAMP);

INSERT INTO conta (usuario_id, nome, saldo, data_criacao)
SELECT u.id, 'Conta Corrente', 1000.00, CURRENT_TIMESTAMP FROM usuario u WHERE u.email = 'maria@email.com';

INSERT INTO conta (usuario_id, nome, saldo, data_criacao)
SELECT u.id, 'Conta Poupança', 5000.00, CURRENT_TIMESTAMP FROM usuario u WHERE u.email = 'maria@email.com';

INSERT INTO conta (usuario_id, nome, saldo, data_criacao)
SELECT u.id, 'Conta Salário', 250.00, CURRENT_TIMESTAMP FROM usuario u WHERE u.email = 'maria@email.com';
