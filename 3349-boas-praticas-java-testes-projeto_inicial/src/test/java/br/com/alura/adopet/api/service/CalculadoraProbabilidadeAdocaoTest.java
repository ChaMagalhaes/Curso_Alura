package br.com.alura.adopet.api.service;

import br.com.alura.adopet.api.dto.CadastroAbrigoDto;
import br.com.alura.adopet.api.dto.CadastroPetDto;
import br.com.alura.adopet.api.model.Abrigo;
import br.com.alura.adopet.api.model.Pet;
import br.com.alura.adopet.api.model.ProbabilidadeAdocao;
import br.com.alura.adopet.api.model.TipoPet;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalculadoraProbabilidadeAdocaoTest {

    @Test
    @DisplayName("Probabilidade alta para gatos jovens com peso baixo")
    void probabilidadeAltaCenario1() {

        //ABRANGE

        Abrigo abrigo = new Abrigo(
                new CadastroAbrigoDto(
                        "Abrigo feliz",
                        "9499994444",
                        "abrigofeliz@gmail.com"
                )
        );

        Pet pet = new Pet(
                new CadastroPetDto(
                        TipoPet.GATO,
                        "Miau",
                        "Siames",
                        4,
                        "Cinza",
                        4.0f
                ), abrigo
        );

        CalculadoraProbabilidadeAdocao calculadora = new CalculadoraProbabilidadeAdocao();


        //ACTION
        ProbabilidadeAdocao probabilidade = calculadora.calcular(pet);

        //ASSERT
        Assertions.assertEquals(ProbabilidadeAdocao.ALTA, probabilidade);
    }

    @Test
    @DisplayName("Probabilidade média para gatos idosos com peso baixo")
    void probabilidadeMediaCenario1() {

        Abrigo abrigo = new Abrigo(
                new CadastroAbrigoDto(
                        "Abrigo feliz",
                        "9499994444",
                        "abrigofeliz@gmail.com"
                )
        );

        Pet pet = new Pet(
                new CadastroPetDto(
                        TipoPet.GATO,
                        "Miau",
                        "Siames",
                        15,
                        "Cinza",
                        4.0f
                ), abrigo
        );

        CalculadoraProbabilidadeAdocao calculadora = new CalculadoraProbabilidadeAdocao();
        ProbabilidadeAdocao probabilidade = calculadora.calcular(pet);

        Assertions.assertEquals(ProbabilidadeAdocao.MEDIA, probabilidade);
    }

}