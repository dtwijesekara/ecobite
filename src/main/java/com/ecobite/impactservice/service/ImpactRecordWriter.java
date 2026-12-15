package com.ecobite.impactservice.service;

import com.ecobite.impactservice.entity.ImpactRecord;
import com.ecobite.impactservice.repository.ImpactRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ImpactRecordWriter {

    private final ImpactRecordRepository repository;

    public ImpactRecordWriter(ImpactRecordRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ImpactRecord saveNewRecord(ImpactRecord record) {
        return repository.saveAndFlush(record);
    }
}
