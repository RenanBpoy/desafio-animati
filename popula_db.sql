TRUNCATE TABLE agendamentos, tipos_exame, salas, pacientes RESTART IDENTITY CASCADE;

INSERT INTO pacientes (nome, cpf, data_nascimento, telefone, email) VALUES
('Ana Paula Rocha', '52998224725', '1988-03-14', '(11) 90000-0001', 'ana.rocha@exemplo.com'),
('Bruno Henrique Lima', '16899535009', '1975-11-02', '(11) 90000-0002', NULL),
('Carla Mendes Souza', '34281346058', '2001-07-23', NULL, 'carla.souza@exemplo.com'),
('Diego Fernandes Alves', '71359820450', '1964-01-30', '(11) 90000-0004', NULL);

INSERT INTO salas (nome, ativa) VALUES
('Sala RX 1', TRUE),
('Sala US 1', TRUE),
('Sala TC 1', TRUE),
('Sala RX 2', FALSE);

INSERT INTO tipos_exame (nome, duracao_minutos) VALUES
('Raio-X de tórax', 15),
('Ultrassom de abdome total', 30),
('Tomografia de crânio', 20);

INSERT INTO agendamentos (paciente_id, sala_id, tipo_exame_id, inicio, fim, status, motivo_cancelamento) VALUES
(1, 1, 1, '2027-12-10 08:00:00', '2027-12-10 08:15:00', 'AGENDADO', NULL),
(2, 1, 1, '2027-12-10 08:15:00', '2027-12-10 08:30:00', 'CONFIRMADO', NULL),
(3, 2, 2, '2027-12-10 09:00:00', '2027-12-10 09:30:00', 'AGENDADO', NULL),
(4, 1, 1, '2027-12-10 08:30:00', '2027-12-10 08:45:00', 'CANCELADO', 'Paciente pediu para remarcar');