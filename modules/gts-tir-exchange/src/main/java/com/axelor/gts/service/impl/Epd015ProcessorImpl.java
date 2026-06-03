package com.axelor.gts.service.impl;

import com.axelor.gts.db.TirMessage;
import com.axelor.gts.db.repo.TirMessageRepository;
import com.axelor.gts.exception.TirValidationException;
import com.axelor.gts.service.TirMessageProcessor;
import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;

@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Epd015ProcessorImpl extends AbstractTirProcessor implements TirMessageProcessor{

    @Override
    public String process(String xmlPayload) {
        try {
            Document doc = parseXml(xmlPayload);
            validateRequired(doc, "GuaranteeNumber", "IruReference", "HolderNumber");

            String guaranteeNumber = getField(doc, "GuaranteeNumber");
            String iruReference = getField(doc, "IruReference");

            if (isRejected(guaranteeNumber)) {
                saveMessage("EPD016", guaranteeNumber, iruReference, "REJECTED", xmlPayload);
                return buildRejectedResponse(guaranteeNumber);
            }

            saveMessage("EPD015", guaranteeNumber, iruReference, "NOTIFICATION_SENT", xmlPayload);
            return """
                    <EPD015>
                        <GuaranteeNumber>%s</GuaranteeNumber>
                        <IruReference>%s</IruReference>
                        <CustomsIndex>CI-%s</CustomsIndex>
                        <Status>NOTIFICATION_SENT</Status>
                    </EPD015>
                    """.formatted(guaranteeNumber, iruReference, System.currentTimeMillis());

        }catch (TirValidationException e) {
            return soapFault("CLIENT_VALIDATION_ERROR", e.getMessage());
        }  catch (Exception e) {
            return soapFault("PARSE_ERROR", "Ошибка парсинга: " + e.getMessage());
        }
    }

}