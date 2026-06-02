package com.axelor.gts.service.impl;

import com.axelor.gts.service.TirMessageProcessor;
import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Document;

@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Epd029ProcessorImpl extends AbstractTirProcessor implements TirMessageProcessor {
    @Override
    public String process(String xmlPayload) {
        try {
            Document doc = parseXml(xmlPayload);
            String guaranteeNumber = getField(doc, "GuaranteeNumber");
            saveMessage("EPD028", guaranteeNumber, null, "TRANSIT_ALLOWED", xmlPayload);
            return """
                    <EPD028>
                        <GuaranteeNumber>%s</GuaranteeNumber>
                        <CustomsIndex>CI-%s</CustomsIndex>
                        <Status>TRANSIT_ALLOWED</Status>
                    </EPD028>
                    """.formatted(guaranteeNumber, System.currentTimeMillis());
        } catch (Exception e) {
            return soapFault("PARSE_ERROR", e.getMessage());
        }
    }


}
