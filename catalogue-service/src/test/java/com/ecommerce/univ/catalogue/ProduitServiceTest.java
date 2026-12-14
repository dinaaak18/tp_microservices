package com.ecommerce.univ.catalogue;

import com.ecommerce.univ.catalogue.dto.ProduitMapper;
import com.ecommerce.univ.catalogue.exception.ResourceNotFoundException;
import com.ecommerce.univ.catalogue.repository.ProduitRepository;
import com.ecommerce.univ.catalogue.service.ProduitService;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ProduitServiceTest {
    @Test
    void unknownProductThrowsNotFound() {
        ProduitRepository repo = mock(ProduitRepository.class);
        when(repo.findById(99L)).thenReturn(Optional.empty());
        ProduitService service = new ProduitService(repo, new ProduitMapper());

        assertThrows(ResourceNotFoundException.class, () -> service.getProduitById(99L));
    }
}
