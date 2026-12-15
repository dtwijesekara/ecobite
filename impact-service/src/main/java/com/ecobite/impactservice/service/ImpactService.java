package com.ecobite.impactservice.service;

import com.ecobite.impactservice.dto.ImpactRecordResponse;
import com.ecobite.impactservice.dto.ImpactRequest;
import com.ecobite.impactservice.dto.ImpactSummaryResponse;

import java.util.List;

public interface ImpactService {

    record RecordResult(ImpactRecordResponse record, boolean created) {
    }

    RecordResult recordImpact(ImpactRequest request);

    List<ImpactRecordResponse> getAllRecords();

    ImpactSummaryResponse getSummary();
}
