-- RN23: lista ampla de profissões, com sinônimos usados na busca e no campo de escolha.
-- "featured" marca as que aparecem como atalho no feed.
ALTER TABLE categories
    ADD COLUMN keywords varchar(300) NOT NULL DEFAULT '',
    ADD COLUMN featured boolean      NOT NULL DEFAULT false;

UPDATE categories SET keywords = 'eletrica, instalacao eletrica, tomada, chuveiro, disjuntor, quadro de luz, iluminacao', featured = true WHERE id = 1;
UPDATE categories SET keywords = 'bombeiro hidraulico, hidraulica, vazamento, cano, esgoto, caixa de agua, registro', featured = true WHERE id = 2;
UPDATE categories SET keywords = 'pintura, parede, textura, grafiato, massa corrida, pintura residencial', featured = true WHERE id = 3;
UPDATE categories SET keywords = 'obra, construcao, reforma, alvenaria, reboco, contrapiso, muro', featured = true WHERE id = 4;
UPDATE categories SET keywords = 'moveis planejados, moveis sob medida, madeira, armario, cozinha planejada', featured = false WHERE id = 5;
UPDATE categories SET keywords = 'reparos, consertos, pequenos servicos, faz tudo, manutencao residencial', featured = true WHERE id = 6;
UPDATE categories SET keywords = 'faxina, faxineira, limpeza, limpeza residencial, limpeza pos obra, empregada', featured = true WHERE id = 7;
UPDATE categories SET keywords = 'jardim, jardinagem, poda, grama, gramado, corte de grama', featured = false WHERE id = 8;
UPDATE categories SET keywords = 'unha, unhas, pedicure, alongamento de unha, gel, nail designer, esmalteria', featured = true WHERE id = 9;
UPDATE categories SET keywords = 'cabelo, corte, escova, progressiva, coloracao, mechas, luzes, salao de beleza', featured = true WHERE id = 10;
UPDATE categories SET keywords = 'barba, corte masculino, barbearia, degrade', featured = true WHERE id = 11;
UPDATE categories SET keywords = 'maquiagem, make, maquiagem de noiva, festa, formatura', featured = false WHERE id = 12;
UPDATE categories SET keywords = 'fotografia, ensaio, casamento, book, eventos, fotos', featured = true WHERE id = 13;
UPDATE categories SET keywords = 'academia, treino, musculacao, condicionamento fisico, emagrecimento', featured = true WHERE id = 14;
UPDATE categories SET keywords = 'aula particular, reforco escolar, aulas, tutor, matematica, enem, vestibular', featured = false WHERE id = 15;
UPDATE categories SET keywords = 'carro, automovel, oficina, motor, revisao, freio, suspensao', featured = true WHERE id = 16;
UPDATE categories SET keywords = 'computador, notebook, formatacao, ti, rede, wifi, suporte tecnico', featured = false WHERE id = 17;
UPDATE categories SET keywords = '', featured = false WHERE id = 18;

