package com.ecobite.impactservice.service;

import com.ecobite.impactservice.calculator.CarbonCalculator;
import com.ecobite.impactservice.calculator.CarbonCalculatorRegistry;
import com.ecobite.impactservice.dto.ImpactRecordResponse;
import com.ecobite.impactservice.dto.ImpactRequest;
import com.ecobite.impactservice.dto.ImpactSummaryResponse;
import com.ecobite.impactservice.entity.ImpactRecord;
import com.ecobite.impactservice.exception.ConflictingImpactException;
import com.ecobite.impactservice.repository.ImpactRecordRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ImpactServiceImpl implements ImpactService {

    private final ImpactRecordRepository repository;
    private final ImpactRecordWriter writer;
    private final CarbonCalculatorRegistry calculatorRegistry;

    public ImpactServiceImpl(
            ImpactRecordRepository repository,
            ImpactRecordWriter writer,
            CarbonCalculatorRegistry calculatorRegistry) {
        this.repository = repository;
        this.writer = writer;
        this.calculatorRegistry = calculatorRegistry;
    }

    @Override
    public RecordResult recordImpact(ImpactRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        double weightKg = request.weightKg() != null ? request.weightKg() : Double.NaN;
        if (!Double.isFinite(weightKg) || weightKg <= 0.0) {
            throw new IllegalArgumentException("weightKg must be a finite positive number");
        }

        Optional<ImpactRecord> existing = repository.findByClaimId(request.claimId());
        if (existing.isPresent()) {
            return handleExisting(existing.get(), request);
        }

        CarbonCalculator calculator = calculatorRegistry.getCalculator(request.category());
        ImpactRecord newRecord = new ImpactRecord(
                request.claimId(),
                request.donorId(),
                request.charityId(),
                request.category(),
                weightKg,
                calculator.calculateCo2eKg(weightKg),
                calculator.calculateEstimatedMeals(weightKg),
                calculator.getFactorVersion(),
                LocalDateTime.now()
        );

        try {
            ImpactRecord saved = writer.saveNewRecord(newRecord);
            return new RecordResult(toResponse(saved), true);
        } catch (DataIntegrityViolationException ex) {
            ImpactRecord stored = repository.findByClaimId(request.claimId())
                    .orElseThrow(() -> ex);
            return handleExisting(stored, request);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImpactRecordResponse> getAllRecords() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ImpactSummaryResponse getSummary() {
        Object[] row = repository.fetchSummaryAggregates();
        if (row == null || row.length == 0) {
            return new ImpactSummaryResponse(0L, 0.0, 0.0, 0.0);
        }
        Object[] aggregates = (row[0] instanceof Object[] nested) ? nested : row;
        long totalClaims = ((Number) aggregates[0]).longValue();
        double totalWeightKg = roundTwoDecimals(((Number) aggregates[1]).doubleValue());
        double totalCo2eKg = roundTwoDecimals(((Number) aggregates[2]).doubleValue());
        double totalMeals = roundTwoDecimals(((Number) aggregates[3]).doubleValue());
        return new ImpactSummaryResponse(totalClaims, totalWeightKg, totalCo2eKg, totalMeals);
    }

    private RecordResult handleExisting(ImpactRecord existing, ImpactRequest request) {
        if (!matchesPayload(existing, request)) {
            throw new ConflictingImpactException(
                    "Impact record already exists for claimId " + request.claimId() + " with different payload");
        }
        return new RecordResult(toResponse(existing), false);
    }

    private boolean matchesPayload(ImpactRecord existing, ImpactRequest request) {
        return Objects.equals(existing.getDonorId(), request.donorId())
                && Objects.equals(existing.getCharityId(), request.charityId())
                && existing.getCategory() == request.category()
                && Double.compare(existing.getWeightKg(), request.weightKg()) == 0;
    }

    private ImpactRecordResponse toResponse(ImpactRecord r) {
        return new ImpactRecordResponse(
                r.getId(),
                r.getClaimId(),
                r.getDonorId(),
                r.getCharityId(),
                r.getCategory(),
                r.getWeightKg(),
                r.getEstimatedCo2eKg(),
                r.getEstimatedMeals(),
                r.getFactorVersion(),
                r.getRecordedAt()
        );
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
