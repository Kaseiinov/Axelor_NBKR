package com.axelor.gts.web;

import com.axelor.gts.db.TirSendRequest;
import com.axelor.rpc.ActionRequest;
import com.axelor.rpc.ActionResponse;
import com.axelor.gts.service.TirMessageService;
import com.axelor.rpc.Context;
import com.google.inject.Inject;
import com.google.inject.servlet.RequestScoped;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class TirRequestController {

    @Inject
    private TirMessageService service;

    public void sendMessage(ActionRequest request, ActionResponse response) {
        Context context = request.getContext();
        TirSendRequest dto = context.asType(TirSendRequest.class);
        log.info("Receive TirSendRequest: {}", dto);

        String xmlPayload = buildXml(dto);

        String result = service.process(xmlPayload);

        if(!result.startsWith("<soap:Fault>")) {
            response.setNotify("Message sent successfully!");
        }else {
            response.setNotify("Validation error!");
        }

        response.setValue("xmlResponse", result);
    }

    private String buildXml(TirSendRequest dto) {
        return """
                <%s>
                    <GuaranteeNumber>%s</GuaranteeNumber>
                    <IruReference>%s</IruReference>
                    <HolderNumber>%s</HolderNumber>
                    <VehicleNumber>%s</VehicleNumber>
                </%s>
                """.formatted(
                        nullSafe(dto.getMessageType()),
                        nullSafe(dto.getGuaranteeNumber()),
                        nullSafe(dto.getIruReference()),
                        nullSafe(dto.getHolderNumber()),
                        nullSafe(dto.getVehicleNumber()),
                        nullSafe(dto.getMessageType())
        );
    }

    private String nullSafe(String value) {
        if (value == null || value.equals("null") || value.isBlank()) {
            return "";
        }
        return value;
    }
}