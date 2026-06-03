package com.axelor.gts.service.impl;

import com.axelor.gts.db.TirMessage;
import com.axelor.gts.db.repo.TirMessageRepository;
import com.axelor.gts.dto.TirMessageDto;
import com.axelor.gts.exception.TirValidationException;
import com.axelor.gts.utils.SoapFaultBuilder;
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


    public String process(String xmlPayload) {
        try {
            Document doc = parseXml(xmlPayload);
            validateRequired(doc, "GuaranteeNumber", "IruReference", "HolderNumber");

            TirMessageDto messageDto = extractDto(doc, xmlPayload);

            if (isRejected(messageDto.getGuaranteeNumber())) {
                saveMessage("EPD016", messageDto, "REJECTED");
                return buildRejectedResponse(messageDto.getGuaranteeNumber());
            }

            saveMessage(getMessageType(), messageDto, getSuccessStatus());
            return buildSuccessResponse(messageDto);

        } catch (TirValidationException e) {
            return SoapFaultBuilder.build("CLIENT_VALIDATION_ERROR", e.getMessage());
        } catch (Exception e) {
            return SoapFaultBuilder.build("PARSE_ERROR", "Ошибка парсинга: " + e.getMessage());
        }
    }

    protected abstract String getMessageType();

    protected abstract String getSuccessStatus();

    protected abstract String buildSuccessResponse(TirMessageDto messageDto);

    private TirMessageDto extractDto(Document doc, String xmlPayload) {
        return TirMessageDto.builder()
                .guaranteeNumber(getField(doc, "GuaranteeNumber"))
                .iruReference(getField(doc, "IruReference"))
                .holderNumber(getField(doc, "HolderNumber"))
                .vehicleNumber(getField(doc, "VehicleNumber"))
                .xmlPayload(xmlPayload)
                .build();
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
    protected void saveMessage(String type, TirMessageDto messageDto, String status) {
        TirMessage message = new TirMessage();
        message.setMessageType(type);
        message.setGuaranteeNumber(messageDto.getGuaranteeNumber());
        message.setIruReference(messageDto.getIruReference());
        message.setStatus(status);
        message.setPayload(messageDto.getXmlPayload());
        repository.save(message);
        log.info("{} saved: guaranteeNumber {}, status {}", type, messageDto.getGuaranteeNumber(), status);
    }

}