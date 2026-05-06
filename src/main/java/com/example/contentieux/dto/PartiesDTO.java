package com.example.contentieux.dto;

import com.example.contentieux.entity.enums.PositionOrange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PartiesDTO {

    private String societeGroupe;
    private String autresSocietes;
    private String clientInterne;

    @NotNull(message = "La position Orange est obligatoire")
    private PositionOrange positionOrange;

    @NotBlank(message = "Les parties adverses sont obligatoires")
    private String partiesAdverses;

    private String autresIntervenants;
}
