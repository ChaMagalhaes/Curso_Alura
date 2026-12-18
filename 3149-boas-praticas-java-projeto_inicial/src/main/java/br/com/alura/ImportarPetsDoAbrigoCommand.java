package br.com.alura;

import br.com.alura.client.ClienteHttpConfiguration;
import br.com.alura.service.PetService;

import java.io.IOException;

public class ImportarPetsDoAbrigoCommand implements Command{
    @Override
    public void execute() {
        try{
            ClienteHttpConfiguration client = new ClienteHttpConfiguration();
            PetService petService = new PetService(client);

            petService.importarPetsDoAbrigo();
        }catch(IOException | InterruptedException ex) {
            System.out.println(ex.getMessage());
        }

    }
}
