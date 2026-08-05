package com.prorrogacao_api.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;

public enum Position {
    GOLEIRO("Goleiro"),
    ZAGUEIRO("Zagueiro"),
    LATERAL("Lateral"),
    VOLANTE("Volante"),
    MEIA("Meia"),
    ATACANTE("Atacante");

    private final String label;

    Position(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static Position fromLabel(String label) {
        return Arrays.stream(values())
                .filter(position -> position.label.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Posição inválida: " + label));
    }
}
