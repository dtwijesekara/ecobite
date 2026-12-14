package com.ecobite.partnerservice.service;

import com.ecobite.partnerservice.dto.PartnerRequestDTO;
import com.ecobite.partnerservice.dto.PartnerResponseDTO;
import com.ecobite.partnerservice.entity.*;
import com.ecobite.partnerservice.exception.DuplicateResourceException;
import com.ecobite.partnerservice.exception.ResourceNotFoundException;
import com.ecobite.partnerservice.repository.PartnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PartnerServiceImpl implements PartnerService {

    private final PartnerRepository partnerRepository;

    @Override
    public PartnerResponseDTO createPartner(PartnerRequestDTO dto, PartnerType type) {
        if (partnerRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Partner with email " + dto.getEmail() + " already exists");
        }

        Partner partner = new Partner();
        partner.setName(dto.getName());
        partner.setEmail(dto.getEmail());
        partner.setPhone(dto.getPhone());
        partner.setAddress(dto.getAddress());
        partner.setPartnerType(type);
        partner.setVerificationStatus(VerificationStatus.PENDING);

        if (type == PartnerType.DONOR) {
            DonorDetails d = new DonorDetails();
            d.setBusinessType(dto.getBusinessType());
            d.setHygieneRating(dto.getHygieneRating());
            d.setPartner(partner);
            partner.setDonorDetails(d);
        }

        if (type == PartnerType.CHARITY) {
            CharityDetails c = new CharityDetails();
            c.setRegistrationNumber(dto.getRegistrationNumber());
            c.setServiceArea(dto.getServiceArea());
            c.setCapacity(dto.getCapacity());
            c.setPartner(partner);
            partner.setCharityDetails(c);
        }

        Partner saved = partnerRepository.save(partner);
        return toResponse(saved);
    }

    @Override
    public List<PartnerResponseDTO> getAllPartners() {
        return partnerRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PartnerResponseDTO getPartnerById(Long id) {
        Partner partner = partnerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found with id " + id));
        return toResponse(partner);
    }

    @Override
    public PartnerResponseDTO updatePartner(Long id, PartnerRequestDTO dto) {
        Partner partner = partnerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found with id " + id));

        if (!partner.getEmail().equals(dto.getEmail())) {
            if (partnerRepository.existsByEmail(dto.getEmail())) {
                throw new DuplicateResourceException("Email already exists");
            }
            partner.setEmail(dto.getEmail());
        }
        partner.setName(dto.getName());
        partner.setPhone(dto.getPhone());
        partner.setAddress(dto.getAddress());

        if (partner.getPartnerType() == PartnerType.DONOR && partner.getDonorDetails() != null) {
            partner.getDonorDetails().setBusinessType(dto.getBusinessType());
            partner.getDonorDetails().setHygieneRating(dto.getHygieneRating());
        }

        if (partner.getPartnerType() == PartnerType.CHARITY && partner.getCharityDetails() != null) {
            partner.getCharityDetails().setRegistrationNumber(dto.getRegistrationNumber());
            partner.getCharityDetails().setServiceArea(dto.getServiceArea());
            partner.getCharityDetails().setCapacity(dto.getCapacity());
        }

        return toResponse(partnerRepository.save(partner));
    }

    @Override
    public void deletePartner(Long id) {
        if (!partnerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Partner not found with id " + id);
        }
        partnerRepository.deleteById(id);
    }

    private PartnerResponseDTO toResponse(Partner p) {
        PartnerResponseDTO res = new PartnerResponseDTO();
        res.setPartnerId(p.getPartnerId());
        res.setName(p.getName());
        res.setEmail(p.getEmail());
        res.setPhone(p.getPhone());
        res.setAddress(p.getAddress());
        res.setPartnerType(p.getPartnerType());
        res.setVerificationStatus(p.getVerificationStatus());
        res.setVerifiedAt(p.getVerifiedAt());
        res.setVerificationReason(p.getVerificationReason());
        res.setCreatedAt(p.getCreatedAt());

        if (p.getDonorDetails() != null) {
            res.setBusinessType(p.getDonorDetails().getBusinessType());
            res.setHygieneRating(p.getDonorDetails().getHygieneRating());
        }
        if (p.getCharityDetails() != null) {
            res.setRegistrationNumber(p.getCharityDetails().getRegistrationNumber());
            res.setServiceArea(p.getCharityDetails().getServiceArea());
            res.setCapacity(p.getCharityDetails().getCapacity());
        }
        return res;
    }
}