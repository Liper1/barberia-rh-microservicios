package com.barberia.service_servicios.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse
{
    private int status;
    private String mensaje;
    private long timestamp;
}
