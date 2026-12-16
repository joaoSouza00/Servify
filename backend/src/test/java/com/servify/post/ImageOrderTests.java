package com.servify.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.servify.shared.exception.InvalidFieldException;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ImageOrderTests {

    private final UUID first = UUID.randomUUID();
    private final UUID second = UUID.randomUUID();

    @Test
    void misturaFotosMantidasEArquivosNovosNaOrdemPedida() {
        ImageOrder order = ImageOrder.parse(
                List.of(second.toString(), "new", first.toString(), "new"), Set.of(first, second), 2);

        assertThat(order.slots()).containsExactly(
                new ImageOrder.Slot(second, null),
                new ImageOrder.Slot(null, 0),
                new ImageOrder.Slot(first, null),
                new ImageOrder.Slot(null, 1));
    }

    @Test
    void exigePeloMenosUmaFoto() {
        assertThatThrownBy(() -> ImageOrder.parse(List.of(), Set.of(first), 0))
                .isInstanceOf(InvalidFieldException.class)
                .hasMessage("Envie pelo menos uma imagem.");
        assertThatThrownBy(() -> ImageOrder.parse(null, Set.of(first), 0))
                .isInstanceOf(InvalidFieldException.class);
    }

    @Test
    void aceitaNoMaximoCincoFotos() {
        List<String> six = Collections.nCopies(6, "new");

        assertThatThrownBy(() -> ImageOrder.parse(six, Set.of(), 6))
                .hasMessage("Envie no máximo 5 imagens.");
    }

    @Test
    void recusaFotoQueNaoEhDaPublicacao() {
        assertThatThrownBy(() -> ImageOrder.parse(List.of(UUID.randomUUID().toString()), Set.of(first), 0))
                .isInstanceOf(InvalidFieldException.class);
        assertThatThrownBy(() -> ImageOrder.parse(List.of("nao-e-um-id"), Set.of(first), 0))
                .isInstanceOf(InvalidFieldException.class);
    }

    @Test
    void recusaAMesmaFotoDuasVezes() {
        assertThatThrownBy(() -> ImageOrder.parse(List.of(first.toString(), first.toString()), Set.of(first), 0))
                .isInstanceOf(InvalidFieldException.class);
    }

    @Test
    void quantidadeDeArquivosPrecisaBaterComOsNew() {
        assertThatThrownBy(() -> ImageOrder.parse(List.of("new"), Set.of(), 2))
                .hasMessage("As imagens enviadas não conferem com a ordem informada.");
    }
}
