package com.axelor.gts.service;

import com.axelor.gts.db.TirMessage;

import java.util.List;

public interface TirMessageProcessor {

    String process(String xmlPayload);
}
