package com.ecommerce.univ.commande;

import com.ecommerce.univ.commande.client.CatalogueClient;
import com.ecommerce.univ.commande.dto.*;
import com.ecommerce.univ.commande.repository.CommandeRepository;
import com.ecommerce.univ.commande.service.CommandeService;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CommandeServiceTest {
    @Test
    void totalUsesCataloguePrice() {
        CommandeRepository repo = mock(CommandeRepository.class);
        CatalogueClient catalogue = mock(CatalogueClient.class);
        when(catalogue.getProduitById(1L)).thenReturn(new ProduitDTO(1L, "Clavier", "", 50.0, 10));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        CommandeService service = new CommandeService(repo, new CommandeMapper(), catalogue);

        var result = service.createCommande(new CommandeRequestDTO(List.of(new LigneCommandeRequestDTO(1L, 3))));

        assertEquals(150.0, result.getMontantTotal());
    }
}
