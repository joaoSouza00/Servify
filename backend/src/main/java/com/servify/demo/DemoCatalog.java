package com.servify.demo;

import java.math.BigDecimal;
import java.util.List;

/** Conteúdo fictício usado na demonstração. Os números de WhatsApp não existem (faixa 90000). */
final class DemoCatalog {

    static final String PASSWORD = "servify123";
    static final String CLIENT_EMAIL = "cliente@servify.demo";
    static final String PROVIDER_EMAIL = "prestador@servify.demo";

    private static final String NOTICE = " Perfil fictício de demonstração.";

    private DemoCatalog() {
    }

    record Provider(String email, String name, String professionalName, String categorySlug, String city,
            String neighborhood, String whatsapp, String bio, String avatar, List<Post> posts) {

        String bioWithNotice() {
            return bio + NOTICE;
        }
    }

    record Post(String description, String photo, BigDecimal priceMin, BigDecimal priceMax, int daysAgo) {
    }

    record Client(String email, String name) {
    }

    /** Conversa entre um cliente e um prestador (índices em CLIENTS e PROVIDERS), há minutesAgo minutos. */
    record Chat(int client, int provider, int minutesAgo, List<Line> lines) {
    }

    record Line(boolean fromClient, String text) {
    }

    /** Nota e comentário de um cliente (pelo índice em CLIENTS) para um prestador (pelo índice em PROVIDERS). */
    record Review(int client, int provider, int rating, String comment, int daysAgo) {
    }

    private static Post post(String description, String photo, Integer min, Integer max, int daysAgo) {
        return new Post(description, photo,
                min == null ? null : BigDecimal.valueOf(min),
                max == null ? null : BigDecimal.valueOf(max),
                daysAgo);
    }

