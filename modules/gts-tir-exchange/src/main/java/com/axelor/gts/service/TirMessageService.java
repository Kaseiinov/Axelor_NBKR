package com.axelor.gts.service;

import com.axelor.gts.db.TirMessage;

import java.util.List;

public interface TirMessageService {
    String process(String xmlPayload);

    List<TirMessage> getTirMessages();
}
