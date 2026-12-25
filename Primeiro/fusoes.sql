-- =============================================================
-- FUSOES (carta principal + curinga)
-- Pode rodar quantas vezes quiser: so cria o que ainda nao existe.
-- A fusao usa os mesmos atributos (ataque/vida/custo) da carta-base.
-- Se a imagem ainda nao existe na pasta, o jogo usa provisoriamente
-- a arte da tropa base; quando a imagem for colocada, passa a usar.
-- =============================================================

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Arqueiro Mítico Fogo', c.tipo, 'Fusao', '+2 de dano fixo ao atacar',
       'imagens/normal_mistura/Arqueiro_Mítico_Fogo.png',
       'imagens/hexagonal/Arqueiro_Mítico_Fogo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Arqueiro Mítico' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Arqueiro Mítico Fogo'
             OR f.imagemNormal LIKE '%/Arqueiro_Mítico\_Fogo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Arqueiro Mítico Gelo', c.tipo, 'Fusao', 'Impede o alvo de se mover por 1 rodada',
       'imagens/normal_mistura/Arqueiro_Mítico_Gelo.png',
       'imagens/hexagonal/Arqueiro_Mítico_Gelo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Arqueiro Mítico' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Arqueiro Mítico Gelo'
             OR f.imagemNormal LIKE '%/Arqueiro_Mítico\_Gelo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Arqueiro Mítico Eletricidade', c.tipo, 'Fusao', 'Impede o alvo de atacar por 1 rodada',
       'imagens/normal_mistura/Arqueiro_Mítico_Eletricidade.png',
       'imagens/hexagonal/Arqueiro_Mítico_Eletricidade_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Arqueiro Mítico' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Arqueiro Mítico Eletricidade'
             OR f.imagemNormal LIKE '%/Arqueiro_Mítico\_Eletricidade.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Carregar Livros Fogo', c.tipo, 'Fusao', '+2 de dano fixo ao atacar',
       'imagens/normal_mistura/Carregar_Livros_Fogo.png',
       'imagens/hexagonal/Carregar_Livros_Fogo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Carregar Livros' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Carregar Livros Fogo'
             OR f.imagemNormal LIKE '%/Carregar_Livros\_Fogo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Carregar Livros Gelo', c.tipo, 'Fusao', 'Impede o alvo de se mover por 1 rodada',
       'imagens/normal_mistura/Carregar_Livros_Gelo.png',
       'imagens/hexagonal/Carregar_Livros_Gelo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Carregar Livros' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Carregar Livros Gelo'
             OR f.imagemNormal LIKE '%/Carregar_Livros\_Gelo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Carregar Livros Eletricidade', c.tipo, 'Fusao', 'Impede o alvo de atacar por 1 rodada',
       'imagens/normal_mistura/Carregar_Livros_Eletricidade.png',
       'imagens/hexagonal/Carregar_Livros_Eletricidade_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Carregar Livros' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Carregar Livros Eletricidade'
             OR f.imagemNormal LIKE '%/Carregar_Livros\_Eletricidade.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Chocoleu Fogo', c.tipo, 'Fusao', '+2 de dano fixo ao atacar',
       'imagens/normal_mistura/Chocoleu_Fogo.png',
       'imagens/hexagonal/Chocoleu_Fogo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Chocoleu' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Chocoleu Fogo'
             OR f.imagemNormal LIKE '%/Chocoleu\_Fogo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Chocoleu Gelo', c.tipo, 'Fusao', 'Impede o alvo de se mover por 1 rodada',
       'imagens/normal_mistura/Chocoleu_Gelo.png',
       'imagens/hexagonal/Chocoleu_Gelo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Chocoleu' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Chocoleu Gelo'
             OR f.imagemNormal LIKE '%/Chocoleu\_Gelo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Chocoleu Eletricidade', c.tipo, 'Fusao', 'Impede o alvo de atacar por 1 rodada',
       'imagens/normal_mistura/Chocoleu_Eletricidade.png',
       'imagens/hexagonal/Chocoleu_Eletricidade_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Chocoleu' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Chocoleu Eletricidade'
             OR f.imagemNormal LIKE '%/Chocoleu\_Eletricidade.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Comandante Fogo', c.tipo, 'Fusao', '+2 de dano fixo ao atacar',
       'imagens/normal_mistura/Comandante_Fogo.png',
       'imagens/hexagonal/Comandante_Fogo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Comandante' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Comandante Fogo'
             OR f.imagemNormal LIKE '%/Comandante\_Fogo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Comandante Gelo', c.tipo, 'Fusao', 'Impede o alvo de se mover por 1 rodada',
       'imagens/normal_mistura/Comandante_Gelo.png',
       'imagens/hexagonal/Comandante_Gelo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Comandante' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Comandante Gelo'
             OR f.imagemNormal LIKE '%/Comandante\_Gelo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Comandante Eletricidade', c.tipo, 'Fusao', 'Impede o alvo de atacar por 1 rodada',
       'imagens/normal_mistura/Comandante_Eletricidade.png',
       'imagens/hexagonal/Comandante_Eletricidade_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Comandante' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Comandante Eletricidade'
             OR f.imagemNormal LIKE '%/Comandante\_Eletricidade.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Iron Nest Fogo', c.tipo, 'Fusao', '+2 de dano fixo ao atacar',
       'imagens/normal_mistura/Iron_Nest_Fogo.png',
       'imagens/hexagonal/Iron_Nest_Fogo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Iron Nest' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Iron Nest Fogo'
             OR f.imagemNormal LIKE '%/Iron_Nest\_Fogo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Iron Nest Gelo', c.tipo, 'Fusao', 'Impede o alvo de se mover por 1 rodada',
       'imagens/normal_mistura/Iron_Nest_Gelo.png',
       'imagens/hexagonal/Iron_Nest_Gelo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Iron Nest' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Iron Nest Gelo'
             OR f.imagemNormal LIKE '%/Iron_Nest\_Gelo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Iron Nest Eletricidade', c.tipo, 'Fusao', 'Impede o alvo de atacar por 1 rodada',
       'imagens/normal_mistura/Iron_Nest_Eletricidade.png',
       'imagens/hexagonal/Iron_Nest_Eletricidade_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Iron Nest' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Iron Nest Eletricidade'
             OR f.imagemNormal LIKE '%/Iron_Nest\_Eletricidade.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Lanceiro Fogo', c.tipo, 'Fusao', '+2 de dano fixo ao atacar',
       'imagens/normal_mistura/Lanceiro_Fogo.png',
       'imagens/hexagonal/Lanceiro_Fogo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Lanceiro' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Lanceiro Fogo'
             OR f.imagemNormal LIKE '%/Lanceiro\_Fogo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Lanceiro Gelo', c.tipo, 'Fusao', 'Impede o alvo de se mover por 1 rodada',
       'imagens/normal_mistura/Lanceiro_Gelo.png',
       'imagens/hexagonal/Lanceiro_Gelo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Lanceiro' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Lanceiro Gelo'
             OR f.imagemNormal LIKE '%/Lanceiro\_Gelo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Lanceiro Eletricidade', c.tipo, 'Fusao', 'Impede o alvo de atacar por 1 rodada',
       'imagens/normal_mistura/Lanceiro_Eletricidade.png',
       'imagens/hexagonal/Lanceiro_Eletricidade_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Lanceiro' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Lanceiro Eletricidade'
             OR f.imagemNormal LIKE '%/Lanceiro\_Eletricidade.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Mago Gelo', c.tipo, 'Fusao', 'Impede o alvo de se mover por 1 rodada',
       'imagens/normal_mistura/Mago_Gelo.png',
       'imagens/hexagonal/Mago_Gelo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Mago de Fogo' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Mago Gelo'
             OR f.imagemNormal LIKE '%/Mago\_Gelo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Mago Eletricidade', c.tipo, 'Fusao', 'Impede o alvo de atacar por 1 rodada',
       'imagens/normal_mistura/Mago_Eletricidade.png',
       'imagens/hexagonal/Mago_Eletricidade_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Mago de Fogo' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Mago Eletricidade'
             OR f.imagemNormal LIKE '%/Mago\_Eletricidade.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Neymar Fogo', c.tipo, 'Fusao', '+2 de dano fixo ao atacar',
       'imagens/normal_mistura/Neymar_Fogo.png',
       'imagens/hexagonal/Neymar_Fogo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Neymar' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Neymar Fogo'
             OR f.imagemNormal LIKE '%/Neymar\_Fogo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Neymar Gelo', c.tipo, 'Fusao', 'Impede o alvo de se mover por 1 rodada',
       'imagens/normal_mistura/Neymar_Gelo.png',
       'imagens/hexagonal/Neymar_Gelo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Neymar' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Neymar Gelo'
             OR f.imagemNormal LIKE '%/Neymar\_Gelo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Neymar Eletricidade', c.tipo, 'Fusao', 'Impede o alvo de atacar por 1 rodada',
       'imagens/normal_mistura/Neymar_Eletricidade.png',
       'imagens/hexagonal/Neymar_Eletricidade_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Neymar' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Neymar Eletricidade'
             OR f.imagemNormal LIKE '%/Neymar\_Eletricidade.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Tungahur Fogo', c.tipo, 'Fusao', '+2 de dano fixo ao atacar',
       'imagens/normal_mistura/Tungahur_Fogo.png',
       'imagens/hexagonal/Tungahur_Fogo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Tungahur' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Tungahur Fogo'
             OR f.imagemNormal LIKE '%/Tungahur\_Fogo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Tungahur Gelo', c.tipo, 'Fusao', 'Impede o alvo de se mover por 1 rodada',
       'imagens/normal_mistura/Tungahur_Gelo.png',
       'imagens/hexagonal/Tungahur_Gelo_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Tungahur' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Tungahur Gelo'
             OR f.imagemNormal LIKE '%/Tungahur\_Gelo.%')
  );

INSERT INTO Carta
(nome, tipo, tipoObtencao, descricao, imagemNormal, imagemHexagonal, AtributoCarta_idAtributoCarta)
SELECT 'Tungahur Eletricidade', c.tipo, 'Fusao', 'Impede o alvo de atacar por 1 rodada',
       'imagens/normal_mistura/Tungahur_Eletricidade.png',
       'imagens/hexagonal/Tungahur_Eletricidade_Hex.png',
       c.AtributoCarta_idAtributoCarta
FROM Carta c
WHERE c.nome = 'Tungahur' AND c.tipoObtencao <> 'Fusao'
  AND NOT EXISTS (
      SELECT 1 FROM Carta f
      WHERE f.tipoObtencao = 'Fusao'
        AND (REPLACE(f.nome, '_', ' ') = 'Tungahur Eletricidade'
             OR f.imagemNormal LIKE '%/Tungahur\_Eletricidade.%')
  );