INSERT INTO categories (id, name, slug, keywords) VALUES
    (19, 'Azulejista', 'azulejista', 'revestimento, porcelanato, ceramica, azulejo, assentamento de piso'),
    (20, 'Gesseiro', 'gesseiro', 'gesso, drywall, forro, sanca, divisoria'),
    (21, 'Serralheiro', 'serralheiro', 'serralheria, portao, grade, solda, ferro, estrutura metalica'),
    (22, 'Vidraceiro', 'vidraceiro', 'vidro, vidracaria, box de banheiro, espelho, janela'),
    (23, 'Telhadista', 'telhadista', 'telhado, telha, calha, goteira, rufo'),
    (24, 'Impermeabilizador', 'impermeabilizador', 'impermeabilizacao, infiltracao, mofo, umidade, laje'),
    (25, 'Chaveiro', 'chaveiro', 'chave, fechadura, copia de chave, abertura de porta, cofre'),
    (26, 'Montador de móveis', 'montador-de-moveis', 'montagem de moveis, desmontagem, guarda-roupa, moveis de loja'),
    (27, 'Instalador de ar-condicionado', 'instalador-de-ar-condicionado', 'ar condicionado, climatizacao, split, higienizacao de ar'),
    (28, 'Técnico em refrigeração', 'tecnico-em-refrigeracao', 'geladeira, freezer, refrigeracao, conserto de geladeira, camara fria'),
    (29, 'Técnico em eletrodomésticos', 'tecnico-em-eletrodomesticos', 'maquina de lavar, lavadora, fogao, micro-ondas, conserto de eletrodomesticos'),
    (30, 'Dedetizador', 'dedetizador', 'dedetizacao, pragas, cupim, baratas, ratos, desratizacao'),
    (31, 'Desentupidor', 'desentupidor', 'desentupimento, esgoto, pia entupida, vaso entupido, fossa'),
    (32, 'Piscineiro', 'piscineiro', 'piscina, limpeza de piscina, tratamento de agua'),
    (33, 'Instalador de câmeras', 'instalador-de-cameras', 'cftv, cameras de seguranca, alarme, monitoramento, interfone, portao eletronico'),
    (34, 'Antenista', 'antenista', 'antena, tv, parabolica, sinal digital'),
    (35, 'Tapeceiro', 'tapeceiro', 'tapecaria, estofado, reforma de sofa, cadeiras'),
    (36, 'Limpeza de estofados', 'limpeza-de-estofados', 'higienizacao, sofa, colchao, tapete, carpete, impermeabilizacao de sofa'),
    (37, 'Arquiteto', 'arquiteto', 'arquitetura, projeto, planta, reforma, regularizacao'),
    (38, 'Designer de interiores', 'designer-de-interiores', 'decoracao, interiores, ambientes, projeto de interiores'),
    (39, 'Engenheiro civil', 'engenheiro-civil', 'engenharia, laudo, projeto estrutural, art, vistoria'),
    (40, 'Mestre de obras', 'mestre-de-obras', 'obra, construcao, empreiteiro, empreitada, reforma'),
    (41, 'Paisagista', 'paisagista', 'paisagismo, projeto de jardim, jardim vertical'),
    (42, 'Instalador de pisos', 'instalador-de-pisos', 'piso laminado, piso vinilico, assoalho, rodape, porcelanato'),
    (43, 'Marmorista', 'marmorista', 'marmore, granito, bancada, pia, soleira'),
    (44, 'Soldador', 'soldador', 'solda, metal, aluminio, inox'),
    (45, 'Instalador de energia solar', 'instalador-de-energia-solar', 'energia solar, placas solares, fotovoltaico, painel solar'),
    (46, 'Passadeira', 'passadeira', 'passar roupa, roupas, lavar e passar'),
    (47, 'Cozinheiro', 'cozinheiro', 'cozinheira, cozinha, marmita, comida caseira, personal chef, refeicoes'),
    (48, 'Babá', 'baba', 'baba, cuidar de criancas, crianca, bebe'),
    (49, 'Cuidador de idosos', 'cuidador-de-idosos', 'cuidadora, idoso, acompanhante, home care'),
    (50, 'Caseiro', 'caseiro', 'chacara, sitio, zelador, manutencao de casa'),
    (51, 'Organizador profissional', 'organizador-profissional', 'personal organizer, organizacao, closet, mudanca'),
    (52, 'Esteticista', 'esteticista', 'estetica, limpeza de pele, drenagem linfatica, tratamento facial'),
    (53, 'Depiladora', 'depiladora', 'depilacao, cera, depilacao a laser'),
    (54, 'Designer de sobrancelhas', 'designer-de-sobrancelhas', 'sobrancelha, henna, micropigmentacao, design de sobrancelha'),
    (55, 'Lash designer', 'lash-designer', 'cilios, extensao de cilios, lash lifting'),
    (56, 'Massagista', 'massagista', 'massagem, massoterapia, relaxamento, quick massage, drenagem'),
    (57, 'Podólogo', 'podologo', 'podologia, unha encravada, pes, calos'),
    (58, 'Tatuador', 'tatuador', 'tatuagem, tattoo, piercing, tatuador'),
    (59, 'Trancista', 'trancista', 'trancas, box braids, nago, tranca'),
    (60, 'Nutricionista', 'nutricionista', 'dieta, alimentacao, reeducacao alimentar, emagrecimento'),
    (61, 'Fisioterapeuta', 'fisioterapeuta', 'fisioterapia, reabilitacao, dor nas costas, rpg'),
    (62, 'Psicólogo', 'psicologo', 'psicologia, terapia, atendimento psicologico, ansiedade'),
    (63, 'Professor de yoga', 'professor-de-yoga', 'yoga, meditacao, respiracao'),
    (64, 'Instrutor de pilates', 'instrutor-de-pilates', 'pilates, alongamento, postura'),
    (65, 'Buffet', 'buffet', 'festa, salgados, comida para eventos, coffee break'),
    (66, 'Confeiteiro', 'confeiteiro', 'bolo, doces, confeitaria, docinhos, bolo de aniversario, brigadeiro'),
    (67, 'Churrasqueiro', 'churrasqueiro', 'churrasco, assador, festa, evento'),
    (68, 'DJ', 'dj', 'musica, som, festa, eventos, iluminacao'),
    (69, 'Músico', 'musico', 'banda, cantor, musica ao vivo, casamento, violao'),
    (70, 'Decorador de festas', 'decorador-de-festas', 'decoracao de festa, baloes, aniversario, mesa de festa'),
    (71, 'Cerimonialista', 'cerimonialista', 'cerimonial, casamento, eventos, assessoria de eventos'),
    (72, 'Garçom', 'garcom', 'garcom, garconete, eventos, bartender'),
    (73, 'Animador de festas', 'animador-de-festas', 'recreacao, recreador, festa infantil, palhaco'),
    (74, 'Videomaker', 'videomaker', 'video, filmagem, edicao de video, drone'),
    (75, 'Funileiro', 'funileiro', 'funilaria, lataria, pintura automotiva, amassado, martelinho de ouro'),
    (76, 'Eletricista automotivo', 'eletricista-automotivo', 'eletrica automotiva, bateria, alarme automotivo, som automotivo'),
    (77, 'Lavador de carros', 'lavador-de-carros', 'lava jato, lavagem, estetica automotiva, polimento, higienizacao automotiva'),
    (78, 'Borracheiro', 'borracheiro', 'pneu, borracharia, estepe, alinhamento'),
    (79, 'Mecânico de motos', 'mecanico-de-motos', 'moto, motocicleta, oficina de moto'),
    (80, 'Guincho', 'guincho', 'reboque, socorro mecanico, guincho 24 horas'),
    (81, 'Motorista particular', 'motorista-particular', 'motorista, transporte, traslado, aeroporto, viagens'),
    (82, 'Frete e mudança', 'frete-e-mudanca', 'mudanca, frete, carreto, transporte de moveis'),
    (83, 'Motoboy', 'motoboy', 'entregas, moto, delivery, courier'),
    (84, 'Professor de inglês', 'professor-de-ingles', 'ingles, idiomas, aula de ingles, conversacao'),
    (85, 'Professor de música', 'professor-de-musica', 'aula de violao, piano, canto, musica, guitarra, bateria'),
    (86, 'Professor de idiomas', 'professor-de-idiomas', 'espanhol, frances, alemao, italiano, libras'),
    (87, 'Instrutor de direção', 'instrutor-de-direcao', 'autoescola, aula de direcao, habilitados, baliza'),
    (88, 'Desenvolvedor de sites', 'desenvolvedor-de-sites', 'site, desenvolvimento web, programador, loja virtual, sistemas, aplicativo'),
    (89, 'Designer gráfico', 'designer-grafico', 'design, logo, logotipo, identidade visual, arte, cartao de visita'),
    (90, 'Social media', 'social-media', 'redes sociais, instagram, marketing digital, conteudo, trafego pago'),
    (91, 'Técnico de celular', 'tecnico-de-celular', 'celular, smartphone, troca de tela, conserto de celular, bateria'),
    (92, 'Redator', 'redator', 'textos, revisao de texto, conteudo, copywriter'),
    (93, 'Tradutor', 'tradutor', 'traducao, versao, interprete, traducao juramentada'),
    (94, 'Contador', 'contador', 'contabilidade, imposto de renda, mei, abertura de empresa, declaracao'),
    (95, 'Advogado', 'advogado', 'direito, advocacia, juridico, processo, trabalhista'),
    (96, 'Corretor de imóveis', 'corretor-de-imoveis', 'imoveis, aluguel, compra e venda, imobiliaria'),
    (97, 'Corretor de seguros', 'corretor-de-seguros', 'seguro, seguro de vida, seguro auto, seguro residencial, previdencia'),
    (98, 'Despachante', 'despachante', 'documentos, detran, licenciamento, transferencia de veiculo'),
    (99, 'Pet sitter', 'pet-sitter', 'cuidador de pets, hospedagem de pets, cachorro, gato'),
    (100, 'Passeador de cães', 'passeador-de-caes', 'dog walker, passeio, cachorro'),
    (101, 'Banho e tosa', 'banho-e-tosa', 'tosa, pet shop, banho em cachorro, tosador'),
    (102, 'Adestrador', 'adestrador', 'adestramento, comportamento canino, cachorro'),
    (103, 'Veterinário', 'veterinario', 'veterinaria, vacina, consulta pet, castracao'),
    (104, 'Costureira', 'costureira', 'costura, ajustes, barra, conserto de roupa, alfaiate'),
    (105, 'Sapateiro', 'sapateiro', 'conserto de sapato, sapataria, bolsas'),
    (106, 'Enfermeiro', 'enfermeiro', 'enfermagem, curativo, aplicacao de injecao, cuidados'),
    (107, 'Consultor de imagem', 'consultor-de-imagem', 'personal stylist, estilo, moda, coloracao pessoal');
