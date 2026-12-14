package com.ecommerce.univ.paiement;

import com.ecommerce.univ.paiement.client.CommandeClient;
import com.ecommerce.univ.paiement.dto.*;
import com.ecommerce.univ.paiement.repository.PaiementRepository;
import com.ecommerce.univ.paiement.service.PaiementService;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PaiementServiceTest {
    @Test
    void amountComesFromOrder() {
        PaiementRepository repo = mock(PaiementRepository.class);
        CommandeClient commandes = mock(CommandeClient.class);
        when(commandes.getCommandeById(1L)).thenReturn(new CommandeDTO(1L, LocalDateTime.now(), "EN_ATTENTE", 100.0));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
        PaiementService service = new PaiementService(repo, new PaiementMapper(), commandes);

        var result = service.createPaiement(new PaiementRequestDTO(1L, "CARTE_BANCAIRE"));

        assertEquals(100.0, result.getMontant());
    }
}
