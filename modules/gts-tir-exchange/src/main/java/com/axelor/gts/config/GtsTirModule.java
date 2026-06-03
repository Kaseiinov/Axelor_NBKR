package com.axelor.gts.config;

import com.axelor.app.AxelorModule;
import com.axelor.gts.service.TirMessageProcessor;
import com.axelor.gts.service.TirMessageService;
import com.axelor.gts.service.impl.*;
import com.axelor.gts.web.TirRequestController;
import com.axelor.gts.web.TirRestController;

public class GtsTirModule extends AxelorModule {

    @Override
    protected void configure() {
        bind(TirMessageProcessor.class).to(TirMessageProcessorImpl.class);
        bind(TirMessageService.class).to(TirMessageServiceImpl.class);
        bind(Epd015ProcessorImpl.class);
        bind(Epd016ProcessorImpl.class);
        bind(Epd028ProcessorImpl.class);
        bind(Epd029ProcessorImpl.class);
        bind(Epd045ProcessorImpl.class);
        bind(Epd051ProcessorImpl.class);
        bind(TirRequestController.class);
    }
}
