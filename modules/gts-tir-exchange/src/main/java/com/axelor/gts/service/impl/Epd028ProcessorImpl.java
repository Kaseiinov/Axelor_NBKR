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
public class Epd028ProcessorImpl extends AbstractTirProcessor implements TirMessageProcessor {

    @Override
    protected String getMessageType() { return "EPD028"; }

    @Override
    protected String getSuccessStatus() { return "CUSTOMS_INDEX_ASSIGNED"; }

    @Override
    protected String buildSuccessResponse(TirMessageDto messageDto) {
        return """
                <EPD028>
                    <GuaranteeNumber>%s</GuaranteeNumber>
                    <CustomsIndex>CI-%s</CustomsIndex>
                    <Status>CUSTOMS_INDEX_ASSIGNED</Status>
                </EPD028>
                """.formatted(messageDto.getGuaranteeNumber(), System.currentTimeMillis());
    }


}