    static final List<Provider> PROVIDERS = List.of(
            new Provider(PROVIDER_EMAIL, "Juliana Moraes", "Juliana Pinturas", "pintor",
                    "Porto Alegre", "Menino Deus", "51900000101",
                    "Pintura residencial e comercial há 12 anos. Massa corrida, textura, grafiato e acabamento fino. "
                            + "Orçamento sem compromisso.",
                    "avatar-01.jpg",
                    List.of(post("Sala pintada em verde-petróleo com massa corrida e acabamento acetinado. "
                                    + "Serviço feito em dois dias, com proteção de piso e móveis.",
                                    "pintor-sala.jpg", 900, 1400, 3),
                            post("Fachada repintada em bege com esquadrias brancas. Lavagem, correção de "
                                    + "trincas e duas demãos de tinta acrílica.",
                                    "pintor-fachada.jpg", 3500, 6000, 18))),
            new Provider("demo-eletricista@servify.demo", "Ricardo Fernandes", "Fernandes Elétrica", "eletricista",
                    "Porto Alegre", "Petrópolis", "51900000102",
                    "Eletricista com NR-10. Troca de quadro, instalação de chuveiro, tomadas, iluminação e "
                            + "revisão completa da parte elétrica.",
                    "avatar-02.jpg",
                    List.of(post("Quadro de disjuntores novo, com DR e circuitos identificados. "
                                    + "Antes era tudo misturado num quadro antigo de fusíveis.",
                                    "eletricista-quadro.jpg", 1200, 2500, 5),
                            post("Iluminação da cozinha refeita: spots embutidos e fita de LED embaixo dos "
                                    + "armários, com interruptores separados.",
                                    "eletricista-cozinha.jpg", 800, 1500, 26))),
            new Provider("demo-diarista@servify.demo", "Ana Paula Ribeiro", "Ana Paula Limpezas", "diarista",
                    "Porto Alegre", "Cidade Baixa", "51900000103",
                    "Faxina completa, limpeza pós-obra e organização. Levo os produtos. Atendo de segunda a sábado.",
                    "avatar-03.jpg",
                    List.of(post("Faxina completa em apartamento de dois dormitórios: cozinha desengordurada, "
                                    + "armários por dentro e janelas.",
                                    "diarista-cozinha.jpg", 180, 250, 2),
                            post("Limpeza pós-obra em banheiro reformado: rejunte, box sem manchas e "
                                    + "remoção de resto de cimento.",
                                    "diarista-banheiro.jpg", 300, 450, 12))),
            new Provider("demo-encanador@servify.demo", "Marcos Rocha", "Rocha Hidráulica", "encanador",
                    "Canoas", "Centro", "51900000104",
                    "Vazamentos, desentupimento, troca de canos e instalação de louças. Atendimento no mesmo dia "
                            + "em Canoas e Porto Alegre.",
                    "avatar-04.jpg",
                    List.of(post("Troca de toda a tubulação embaixo da pia, com sifão e registros novos. "
                                    + "Acabou o vazamento que molhava o armário.",
                                    "encanador-pia.jpg", 250, 400, 7),
                            post("Instalação de chuveiro novo com misturador e troca da fiação do ponto.",
                                    "encanador-chuveiro.jpg", 150, 250, 30))),
            new Provider("demo-manicure@servify.demo", "Bianca Souza", "Studio Bela Unhas", "manicure",
                    "Porto Alegre", "Moinhos de Vento", "51900000105",
                    "Manicure e pedicure, alongamento em gel e nail art. Atendimento com hora marcada e material "
                            + "esterilizado.",
                    "avatar-05.jpg",
                    List.of(post("Esmaltação nude com detalhes em dourado. Dura até duas semanas.",
                                    "manicure-nude.jpg", 60, 80, 1),
                            post("Alongamento em gel formato amendoado, esmaltação vinho.",
                                    "manicure-gel.jpg", 160, 200, 9))),
            new Provider("demo-barbeiro@servify.demo", "Leonardo Alves", "Barbearia do Léo", "barbeiro",
                    "Porto Alegre", "Bom Fim", "51900000106",
                    "Corte masculino, degradê, barba na toalha quente e sobrancelha. Cerveja gelada enquanto espera.",
                    "avatar-06.jpg",
                    List.of(post("Degradê navalhado com acabamento na tesoura em cima.",
                                    "barbeiro-degrade.jpg", 50, 60, 4),
                            post("Barba com toalha quente, navalha e linha bem marcada.",
                                    "barbeiro-barba.jpg", 40, 45, 15))),
            new Provider("demo-marceneiro@servify.demo", "Paulo Bento", "Marcenaria Bento", "marceneiro",
                    "Novo Hamburgo", "Centro", "51900000107",
                    "Móveis planejados sob medida: cozinhas, dormitórios e home office. Projeto 3D antes da produção.",
                    "avatar-07.jpg",
                    List.of(post("Cozinha planejada em MDF carvalho com aéreos brancos e torre quente.",
                                    "marceneiro-cozinha.jpg", 18000, 26000, 10),
                            post("Guarda-roupa de portas de correr com escrivaninha embutida, em MDF nogueira.",
                                    "marceneiro-armario.jpg", 9000, 14000, 40))),
            new Provider("demo-paisagista@servify.demo", "Tiago Mendes", "Jardins do Tiago", "paisagista",
                    "Porto Alegre", "Três Figueiras", "51900000108",
                    "Projeto e execução de jardins, jardim vertical e manutenção mensal. Trabalho com plantas "
                            + "adaptadas ao clima do Sul.",
                    "avatar-08.jpg",
                    List.of(post("Jardim com deck de madeira, caminho de pedras e iluminação baixa.",
                                    "paisagista-jardim.jpg", null, null, 6),
                            post("Jardim vertical na sacada com samambaias e filodendros, irrigação automática.",
                                    "paisagista-vertical.jpg", 2500, 4000, 22))),
            new Provider("demo-personal@servify.demo", "Renata Lopes", "Movimente Personal", "personal-trainer",
                    "Porto Alegre", "Auxiliadora", "51900000109",
                    "Equipe de personal trainers. Treino funcional ao ar livre, musculação e corrida. "
                            + "Primeira aula experimental grátis.",
                    "avatar-09.jpg",
                    List.of(post("Treino funcional no parque com kettlebell e escada de agilidade, três vezes "
                                    + "por semana.",
                                    "personal-parque.jpg", 400, 600, 3))),
            new Provider("demo-fotografo@servify.demo", "Rafael Lima", "Lima Fotografia", "fotografo",
                    "Porto Alegre", "Centro Histórico", "51900000110",
                    "Casamentos, ensaios e eventos. Entrega das fotos editadas em até 15 dias.",
                    "avatar-10.jpg",
                    List.of(post("Ensaio pré-casamento no pôr do sol da orla do Guaíba.",
                                    "fotografo-casal.jpg", 700, 1200, 8),
                            post("Cobertura completa de casamento em vinícola na Serra, da cerimônia à festa.",
                                    "fotografo-casamento.jpg", 4500, 7000, 35))),
            new Provider("demo-confeiteira@servify.demo", "Neide Carvalho", "Doces da Neide", "confeiteiro",
                    "Porto Alegre", "Partenon", "51900000111",
                    "Bolos de aniversário, docinhos e kits de festa feitos em casa. Encomendas com três dias de "
                            + "antecedência.",
                    "avatar-11.jpg",
                    List.of(post("Bolo de dois andares com chantininho, morangos e ganache de chocolate.",
                                    "confeiteiro-bolo.jpg", 220, 350, 2),
                            post("Caixa com 16 brigadeiros gourmet: tradicional, pistache e coco.",
                                    "confeiteiro-brigadeiros.jpg", 70, 70, 11))),
            new Provider("demo-mecanico@servify.demo", "José Silva", "Silva Auto Center", "mecanico",
                    "Canoas", "Niterói", "51900000112",
                    "Mecânica geral, revisão, freios e suspensão. Orçamento detalhado antes de começar o serviço.",
                    "avatar-12.jpg",
                    List.of(post("Revisão completa dos 60 mil km: troca de óleo, filtros, velas e correias.",
                                    "mecanico-motor.jpg", 600, 900, 5),
                            post("Troca de discos e pastilhas de freio dianteiros, com sangria do sistema.",
                                    "mecanico-freio.jpg", 450, 700, 19))),
            new Provider("demo-pedreiro@servify.demo", "Rafael Antunes", "Rafa Reformas", "pedreiro",
                    "Viamão", "Centro", "51900000113",
                    "Reformas de banheiro, cozinha e área externa. Assentamento de porcelanato, alvenaria e "
                            + "churrasqueira.",
                    "avatar-13.jpg",
                    List.of(post("Banheiro reformado do zero: porcelanato grande, nicho no box e bancada "
                                    + "suspensa.",
                                    "pedreiro-banheiro.jpg", 7000, 11000, 9),
                            post("Área de churrasco coberta com churrasqueira de tijolinho e piso novo.",
                                    "pedreiro-churrasqueira.jpg", 15000, 22000, 45))));

