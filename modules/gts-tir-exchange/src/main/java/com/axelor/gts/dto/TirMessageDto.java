package com.axelor.gts.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TirMessageDto {
    private final String guaranteeNumber;
    private final String iruReference;
    private final String holderNumber;
    private final String vehicleNumber;
    private final String xmlPayload;
}
