package com.axelor.gts.service.impl;

import com.axelor.gts.dto.TirMessageDto;
import com.axelor.gts.exception.TirValidationException;
import com.axelor.gts.service.TirMessageProcessor;
import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.w3c.dom.Document;

@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Epd045ProcessorImpl extends AbstractTirProcessor implements TirMessageProcessor {

    @Override
    protected String getMessageType() { return "EPD045"; }

    @Override
    protected String getSuccessStatus() { return "COMPLETED"; }

    @Override
    protected String buildSuccessResponse(TirMessageDto messageDto) {
        return """
                <EPD045>
                    <GuaranteeNumber>%s</GuaranteeNumber>
                    <CustomsIndex>CI-%s</CustomsIndex>
                    <Status>COMPLETED</Status>
                </EPD045>
                """.formatted(messageDto.getGuaranteeNumber(), System.currentTimeMillis());
    }
}
