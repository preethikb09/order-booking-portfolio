package com.assessment.orderbooking.service;

import com.assessment.orderbooking.persistence.entity.TraderEntity;
import com.assessment.orderbooking.persistence.repository.TraderRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TraderService {

    private final TraderRepository traderRepository;

    public TraderService(TraderRepository traderRepository) {
        this.traderRepository = traderRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public TraderEntity getOrCreateLocked(String traderId) {
        return traderRepository.findByTraderIdForUpdate(traderId)
            .orElseGet(() -> createAndRecoverIfNeeded(traderId));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public TraderEntity lockExisting(Long traderPk) {
        return traderRepository.findByIdForUpdate(traderPk)
            .orElseThrow(() -> new IllegalStateException("Trader %s was not found.".formatted(traderPk)));
    }

    private TraderEntity createAndRecoverIfNeeded(String traderId) {
        try {
            return traderRepository.saveAndFlush(new TraderEntity(traderId));
        } catch (DataIntegrityViolationException ex) {
            return traderRepository.findByTraderIdForUpdate(traderId)
                .orElseThrow(() -> ex);
        }
    }
}
