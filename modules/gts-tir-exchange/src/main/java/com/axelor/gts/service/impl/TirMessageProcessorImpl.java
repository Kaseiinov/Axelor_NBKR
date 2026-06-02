package com.axelor.gts.service.impl;

import com.axelor.gts.db.TirMessage;
import com.axelor.gts.db.repo.TirMessageRepository;
import com.axelor.gts.service.TirMessageProcessor;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Slf4j
@Singleton
public class TirMessageProcessorImpl implements TirMessageProcessor {

    private interface EpdMessageProcessor extends Function<String, String> {}

    private final Map<String, EpdMessageProcessor> processors = new HashMap<>();

    @Inject private Epd015ProcessorImpl epd015Processor;
    @Inject private Epd016ProcessorImpl epd016Processor;
    @Inject private Epd028ProcessorImpl epd028Processor;
    @Inject private Epd029ProcessorImpl epd029Processor;
    @Inject private Epd045ProcessorImpl epd045Processor;
    @Inject private Epd051ProcessorImpl epd051Processor;
    @Inject private TirMessageRepository tirMessageRepository;

    @Inject
    public void init() {
        processors.put("EPD015", epd015Processor::process);
        processors.put("EPD016", epd016Processor::process);
        processors.put("EPD028", epd028Processor::process);
        processors.put("EPD029", epd029Processor::process);
        processors.put("EPD045", epd045Processor::process);
        processors.put("EPD051", epd051Processor::process);
    }

    @Override
    public String process(String xmlPayload) {
        if (xmlPayload == null || xmlPayload.isBlank()) {
            return soapFault("CLIENT_VALIDATION_ERROR", "Пустой XML payload");
        }

        String messageType = detectMessageType(xmlPayload);
        log.info("Detected message type: {}", messageType);

        EpdMessageProcessor processor = processors.get(messageType);
        if (processor == null) {
            log.warn("Unknown message type: {}", messageType);
            return soapFault("UNKNOWN_MESSAGE_TYPE", "Неизвестный тип: " + messageType);
        }

        try {
            return processor.apply(xmlPayload);
        } catch (Exception e) {
            log.error("Error processing message type {}: {}", messageType, e.getMessage(), e);
            return soapFault("PROCESSING_ERROR", "Ошибка обработки: " + e.getMessage());
        }
    }

    private String detectMessageType(String xml) {
        int start = xml.indexOf('<');
        int end = xml.indexOf('>');
        if (start == -1 || end == -1) return "UNKNOWN";
        return xml.substring(start + 1, end).trim().toUpperCase();
    }

    private String soapFault(String code, String message) {
        return """
                <soap:Fault>
                    <faultcode>%s</faultcode>
                    <faultstring>%s</faultstring>
                </soap:Fault>
                """.formatted(code, message);
    }
}