package com.tecnotecido.config;

import com.tecnotecido.model.Tecido;
import com.tecnotecido.repository.TecidoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** Insere tecidos de exemplo somente quando a tabela está vazia. */
@Configuration
public class DataLoader {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    @Bean
    CommandLineRunner carregarDadosIniciais(TecidoRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.saveAll(List.of(
                    new Tecido("Algodão Cru", "Algodão", "Bege", "120.00", "18.90", "30.00"),
                    new Tecido("Algodão Azul", "Algodão", "Azul", "5.00", "21.50", "10.00"),
                    new Tecido("Linho Branco", "Linho", "Branco", "3.00", "45.00", "8.00"),
                    new Tecido("Seda Pura", "Seda", "Vermelho", "25.50", "129.90", "10.00"),
                    new Tecido("Poliéster Preto", "Poliéster", "Preto", "200.00", "12.00", "50.00"),
                    new Tecido("Malha Cotton", "Algodão", "Cinza", "60.00", "27.80", "20.00"),
                    new Tecido("Tricoline Floral", "Algodão", "Estampado", "8.00", "24.90", "15.00"),
                    new Tecido("Cetim Champagne", "Poliéster", "Dourado", "40.00", "32.00", "12.00")
            ));
            log.info("Banco vazio: tecidos de exemplo cadastrados.");
        };
    }
}
