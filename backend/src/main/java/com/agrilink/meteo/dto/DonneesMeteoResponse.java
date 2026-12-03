
package com.agrilink.meteo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.agrilink.meteo.entity.DonneesMeteo;

public record DonneesMeteoResponse(
    LocalDateTime date,
    BigDecimal temperature,
    BigDecimal precipitations,
    BigDecimal humidite,
    BigDecimal vent
) {

    public static DonneesMeteoResponse from(DonneesMeteo meteo) {
        return new DonneesMeteoResponse(
            meteo.getDate(),
            meteo.getTemperature(),
            meteo.getPrecipitations(),
            meteo.getHumidite(),
            meteo.getVent()
        );
    }
}
