package com.axelor.gts.service.impl;

import com.axelor.gts.dto.TirMessageDto;
import com.axelor.gts.service.TirMessageProcessor;
import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Epd015ProcessorImpl extends AbstractTirProcessor implements TirMessageProcessor{

    @Override
    protected String getMessageType() { return "EPD015"; }

    @Override
    protected String getSuccessStatus() { return "NOTIFICATION_SENT"; }

    @Override
    protected String buildSuccessResponse(TirMessageDto messageDto) {
        return """
            <EPD015>
                <GuaranteeNumber>%s</GuaranteeNumber>
                <IruReference>%s</IruReference>
                <CustomsIndex>CI-%s</CustomsIndex>
                <Status>NOTIFICATION_SENT</Status>
            </EPD015>
            """.formatted(messageDto.getGuaranteeNumber(), messageDto.getIruReference(), System.currentTimeMillis());
    }

}