    static final List<Client> CLIENTS = List.of(
            new Client(CLIENT_EMAIL, "Mariana Costa"),
            new Client("demo-cliente2@servify.demo", "Pedro Henrique Dias"),
            new Client("demo-cliente3@servify.demo", "Luiza Martins"),
            new Client("demo-cliente4@servify.demo", "Gabriel Rocha"));

    static final List<Review> REVIEWS = List.of(
            new Review(0, 0, 5, "Caprichosa e pontual. A sala ficou linda e ela deixou tudo limpo.", 2),
            new Review(1, 0, 5, "Ótimo acabamento, preço justo.", 10),
            new Review(2, 0, 4, "Trabalho muito bom, só atrasou um dia por causa da chuva.", 16),
            new Review(0, 1, 5, "Trocou o quadro todo e explicou cada circuito. Recomendo.", 4),
            new Review(3, 1, 5, null, 20),
            new Review(1, 2, 5, "Deixou o apartamento brilhando. Já marquei de novo.", 1),
            new Review(2, 2, 5, "Muito cuidadosa com as minhas coisas.", 8),
            new Review(3, 2, 4, "Boa faxina, chegou um pouco atrasada.", 14),
            new Review(0, 3, 4, "Resolveu o vazamento rápido.", 6),
            new Review(2, 4, 5, "Unhas perfeitas e ambiente super limpo.", 1),
            new Review(0, 4, 5, "Melhor alongamento que já fiz.", 7),
            new Review(1, 5, 5, "Degradê impecável, voltei três vezes já.", 3),
            new Review(3, 5, 4, "Bom corte, mas sábado é bem cheio.", 12),
            new Review(0, 6, 5, "A cozinha ficou igual ao projeto 3D. Montagem caprichada.", 9),
            new Review(2, 7, 5, "Transformou o nosso pátio.", 5),
            new Review(1, 8, 4, "Treinos puxados e divertidos.", 2),
            new Review(2, 9, 5, "As fotos do nosso ensaio ficaram lindas!", 7),
            new Review(0, 10, 5, "Bolo delicioso e lindo, todo mundo elogiou.", 1),
            new Review(3, 10, 5, "Brigadeiros maravilhosos.", 9),
            new Review(1, 11, 3, "Serviço bom, mas demorou mais do que o combinado.", 4),
            new Review(3, 11, 4, "Orçamento honesto.", 18),
            new Review(2, 12, 5, "Reforma do banheiro dentro do prazo e do orçamento.", 8));

    static final List<Chat> CHATS = List.of(
            new Chat(0, 0, 90, List.of(
                    new Line(true, "Olá! Vi seu trabalho no Servify. Vocês pintam apartamento de 2 dormitórios?"),
                    new Line(false, "Oi, Mariana! Pintamos sim. Qual o bairro?"),
                    new Line(true, "Menino Deus. Seria a sala e os dois quartos."),
                    new Line(false, "Ótimo, fica perto de mim. Posso passar amanhã às 9h para medir e "
                            + "fazer o orçamento?"))),
            new Chat(0, 1, 3 * 24 * 60, List.of(
                    new Line(true, "Boa tarde! O disjuntor desarma quando ligo o chuveiro. Consegue olhar "
                            + "essa semana?"),
                    new Line(false, "Boa tarde! Consigo na quinta de manhã. Provavelmente o disjuntor é "
                            + "menor do que o chuveiro pede, levo um novo."),
                    new Line(true, "Perfeito, quinta então. Obrigada!"))),
            new Chat(1, 0, 5 * 60, List.of(
                    new Line(true, "Oi, Juliana! Você faz textura em parede externa?"))));
}
