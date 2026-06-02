package com.axelor.gts.service.impl;

import com.axelor.gts.db.TirMessage;
import com.axelor.gts.db.repo.TirMessageRepository;
import com.axelor.gts.service.TirMessageProcessor;
import com.axelor.gts.service.TirMessageService;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class TirMessageServiceImpl implements TirMessageService {

    @Inject private TirMessageProcessor processor;
    @Inject private TirMessageRepository repository;

    @Override
    public String process(String xmlPayload) {
        return processor.process(xmlPayload);
    }

    @Override
    public List<TirMessage> getTirMessages() {
        return repository.all().fetch();
    }
}