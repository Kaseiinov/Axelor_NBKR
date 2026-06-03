package com.axelor.gts.web;

import com.axelor.rpc.ActionRequest;
import com.axelor.rpc.ActionResponse;
import com.axelor.gts.service.TirMessageService;
import com.google.inject.Inject;
import com.google.inject.servlet.RequestScoped;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class TirRequestController {

    @Inject
    private TirMessageService service;

    public void sendMessage(ActionRequest request, ActionResponse response) {
        String messageType    = (String) request.getContext().get("messageType");
        String guaranteeNumber = (String) request.getContext().get("guaranteeNumber");
        String iruReference   = (String) request.getContext().get("iruReference");
        String holderNumber   = (String) request.getContext().get("holderNumber");
        String vehicleNumber  = (String) request.getContext().get("vehicleNumber");

        String xmlPayload = buildXml(messageType, guaranteeNumber,
                iruReference, holderNumber, vehicleNumber);

        String result = service.process(xmlPayload);

        response.setValue("xmlResponse", result);
        response.setNotify("Message sent successfully!");
    }

    private String buildXml(String type, String guaranteeNumber,
                            String iruReference, String holderNumber,
                            String vehicleNumber) {
        return """
                <%s>
                    <GuaranteeNumber>%s</GuaranteeNumber>
                    <IruReference>%s</IruReference>
                    <HolderNumber>%s</HolderNumber>
                    <VehicleNumber>%s</VehicleNumber>
                </%s>
                """.formatted(
                        nullSafe(type),
                        nullSafe(guaranteeNumber),
                        nullSafe(iruReference),
                        nullSafe(holderNumber),
                        nullSafe(vehicleNumber),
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