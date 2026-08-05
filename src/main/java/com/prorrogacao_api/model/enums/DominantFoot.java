package com.prorrogacao_api.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;

public enum DominantFoot {
    DIREITO("Direito"),
    ESQUERDO("Esquerdo"),
    AMBIDESTRO("Ambidestro");

    private final String label;

    DominantFoot(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static DominantFoot fromLabel(String label) {
        return Arrays.stream(values())
                .filter(foot -> foot.label.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pé dominante inválido: " + label));
    }
}
