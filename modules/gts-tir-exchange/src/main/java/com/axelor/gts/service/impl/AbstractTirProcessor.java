package com.axelor.gts.service.impl;

import com.axelor.gts.db.TirMessage;
import com.axelor.gts.db.repo.TirMessageRepository;
import com.axelor.gts.exception.TirValidationException;
import com.google.inject.Inject;
import com.google.inject.persist.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;

@Slf4j
public abstract class AbstractTirProcessor {

    @Inject
    protected TirMessageRepository repository;


    protected abstract String getMessageType();

    protected abstract String getSuccessStatus();

    protected abstract String buildSuccessResponse(String guaranteeNumber, String iruReference);

    public String process(String xmlPayload) {
        try {
            Document doc = parseXml(xmlPayload);
            validateRequired(doc, "GuaranteeNumber", "IruReference", "HolderNumber");

            String guaranteeNumber = getField(doc, "GuaranteeNumber");
            String iruReference    = getField(doc, "IruReference");

            if (isRejected(guaranteeNumber)) {
                saveMessage("EPD016", guaranteeNumber, iruReference, "REJECTED", xmlPayload);
                return buildRejectedResponse(guaranteeNumber);
            }

            saveMessage(getMessageType(), guaranteeNumber, iruReference, getSuccessStatus(), xmlPayload);
            return buildSuccessResponse(guaranteeNumber, iruReference);

        } catch (TirValidationException e) {
            return soapFault("CLIENT_VALIDATION_ERROR", e.getMessage());
        } catch (Exception e) {
            return soapFault("PARSE_ERROR", "Ошибка парсинга: " + e.getMessage());
        }
    }


    protected void validateRequired(Document doc, String... fields) {
        for (String field : fields) {
            String value = getField(doc, field);
            if (value == null || value.isBlank()) {
                throw new TirValidationException("Отсутствует элемент: " + field);
            }
        }
    }

    protected boolean isRejected(String guaranteeNumber) {
        return !guaranteeNumber.startsWith("KG");
    }

    protected String buildRejectedResponse(String guaranteeNumber) {
        return """
                <EPD016>
                    <GuaranteeNumber>%s</GuaranteeNumber>
                    <Status>REJECTED</Status>
                    <Reason>Unknown country</Reason>
                </EPD016>
                """.formatted(guaranteeNumber);
    }

    protected Document parseXml(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new ByteArrayInputStream(xml.getBytes()));
    }

    protected String getField(Document doc, String tagName) {
        NodeList list = doc.getElementsByTagName(tagName);
        if (list.getLength() == 0) return null;
        return list.item(0).getTextContent();
    }

    @Transactional
    protected void saveMessage(String type, String guaranteeNumber,
                               String iruReference, String status, String payload) {
        TirMessage message = new TirMessage();
        message.setMessageType(type);
        message.setGuaranteeNumber(guaranteeNumber);
        message.setIruReference(iruReference);
        message.setStatus(status);
        message.setPayload(payload);
        repository.save(message);
        log.info("{} saved: guaranteeNumber={}, status={}", type, guaranteeNumber, status);
    }

    protected String soapFault(String code, String message) {
        return """
                <soap:Fault>
                    <faultcode>%s</faultcode>
                    <faultstring>%s</faultstring>
                </soap:Fault>
                """.formatted(code, message);
    }
}