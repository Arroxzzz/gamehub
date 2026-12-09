-- Roda toda vez que o sistema inicia, antes do Hibernate.
-- O Hibernate criou a tabela com uma trava que só aceitava as 6 primeiras plataformas,
-- e o "ddl-auto=update" não atualiza essa trava. Ela sai daqui; quem garante as plataformas válidas
-- é o enum Plataforma. Em banco novo a tabela ainda não existe e o comando não faz nada.
ALTER TABLE IF EXISTS item_colecao DROP CONSTRAINT IF EXISTS item_colecao_plataforma_check;
