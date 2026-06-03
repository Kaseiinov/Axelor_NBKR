package com.axelor.gts.web;

import com.axelor.gts.dto.TirMessageDto;
import com.axelor.rpc.ActionRequest;
import com.axelor.rpc.ActionResponse;
import com.axelor.gts.service.TirMessageService;
import com.google.inject.Inject;
import com.google.inject.servlet.RequestScoped;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Document;

@Slf4j
@RequestScoped
public class TirRequestController {

    @Inject
    private TirMessageService service;

    public void sendMessage(ActionRequest request, ActionResponse response) {
        String messageType = (String) request.getContext().get("messageType");

        TirMessageDto messageDto = extractDto(request);

        String xmlPayload = buildXml(messageType, messageDto);

        String result = service.process(xmlPayload);

        response.setValue("xmlResponse", result);
        response.setNotify("Message sent successfully!");
    }

    private TirMessageDto extractDto(ActionRequest request) {
        return TirMessageDto.builder()
                .guaranteeNumber( (String) request.getContext().get("guaranteeNumber"))
                .iruReference( (String) request.getContext().get("iruReference"))
                .holderNumber( (String) request.getContext().get("holderNumber"))
                .vehicleNumber( (String) request.getContext().get("vehicleNumber"))
                .build();
    }

    private String buildXml(String type, TirMessageDto messageDto) {
        return """
                <%s>
                    <GuaranteeNumber>%s</GuaranteeNumber>
                    <IruReference>%s</IruReference>
                    <HolderNumber>%s</HolderNumber>
                    <VehicleNumber>%s</VehicleNumber>
                </%s>
                """.formatted(
                        nullSafe(type),
                        nullSafe(messageDto.getGuaranteeNumber()),
                        nullSafe(messageDto.getIruReference()),
                        nullSafe(messageDto.getHolderNumber()),
                        nullSafe(messageDto.getVehicleNumber()),
                        nullSafe(type)
        );
    }



    private String nullSafe(String value) {
        if (value == null || value.equals("null") || value.isBlank()) {
            return "";
        }
        return value;
    }
}