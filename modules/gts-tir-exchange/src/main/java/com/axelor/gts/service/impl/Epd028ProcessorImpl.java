package com.axelor.gts.service.impl;

import com.axelor.gts.exception.TirValidationException;
import com.axelor.gts.service.TirMessageProcessor;
import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Document;

@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Epd028ProcessorImpl extends AbstractTirProcessor implements TirMessageProcessor {

    @Override
    public String process(String xmlPayload) {
        try {
            Document doc = parseXml(xmlPayload);
            validateRequired(doc, "GuaranteeNumber", "HolderNumber", "IruReference");

            String guaranteeNumber = getField(doc, "GuaranteeNumber");
            String iruReference    = getField(doc, "IruReference");

            if (isRejected(guaranteeNumber)) {
                saveMessage("EPD016", guaranteeNumber, iruReference, "REJECTED", xmlPayload);
                return buildRejectedResponse(guaranteeNumber);
            }

            saveMessage("EPD028", guaranteeNumber, iruReference, "CUSTOMS_INDEX_ASSIGNED", xmlPayload);
            return """
                    <EPD028>
                        <GuaranteeNumber>%s</GuaranteeNumber>
                        <CustomsIndex>CI-%s</CustomsIndex>
                        <Status>CUSTOMS_INDEX_ASSIGNED</Status>
                    </EPD028>
                    """.formatted(guaranteeNumber, System.currentTimeMillis());
        } catch (TirValidationException e) {
            return soapFault("CLIENT_VALIDATION_ERROR", e.getMessage());
        } catch (Exception e) {
            return soapFault("PARSE_ERROR", e.getMessage());
        }
    }


}
