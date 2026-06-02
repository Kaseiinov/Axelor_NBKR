package com.axelor.gts.service.impl;

import com.axelor.gts.db.TirMessage;
import com.axelor.gts.db.repo.TirMessageRepository;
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

    private final TirMessageRepository repository;

    @Override
    public String process(String xmlPayload) {
        try {
            Document doc = parseXml(xmlPayload);
            String guaranteeNumber = getField(doc, "GuaranteeNumber");
            String iruReference    = getField(doc, "IruReference");
            String holderNumber    = getField(doc, "HolderNumber");

            if (holderNumber == null || holderNumber.isBlank())
                return soapFault("CLIENT_VALIDATION_ERROR", "Отсутствует HolderNumber");

            if (guaranteeNumber == null || guaranteeNumber.isBlank())
                return soapFault("CLIENT_VALIDATION_ERROR", "Отсутствует GuaranteeNumber");

            if (!guaranteeNumber.startsWith("KG")) {
                saveMessage("EPD016", guaranteeNumber, iruReference, "REJECTED", xmlPayload);
                return """
                        <EPD016>
                            <GuaranteeNumber>%s</GuaranteeNumber>
                            <Status>REJECTED</Status>
                        </EPD016>
                        """.formatted(guaranteeNumber);
            }

            saveMessage("EPD015", guaranteeNumber, iruReference, "NOTIFICATION_SENT", xmlPayload);
            return """
                    <EPD028>
                        <GuaranteeNumber>%s</GuaranteeNumber>
                        <IruReference>%s</IruReference>
                        <CustomsIndex>CI-%s</CustomsIndex>
                        <Status>NOTIFICATION_SENT</Status>
                    </EPD028>
                    """.formatted(guaranteeNumber, iruReference, System.currentTimeMillis());

        } catch (Exception e) {
            return soapFault("PARSE_ERROR", "Ошибка парсинга: " + e.getMessage());
        }
    }

}