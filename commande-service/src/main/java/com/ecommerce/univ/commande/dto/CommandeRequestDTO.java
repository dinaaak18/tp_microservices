package com.ecommerce.univ.commande.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public class CommandeRequestDTO {

    @NotEmpty @jakarta.validation.Valid private List<LigneCommandeRequestDTO> lignes;

    public CommandeRequestDTO() {}

    public CommandeRequestDTO(List<LigneCommandeRequestDTO> lignes) {
        this.lignes = lignes;
    }

    public List<LigneCommandeRequestDTO> getLignes() { return lignes; }
    public void setLignes(List<LigneCommandeRequestDTO> lignes) { this.lignes = lignes; }
}
